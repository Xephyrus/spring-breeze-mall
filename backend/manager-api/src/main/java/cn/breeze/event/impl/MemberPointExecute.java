package cn.breeze.event.impl;

import cn.breeze.cache.Cache;
import cn.breeze.common.utils.SettingValues;
import cn.breeze.common.utils.Strings;
import cn.breeze.event.GoodsCommentCompleteEvent;
import cn.breeze.event.MemberRegisterEvent;
import cn.breeze.event.OrderStatusChangeEvent;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberEvaluation;
import cn.breeze.modules.member.entity.enums.PointSourceEnum;
import cn.breeze.modules.member.entity.enums.PointTypeEnum;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dto.OrderMessage;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.system.entity.dto.PointSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 客户积分
 *
 * @author Bulbasaur
 * @since 2020-07-03 11:20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberPointExecute implements MemberRegisterEvent, GoodsCommentCompleteEvent, OrderStatusChangeEvent {

    private final SettingService settingService;
    private final MemberService memberService;
    private final OrderService orderService;
    private final Cache<Object> cache;

    /**
     * 客户注册赠送积分
     *
     * @param member 客户
     */
    @Override
    public void memberRegister(Member member) {
        // 获取积分设置
        PointSetting pointSetting = getPointSetting();
        // 赠送客户积分
        memberService.updateMemberPoint(
                pointSetting.getRegister().longValue(),
                PointTypeEnum.INCREASE.name(),
                member.getId(),
                "客户注册，赠送积分" + pointSetting.getRegister() + "分",
                PointSourceEnum.REGISTER.name());
    }

    /**
     * 客户完成评价后按积分配置赠送评价积分，提货卡订单与普通订单一致，不按支付方式排除。
     *
     * @param memberEvaluation 客户评价
     */
    @Override
    public void goodsComment(MemberEvaluation memberEvaluation) {
        // 获取积分设置
        PointSetting pointSetting = getPointSetting();
        // 赠送客户积分
        memberService.updateMemberPoint(
                pointSetting.getComment().longValue(),
                PointTypeEnum.INCREASE.name(),
                memberEvaluation.getMemberId(),
                "客户评价，赠送积分" + pointSetting.getComment() + "分",
                PointSourceEnum.COMMENT.name());
    }

    /**
     * 处理订单取消时返还支付积分；购物赠送积分统一由关闭售后任务发放
     *
     * @param orderMessage 订单消息
     */
    @Override
    public void orderChange(OrderMessage orderMessage) {

        switch (orderMessage.getNewStatus()) {
            case CANCELLED: {
                Order order = orderService.getBySn(orderMessage.getOrderSn());
                if (order == null || order.getPriceDetailDTO() == null) {
                    return;
                }
                Long point = order.getPriceDetailDTO().getPayPoint();
                if (point == null || point <= 0 || Strings.isBlank(order.getMemberId())) {
                    return;
                }
                String cacheKey = "order:point:refund:" + order.getSn();
                if (cache != null && Boolean.TRUE.equals(cache.hasKey(cacheKey))) {
                    log.info("订单[{}]取消积分已返还，跳过重复处理", order.getSn());
                    return;
                }
                String content = "订单取消，积分返还：" + point + "分";
                // 归还客户积分（下单时已扣减，取消时无论是否付款均应返还）
                Boolean success = memberService.updateMemberPoint(
                        point,
                        PointTypeEnum.INCREASE.name(),
                        order.getMemberId(),
                        content,
                        PointSourceEnum.ORDER.name());
                if (Boolean.TRUE.equals(success) && cache != null) {
                    cache.put(cacheKey, 1, 7L, TimeUnit.DAYS);
                }
                break;
            }
            default:
                break;
        }
    }

    /**
     * 获取积分设置
     *
     * @return 积分设置
     */
    private PointSetting getPointSetting() {
        return SettingValues.optional(settingService, SettingEnum.POINT_SETTING, PointSetting.class);
    }
}
