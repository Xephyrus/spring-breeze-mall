package cn.breeze.modules.statistics.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.order.order.entity.dos.StoreFlow;
import cn.breeze.modules.statistics.entity.vo.CategoryStatisticsDataVO;
import cn.breeze.modules.statistics.entity.vo.GoodsStatisticsDataVO;
import cn.breeze.modules.statistics.entity.vo.StoreStatisticsDataVO;
import cn.breeze.modules.statistics.mapper.StoreFlowStatisticsMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * 流水统计 Repository 的聚合方法委托测试。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@SuppressWarnings("unchecked")
class StoreFlowStatisticsRepositoryTest {

    private final StoreFlowStatisticsMapper mapper = mock(StoreFlowStatisticsMapper.class);
    private final StoreFlowStatisticsRepository repository = new StoreFlowStatisticsRepository(mapper);

    @Test
    void aggregateQueriesDelegateToMapper() {
        IPage<GoodsStatisticsDataVO> page = new Page<>(1, 10);
        Wrapper<GoodsStatisticsDataVO> goodsWrapper = mock(Wrapper.class);
        List<GoodsStatisticsDataVO> goods = List.of(new GoodsStatisticsDataVO());
        when(mapper.getGoodsStatisticsData(page, goodsWrapper)).thenReturn(goods);
        assertThat(repository.getGoodsStatisticsData(page, goodsWrapper)).isSameAs(goods);

        Wrapper<CategoryStatisticsDataVO> categoryWrapper = mock(Wrapper.class);
        List<CategoryStatisticsDataVO> categories = List.of(new CategoryStatisticsDataVO());
        when(mapper.getCateGoryStatisticsData(categoryWrapper)).thenReturn(categories);
        assertThat(repository.getCategoryStatisticsData(categoryWrapper)).isSameAs(categories);

        Wrapper<GoodsStatisticsDataVO> storeWrapper = mock(Wrapper.class);
        List<StoreStatisticsDataVO> stores = List.of(new StoreStatisticsDataVO());
        when(mapper.getStoreStatisticsData(page, storeWrapper)).thenReturn(stores);
        assertThat(repository.getStoreStatisticsData(page, storeWrapper)).isSameAs(stores);
    }

    @Test
    void payerCountsAndFirstRowMapDelegate() {
        Date start = new Date(1);
        Date end = new Date(2);
        when(mapper.countPayersByStore("store-1", start, end)).thenReturn(3L);
        when(mapper.countPayers(start, end)).thenReturn(9L);
        assertThat(repository.countPayersByStore("store-1", start, end)).isEqualTo(3L);
        assertThat(repository.countPayers(start, end)).isEqualTo(9L);

        QueryWrapper<StoreFlow> wrapper = new QueryWrapper<>();
        when(mapper.selectMaps(wrapper)).thenReturn(List.of(Map.of("price", 12)));
        assertThat(repository.getMap(wrapper)).containsEntry("price", 12);
        verify(mapper).selectMaps(wrapper);
    }
}
