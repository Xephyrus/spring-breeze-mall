package cn.lili.modules.order.order.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.modules.order.order.entity.dos.Order;
import cn.lili.modules.order.order.mapper.OrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * {@link OrderRepository} 的状态迁移守卫测试。
 *
 * <p>这些用例断言的是**生成的 SQL 条件与参数值**，而不只是「调用方拿到 0 会抛错」：
 * 后者用 mock mapper 就能满足，即使守卫条件被删掉测试也照样绿——那就成了假测试。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
class OrderRepositoryTest {

    private final OrderMapper orderMapper = mock(OrderMapper.class);
    private final OrderRepository repository = new OrderRepository(orderMapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    /** 发货收尾必须带「待发货/部分发货」状态守卫。 */
    @Test
    void markDeliveredGuardsAllowedStatuses() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        int affected = repository.markDelivered(
                "O001", List.of("UNDELIVERED", "PARTS_DELIVERED"), "SF", "顺丰", "SF123", new Date());

        assertThat(affected).isEqualTo(1);
        Wrapper<Order> wrapper = capturedWrapper();
        assertThat(wrapper.getSqlSegment()).contains("order_status").contains("IN");
        assertThat(paramValues(wrapper).values()).contains("UNDELIVERED", "PARTS_DELIVERED");
    }

    /** 发货收尾同时写物流快照与 deliver_status。 */
    @Test
    void markDeliveredAlsoWritesLogisticsSnapshot() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.markDelivered("O001", List.of("UNDELIVERED"), "SF", "顺丰", "SF123", new Date());

        assertThat(paramValues(capturedWrapper()).values()).contains("DELIVERED", "SF123", "顺丰");
    }

    /** 部分发货只允许从 UNDELIVERED 进入。 */
    @Test
    void markPartsDeliveredOnlyFromUndelivered() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.markPartsDelivered("O001");

        Wrapper<Order> wrapper = capturedWrapper();
        assertThat(wrapper.getSqlSegment()).contains("order_status").contains("=");
        assertThat(paramValues(wrapper).values()).contains("UNDELIVERED", "PARTS_DELIVERED");
    }

    /** 完成订单必须带「已发货 / 待核验 / 待自提」白名单，不能放行未支付订单。 */
    @Test
    void completeGuardsAllowedStatuses() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.complete("O001", List.of("DELIVERED", "TAKE", "STAY_PICKED_UP"), new Date());

        Wrapper<Order> wrapper = capturedWrapper();
        assertThat(wrapper.getSqlSegment()).contains("order_status").contains("IN");
        assertThat(paramValues(wrapper).values()).contains("DELIVERED", "TAKE", "STAY_PICKED_UP");
    }

    /** 空的状态集合直接返回 0，不产生 UPDATE。 */
    @Test
    void emptyAllowedFromSkipsUpdate() {
        assertThat(repository.markDelivered("O001", List.of(), "SF", "顺丰", "SF123", new Date()))
                .isZero();
        assertThat(repository.transitionStatus("O001", List.of(), "DELIVERED")).isZero();
        assertThat(repository.cancelWithReason("O001", List.of(), "reason")).isZero();
        verify(orderMapper, never()).update(any(), any());
    }

    @SuppressWarnings("unchecked")
    private Wrapper<Order> capturedWrapper() {
        ArgumentCaptor<Wrapper<Order>> captor =
                (ArgumentCaptor<Wrapper<Order>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(orderMapper).update(any(), captor.capture());
        return captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> paramValues(Wrapper<Order> wrapper) {
        return ((AbstractWrapper<Order, ?, ?>) wrapper).getParamNameValuePairs();
    }
}
