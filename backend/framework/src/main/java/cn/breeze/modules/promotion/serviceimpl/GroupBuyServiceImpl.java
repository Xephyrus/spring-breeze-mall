package cn.breeze.modules.promotion.serviceimpl;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dto.OrderSearchParams;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.GroupBuy;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.entity.dto.search.PromotionGoodsSearchParams;
import cn.breeze.modules.promotion.entity.enums.PromotionsScopeTypeEnum;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.entity.vos.GroupBuyMemberVO;
import cn.breeze.modules.promotion.entity.vos.GroupBuyShareVO;
import cn.breeze.modules.promotion.entity.vos.GroupBuyVO;
import cn.breeze.modules.promotion.repository.GroupBuyRepository;
import cn.breeze.modules.promotion.service.GroupBuyService;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import cn.breeze.modules.promotion.tools.PromotionTools;
import cn.breeze.trigger.enums.DelayTypeEnums;
import cn.breeze.trigger.interfaces.TimeTrigger;
import cn.breeze.trigger.model.TimeExecuteConstant;
import cn.breeze.trigger.model.TimeTriggerMsg;
import cn.breeze.trigger.util.DelayQueueTools;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * 拼团业务层实现
 *
 * @author Chopper
 * @since 2020/8/21
 */
@Slf4j
@Service
public class GroupBuyServiceImpl extends AbstractPromotionsServiceImpl<GroupBuy> implements GroupBuyService {
    /**
     * 依赖全部构造器注入；促销公共依赖交给抽象基类。
     */
    public GroupBuyServiceImpl(
            GoodsSkuService goodsSkuService,
            MemberService memberService,
            OrderService orderService,
            TimeTrigger timeTrigger,
            PromotionGoodsService promotionGoodsService,
            RocketmqCustomProperties rocketmqCustomProperties,
            ApplicationEventPublisher applicationEventPublisher,
            GroupBuyRepository groupBuyRepository) {
        super(groupBuyRepository, promotionGoodsService, rocketmqCustomProperties, applicationEventPublisher);
        this.goodsSkuService = goodsSkuService;
        this.memberService = memberService;
        this.orderService = orderService;
        this.timeTrigger = timeTrigger;
    }

    /**
     * 促销商品
     */
    /**
     * 规格商品
     */
    private final GoodsSkuService goodsSkuService;
    /**
     * 客户
     */
    private final MemberService memberService;
    /**
     * 订单
     */
    private final OrderService orderService;

    /**
     * 延时任务
     */
    private final TimeTrigger timeTrigger;

    /**
     * RocketMQ
     */

    /**
     * 获取当前拼团的客户
     *
     * @param groupBuyId 拼图id
     * @return 当前拼团的客户列表
     */
    @Override
    public List<GroupBuyMemberVO> getGroupBuyMember(String groupBuyId) {
        List<GroupBuyMemberVO> members = new ArrayList<>();
        GroupBuy groupBuy = this.getById(groupBuyId);
        if (groupBuy == null) {
            log.error("拼团活动为" + groupBuyId + "的拼团活动不存在！");
            return new ArrayList<>();
        }
        OrderSearchParams searchParams = new OrderSearchParams();
        searchParams.setOrderStatus(OrderStatusEnum.PAID.name());
        searchParams.setPromotionId(groupBuyId);
        searchParams.setOrderPromotionType(PromotionTypeEnum.GROUP_BUY.name());
        searchParams.setParentOrderSn("");
        searchParams.setMemberId("");
        List<Order> orders = orderService.queryListByParams(searchParams);
        // 遍历订单状态为已支付，为团长的拼团订单
        for (Order order : orders) {
            Member member = memberService.getById(order.getMemberId());
            GroupBuyMemberVO memberVO = new GroupBuyMemberVO(member);
            // 获取已参团人数
            this.setMemberVONum(memberVO, groupBuy.getRequiredNum(), order.getSn());
            memberVO.setOrderSn(order.getSn());
            if (memberVO.getToBeGroupedNum() > 0) {
                members.add(memberVO);
            }
        }
        return members;
    }

    /**
     * 查询拼团活动详情
     *
     * @param id 拼团ID
     * @return 拼团活动详情
     */
    @Override
    public GroupBuyVO getGroupBuyVO(String id) {
        GroupBuy groupBuy = this.getById(id);
        if (groupBuy == null) {
            log.error("拼团活动id[" + id + "]的拼团活动不存在！");
            throw new ServiceException(ResultCode.GROUP_BUY_NOT_EXIST_ERROR);
        }
        GroupBuyVO groupBuyVO = PromotionConvertMapper.INSTANCE.toGroupBuyVO(groupBuy);
        PromotionGoodsSearchParams searchParams = new PromotionGoodsSearchParams();
        searchParams.setPromotionId(groupBuy.getId());
        groupBuyVO.setPromotionGoodsList(promotionGoodsService.listFindAll(searchParams));
        return groupBuyVO;
    }

    /**
     * 获取拼团分享信息
     *
     * @param parentOrderSn 拼团团长订单sn
     * @param skuId         商品skuId
     * @return 拼团分享信息
     */
    @Override
    public GroupBuyShareVO getGroupBuyShareInfo(String parentOrderSn, String skuId) {
        GroupBuyShareVO groupBuyShareVO = new GroupBuyShareVO();
        groupBuyShareVO.setGroupBuyMemberVOS(new ArrayList<>());
        // 查找团长订单和已和当前拼团订单拼团的订单
        List<Order> orders = orderService.queryListByPromotion(
                PromotionTypeEnum.GROUP_BUY.name(), PayStatusEnum.PAID.name(), parentOrderSn, parentOrderSn);
        this.setGroupBuyOrderInfo(orders, groupBuyShareVO, skuId);
        // 如果为根据团员订单sn查询拼团订单信息时，找到团长订单sn，然后找到所有参与到同一拼团的订单信息
        if (!orders.isEmpty() && groupBuyShareVO.getPromotionGoods() == null) {
            List<Order> parentOrders = orderService.queryListByPromotion(
                    PromotionTypeEnum.GROUP_BUY.name(),
                    PayStatusEnum.PAID.name(),
                    orders.get(0).getParentOrderSn(),
                    orders.get(0).getParentOrderSn());
            this.setGroupBuyOrderInfo(parentOrders, groupBuyShareVO, skuId);
        }
        return groupBuyShareVO;
    }

    /**
     * 更新促销商品信息
     *
     * @param promotions 促销实体
     * @return 是否更新成功
     */
    @Override
    public boolean updatePromotionsGoods(GroupBuy promotions) {
        boolean result = super.updatePromotionsGoods(promotions);
        if (!PromotionsStatusEnum.CLOSE.name().equals(promotions.getPromotionStatus())
                && PromotionsScopeTypeEnum.PORTION_GOODS.name().equals(promotions.getScopeType())
                && promotions.getPromotionGoodsList() != null) {
            this.updateGroupBuyPromotionGoods(promotions);
            TimeTriggerMsg timeTriggerMsg = new TimeTriggerMsg(
                    TimeExecuteConstant.PROMOTION_EXECUTOR,
                    promotions.getEndTime().getTime(),
                    promotions,
                    DelayQueueTools.wrapperUniqueKey(DelayTypeEnums.GROUP_BUY_ORDER, (promotions.getId())),
                    rocketmqCustomProperties.getPromotionTopic());
            // 发送促销活动开始的延时任务
            this.timeTrigger.addDelay(timeTriggerMsg);
        }
        if (promotions.getEndTime() == null && promotions.getStartTime() == null) {
            // 过滤父级拼团订单，根据父级拼团订单分组
            this.orderService.checkFictitiousOrder(
                    promotions.getId(), promotions.getRequiredNum(), promotions.getFictitious());
        }
        return result;
    }

    /**
     * 更新促销信息到商品索引
     *
     * @param promotions 促销实体
     */
    @Override
    public void updateGoodsIndex(GroupBuy promotions) {
        GroupBuy groupBuy = promotions;
        super.updateGoodsIndex(groupBuy);
    }

    /**
     * 当前促销类型
     *
     * @return 当前促销类型
     */
    @Override
    public PromotionTypeEnum getPromotionType() {
        return PromotionTypeEnum.GROUP_BUY;
    }

    /**
     * 根据订单信息，从中提取出拼团信息，设置拼团信息
     *
     * @param orders         订单列表
     * @param groupBuyShareVO 拼团信息
     * @param skuId          商品skuId（用于获取拼团商品信息）
     */
    private void setGroupBuyOrderInfo(List<Order> orders, GroupBuyShareVO groupBuyShareVO, String skuId) {
        for (Order order : orders) {
            if (groupBuyShareVO.getGroupBuyMemberVOS().stream()
                    .anyMatch(i -> i.getMemberId().equals(order.getMemberId()))) {
                continue;
            }
            Member member = memberService.getById(order.getMemberId());
            GroupBuyMemberVO memberVO = new GroupBuyMemberVO(member);
            if (Strings.isEmpty(order.getParentOrderSn())) {
                memberVO.setOrderSn("");
                PromotionGoodsSearchParams searchParams = new PromotionGoodsSearchParams();
                searchParams.setPromotionStatus(PromotionsStatusEnum.START.name());
                searchParams.setPromotionId(order.getPromotionId());
                searchParams.setSkuId(skuId);
                PromotionGoods promotionGoods = promotionGoodsService.getPromotionsGoods(searchParams);
                if (promotionGoods == null) {
                    throw new ServiceException(ResultCode.GROUP_BUY_GOODS_NOT_EXIST_ERROR);
                }
                groupBuyShareVO.setPromotionGoods(promotionGoods);
                GroupBuy groupBuyById = this.getById(order.getPromotionId());
                // 获取已参团人数
                this.setMemberVONum(memberVO, groupBuyById.getRequiredNum(), order.getSn());
            }
            groupBuyShareVO.getGroupBuyMemberVOS().add(memberVO);
        }
    }

    private void setMemberVONum(GroupBuyMemberVO memberVO, Integer requiredNum, String orderSn) {
        long count = this.orderService.queryCountByPromotion(
                PromotionTypeEnum.GROUP_BUY.name(), PayStatusEnum.PAID.name(), orderSn, orderSn);
        Order order = orderService.getBySn(orderSn);
        long toBoGrouped = requiredNum - count;
        if (order.getOrderStatus().equals(OrderStatusEnum.UNDELIVERED.name())) {
            toBoGrouped = 0L;
        }
        // 获取待参团人数
        memberVO.setGroupNum(requiredNum);
        memberVO.setGroupedNum(count);
        memberVO.setToBeGroupedNum(toBoGrouped);
    }

    /**
     * 更新记录的促销商品信息
     *
     * @param groupBuy 拼团信息
     */
    private void updateGroupBuyPromotionGoods(GroupBuy groupBuy) {

        if (groupBuy.getPromotionGoodsList() != null
                && !groupBuy.getPromotionGoodsList().isEmpty()) {
            List<PromotionGoods> promotionGoods = PromotionTools.promotionGoodsInit(
                    groupBuy.getPromotionGoodsList(), groupBuy, PromotionTypeEnum.GROUP_BUY);
            for (PromotionGoods promotionGood : promotionGoods) {
                if (goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(promotionGood.getSkuId()) == null) {
                    log.error("商品[" + promotionGood.getGoodsName() + "]不存在或处于不可售卖状态！");
                    throw new ServiceException("商品[" + promotionGood.getGoodsName() + "]不存在或处于不可售卖状态！");
                }
                // 查询是否在同一时间段参与了拼团活动
                Integer count = promotionGoodsService.findInnerOverlapPromotionGoods(
                        PromotionTypeEnum.SECKILL.name(),
                        promotionGood.getSkuId(),
                        groupBuy.getStartTime(),
                        groupBuy.getEndTime(),
                        groupBuy.getId());
                // 查询是否在同一时间段参与了限时抢购活动
                count += promotionGoodsService.findInnerOverlapPromotionGoods(
                        PromotionTypeEnum.GROUP_BUY.name(),
                        promotionGood.getSkuId(),
                        groupBuy.getStartTime(),
                        groupBuy.getEndTime(),
                        groupBuy.getId());
                if (count > 0) {
                    log.error("商品[" + promotionGood.getGoodsName() + "]已经在重叠的时间段参加了秒杀活动或拼团活动，不能参加拼团活动");
                    throw new ServiceException(
                            "商品[" + promotionGood.getGoodsName() + "]已经在重叠的时间段参加了秒杀活动或拼团活动，不能参加拼团活动");
                }
            }
            PromotionGoodsSearchParams searchParams = new PromotionGoodsSearchParams();
            searchParams.setPromotionId(groupBuy.getId());
            searchParams.setPromotionType(PromotionTypeEnum.GROUP_BUY.name());
            promotionGoodsService.deletePromotionGoods(searchParams);
            promotionGoodsService.saveOrUpdateBatch(promotionGoods);
        }
    }
}
