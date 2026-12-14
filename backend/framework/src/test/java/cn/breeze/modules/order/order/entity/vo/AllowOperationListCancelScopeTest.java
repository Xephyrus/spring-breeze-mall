package cn.breeze.modules.order.order.entity.vo;

import static org.assertj.core.api.Assertions.assertThat;

import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.order.entity.enums.DeliverStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 订单列表与详情页「可取消」判定的一致性。
 *
 * <p>列表页（`OrderSimpleVO` 入口，`detail=false`）原先允许「部分发货」的订单取消，
 * 而详情页（`Order` 入口，`detail=true`）不允许——同一个订单在两个页面给出相反的按钮，
 * 且列表上点了取消会被服务端拒绝（`OrderStatusSupport.cancel` 只允许未发货/待自提/已核销）。
 *
 * <p>同时列表页漏了「待自提」「已核销」两种状态，导致这两类订单在列表里没有取消入口。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class AllowOperationListCancelScopeTest {

    /**
     * 构造一个列表页订单视图。
     *
     * @param orderStatus 订单状态
     * @return 订单视图
     */
    private OrderSimpleVO listOrder(String orderStatus) {
        OrderSimpleVO vo = new OrderSimpleVO();
        vo.setOrderType(OrderTypeEnum.NORMAL.name());
        vo.setPayStatus(PayStatusEnum.PAID.name());
        vo.setOrderStatus(orderStatus);
        vo.setDeliverStatus(DeliverStatusEnum.DELIVERED.name());
        vo.setDeliveryMethod(DeliveryMethodEnum.LOGISTICS.name());
        return vo;
    }

    @DisplayName("列表页：部分发货订单不允许取消（与详情页、服务端判定一致）")
    @Test
    void partsDeliveredOrderCannotBeCancelledInList() {
        AllowOperation operation = new AllowOperation(listOrder(OrderStatusEnum.PARTS_DELIVERED.name()));

        assertThat(operation.getCancel()).isFalse();
    }

    @DisplayName("列表页：待自提、已核销订单允许取消")
    @Test
    void pickedUpAndVerifiedOrdersCanBeCancelledInList() {
        assertThat(new AllowOperation(listOrder(OrderStatusEnum.STAY_PICKED_UP.name())).getCancel())
                .isTrue();
        assertThat(new AllowOperation(listOrder(OrderStatusEnum.TAKE.name())).getCancel())
                .isTrue();
    }

    @DisplayName("列表页：未支付、已支付、未发货仍可取消（原有行为不变）")
    @Test
    void cancellableStatusesStillWorkInList() {
        assertThat(new AllowOperation(listOrder(OrderStatusEnum.UNPAID.name())).getCancel())
                .isTrue();
        assertThat(new AllowOperation(listOrder(OrderStatusEnum.PAID.name())).getCancel())
                .isTrue();
        assertThat(new AllowOperation(listOrder(OrderStatusEnum.UNDELIVERED.name())).getCancel())
                .isTrue();
    }

    @DisplayName("列表页：已发货、已完成等终态不可取消")
    @Test
    void terminalStatusesCannotBeCancelledInList() {
        for (String status : new String[] {
            OrderStatusEnum.DELIVERED.name(), OrderStatusEnum.COMPLETED.name(), OrderStatusEnum.CANCELLED.name()
        }) {
            assertThat(new AllowOperation(listOrder(status)).getCancel())
                    .as("状态 %s 不应允许取消", status)
                    .isFalse();
        }
    }
}
