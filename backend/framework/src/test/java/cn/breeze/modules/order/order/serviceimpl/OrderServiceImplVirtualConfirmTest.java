package cn.breeze.modules.order.order.serviceimpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dto.OrderMessage;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * virtualOrderConfirm 仅 VIRTUAL+PAID 写 TAKE；E_COUPON 误入时拒绝。
 *
 * @author Mike
 * @date 2026-07-31
 */
// Mockito/MyBatis-Plus 的泛型在运行时擦除，这里的 unchecked 告警无法在不改变语义前提下消除。
@SuppressWarnings("unchecked")
class OrderServiceImplVirtualConfirmTest {

    private OrderServiceImpl orderService;
    private ECouponFulfillmentService eCouponFulfillmentService;

    private cn.breeze.modules.order.order.mapper.OrderMapper orderStatusSupportMapper;

    /**
     * 初始化订单实体的MyBatis-Plus元数据。
     */
    @BeforeAll
    static void initOrderEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    /**
     * 初始化当前用例的模拟依赖及测试数据。
     */
    @BeforeEach
    void setUp() {
        orderService = spy(new OrderServiceImpl(
                null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null));
        ReflectionTestUtils.setField(
                orderService,
                "pickupCardOrderService",
                org.mockito.Mockito.mock(cn.breeze.modules.promotion.service.PickupCardOrderService.class));
        eCouponFulfillmentService = mock(ECouponFulfillmentService.class);
        ReflectionTestUtils.setField(orderService, "eCouponFulfillmentService", eCouponFulfillmentService);
        orderStatusSupportMapper = org.mockito.Mockito.mock(cn.breeze.modules.order.order.mapper.OrderMapper.class);
        ReflectionTestUtils.setField(
                orderService,
                "orderRepository",
                new cn.breeze.modules.order.order.repository.OrderRepository(orderStatusSupportMapper));
    }

    /** E_COUPON 误入 virtualOrderConfirm 时不转发履约、不写 TAKE。 */
    @Test
    void virtualOrderConfirmRejectsECouponMisroute() {
        Order order = new Order();
        order.setSn("O-ECOUPON");
        order.setOrderType(OrderTypeEnum.E_COUPON.name());
        order.setOrderStatus(OrderStatusEnum.PAID.name());
        doReturn(order).when(orderService).getBySn("O-ECOUPON");

        orderService.virtualOrderConfirm("O-ECOUPON");

        verify(eCouponFulfillmentService, never()).fulfillAfterPayment(any());
        verify(orderStatusSupportMapper, never()).update(any(), any(Wrapper.class));
        verify(orderService, never()).sendUpdateStatusMessage(any(OrderMessage.class));
    }

    /**
     * 验证虚拟订单状态条件更新失败时不执行核销。
     */
    @Test
    void virtualOrderConfirmSkipsTakeWhenCasUpdateFails() {
        Order order = new Order();
        order.setSn("O-VIRTUAL");
        order.setOrderType(OrderTypeEnum.VIRTUAL.name());
        order.setOrderStatus(OrderStatusEnum.COMPLETED.name());
        doReturn(order).when(orderService).getBySn("O-VIRTUAL");
        doReturn(0).when(orderStatusSupportMapper).update(any(), any(Wrapper.class));

        orderService.virtualOrderConfirm("O-VIRTUAL");

        verify(eCouponFulfillmentService, never()).fulfillAfterPayment(any());
        verify(orderService, never()).sendUpdateStatusMessage(any(OrderMessage.class));
    }

    /**
     * 验证仅已付款虚拟订单确认后设置核销状态。
     */
    @Test
    void virtualOrderConfirmSetsTakeOnlyForVirtualPaid() {
        Order order = new Order();
        order.setSn("O-VIRTUAL");
        order.setOrderType(OrderTypeEnum.VIRTUAL.name());
        order.setOrderStatus(OrderStatusEnum.PAID.name());
        doReturn(order).when(orderService).getBySn("O-VIRTUAL");
        doReturn(1).when(orderStatusSupportMapper).update(any(), any(Wrapper.class));
        doNothing().when(orderService).sendUpdateStatusMessage(any(OrderMessage.class));

        orderService.virtualOrderConfirm("O-VIRTUAL");

        verify(orderStatusSupportMapper).update(any(), any(Wrapper.class));
        verify(orderService).sendUpdateStatusMessage(any(OrderMessage.class));
    }

    /** 未知或空 orderType 不进入任何确认分支。 */
    @Test
    void afterOrderConfirmRejectsUnknownAndNullOrderTypes() {
        Order unknownOrder = new Order();
        unknownOrder.setSn("O-UNKNOWN");
        unknownOrder.setOrderType("UNKNOWN");
        unknownOrder.setOrderStatus(OrderStatusEnum.PAID.name());
        Order nullTypeOrder = new Order();
        nullTypeOrder.setSn("O-NULL-TYPE");
        nullTypeOrder.setOrderStatus(OrderStatusEnum.PAID.name());
        doReturn(unknownOrder).when(orderService).getBySn("O-UNKNOWN");
        doReturn(nullTypeOrder).when(orderService).getBySn("O-NULL-TYPE");

        orderService.afterOrderConfirm("O-UNKNOWN");
        orderService.afterOrderConfirm("O-NULL-TYPE");

        verify(orderService, never()).normalOrderConfirm(any());
        verify(orderService, never()).virtualOrderConfirm(any());
        verify(eCouponFulfillmentService, never()).fulfillAfterPayment(any());
        verify(eCouponFulfillmentService, never()).reserveByOrder(any());
    }
}
