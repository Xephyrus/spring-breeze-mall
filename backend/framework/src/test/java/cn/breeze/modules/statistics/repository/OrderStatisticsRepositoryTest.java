package cn.breeze.modules.statistics.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.vo.OrderSimpleVO;
import cn.breeze.modules.statistics.entity.vo.OrderStatisticsDataVO;
import cn.breeze.modules.statistics.mapper.OrderStatisticsMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * 订单统计 Repository 的聚合查询委托测试。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@SuppressWarnings("unchecked")
class OrderStatisticsRepositoryTest {

    private final OrderStatisticsMapper mapper = mock(OrderStatisticsMapper.class);
    private final OrderStatisticsRepository repository = new OrderStatisticsRepository(mapper);

    @Test
    void amountAndCountQueriesDelegate() {
        Wrapper<OrderItem> wrapper = mock(Wrapper.class);
        when(mapper.getPayOrderNum(wrapper)).thenReturn(3L);
        when(mapper.getPayOrderPrice(wrapper)).thenReturn(10.5D);
        when(mapper.getGoodsPrice(wrapper)).thenReturn(8.0D);
        when(mapper.getRefundPrice(wrapper)).thenReturn(1.5D);
        assertThat(repository.getPayOrderNum(wrapper)).isEqualTo(3L);
        assertThat(repository.getPayOrderPrice(wrapper)).isEqualTo(10.5D);
        assertThat(repository.getGoodsPrice(wrapper)).isEqualTo(8.0D);
        assertThat(repository.getRefundPrice(wrapper)).isEqualTo(1.5D);
    }

    @Test
    void chartPageAndDailyGroupsDelegate() {
        Wrapper<Object> qw = mock(Wrapper.class);
        List<OrderStatisticsDataVO> chart = List.of(new OrderStatisticsDataVO());
        when(mapper.getOrderStatisticsData(qw)).thenReturn(chart);
        assertThat(repository.getOrderStatisticsData(qw)).isSameAs(chart);

        IPage<OrderSimpleVO> page = new Page<>(1, 10);
        Wrapper<OrderSimpleVO> pageWrapper = mock(Wrapper.class);
        when(mapper.queryByParams(page, pageWrapper)).thenReturn(page);
        assertThat(repository.queryByParams(page, pageWrapper)).isSameAs(page);

        Map<String, Object> row = Map.of("num", 1);
        List<Map<String, Object>> rows = List.of(row);
        when(mapper.groupOrderByDay(qw)).thenReturn(rows);
        when(mapper.groupPaymentByDay(qw)).thenReturn(rows);
        when(mapper.groupRefundByDay(qw)).thenReturn(rows);
        assertThat(repository.groupOrderByDay(qw)).isSameAs(rows);
        assertThat(repository.groupPaymentByDay(qw)).isSameAs(rows);
        assertThat(repository.groupRefundByDay(qw)).isSameAs(rows);
    }

    @Test
    void selectMapReturnsFirstAggregateRow() {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        when(mapper.selectMaps(wrapper)).thenReturn(List.of(Map.of("num", 3)));
        assertThat(repository.selectMap(wrapper)).containsEntry("num", 3);
        verify(mapper).selectMaps(wrapper);
    }
}
