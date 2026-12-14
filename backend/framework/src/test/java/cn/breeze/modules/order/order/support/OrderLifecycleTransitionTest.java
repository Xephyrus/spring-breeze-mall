package cn.breeze.modules.order.order.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.repository.OrderRepository;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 预约订单推进到待核销的返回值语义。
 *
 * <p>背景：这个方法以前是 `void`，调用方无法知道「到底推进成功了没有」。履约流程里它和
 * 「创建工单 + 生成核销码」在同一个事务里：状态没推进成功却继续往下走，就会留下
 * 「有工单、有核销码，订单还是 PAID」的脏数据。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class OrderLifecycleTransitionTest {

    private final OrderMapper orders = mock(OrderMapper.class);
    private final OrderRepository orderRepository = new OrderRepository(orders);
    private final OrderStatusSupport statuses = mock(OrderStatusSupport.class);
    private final OrderLifecycleSupport support = new OrderLifecycleSupport(orders, orderRepository, statuses);

    /** Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    /** 订单不在 PAID 时返回 false，且不发状态消息。 */
    @Test
    void returnsFalseWhenOrderIsNoLongerPaid() {
        when(orders.update(any(), any())).thenReturn(0);

        assertThat(support.transitionAppointmentToTake("O-1")).isFalse();
        verify(statuses, never()).sendUpdateStatusMessage(any());
    }

    /** 推进成功时返回 true 并发送一次状态消息。 */
    @Test
    void returnsTrueAndSendsMessageWhenAdvanced() {
        when(orders.update(any(), any())).thenReturn(1);

        assertThat(support.transitionAppointmentToTake("O-1")).isTrue();
        verify(statuses).sendUpdateStatusMessage(any());
    }

    /** 条件里必须带订单类型与 PAID 白名单，避免把其它类型订单推进成 TAKE。 */
    @Test
    void conditionsIncludeOrderTypeAndPaidWhitelist() {
        when(orders.update(any(), any())).thenReturn(1);

        support.transitionAppointmentToTake("O-1");

        Wrapper<Order> wrapper = capturedWrapper();
        // 先渲染 SQL 片段：MyBatis-Plus 的部分条件参数是渲染时才写入 paramNameValuePairs 的
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("sn =").contains("order_type =").contains("order_status IN");
        assertThat(((AbstractWrapper<Order, ?, ?>) wrapper)
                        .getParamNameValuePairs()
                        .values())
                .contains("APPOINTMENT", "PAID", "TAKE");
    }

    @SuppressWarnings("unchecked")
    private Wrapper<Order> capturedWrapper() {
        ArgumentCaptor<Wrapper<Order>> captor =
                (ArgumentCaptor<Wrapper<Order>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(orders).update(any(), captor.capture());
        return captor.getValue();
    }
}
