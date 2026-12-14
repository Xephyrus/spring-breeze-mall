package cn.breeze.modules.promotion.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dto.OrderSearchParams;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.promotion.entity.dos.GroupBuy;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.entity.dto.search.PromotionGoodsSearchParams;
import cn.breeze.modules.promotion.entity.enums.PromotionsScopeTypeEnum;
import cn.breeze.modules.promotion.entity.vos.GroupBuyMemberVO;
import cn.breeze.modules.promotion.entity.vos.GroupBuyShareVO;
import cn.breeze.modules.promotion.entity.vos.GroupBuyVO;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import cn.breeze.trigger.interfaces.TimeTrigger;
import cn.breeze.trigger.model.TimeTriggerMsg;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

/**
 * 拼团活动的人数与商品范围断言。
 *
 * <p>拼团有三处容易算错、且错了会直接影响钱与展示的地方：
 *
 * <ul>
 *   <li>**待成团人数** = 成团所需人数 - 已支付参团人数；订单一旦进入「待发货」说明团已满，
 *       必须强制为 0，否则分享页会一直显示"还差 N 人"骗人继续拉人；
 *   <li>**商品互斥**：同一 SKU 在同一时间段不能同时参加秒杀与拼团，重复参加会让两个活动
 *       都以为自己卖得动，库存与价格双算；
 *   <li>**结束时间延任务**：改活动结束时间必须重新投递延时任务，否则旧任务按旧时间触发，
 *       活动提前/延后结束。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class GroupBuyServiceImplTest {

    private static final String GROUP_BUY_ID = "GB-1";
    private static final String SKU_ID = "SKU-1";
    private static final String LEADER_SN = "ORDER-LEADER";

    private GoodsSkuService goodsSkuService;
    private MemberService memberService;
    private OrderService orderService;
    private TimeTrigger timeTrigger;
    private PromotionGoodsService promotionGoodsService;
    private GroupBuyServiceImpl groupBuyService;

    @BeforeEach
    void setUp() {
        goodsSkuService = mock(GoodsSkuService.class);
        memberService = mock(MemberService.class);
        orderService = mock(OrderService.class);
        timeTrigger = mock(TimeTrigger.class);
        promotionGoodsService = mock(PromotionGoodsService.class);
        groupBuyService = spy(new GroupBuyServiceImpl(
                goodsSkuService,
                memberService,
                orderService,
                timeTrigger,
                promotionGoodsService,
                new RocketmqCustomProperties(),
                mock(ApplicationEventPublisher.class),
                mock(cn.breeze.modules.promotion.repository.GroupBuyRepository.class)));
    }

    @DisplayName("活动不存在：查详情报 GROUP_BUY_NOT_EXIST_ERROR")
    @Test
    void getGroupBuyVoRejectsMissingActivity() {
        doReturn(null).when(groupBuyService).getById(GROUP_BUY_ID);

        assertThatThrownBy(() -> groupBuyService.getGroupBuyVO(GROUP_BUY_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.GROUP_BUY_NOT_EXIST_ERROR.message());
    }

    @DisplayName("查详情：按活动主键带出促销商品")
    @Test
    void getGroupBuyVoLoadsPromotionGoods() {
        doReturn(groupBuy(3)).when(groupBuyService).getById(GROUP_BUY_ID);
        PromotionGoods goods = new PromotionGoods();
        goods.setSkuId(SKU_ID);
        when(promotionGoodsService.listFindAll(any(PromotionGoodsSearchParams.class)))
                .thenReturn(List.of(goods));

        GroupBuyVO vo = groupBuyService.getGroupBuyVO(GROUP_BUY_ID);

        assertThat(vo.getId()).isEqualTo(GROUP_BUY_ID);
        assertThat(vo.getPromotionGoodsList()).hasSize(1);
        ArgumentCaptor<PromotionGoodsSearchParams> captor = ArgumentCaptor.forClass(PromotionGoodsSearchParams.class);
        verify(promotionGoodsService).listFindAll(captor.capture());
        assertThat(captor.getValue().getPromotionId()).isEqualTo(GROUP_BUY_ID);
    }

    @DisplayName("活动不存在：参团成员返回空，且不查订单")
    @Test
    void getGroupBuyMemberReturnsEmptyWhenActivityMissing() {
        doReturn(null).when(groupBuyService).getById(GROUP_BUY_ID);

        assertThat(groupBuyService.getGroupBuyMember(GROUP_BUY_ID)).isEmpty();
        verify(orderService, never()).queryListByParams(any(OrderSearchParams.class));
    }

    @DisplayName("参团成员：满团（待发货）与已成团的都不再展示")
    @Test
    void getGroupBuyMemberSkipsCompletedGroups() {
        doReturn(groupBuy(2)).when(groupBuyService).getById(GROUP_BUY_ID);
        Order leader = order(LEADER_SN, "M-1", OrderStatusEnum.PAID);
        // 第二单已被拉入同一团（parentOrderSn 非空），但成员列表按团长订单聚合，这里只造团长单
        when(orderService.queryListByParams(any(OrderSearchParams.class))).thenReturn(List.of(leader));
        when(memberService.getById("M-1")).thenReturn(member("M-1"));
        // 已参团 1 人（含团长）
        when(orderService.queryCountByPromotion(PromotionTypeEnum.GROUP_BUY.name(), "PAID", LEADER_SN, LEADER_SN))
                .thenReturn(1L);
        when(orderService.getBySn(LEADER_SN)).thenReturn(leader);

        List<GroupBuyMemberVO> members = groupBuyService.getGroupBuyMember(GROUP_BUY_ID);

        assertThat(members).hasSize(1);
        assertThat(members.get(0).getGroupNum()).isEqualTo(2);
        assertThat(members.get(0).getGroupedNum()).isEqualTo(1L);
        assertThat(members.get(0).getToBeGroupedNum()).isEqualTo(1L);
    }

    @DisplayName("参团成员：订单进入待发货说明团已满，待成团人数必须归零")
    @Test
    void getGroupBuyMemberZeroesPendingCountForUndeliveredOrder() {
        doReturn(groupBuy(2)).when(groupBuyService).getById(GROUP_BUY_ID);
        Order order = order(LEADER_SN, "M-1", OrderStatusEnum.UNDELIVERED);
        when(orderService.queryListByParams(any(OrderSearchParams.class))).thenReturn(List.of(order));
        when(memberService.getById("M-1")).thenReturn(member("M-1"));
        when(orderService.queryCountByPromotion(PromotionTypeEnum.GROUP_BUY.name(), "PAID", LEADER_SN, LEADER_SN))
                .thenReturn(1L);
        when(orderService.getBySn(LEADER_SN)).thenReturn(order);

        assertThat(groupBuyService.getGroupBuyMember(GROUP_BUY_ID)).isEmpty();
    }

    @DisplayName("关闭的活动（起止为空）：不重建商品、不投递延时任务，但要清理虚构团")
    @Test
    void updatePromotionsGoodsSkipsClosedActivity() {
        // 状态是计算属性：startTime/endTime 都为空时 getPromotionStatus() 返回 CLOSE
        GroupBuy promotions = groupBuy(2);
        promotions.setStartTime(null);
        promotions.setEndTime(null);
        promotions.setScopeType(PromotionsScopeTypeEnum.PORTION_GOODS.name());
        promotions.setPromotionGoodsList(List.of(promotionGoods()));

        groupBuyService.updatePromotionsGoods(promotions);

        verify(timeTrigger, never()).addDelay(any(TimeTriggerMsg.class));
        verify(promotionGoodsService, never()).saveOrUpdateBatch(any());
        verify(orderService).checkFictitiousOrder(GROUP_BUY_ID, 2, Boolean.TRUE);
    }

    @DisplayName("SKU 不可售卖：拒绝把商品加入拼团")
    @Test
    void updatePromotionsGoodsRejectsUnavailableSku() {
        GroupBuy promotions = activeGroupBuy();
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(null);

        assertThatThrownBy(() -> groupBuyService.updatePromotionsGoods(promotions))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("不存在或处于不可售卖状态");

        verify(promotionGoodsService, never()).saveOrUpdateBatch(any());
        verify(timeTrigger, never()).addDelay(any(TimeTriggerMsg.class));
    }

    @DisplayName("时间段与秒杀/拼团重叠：拒绝加入")
    @Test
    void updatePromotionsGoodsRejectsOverlappingPromotion() {
        GroupBuy promotions = activeGroupBuy();
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(new GoodsSku());
        // 秒杀重叠 1 条
        when(promotionGoodsService.findInnerOverlapPromotionGoods(
                        eq(PromotionTypeEnum.SECKILL.name()), eq(SKU_ID), any(), any(), eq(GROUP_BUY_ID)))
                .thenReturn(1);
        when(promotionGoodsService.findInnerOverlapPromotionGoods(
                        eq(PromotionTypeEnum.GROUP_BUY.name()), eq(SKU_ID), any(), any(), eq(GROUP_BUY_ID)))
                .thenReturn(0);

        assertThatThrownBy(() -> groupBuyService.updatePromotionsGoods(promotions))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已经在重叠的时间段参加");

        verify(promotionGoodsService, never()).saveOrUpdateBatch(any());
    }

    @DisplayName("正常更新：重建商品并**按新的结束时间**投递延时任务")
    @Test
    void updatePromotionsGoodsRebuildsGoodsAndReschedulesTask() {
        GroupBuy promotions = activeGroupBuy();
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(new GoodsSku());
        when(promotionGoodsService.findInnerOverlapPromotionGoods(anyString(), anyString(), any(), any(), anyString()))
                .thenReturn(0);
        doReturn(true).when(promotionGoodsService).saveOrUpdateBatch(any());

        assertThat(groupBuyService.updatePromotionsGoods(promotions)).isTrue();

        verify(promotionGoodsService).deletePromotionGoods(any(PromotionGoodsSearchParams.class));
        verify(promotionGoodsService).saveOrUpdateBatch(any());

        ArgumentCaptor<TimeTriggerMsg> msg = ArgumentCaptor.forClass(TimeTriggerMsg.class);
        verify(timeTrigger).addDelay(msg.capture());
        assertThat(msg.getValue().getTriggerTime())
                .isEqualTo(promotions.getEndTime().getTime());
    }

    @DisplayName("分享信息：团长订单带出促销商品与成员")
    @Test
    void getGroupBuyShareInfoLoadsPromotionGoodsForLeaderOrder() {
        Order leader = order(LEADER_SN, "M-1", OrderStatusEnum.PAID);
        leader.setPromotionId(GROUP_BUY_ID);
        leader.setParentOrderSn("");
        when(orderService.queryListByPromotion(PromotionTypeEnum.GROUP_BUY.name(), "PAID", LEADER_SN, LEADER_SN))
                .thenReturn(List.of(leader));
        when(memberService.getById("M-1")).thenReturn(member("M-1"));
        when(promotionGoodsService.getPromotionsGoods(any(PromotionGoodsSearchParams.class)))
                .thenReturn(promotionGoods());
        doReturn(groupBuy(2)).when(groupBuyService).getById(GROUP_BUY_ID);
        when(orderService.queryCountByPromotion(PromotionTypeEnum.GROUP_BUY.name(), "PAID", LEADER_SN, LEADER_SN))
                .thenReturn(1L);
        when(orderService.getBySn(LEADER_SN)).thenReturn(leader);

        GroupBuyShareVO share = groupBuyService.getGroupBuyShareInfo(LEADER_SN, SKU_ID);

        assertThat(share.getPromotionGoods()).isNotNull();
        assertThat(share.getGroupBuyMemberVOS()).hasSize(1);
    }

    @DisplayName("分享信息：团长订单查不到促销商品时报 GROUP_BUY_GOODS_NOT_EXIST_ERROR")
    @Test
    void getGroupBuyShareInfoRejectsMissingPromotionGoods() {
        Order leader = order(LEADER_SN, "M-1", OrderStatusEnum.PAID);
        leader.setPromotionId(GROUP_BUY_ID);
        leader.setParentOrderSn("");
        when(orderService.queryListByPromotion(PromotionTypeEnum.GROUP_BUY.name(), "PAID", LEADER_SN, LEADER_SN))
                .thenReturn(List.of(leader));
        when(memberService.getById("M-1")).thenReturn(member("M-1"));
        when(promotionGoodsService.getPromotionsGoods(any(PromotionGoodsSearchParams.class)))
                .thenReturn(null);

        assertThatThrownBy(() -> groupBuyService.getGroupBuyShareInfo(LEADER_SN, SKU_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.GROUP_BUY_GOODS_NOT_EXIST_ERROR.message());
    }

    private GroupBuy groupBuy(int requiredNum) {
        GroupBuy groupBuy = new GroupBuy();
        groupBuy.setId(GROUP_BUY_ID);
        groupBuy.setRequiredNum(requiredNum);
        groupBuy.setFictitious(Boolean.TRUE);
        return groupBuy;
    }

    private GroupBuy activeGroupBuy() {
        GroupBuy groupBuy = groupBuy(2);
        groupBuy.setScopeType(PromotionsScopeTypeEnum.PORTION_GOODS.name());
        groupBuy.setStartTime(new Date(System.currentTimeMillis() - 3_600_000L));
        groupBuy.setEndTime(new Date(System.currentTimeMillis() + 3_600_000L));
        groupBuy.setPromotionGoodsList(List.of(promotionGoods()));
        return groupBuy;
    }

    private PromotionGoods promotionGoods() {
        PromotionGoods goods = new PromotionGoods();
        goods.setSkuId(SKU_ID);
        goods.setGoodsName("测试商品");
        return goods;
    }

    private Order order(String sn, String memberId, OrderStatusEnum status) {
        Order order = new Order();
        order.setSn(sn);
        order.setMemberId(memberId);
        order.setPayStatus("PAID");
        order.setOrderStatus(status.name());
        return order;
    }

    private Member member(String id) {
        Member member = new Member();
        member.setId(id);
        member.setNickName("会员" + id);
        return member;
    }
}
