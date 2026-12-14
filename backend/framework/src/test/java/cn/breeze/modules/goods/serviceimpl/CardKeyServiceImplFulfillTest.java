package cn.breeze.modules.goods.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.goods.service.GiftFulfillmentAlertPublisher;
import cn.breeze.modules.goods.support.CardKeyAllocationSupport;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.enums.OrderPromotionTypeEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.serviceimpl.ECouponFulfillmentService;
import cn.breeze.modules.order.order.support.ECouponOrderLifecycleSupport;
import cn.breeze.modules.order.trade.entity.dos.OrderLog;
import cn.breeze.modules.order.trade.service.OrderLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * fulfillAfterPayment 履约分支单元测试。
 *
 * <p>履约编排已从 {@code CardKeyServiceImpl} 下沉到 {@link ECouponFulfillmentService}
 * （构造器注入：订单 mapper、分配组件、生命周期组件、满赠告警、订单日志），
 * 测试直接构造该组件，断言它如何驱动下游组件。</p>
 */
class CardKeyServiceImplFulfillTest {

    private ECouponFulfillmentService fulfillment;
    private OrderMapper orders;
    private CardKeyAllocationSupport allocation;
    private ECouponOrderLifecycleSupport lifecycle;
    private GiftFulfillmentAlertPublisher giftAlerts;
    private OrderLogService orderLogs;

    /**
     * 初始化当前用例的模拟依赖及测试数据。
     */
    @BeforeEach
    void setUp() {
        orders = mock(OrderMapper.class);
        allocation = mock(CardKeyAllocationSupport.class);
        lifecycle = mock(ECouponOrderLifecycleSupport.class);
        giftAlerts = mock(GiftFulfillmentAlertPublisher.class);
        orderLogs = mock(OrderLogService.class);
        fulfillment = new ECouponFulfillmentService(
                orders,
                new cn.breeze.modules.order.order.repository.OrderRepository(orders),
                allocation,
                lifecycle,
                giftAlerts,
                orderLogs);
    }

    /**
     * 验证拼团订单付款后等待成团再交付卡密。
     */
    @Test
    void fulfillAfterPaymentWaitsForGroupBuyGroup() {
        Order order = groupBuyOrder(OrderStatusEnum.PAID.name());
        when(orders.selectForUpdateBySn("PT-001")).thenReturn(order);

        fulfillment.fulfillAfterPayment("PT-001");

        verify(lifecycle, never()).complete(any());
        verify(lifecycle, never()).cancel(any(), any(), any());
        verify(allocation, never()).allocateByOrder(any());
    }

    /**
     * 验证已完成的卡密订单不重复履约。
     */
    @Test
    void fulfillAfterPaymentSkipsWhenAlreadyCompleted() {
        Order order = purchaseTypeOrder(OrderStatusEnum.COMPLETED.name());
        when(orders.selectForUpdateBySn("O001")).thenReturn(order);

        fulfillment.fulfillAfterPayment("O001");

        verify(lifecycle, never()).complete(any());
    }

    /**
     * 验证未付款的卡密订单不能履约。
     */
    @Test
    void fulfillAfterPaymentRejectsWhenPayStatusNotPaid() {
        Order order = purchaseTypeOrder(OrderStatusEnum.PAID.name());
        order.setPayStatus(PayStatusEnum.UNPAID.name());
        when(orders.selectForUpdateBySn("O001")).thenReturn(order);

        fulfillment.fulfillAfterPayment("O001");

        verify(lifecycle, never()).complete(any());
    }

    /**
     * 验证购买类型卡密订单完成付款后：分配卡密 → 完成订单。
     */
    @Test
    void fulfillAfterPaymentCompletesPurchaseTypeOrder() {
        Order order = purchaseTypeOrder(OrderStatusEnum.PAID.name());
        when(orders.selectForUpdateBySn("O001")).thenReturn(order);
        when(lifecycle.complete("O001")).thenReturn(true);

        fulfillment.fulfillAfterPayment("O001");

        verify(allocation).allocateByOrder("O001");
        verify(lifecycle).complete("O001");
    }

    /**
     * 验证积分卡密订单完成付款后履约流程。
     */
    @Test
    void fulfillAfterPaymentCompletesPointsOrder() {
        Order order = purchaseTypeOrder(OrderStatusEnum.PAID.name());
        order.setOrderPromotionType(OrderPromotionTypeEnum.POINTS.name());
        when(orders.selectForUpdateBySn("O001")).thenReturn(order);
        when(lifecycle.complete("O001")).thenReturn(true);

        fulfillment.fulfillAfterPayment("O001");

        verify(allocation).allocateByOrder("O001");
        verify(lifecycle).complete("O001");
    }

    /**
     * 验证砍价卡密订单完成付款后履约流程。
     */
    @Test
    void fulfillAfterPaymentCompletesBargainOrder() {
        Order order = purchaseTypeOrder(OrderStatusEnum.PAID.name());
        order.setOrderPromotionType(OrderPromotionTypeEnum.BARGAIN.name());
        when(orders.selectForUpdateBySn("O001")).thenReturn(order);
        when(lifecycle.complete("O001")).thenReturn(true);

        fulfillment.fulfillAfterPayment("O001");

        verify(allocation).allocateByOrder("O001");
        verify(lifecycle).complete("O001");
    }

    /**
     * 验证赠品卡密订单分配卡密并完成履约。
     */
    @Test
    void fulfillAfterPaymentAllocatesAndCompletesGiftOrder() {
        Order gift = giftOrder(OrderStatusEnum.PAID.name());
        when(orders.selectForUpdateBySn("G001")).thenReturn(gift);
        when(lifecycle.complete("G001")).thenReturn(true);

        fulfillment.fulfillAfterPayment("G001");

        verify(allocation).allocateGiftByOrder("G001");
        verify(lifecycle).complete("G001");
        verify(lifecycle, never()).cancel(any(), any(), any());
    }

    /**
     * 验证赠品卡密履约失败时作废卡密、取消子单（不退款）并写主子单日志 + 告警。
     */
    @Test
    void fulfillAfterPaymentCancelsGiftWithoutRefundAndWritesLogs() {
        Order gift = giftOrder(OrderStatusEnum.PAID.name());
        Order parent = purchaseTypeOrder(OrderStatusEnum.COMPLETED.name());
        parent.setSn("P001");
        gift.setParentOrderSn("P001");
        when(orders.selectForUpdateBySn("G001")).thenReturn(gift);
        when(orders.selectOne(any())).thenReturn(parent);
        doThrow(new IllegalStateException("card pool empty")).when(allocation).allocateGiftByOrder("G001");

        fulfillment.fulfillAfterPayment("G001");

        verify(allocation).voidOnSystemFailure("G001");
        verify(allocation).syncOrderStock("G001");
        verify(lifecycle).cancel("G001", "满赠电子卡券发放失败", false);
        verify(giftAlerts).onGiftFulfillmentFailure(eq(gift), eq(parent), any());

        ArgumentCaptor<OrderLog> logCaptor = ArgumentCaptor.forClass(OrderLog.class);
        verify(orderLogs, org.mockito.Mockito.times(2)).save(logCaptor.capture());
        assertThat(logCaptor.getAllValues())
                .anyMatch(log -> log.getMessage().contains("赠品子单已取消"))
                .anyMatch(log -> "P001".equals(log.getOrderSn()));
    }

    /**
     * 验证购买订单卡密分配失败时作废、同步库存并取消订单（需退款）。
     */
    @Test
    void fulfillAfterPaymentCancelsWhenPurchaseAllocateFails() {
        Order order = purchaseTypeOrder(OrderStatusEnum.PAID.name());
        when(orders.selectForUpdateBySn("O001")).thenReturn(order);
        doThrow(new IllegalStateException("card pool empty")).when(allocation).allocateByOrder("O001");

        fulfillment.fulfillAfterPayment("O001");

        verify(allocation).voidOnSystemFailure("O001");
        verify(allocation).syncOrderStock("O001");
        verify(lifecycle).cancel("O001", "库存不足，出库失败", true);
    }

    /**
     * 验证非卡密订单不执行卡密付款履约。
     */
    @Test
    void fulfillAfterPaymentSkipsNonECouponOrder() {
        Order order = purchaseTypeOrder(OrderStatusEnum.PAID.name());
        order.setOrderType(OrderTypeEnum.VIRTUAL.name());
        when(orders.selectForUpdateBySn("O001")).thenReturn(order);

        fulfillment.fulfillAfterPayment("O001");

        verify(lifecycle, never()).complete(any());
    }

    /**
     * 构造拼团卡密订单。
     *
     * @param status 订单状态
     * @return 拼团卡密订单
     */
    private Order groupBuyOrder(String status) {
        Order order = purchaseTypeOrder(status);
        order.setSn("PT-001");
        order.setOrderPromotionType(OrderPromotionTypeEnum.GROUP_BUY.name());
        return order;
    }

    /**
     * 构造购买型卡密订单。
     *
     * @param status 订单状态
     * @return 购买型卡密订单
     */
    private Order purchaseTypeOrder(String status) {
        Order order = new Order();
        order.setSn("O001");
        order.setOrderType(OrderTypeEnum.E_COUPON.name());
        order.setOrderPromotionType(OrderPromotionTypeEnum.NORMAL.name());
        order.setOrderStatus(status);
        order.setPayStatus(PayStatusEnum.PAID.name());
        order.setMemberId("member-1");
        return order;
    }

    /**
     * 构造满赠子单。
     *
     * @param status 订单状态
     * @return 满赠子单
     */
    private Order giftOrder(String status) {
        Order order = purchaseTypeOrder(status);
        order.setSn("G001");
        order.setOrderPromotionType(OrderPromotionTypeEnum.GIFT.name());
        return order;
    }
}
