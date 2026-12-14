package cn.breeze.modules.order.order.support;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.order.service.ReceiptService;
import cn.breeze.modules.order.trade.service.OrderLogService;
import cn.breeze.modules.promotion.service.PickupCardOrderService;
import cn.breeze.modules.system.service.SettingService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 订单「确认发货」与「确认完成」的并发保护。
 *
 * <p>两个都是无条件 update：拼团成团可能被多个支付回调同时触发（重复确认发货），
 * 买家重复点「确认收货」会让销量消息发两次（双倍销量），甚至把已取消订单复活。
 *
 * @author Bulishi
 */
@SuppressWarnings("unchecked")
class OrderStatusConfirmCasTest {

    private OrderStatusSupport support;
    private OrderMapper orderMapper;
    private OrderItemService orderItemService;

    private cn.breeze.modules.order.order.mapper.OrderItemMapper orderItemMapper;
    private OrderService orderService;
    private cn.breeze.message.BreezeMessageTemplate messageTemplate;
    private RocketmqCustomProperties rocketmq;

    @BeforeAll
    static void initMybatisEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, OrderItem.class);
    }

    @BeforeEach
    void setUp() {
        support = new OrderStatusSupport(
                null,
                orderItemService = mock(OrderItemService.class),
                mock(OrderLogService.class),
                mock(PickupCardOrderService.class),
                mock(SettingService.class),
                messageTemplate = mock(cn.breeze.message.BreezeMessageTemplate.class),
                rocketmq = mock(RocketmqCustomProperties.class),
                mock(ApplicationEventPublisher.class),
                mock(ReceiptService.class),
                mock(OrderPaymentSupport.class),
                null,
                null);
        orderMapper = mock(OrderMapper.class);
        orderService = mock(OrderService.class);
        ReflectionTestUtils.setField(support, "orderMapper", orderMapper);
        ReflectionTestUtils.setField(
                support,
                "orderItemRepository",
                new cn.breeze.modules.order.order.repository.OrderItemRepository(
                        orderItemMapper = mock(cn.breeze.modules.order.order.mapper.OrderItemMapper.class)));
        ReflectionTestUtils.setField(
                support, "orderRepository", new cn.breeze.modules.order.order.repository.OrderRepository(orderMapper));
        when(rocketmq.getGoodsTopic()).thenReturn("goods-topic");
    }

    private Order order(String status, String deliveryMethod) {
        Order order = new Order();
        order.setSn("O-1");
        order.setOrderStatus(status);
        order.setDeliveryMethod(deliveryMethod);
        order.setMemberId("M-1");
        return order;
    }

    @Test
    @DisplayName("已完成/已取消的订单不再重复完成，销量消息只发一次")
    void completeIsIdempotent() {
        Order done = order(OrderStatusEnum.COMPLETED.name(), DeliveryMethodEnum.LOGISTICS.name());
        when(orderMapper.update(any(), any(Wrapper.class))).thenReturn(0);

        support.complete(done, "O-1");

        verify(orderItemMapper, never()).update(any(), any());
        verify(messageTemplate, never()).asyncSend(anyString(), anyString(), any());
    }

    @Test
    @DisplayName("首次完成：更新评论状态并发送一次销量消息")
    void completeSendsSalesMessageOnce() {
        Order order = order(OrderStatusEnum.DELIVERED.name(), DeliveryMethodEnum.LOGISTICS.name());
        when(orderMapper.update(any(), any(Wrapper.class))).thenReturn(1);
        OrderItem item = new OrderItem();
        item.setOrderSn("O-1");
        item.setGoodsId("G-1");
        item.setSkuId("SKU-1");
        item.setNum(2);
        when(orderItemMapper.update(any(), any())).thenReturn(1);
        when(orderItemService.getByOrderSn("O-1")).thenReturn(List.of(item));

        support.complete(order, "O-1");

        verify(orderItemMapper).update(any(), any());
        verify(messageTemplate, times(1)).asyncSend(eq("goods-topic:BUY_GOODS_COMPLETE"), anyString(), any());
    }

    @Test
    @DisplayName("未支付订单不会被完成：状态守卫拦在 SQL 层")
    void completeSkipsUnpaidOrder() {
        Order unpaid = order(OrderStatusEnum.UNPAID.name(), DeliveryMethodEnum.LOGISTICS.name());
        // 守卫不命中（order_status 不在白名单里）
        when(orderMapper.update(any(), any(Wrapper.class))).thenReturn(0);

        support.complete(unpaid, "O-1");

        verify(orderItemMapper, never()).update(any(), any());
        verify(messageTemplate, never()).asyncSend(anyString(), anyString(), any());
    }

    @Test
    @DisplayName("非已支付订单不再重复确认发货（拼团回调并发场景）")
    void normalConfirmSkipsWhenNotPaid() {
        when(orderService.getBySn("O-1"))
                .thenReturn(order(OrderStatusEnum.UNDELIVERED.name(), DeliveryMethodEnum.LOGISTICS.name()));
        when(orderMapper.update(any(), any(Wrapper.class))).thenReturn(0);

        support.normalOrderConfirm("O-1", orderService);

        verify(orderService, never()).sendUpdateStatusMessage(any());
    }

    @Test
    @DisplayName("已支付订单确认发货并发送一次状态消息")
    void normalConfirmMovesPaidToUndelivered() {
        when(orderService.getBySn("O-1"))
                .thenReturn(order(OrderStatusEnum.PAID.name(), DeliveryMethodEnum.LOGISTICS.name()));
        when(orderMapper.update(any(), any(Wrapper.class))).thenReturn(1);

        support.normalOrderConfirm("O-1", orderService);

        verify(orderService).sendUpdateStatusMessage(any());
    }

    @Test
    @DisplayName("自提单确认后进入待自提")
    void normalConfirmSelfPickUp() {
        when(orderService.getBySn("O-1"))
                .thenReturn(order(OrderStatusEnum.PAID.name(), DeliveryMethodEnum.SELF_PICK_UP.name()));
        when(orderMapper.update(any(), any(Wrapper.class))).thenReturn(1);

        support.normalOrderConfirm("O-1", orderService);

        verify(orderService).sendUpdateStatusMessage(any());
    }
}
