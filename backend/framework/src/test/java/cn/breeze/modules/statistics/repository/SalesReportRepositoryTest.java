package cn.breeze.modules.statistics.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.breeze.modules.statistics.entity.vo.GoodsSalesRangeVO;
import cn.breeze.modules.statistics.entity.vo.GoodsSalesSummaryReportVO;
import cn.breeze.modules.statistics.entity.vo.SalesOrderDetailReportVO;
import cn.breeze.modules.statistics.entity.vo.StoreOrderStatsVO;
import cn.breeze.modules.statistics.entity.vo.StorePerformanceReportVO;
import cn.breeze.modules.statistics.mapper.SalesReportMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 销售报表 Repository 的 16 个查询委托测试。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@SuppressWarnings("unchecked")
class SalesReportRepositoryTest {

    private final SalesReportMapper mapper = mock(SalesReportMapper.class);
    private final SalesReportRepository repository = new SalesReportRepository(mapper);

    @Test
    void storePerformanceQueriesDelegate() {
        IPage<StorePerformanceReportVO> page = new Page<>(1, 10);
        Wrapper<StorePerformanceReportVO> wrapper = mock(Wrapper.class);
        List<StorePerformanceReportVO> rows = List.of(new StorePerformanceReportVO());
        when(mapper.storePerformanceByStore(page, wrapper)).thenReturn(page);
        when(mapper.storePerformanceByStoreList(wrapper)).thenReturn(rows);
        when(mapper.storePerformanceByDay(page, wrapper)).thenReturn(page);
        when(mapper.storePerformanceByDayList(wrapper)).thenReturn(rows);
        when(mapper.sumOperatingIncome(wrapper)).thenReturn(12.0D);
        assertThat(repository.storePerformanceByStore(page, wrapper)).isSameAs(page);
        assertThat(repository.storePerformanceByStoreList(wrapper)).isSameAs(rows);
        assertThat(repository.storePerformanceByDay(page, wrapper)).isSameAs(page);
        assertThat(repository.storePerformanceByDayList(wrapper)).isSameAs(rows);
        assertThat(repository.sumOperatingIncome(wrapper)).isEqualTo(12.0D);

        Wrapper<StoreOrderStatsVO> statsWrapper = mock(Wrapper.class);
        List<StoreOrderStatsVO> stats = List.of(new StoreOrderStatsVO());
        when(mapper.storeOrderCountList(statsWrapper)).thenReturn(stats);
        when(mapper.storeUvList(statsWrapper)).thenReturn(stats);
        assertThat(repository.storeOrderCountList(statsWrapper)).isSameAs(stats);
        assertThat(repository.storeUvList(statsWrapper)).isSameAs(stats);
    }

    @Test
    void goodsAndDetailQueriesDelegate() {
        IPage<GoodsSalesRangeVO> rangePage = new Page<>(1, 10);
        Wrapper<GoodsSalesRangeVO> rangeWrapper = mock(Wrapper.class);
        List<GoodsSalesRangeVO> rangeRows = List.of(new GoodsSalesRangeVO());
        when(mapper.goodsSalesByRange(rangePage, rangeWrapper)).thenReturn(rangePage);
        when(mapper.goodsSalesByRangeList(rangeWrapper)).thenReturn(rangeRows);
        when(mapper.sumSalesAmount(rangeWrapper)).thenReturn(100.0D);
        when(mapper.sumSalesNum(rangeWrapper)).thenReturn(5L);
        assertThat(repository.goodsSalesByRange(rangePage, rangeWrapper)).isSameAs(rangePage);
        assertThat(repository.goodsSalesByRangeList(rangeWrapper)).isSameAs(rangeRows);
        assertThat(repository.sumSalesAmount(rangeWrapper)).isEqualTo(100.0D);
        assertThat(repository.sumSalesNum(rangeWrapper)).isEqualTo(5L);

        IPage<GoodsSalesSummaryReportVO> summaryPage = new Page<>(1, 10);
        Wrapper<GoodsSalesSummaryReportVO> summaryWrapper = mock(Wrapper.class);
        List<GoodsSalesSummaryReportVO> summaryRows = List.of(new GoodsSalesSummaryReportVO());
        when(mapper.goodsSalesSummary(summaryPage, summaryWrapper)).thenReturn(summaryPage);
        when(mapper.goodsSalesSummaryList(summaryWrapper)).thenReturn(summaryRows);
        when(mapper.sumGoodsNetSalesAmount(summaryWrapper)).thenReturn(80.0D);
        assertThat(repository.goodsSalesSummary(summaryPage, summaryWrapper)).isSameAs(summaryPage);
        assertThat(repository.goodsSalesSummaryList(summaryWrapper)).isSameAs(summaryRows);
        assertThat(repository.sumGoodsNetSalesAmount(summaryWrapper)).isEqualTo(80.0D);

        IPage<SalesOrderDetailReportVO> detailPage = new Page<>(1, 10);
        Wrapper<SalesOrderDetailReportVO> detailWrapper = mock(Wrapper.class);
        List<SalesOrderDetailReportVO> detailRows = List.of(new SalesOrderDetailReportVO());
        when(mapper.salesOrderDetail(detailPage, detailWrapper)).thenReturn(detailPage);
        when(mapper.salesOrderDetailList(detailWrapper)).thenReturn(detailRows);
        assertThat(repository.salesOrderDetail(detailPage, detailWrapper)).isSameAs(detailPage);
        assertThat(repository.salesOrderDetailList(detailWrapper)).isSameAs(detailRows);
    }
}
