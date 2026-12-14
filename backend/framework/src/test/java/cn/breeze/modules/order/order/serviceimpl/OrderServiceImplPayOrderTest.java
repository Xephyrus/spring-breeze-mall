package cn.breeze.modules.order.order.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.event.TransactionCommitSendMQEvent;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.modules.distribution.event.DistributionPaymentRewardsEvent;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.event.OrderPaidEvent;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.trade.entity.dos.OrderLog;
import cn.breeze.modules.order.trade.service.OrderLogService;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import cn.breeze.modules.promotion.service.GiftCardCashService;
import cn.breeze.rocketmq.tags.OrderTagsEnum;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * payOrder 只发布分销入账事件，支付事务内不再同步写分销。
 *
 * @author Mike
 * @date 2026-09-07
 */
class OrderServiceImplPayOrderTest {

    private OrderServiceImpl orderService;
    private OrderLogService orderLogService;
    private ApplicationEventPublisher applicationEventPublisher;
    private cn.breeze.modules.order.order.mapper.OrderMapper statusSupportMapper;
    private cn.breeze.modules.order.order.service.OrderItemService statusSupportItems;
    private cn.breeze.modules.promotion.service.PickupCardOrderService statusSupportPickup;
    private RocketmqCustomProperties statusSupportRocketmq;

    /**
     * 初始化当前测试使用的MyBatis-Plus实体元数据。
     */
    @BeforeAll
    static void initMybatisEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, OrderItem.class);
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
        orderLogService = mock(OrderLogService.class);
        applicationEventPublisher = mock(ApplicationEventPublisher.class);
        RocketmqCustomProperties rocketmqCustomProperties = mock(RocketmqCustomProperties.class);
        statusSupportMapper = mock(cn.breeze.modules.order.order.mapper.OrderMapper.class);
        ReflectionTestUtils.setField(
                orderService,
                "orderRepository",
                new cn.breeze.modules.order.order.repository.OrderRepository(statusSupportMapper));
        statusSupportItems = mock(cn.breeze.modules.order.order.service.OrderItemService.class);
        statusSupportPickup = mock(cn.breeze.modules.promotion.service.PickupCardOrderService.class);
        statusSupportRocketmq = rocketmqCustomProperties;

        ReflectionTestUtils.setField(orderService, "orderLogService", orderLogService);
        ReflectionTestUtils.setField(orderService, "applicationEventPublisher", applicationEventPublisher);
        ReflectionTestUtils.setField(orderService, "rocketmqCustomProperties", rocketmqCustomProperties);

        OrderItemService orderItemService = mock(OrderItemService.class);
        GiftCardCashService giftCardCashService = mock(GiftCardCashService.class);
        ReflectionTestUtils.setField(orderService, "orderItemService", orderItemService);
        ReflectionTestUtils.setField(orderService, "giftCardCashService", giftCardCashService);
        when(rocketmqCustomProperties.getOrderTopic()).thenReturn("order-topic");
        when(orderLogService.save(any(OrderLog.class))).thenReturn(true);
        doReturn(true).when(orderService).updateById(any(Order.class));
        // 支付记账现在走 OrderRepository → OrderMapper.update，必须显式命中一次
        when(statusSupportMapper.update(any(), any())).thenReturn(1);
    }

    /**
     * 支付成功发布分销入账事件，订单保持已支付。
     */
    @Test
    void payOrderPublishesDistributionEventAndKeepsOrderPaid() {
        Order order = unpaidOrder("O001");
        doReturn(order).when(orderService).getBySn("O001");

        // 支付成功：只发布分销入账事件，事务内不写分销
        orderService.payOrder("O001", PaymentMethodEnum.WECHAT.name(), "recv-1");

        assertThat(order.getPayStatus()).isEqualTo(PayStatusEnum.PAID.name());
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatusEnum.PAID.name());
        verify(orderLogService).save(any(OrderLog.class));

        ArgumentCaptor<ApplicationEvent> eventCaptor = ArgumentCaptor.forClass(ApplicationEvent.class);
        verify(applicationEventPublisher, times(3)).publishEvent(eventCaptor.capture());
        List<ApplicationEvent> events = eventCaptor.getAllValues();
        assertThat(events.get(0)).isInstanceOf(OrderPaidEvent.class);
        assertThat(((OrderPaidEvent) events.get(0)).getOrder().getSn()).isEqualTo("O001");
        assertThat(events.get(1)).isInstanceOf(TransactionCommitSendMQEvent.class);
        TransactionCommitSendMQEvent mqEvent = (TransactionCommitSendMQEvent) events.get(1);
        assertThat(mqEvent.getTag()).isEqualTo(OrderTagsEnum.STATUS_CHANGE.name());
        assertThat(events.get(2)).isInstanceOf(DistributionPaymentRewardsEvent.class);
        assertThat(((DistributionPaymentRewardsEvent) events.get(2)).getOrderSn())
                .isEqualTo("O001");
    }

    /**
     * 已支付订单不再发布分销事件。
     */
    @Test
    void alreadyPaidOrderDoesNotPublishDistributionEvent() {
        Order order = unpaidOrder("O001");
        order.setPayStatus(PayStatusEnum.PAID.name());
        doReturn(order).when(orderService).getBySn("O001");

        // 已支付订单拒绝再次支付，且不发分销事件
        assertThatThrownBy(() -> orderService.payOrder("O001", PaymentMethodEnum.WECHAT.name(), "recv-1"))
                .isInstanceOf(ServiceException.class);

        verify(applicationEventPublisher, never()).publishEvent(any());
    }

    /**
     * 构造未支付订单。
     */
    /**
     * 已取消订单收到延迟支付时拒绝入账复活，不产生店铺流水与分销，记录日志。
     */
    @Test
    void payOrderRefusesCancelledOrderAndDoesNotReviveIt() {
        Order order = unpaidOrder("O002");
        order.setOrderStatus(OrderStatusEnum.CANCELLED.name());
        order.setFlowPrice(100.0);
        order.setMemberId("M001");
        doReturn(order).when(orderService).getBySn("O002");

        orderService.payOrder("O002", PaymentMethodEnum.WECHAT.name(), "recv-late-1");

        // 订单状态绝不被复活为 PAID
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatusEnum.CANCELLED.name());
        assertThat(order.getPayStatus()).isEqualTo(PayStatusEnum.UNPAID.name());
        // 不记录店铺支付流水
        // 不发布入账与分销事件
        verify(applicationEventPublisher, never()).publishEvent(any());
        // 记录系统退款操作日志
        verify(orderLogService).save(any(OrderLog.class));
    }

    /**
     * 超时关单（无需退款）仅允许针对 UNPAID 订单，若已是 PAID 状态则拒绝关单。
     *
     * <p>取消逻辑现在位于 {@link cn.breeze.modules.order.order.support.OrderStatusSupport}，
     * 内部用 orderMapper 做条件更新，因此这里直接对组件断言。</p>
     */
    @Test
    void systemCancelRejectsAlreadyPaidOrderWhenRefundMoneyIsFalse() {
        Order order = unpaidOrder("O003");
        order.setOrderStatus(OrderStatusEnum.PAID.name());
        order.setPayStatus(PayStatusEnum.PAID.name());
        when(statusSupportMapper.selectOne(any())).thenReturn(order);

        cn.breeze.modules.order.order.support.OrderStatusSupport support = statusSupport();
        support.systemCancel("O003", "超时未支付自动取消", false);

        // 非待支付订单拒绝不退款关单：不写库、不发消息
        verify(statusSupportMapper, never()).update(any(), any());
        verify(applicationEventPublisher, never()).publishEvent(any());
    }

    /**
     * 超时关单（未付款，refundMoney=false）执行条件更新、订单项失效并发送状态变更 MQ。
     */
    @Test
    void systemCancelUnpaidOrderCancelsAndPublishesStatusMessage() {
        Order order = unpaidOrder("O004");
        when(statusSupportMapper.selectOne(any())).thenReturn(order);
        when(statusSupportMapper.update(any(), any())).thenReturn(1);

        cn.breeze.modules.order.order.support.OrderStatusSupport support = statusSupport();
        support.systemCancel("O004", "超时未支付自动取消", false);

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatusEnum.CANCELLED.name());
        // 未支付订单不发布 OrderCancelledEvent，只发状态变更 MQ（驱动前端刷新）
        ArgumentCaptor<ApplicationEvent> captor = ArgumentCaptor.forClass(ApplicationEvent.class);
        verify(applicationEventPublisher).publishEvent(captor.capture());
        assertThat(captor.getValue()).isInstanceOf(TransactionCommitSendMQEvent.class);
        assertThat(((TransactionCommitSendMQEvent) captor.getValue()).getTag())
                .isEqualTo(OrderTagsEnum.STATUS_CHANGE.name());
    }

    /**
     * 构造被测的订单状态组件（依赖全部注入 mock）。
     *
     * @return 订单状态组件
     */
    private cn.breeze.modules.order.order.support.OrderStatusSupport statusSupport() {
        cn.breeze.modules.order.order.support.OrderStatusSupport support =
                new cn.breeze.modules.order.order.support.OrderStatusSupport(
                        statusSupportMapper,
                        statusSupportItems,
                        orderLogService,
                        statusSupportPickup,
                        mock(cn.breeze.modules.system.service.SettingService.class),
                        mock(cn.breeze.message.BreezeMessageTemplate.class),
                        statusSupportRocketmq,
                        applicationEventPublisher,
                        mock(cn.breeze.modules.order.order.service.ReceiptService.class),
                        mock(cn.breeze.modules.order.order.support.OrderPaymentSupport.class),
                        new cn.breeze.modules.order.order.repository.OrderRepository(statusSupportMapper),
                        new cn.breeze.modules.order.order.repository.OrderItemRepository(
                                mock(cn.breeze.modules.order.order.mapper.OrderItemMapper.class)));
        return support;
    }

    private static Order unpaidOrder(String sn) {
        Order order = new Order();
        order.setSn(sn);
        order.setPayStatus(PayStatusEnum.UNPAID.name());
        order.setOrderStatus(OrderStatusEnum.UNPAID.name());
        return order;
    }
}
