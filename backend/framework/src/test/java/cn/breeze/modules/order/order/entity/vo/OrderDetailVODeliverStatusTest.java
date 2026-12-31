package cn.breeze.modules.order.order.entity.vo;

import static org.assertj.core.api.Assertions.assertThat;

import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.enums.DeliverStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * {@link OrderDetailVO#getDeliverStatusValue()} 的适用性测试。
 *
 * <p>背景：`deliver_status` 只在「实物订单 + 物流配送」流程里被真正推进；虚拟单、预约单、
 * 卡券单、自提单的值停在下单时的初始 `UNDELIVERED`。直接展示会误导成「未发货」，
 * 所以这些订单必须返回空串（见 docs/order-status-transitions.md §8.2 D1/D2）。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
class OrderDetailVODeliverStatusTest {

    @Test
    void logisticsOrderShowsDeliverStatus() {
        OrderDetailVO vo = vo(OrderTypeEnum.NORMAL.name(), DeliveryMethodEnum.LOGISTICS.name(), "DELIVERED");

        assertThat(vo.getDeliverStatusValue()).isEqualTo(DeliverStatusEnum.DELIVERED.getDescription());
    }

    @Test
    void virtualOrderHidesDeliverStatus() {
        OrderDetailVO vo = vo(OrderTypeEnum.VIRTUAL.name(), DeliveryMethodEnum.LOGISTICS.name(), "UNDELIVERED");

        assertThat(vo.getDeliverStatusValue()).isEmpty();
    }

    @Test
    void selfPickUpOrderHidesDeliverStatus() {
        OrderDetailVO vo = vo(OrderTypeEnum.NORMAL.name(), DeliveryMethodEnum.SELF_PICK_UP.name(), "UNDELIVERED");

        assertThat(vo.getDeliverStatusValue()).isEmpty();
    }

    @Test
    void appointmentOrderHidesDeliverStatus() {
        OrderDetailVO vo = vo(OrderTypeEnum.APPOINTMENT.name(), DeliveryMethodEnum.LOGISTICS.name(), "UNDELIVERED");

        assertThat(vo.getDeliverStatusValue()).isEmpty();
    }

    @Test
    void nullDeliverStatusDoesNotThrow() {
        OrderDetailVO vo = vo(OrderTypeEnum.NORMAL.name(), DeliveryMethodEnum.LOGISTICS.name(), null);

        assertThat(vo.getDeliverStatusValue()).isEmpty();
    }

    @Test
    void unknownAndMissingStatusValuesFallBackToEmptyString() {
        Order order = new Order();
        order.setOrderType(OrderTypeEnum.NORMAL.name());
        order.setDeliveryMethod(DeliveryMethodEnum.LOGISTICS.name());
        order.setDeliverStatus("NOT_A_STATUS");
        order.setOrderStatus("NOT_A_STATUS");
        order.setPayStatus(null);
        order.setPaymentMethod(null);
        OrderDetailVO vo = new OrderDetailVO(new OrderInfoVO(order, null), List.of(), List.of(), null);

        assertThat(vo.getOrderStatusValue()).isEmpty();
        assertThat(vo.getPayStatusValue()).isEmpty();
        assertThat(vo.getDeliverStatusValue()).isEmpty();
        assertThat(vo.getPaymentMethodValue()).isEmpty();
    }

    private OrderDetailVO vo(String orderType, String deliveryMethod, String deliverStatus) {
        Order order = new Order();
        order.setOrderType(orderType);
        order.setDeliveryMethod(deliveryMethod);
        order.setDeliverStatus(deliverStatus);
        return new OrderDetailVO(new OrderInfoVO(order, null), List.of(), List.of(), null);
    }
}
