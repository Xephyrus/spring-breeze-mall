package cn.breeze.event.impl;

import cn.breeze.common.utils.Randoms;
import cn.breeze.event.OrderStatusChangeEvent;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dto.OrderMessage;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 虚拟商品
 *
 * @author Bulbasaur
 * @since 2021/5/29 9:17 上午
 */
@Component
@RequiredArgsConstructor
public class VerificationOrderExecute implements OrderStatusChangeEvent {

    private final OrderService orderService;
    private final OrderItemService orderItemService;

    @Override
    public void orderChange(OrderMessage orderMessage) {
        // 订单状态为待核验，添加订单添加核验码
        if (orderMessage.getNewStatus().equals(OrderStatusEnum.TAKE)
                || orderMessage.getNewStatus().equals(OrderStatusEnum.STAY_PICKED_UP)) {
            // 获取订单信息
            Order order = orderService.getBySn(orderMessage.getOrderSn());
            // E_COUPON 支付后直接 COMPLETED；APPOINTMENT 使用 breeze_appointment_verification_code
            if (order == null
                    || OrderTypeEnum.E_COUPON.name().equals(order.getOrderType())
                    || OrderTypeEnum.APPOINTMENT.name().equals(order.getOrderType())) {
                return;
            }
            // 获取随机数，判定是否存在
            String code = getCode(order.getStoreId());
            // 设置订单验证码
            orderService.updateVerificationCode(orderMessage.getOrderSn(), code);
            // 修改虚拟订单货物可以进行售后、投诉
            orderItemService.resetAfterVerification(orderMessage.getOrderSn());
        }
    }

    /**
     * 获取随机数
     * 判断当前店铺下是否使用验证码，如果已使用则重新获取
     *
     * @param storeId 店铺ID
     * @return
     */
    private String getCode(String storeId) {
        // 获取八位验证码
        String code = Long.toString(Randoms.randomLong(10000000, 99999999));

        if (!orderService.existsVerificationCode(storeId, code)) {
            return code;
        } else {
            return this.getCode(storeId);
        }
    }
}
