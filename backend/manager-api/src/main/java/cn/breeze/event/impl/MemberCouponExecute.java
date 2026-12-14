package cn.breeze.event.impl;

import cn.breeze.common.utils.Strings;
import cn.breeze.event.AfterSaleStatusChangeEvent;
import cn.breeze.event.OrderStatusChangeEvent;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dto.OrderMessage;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.trade.entity.enums.AfterSaleStatusEnum;
import cn.breeze.modules.promotion.service.MemberCouponService;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 客户优惠券执行类
 *
 * @author paulG
 * @since 2022/8/12
 **/
@Service
@RequiredArgsConstructor
public class MemberCouponExecute implements OrderStatusChangeEvent, AfterSaleStatusChangeEvent {

    /**
     * 订单
     */
    private final OrderService orderService;

    private final MemberCouponService memberCouponService;

    @Override
    public void orderChange(OrderMessage orderMessage) {
        // 订单取消返还优惠券
        if (orderMessage.getNewStatus() == OrderStatusEnum.CANCELLED) {
            this.refundCoupon(orderMessage.getOrderSn());
        }
    }

    @Override
    public void afterSaleStatusChange(AfterSale afterSale) {
        // 售后完成返还优惠券
        if (afterSale.getServiceStatus().equals(AfterSaleStatusEnum.COMPLETE.name())) {
            this.refundCoupon(afterSale.getOrderSn());
        }
    }

    /**
     * 退款返还优惠券
     * @param orderSn 订单编号
     */
    private void refundCoupon(String orderSn) {
        Order order = orderService.getBySn(orderSn);
        if (order == null) {
            return;
        }
        if (Strings.isNotEmpty(order.getUseStoreMemberCouponIds())) {
            memberCouponService.recoveryMemberCoupon(
                    Arrays.asList(order.getUseStoreMemberCouponIds().split(",")));
        }
        if (Strings.isNotEmpty(order.getUsePlatformMemberCouponId())) {
            memberCouponService.recoveryMemberCoupon(
                    Arrays.asList(order.getUsePlatformMemberCouponId().split(",")));
        }
    }
}
