package cn.breeze.modules.order.order.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.event.TransactionCommitSendMQEvent;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.mapper.OrderItemMapper;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.support.ECouponOrderLifecycleSupport;
import cn.breeze.modules.order.order.support.OrderPaymentSupport;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

/**
 * E_COUPON 专用完成/取消 CAS 单元测试。
 *
 * <p>CAS 逻辑已从 {@code OrderServiceImpl} 下沉到 {@link ECouponOrderLifecycleSupport}
 * （构造器注入 mapper / 支付分摊 / 事件 / MQ），测试直接构造该组件。</p>
 *
 * @author Mike
 * @date 2026-08-03
 */
class OrderServiceImplECouponCasTest {

    private ECouponOrderLifecycleSupport lifecycleSupport;
    private OrderMapper orders;
    private OrderItemMapper items;
    private OrderPaymentSupport payments;
    private ApplicationEventPublisher events;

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
        orders = mock(OrderMapper.class);
        items = mock(OrderItemMapper.class);
        payments = mock(OrderPaymentSupport.class);
        events = mock(ApplicationEventPublisher.class);
        RocketmqCustomProperties mqProperties = mock(RocketmqCustomProperties.class);
        when(mqProperties.getOrderTopic()).thenReturn("order-topic");
        when(mqProperties.getGoodsTopic()).thenReturn("goods-topic");

        SettingService settings = mock(SettingService.class);
        Setting orderSetting = new Setting();
        orderSetting.setSettingValue("{\"closeComplaint\":1}");
        when(settings.get(SettingEnum.ORDER_SETTING.name())).thenReturn(orderSetting);

        when(items.selectList(any())).thenReturn(Collections.emptyList());

        lifecycleSupport = new ECouponOrderLifecycleSupport(
                orders,
                items,
                new cn.breeze.modules.order.order.repository.OrderItemRepository(items),
                new cn.breeze.modules.order.order.repository.OrderRepository(orders),
                settings,
                payments,
                events,
                mqProperties,
                mock(BreezeMessageTemplate.class));
    }

    /** PAID 态 E_COUPON 可 CAS 完成并触发完成副作用。 */
    @Test
    void systemCompleteECouponCompletesPaidECouponOrder() {
        Order order = paidECoupon("O001");
        when(orders.selectOne(any())).thenReturn(order);
        when(orders.update(any(), any())).thenReturn(1);

        assertThat(lifecycleSupport.complete("O001")).isTrue();
        // CAS 一次 + 写完成时间一次
        verify(orders, times(2)).update(any(), any());
        verify(items).update(any(), any());
        verify(events).publishEvent(any(TransactionCommitSendMQEvent.class));
    }

    /** 已完成订单幂等返回 true。 */
    @Test
    void systemCompleteECouponIsIdempotentWhenAlreadyCompleted() {
        Order order = paidECoupon("O001");
        order.setOrderStatus(OrderStatusEnum.COMPLETED.name());
        when(orders.selectOne(any())).thenReturn(order);

        assertThat(lifecycleSupport.complete("O001")).isTrue();
        verify(orders, never()).update(any(), any());
    }

    /** 已取消订单不可再完成。 */
    @Test
    void systemCompleteECouponRejectsCancelledOrder() {
        Order order = paidECoupon("O001");
        order.setOrderStatus(OrderStatusEnum.CANCELLED.name());
        when(orders.selectOne(any())).thenReturn(order);

        assertThat(lifecycleSupport.complete("O001")).isFalse();
        verify(orders, never()).update(any(), any());
    }

    /** 非 E_COUPON 订单拒绝完成 CAS。 */
    @Test
    void systemCompleteECouponRejectsVirtualOrder() {
        Order order = paidECoupon("O001");
        order.setOrderType(OrderTypeEnum.VIRTUAL.name());
        when(orders.selectOne(any())).thenReturn(order);

        assertThat(lifecycleSupport.complete("O001")).isFalse();
        verify(orders, never()).update(any(), any());
    }

    /** PAID 态 E_COUPON 可 CAS 取消，并按退款规则调用分摊退款。 */
    @Test
    void systemCancelECouponCancelsPaidECouponOrder() {
        Order order = paidECoupon("O001");
        when(orders.selectOne(any())).thenReturn(order);
        when(orders.update(any(), any())).thenReturn(1);

        assertThat(lifecycleSupport.cancel("O001", "test", true)).isTrue();
        verify(orders).update(any(), any());
        verify(items).update(any(), any());
        verify(payments).refundCanceledOrderBySplit(order, "test");
    }

    /** 已取消订单幂等返回 true。 */
    @Test
    void systemCancelECouponIsIdempotentWhenAlreadyCancelled() {
        Order order = paidECoupon("O001");
        order.setOrderStatus(OrderStatusEnum.CANCELLED.name());
        when(orders.selectOne(any())).thenReturn(order);

        assertThat(lifecycleSupport.cancel("O001", "test", true)).isTrue();
        verify(orders, never()).update(any(), any());
    }

    /** 已完成订单不可取消。 */
    @Test
    void systemCancelECouponRejectsCompletedOrder() {
        Order order = paidECoupon("O001");
        order.setOrderStatus(OrderStatusEnum.COMPLETED.name());
        when(orders.selectOne(any())).thenReturn(order);

        assertThat(lifecycleSupport.cancel("O001", "test", true)).isFalse();
        verify(orders, never()).update(any(), any());
    }

    /**
     * TS-58：完成与取消 CAS 并发竞争，仅一方可写成功。
     */
    @Test
    void completeAndCancelRaceOnlyOneCasUpdateSucceeds() throws Exception {
        when(orders.selectOne(any())).thenAnswer(invocation -> paidECoupon("O-RACE"));

        AtomicInteger casUpdates = new AtomicInteger(0);
        doAnswer(invocation -> casUpdates.incrementAndGet() == 1 ? 1 : 0)
                .when(orders)
                .update(any(), any());

        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> completeFuture = pool.submit(() -> {
                start.await(5, TimeUnit.SECONDS);
                return lifecycleSupport.complete("O-RACE");
            });
            Future<Boolean> cancelFuture = pool.submit(() -> {
                start.await(5, TimeUnit.SECONDS);
                return lifecycleSupport.cancel("O-RACE", "user cancel", true);
            });
            start.countDown();

            boolean completeOk = completeFuture.get(10, TimeUnit.SECONDS);
            boolean cancelOk = cancelFuture.get(10, TimeUnit.SECONDS);

            assertThat(completeOk ^ cancelOk).isTrue();
            // 两个线程都会尝试一次 CAS（共 2 次）；完成方成功时再多一次「写完成时间」
            verify(orders, times(completeOk ? 3 : 2)).update(any(), any());
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * 构造已付款的卡密订单。
     *
     * @param sn 订单编号
     * @return 已付款的卡密订单
     */
    private Order paidECoupon(String sn) {
        Order order = new Order();
        order.setSn(sn);
        order.setOrderType(OrderTypeEnum.E_COUPON.name());
        order.setOrderStatus(OrderStatusEnum.PAID.name());
        order.setPayStatus(PayStatusEnum.PAID.name());
        order.setMemberId("m1");
        order.setFlowPrice(10D);
        order.setPaymentMethod("WALLET");
        return order;
    }
}
