package cn.breeze.modules.order.order.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.OrderItemAfterSaleStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderPromotionTypeEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.entity.enums.RefundStatusEnum;
import cn.breeze.modules.order.order.event.OrderCancelledEvent;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.repository.OrderItemRepository;
import cn.breeze.modules.order.order.repository.OrderRepository;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.order.service.ReceiptService;
import cn.breeze.modules.order.trade.service.OrderLogService;
import cn.breeze.modules.promotion.service.PickupCardOrderService;
import cn.breeze.modules.system.service.SettingService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.context.ApplicationEventPublisher;

/**
 * 订单状态流转的守卫与幂等断言。
 *
 * <p>这个类所有方法都是 `先判断当前状态、再做条件更新`，判断错或漏判断的后果都不是"少个字段"：
 *
 * <ul>
 *   <li>**并发取消**：两次取消都通过状态检查 → 重复退款 + 重复还库存（OrderCancelledEvent 发两次）；
 *   <li>**未成团拼团被主动取消**：团长以为有人参团，实际团直接散了；
 *   <li>**不退款关单放宽到非未支付**：已付款订单被静默关单且钱不退；
 *   <li>**已完成订单被系统关单**：用户货已收到、订单却变成已取消；
 *   <li>**确认订单把已发货改回未发货**：后续状态机全乱（拼团多个支付回调会同时触发）；
 *   <li>**未支付订单被完成**：写出一张没付钱却已完成的订单。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class OrderStatusSupportTest {

    private static final String ORDER_SN = "O-20261211-1";

    private OrderMapper orderMapper;
    private OrderRepository orderRepository;
    private OrderItemRepository orderItemRepository;
    private OrderItemService orderItemService;
    private OrderLogService orderLogService;
    private PickupCardOrderService pickupCardOrderService;
    private SettingService settingService;
    private BreezeMessageTemplate breezeMessageTemplate;
    private ReceiptService receiptService;
    private OrderPaymentSupport orderPaymentSupport;
    private ApplicationEventPublisher applicationEventPublisher;
    private OrderStatusSupport support;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        orderRepository = mock(OrderRepository.class);
        orderItemRepository = mock(OrderItemRepository.class);
        orderItemService = mock(OrderItemService.class);
        orderLogService = mock(OrderLogService.class);
        pickupCardOrderService = mock(PickupCardOrderService.class);
        settingService = mock(SettingService.class);
        breezeMessageTemplate = mock(BreezeMessageTemplate.class);
        receiptService = mock(ReceiptService.class);
        orderPaymentSupport = mock(OrderPaymentSupport.class);
        applicationEventPublisher = mock(ApplicationEventPublisher.class);
        support = new OrderStatusSupport(
                orderMapper,
                orderItemService,
                orderLogService,
                pickupCardOrderService,
                settingService,
                breezeMessageTemplate,
                new RocketmqCustomProperties(),
                applicationEventPublisher,
                receiptService,
                orderPaymentSupport,
                orderRepository,
                orderItemRepository);
    }

    @DisplayName("拼团订单未成团：禁止主动取消")
    @Test
    void cancelRejectsUnformedGroupBuy() {
        Order order = order(OrderStatusEnum.UNPAID, PayStatusEnum.UNPAID);
        order.setOrderPromotionType(OrderPromotionTypeEnum.GROUP_BUY.name());
        OrderService orderService = orderServiceReturning(order);

        MockedStatic<UserContext> users = manager();
        try (users) {
            assertThatThrownBy(() -> support.cancel(ORDER_SN, "不想要了", orderService))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining(ResultCode.ORDER_CAN_NOT_CANCEL.message());
        }

        verify(orderRepository, never()).cancelWithReason(anyString(), anyList(), anyString());
    }

    @DisplayName("已完成订单：禁止取消")
    @Test
    void cancelRejectsCompletedOrder() {
        OrderService orderService = orderServiceReturning(order(OrderStatusEnum.COMPLETED, PayStatusEnum.PAID));

        MockedStatic<UserContext> users = manager();
        try (users) {
            assertThatThrownBy(() -> support.cancel(ORDER_SN, "不想要了", orderService))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining(ResultCode.ORDER_CAN_NOT_CANCEL.message());
        }

        verify(orderRepository, never()).cancelWithReason(anyString(), anyList(), anyString());
    }

    @DisplayName("并发取消：CAS 未命中时抛错，且不退款、不发事件（防重复退款）")
    @Test
    void cancelStopsWhenCasLoses() {
        Order order = order(OrderStatusEnum.UNPAID, PayStatusEnum.PAID);
        OrderService orderService = orderServiceReturning(order);
        when(orderRepository.cancelWithReason(eq(ORDER_SN), anyList(), anyString()))
                .thenReturn(0);

        MockedStatic<UserContext> users = manager();
        try (users) {
            assertThatThrownBy(() -> support.cancel(ORDER_SN, "重复取消", orderService))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining(ResultCode.ORDER_CAN_NOT_CANCEL.message());
        }

        verify(orderPaymentSupport, never()).refundCanceledOrderBySplit(any(), anyString());
        verify(applicationEventPublisher, never()).publishEvent(any());
    }

    @DisplayName("已支付订单取消：关闭明细标退款、触发退款分摊、发取消事件")
    @Test
    void cancelPaidOrderRefundsAndPublishesEvent() {
        Order order = order(OrderStatusEnum.UNDELIVERED, PayStatusEnum.PAID);
        OrderService orderService = orderServiceReturning(order);
        when(orderRepository.cancelWithReason(eq(ORDER_SN), anyList(), anyString()))
                .thenReturn(1);
        when(pickupCardOrderService.isPickupOrder(ORDER_SN)).thenReturn(false);

        MockedStatic<UserContext> users = manager();
        try (users) {
            Order cancelled = support.cancel(ORDER_SN, "不想要了", orderService);

            assertThat(cancelled.getOrderStatus()).isEqualTo(OrderStatusEnum.CANCELLED.name());
            assertThat(cancelled.getCancelReason()).isEqualTo("不想要了");
        }

        // 已支付且非自提：明细要标退款
        verify(orderItemRepository).closeItemsOnCancel(eq(ORDER_SN), eq(true), anyString(), anyString(), anyString());
        verify(orderPaymentSupport).refundCanceledOrderBySplit(order, "不想要了");
        verify(applicationEventPublisher).publishEvent(any(OrderCancelledEvent.class));
    }

    @DisplayName("未支付订单取消：不退款、不发取消事件（避免凭空冲流水）")
    @Test
    void cancelUnpaidOrderDoesNotRefund() {
        Order order = order(OrderStatusEnum.UNPAID, PayStatusEnum.UNPAID);
        OrderService orderService = orderServiceReturning(order);
        when(orderRepository.cancelWithReason(eq(ORDER_SN), anyList(), anyString()))
                .thenReturn(1);
        when(pickupCardOrderService.isPickupOrder(ORDER_SN)).thenReturn(false);

        MockedStatic<UserContext> users = manager();
        try (users) {
            support.cancel(ORDER_SN, "不想要了", orderService);
        }

        verify(orderItemRepository).closeItemsOnCancel(eq(ORDER_SN), eq(false), anyString(), anyString(), anyString());
        verify(applicationEventPublisher, never()).publishEvent(any(OrderCancelledEvent.class));
    }

    @DisplayName("系统关单（不退款）：非待支付订单拒绝，防止已付订单被静默关单")
    @Test
    void systemCancelWithoutRefundRejectsPaidOrder() {
        when(orderRepository.findBySn(ORDER_SN))
                .thenReturn(Optional.of(order(OrderStatusEnum.UNDELIVERED, PayStatusEnum.PAID)));

        support.systemCancel(ORDER_SN, "超时", Boolean.FALSE);

        verify(orderRepository, never()).cancelWithReason(anyString(), anyList(), anyString());
        verify(orderPaymentSupport, never()).refundCanceledOrderBySplit(any(), anyString());
    }

    @DisplayName("系统关单（退款）：已完成订单拒绝")
    @Test
    void systemCancelWithRefundRejectsCompletedOrder() {
        when(orderRepository.findBySn(ORDER_SN))
                .thenReturn(Optional.of(order(OrderStatusEnum.COMPLETED, PayStatusEnum.PAID)));

        support.systemCancel(ORDER_SN, "超时", Boolean.TRUE);

        verify(orderRepository, never()).cancelWithReason(anyString(), anyList(), anyString());
    }

    @DisplayName("系统关单：已取消的订单直接跳过（幂等）")
    @Test
    void systemCancelIsIdempotentForCancelledOrder() {
        when(orderRepository.findBySn(ORDER_SN))
                .thenReturn(Optional.of(order(OrderStatusEnum.CANCELLED, PayStatusEnum.UNPAID)));

        support.systemCancel(ORDER_SN, "超时", Boolean.TRUE);

        verify(orderRepository, never()).cancelWithReason(anyString(), anyList(), anyString());
        verify(orderItemRepository, never())
                .closeItemsOnCancel(any(), anyBoolean(), anyString(), anyString(), anyString());
    }

    @DisplayName("确认订单：自提 → 待自提，物流 → 待发货")
    @Test
    void normalOrderConfirmPicksStatusByDeliveryMethod() {
        Order selfPickup = order(OrderStatusEnum.PAID, PayStatusEnum.PAID);
        selfPickup.setDeliveryMethod(DeliveryMethodEnum.SELF_PICK_UP.name());
        OrderService orderService = orderServiceReturning(selfPickup);
        when(orderRepository.transitionStatus(
                        ORDER_SN, List.of(OrderStatusEnum.PAID.name()), OrderStatusEnum.STAY_PICKED_UP.name()))
                .thenReturn(1);

        support.normalOrderConfirm(ORDER_SN, orderService);

        verify(orderService).sendUpdateStatusMessage(any());

        Order logistics = order(OrderStatusEnum.PAID, PayStatusEnum.PAID);
        logistics.setDeliveryMethod(DeliveryMethodEnum.LOGISTICS.name());
        OrderService orderService2 = orderServiceReturning(logistics);
        when(orderRepository.transitionStatus(
                        ORDER_SN, List.of(OrderStatusEnum.PAID.name()), OrderStatusEnum.UNDELIVERED.name()))
                .thenReturn(1);

        support.normalOrderConfirm(ORDER_SN, orderService2);

        verify(orderService2).sendUpdateStatusMessage(any());
    }

    @DisplayName("确认订单：状态已不是已支付时 CAS 不命中，不发状态消息（防把已发货改回未发货）")
    @Test
    void normalOrderConfirmSkipsWhenNotPaid() {
        Order order = order(OrderStatusEnum.DELIVERED, PayStatusEnum.PAID);
        order.setDeliveryMethod(DeliveryMethodEnum.LOGISTICS.name());
        OrderService orderService = orderServiceReturning(order);
        when(orderRepository.transitionStatus(anyString(), anyList(), anyString()))
                .thenReturn(0);

        support.normalOrderConfirm(ORDER_SN, orderService);

        verify(orderService, never()).sendUpdateStatusMessage(any());
    }

    @DisplayName("虚拟订单确认：非虚拟订单不动状态")
    @Test
    void virtualOrderConfirmIgnoresNonVirtualOrder() {
        Order order = order(OrderStatusEnum.PAID, PayStatusEnum.PAID);
        order.setOrderType(OrderTypeEnum.NORMAL.name());
        OrderService orderService = orderServiceReturning(order);

        support.virtualOrderConfirm(ORDER_SN, orderService);

        verify(orderRepository, never()).transitionStatusIfType(anyString(), anyString(), anyList(), anyString());
        verify(orderService, never()).sendUpdateStatusMessage(any());
    }

    @DisplayName("完成订单：状态不合法时跳过，不写评价状态、不发消息、不上报销量")
    @Test
    void completeSkipsWhenStatusInvalid() {
        Order order = order(OrderStatusEnum.UNPAID, PayStatusEnum.UNPAID);
        when(orderRepository.complete(eq(ORDER_SN), anyList(), any())).thenReturn(0);

        support.complete(order, ORDER_SN);

        verify(orderItemRepository, never()).updateCommentStatusByOrderSn(anyString(), anyString());
        verify(breezeMessageTemplate, never()).asyncSend(anyString(), anyString(), any());
    }

    @DisplayName("完成订单：合法状态时标记评价、上报销量")
    @Test
    void completeReportsGoodsWhenStatusValid() {
        Order order = order(OrderStatusEnum.DELIVERED, PayStatusEnum.PAID);
        order.setMemberId("M-1");
        when(orderRepository.complete(eq(ORDER_SN), anyList(), any())).thenReturn(1);
        OrderItem item = new OrderItem();
        item.setGoodsId("GOODS-1");
        item.setSkuId("SKU-1");
        item.setNum(2);
        when(orderItemService.getByOrderSn(ORDER_SN)).thenReturn(List.of(item));

        support.complete(order, ORDER_SN);

        verify(orderItemRepository).updateCommentStatusByOrderSn(eq(ORDER_SN), anyString());
        verify(breezeMessageTemplate).asyncSend(anyString(), anyString(), any());
    }

    private Order order(OrderStatusEnum status, PayStatusEnum payStatus) {
        Order order = new Order();
        order.setSn(ORDER_SN);
        order.setOrderStatus(status.name());
        order.setPayStatus(payStatus.name());
        order.setMemberId("M-1");
        order.setStoreId("S-1");
        return order;
    }

    private OrderService orderServiceReturning(Order order) {
        OrderService orderService = mock(OrderService.class);
        when(orderService.getBySn(ORDER_SN)).thenReturn(order);
        return orderService;
    }

    private MockedStatic<UserContext> manager() {
        MockedStatic<UserContext> users = mockStatic(UserContext.class);
        users.when(UserContext::getCurrentUser)
                .thenReturn(AuthUser.builder()
                        .id("manager-1")
                        .role(UserEnums.MANAGER)
                        .build());
        return users;
    }

    @DisplayName("已发生售后的订单：禁止整单取消（剩余商品应走售后）")
    @Test
    void cancelRejectsAfterSaleOrder() {
        Order order = order(OrderStatusEnum.UNDELIVERED, PayStatusEnum.PAID);
        OrderService orderService = orderServiceReturning(order);
        OrderItem item = new OrderItem();
        item.setSn("OI-1");
        item.setReturnGoodsNumber(1);
        item.setIsRefund(RefundStatusEnum.PART_REFUND.name());
        item.setAfterSaleStatus(OrderItemAfterSaleStatusEnum.PART_AFTER_SALE.name());
        when(orderItemRepository.listByOrderSn(ORDER_SN)).thenReturn(List.of(item));

        MockedStatic<UserContext> users = manager();
        try (users) {
            assertThatThrownBy(() -> support.cancel(ORDER_SN, "不想要了", orderService))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining(ResultCode.ORDER_AFTER_SALE_CANNOT_CANCEL.message());
        }

        verify(orderRepository, never()).cancelWithReason(anyString(), anyList(), anyString());
        verify(orderPaymentSupport, never()).refundCanceledOrderBySplit(any(), anyString());
    }

    @DisplayName("售后已过期且未退款：仍然允许取消")
    @Test
    void cancelAllowsOrderWithoutEffectiveAfterSale() {
        Order order = order(OrderStatusEnum.UNDELIVERED, PayStatusEnum.PAID);
        OrderService orderService = orderServiceReturning(order);
        OrderItem item = new OrderItem();
        item.setSn("OI-1");
        item.setReturnGoodsNumber(0);
        item.setIsRefund(RefundStatusEnum.NO_REFUND.name());
        item.setAfterSaleStatus(OrderItemAfterSaleStatusEnum.EXPIRED.name());
        when(orderItemRepository.listByOrderSn(ORDER_SN)).thenReturn(List.of(item));
        when(orderRepository.cancelWithReason(eq(ORDER_SN), anyList(), anyString()))
                .thenReturn(1);
        when(pickupCardOrderService.isPickupOrder(ORDER_SN)).thenReturn(false);

        MockedStatic<UserContext> users = manager();
        try (users) {
            Order cancelled = support.cancel(ORDER_SN, "不想要了", orderService);
            assertThat(cancelled.getOrderStatus()).isEqualTo(OrderStatusEnum.CANCELLED.name());
        }
    }

    @DisplayName("系统关单：已发生售后时跳过，不退款也不改状态")
    @Test
    void systemCancelSkipsAfterSaleOrder() {
        Order order = order(OrderStatusEnum.UNDELIVERED, PayStatusEnum.PAID);
        when(orderRepository.findBySn(ORDER_SN)).thenReturn(Optional.of(order));
        OrderItem item = new OrderItem();
        item.setSn("OI-1");
        item.setReturnGoodsNumber(2);
        when(orderItemRepository.listByOrderSn(ORDER_SN)).thenReturn(List.of(item));

        support.systemCancel(ORDER_SN, "超时关单", true);

        verify(orderRepository, never()).cancelWithReason(anyString(), anyList(), anyString());
        verify(orderPaymentSupport, never()).refundCanceledOrderBySplit(any(), anyString());
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatusEnum.UNDELIVERED.name());
    }
}
