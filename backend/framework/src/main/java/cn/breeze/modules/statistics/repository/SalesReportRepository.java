package cn.breeze.modules.statistics.repository;

import cn.breeze.modules.statistics.entity.vo.GoodsSalesRangeVO;
import cn.breeze.modules.statistics.entity.vo.GoodsSalesSummaryReportVO;
import cn.breeze.modules.statistics.entity.vo.SalesOrderDetailReportVO;
import cn.breeze.modules.statistics.entity.vo.StoreOrderStatsVO;
import cn.breeze.modules.statistics.entity.vo.StorePerformanceReportVO;
import cn.breeze.modules.statistics.mapper.SalesReportMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 销售报表（店铺业绩 / 商品对比 / 订单明细 / 商品汇总）数据访问。
 *
 * <p>报表 SQL 在 {@link SalesReportMapper}，这里只做意图命名与参数转发。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@Repository
@RequiredArgsConstructor
public class SalesReportRepository {

    private final SalesReportMapper salesReportMapper;

    /**
     * 店铺业绩分页（按店铺聚合）。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    public IPage<StorePerformanceReportVO> storePerformanceByStore(
            IPage<StorePerformanceReportVO> page, Wrapper<StorePerformanceReportVO> queryWrapper) {
        return salesReportMapper.storePerformanceByStore(page, queryWrapper);
    }

    /**
     * 店铺业绩全量（按店铺聚合，导出用）。
     *
     * @param queryWrapper 查询条件
     * @return 业绩列表
     */
    public List<StorePerformanceReportVO> storePerformanceByStoreList(Wrapper<StorePerformanceReportVO> queryWrapper) {
        return salesReportMapper.storePerformanceByStoreList(queryWrapper);
    }

    /**
     * 店铺业绩分页（按天聚合）。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    public IPage<StorePerformanceReportVO> storePerformanceByDay(
            IPage<StorePerformanceReportVO> page, Wrapper<StorePerformanceReportVO> queryWrapper) {
        return salesReportMapper.storePerformanceByDay(page, queryWrapper);
    }

    /**
     * 店铺业绩全量（按天聚合，导出用）。
     *
     * @param queryWrapper 查询条件
     * @return 业绩列表
     */
    public List<StorePerformanceReportVO> storePerformanceByDayList(Wrapper<StorePerformanceReportVO> queryWrapper) {
        return salesReportMapper.storePerformanceByDayList(queryWrapper);
    }

    /**
     * 店铺经营收入合计。
     *
     * @param queryWrapper 查询条件
     * @return 经营收入合计
     */
    public Double sumOperatingIncome(Wrapper<StorePerformanceReportVO> queryWrapper) {
        return salesReportMapper.sumOperatingIncome(queryWrapper);
    }

    /**
     * 店铺订单数/下单人数（按店铺聚合）。
     *
     * @param queryWrapper 查询条件
     * @return 店铺订单统计列表
     */
    public List<StoreOrderStatsVO> storeOrderCountList(Wrapper<StoreOrderStatsVO> queryWrapper) {
        return salesReportMapper.storeOrderCountList(queryWrapper);
    }

    /**
     * 店铺访客数（按店铺聚合）。
     *
     * @param queryWrapper 查询条件
     * @return 店铺访客统计列表
     */
    public List<StoreOrderStatsVO> storeUvList(Wrapper<StoreOrderStatsVO> queryWrapper) {
        return salesReportMapper.storeUvList(queryWrapper);
    }

    /**
     * 商品销售区间分页。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    public IPage<GoodsSalesRangeVO> goodsSalesByRange(
            IPage<GoodsSalesRangeVO> page, Wrapper<GoodsSalesRangeVO> queryWrapper) {
        return salesReportMapper.goodsSalesByRange(page, queryWrapper);
    }

    /**
     * 商品销售区间全量（导出用）。
     *
     * @param queryWrapper 查询条件
     * @return 区间商品列表
     */
    public List<GoodsSalesRangeVO> goodsSalesByRangeList(Wrapper<GoodsSalesRangeVO> queryWrapper) {
        return salesReportMapper.goodsSalesByRangeList(queryWrapper);
    }

    /**
     * 商品销售金额合计。
     *
     * @param queryWrapper 查询条件
     * @return 销售金额合计
     */
    public Double sumSalesAmount(Wrapper<GoodsSalesRangeVO> queryWrapper) {
        return salesReportMapper.sumSalesAmount(queryWrapper);
    }

    /**
     * 商品销售数量合计。
     *
     * @param queryWrapper 查询条件
     * @return 销售数量合计
     */
    public Long sumSalesNum(Wrapper<GoodsSalesRangeVO> queryWrapper) {
        return salesReportMapper.sumSalesNum(queryWrapper);
    }

    /**
     * 商品销售汇总分页。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    public IPage<GoodsSalesSummaryReportVO> goodsSalesSummary(
            IPage<GoodsSalesSummaryReportVO> page, Wrapper<GoodsSalesSummaryReportVO> queryWrapper) {
        return salesReportMapper.goodsSalesSummary(page, queryWrapper);
    }

    /**
     * 商品销售汇总全量（导出用）。
     *
     * @param queryWrapper 查询条件
     * @return 汇总列表
     */
    public List<GoodsSalesSummaryReportVO> goodsSalesSummaryList(Wrapper<GoodsSalesSummaryReportVO> queryWrapper) {
        return salesReportMapper.goodsSalesSummaryList(queryWrapper);
    }

    /**
     * 商品净销售额合计。
     *
     * @param queryWrapper 查询条件
     * @return 净销售额合计
     */
    public Double sumGoodsNetSalesAmount(Wrapper<GoodsSalesSummaryReportVO> queryWrapper) {
        return salesReportMapper.sumGoodsNetSalesAmount(queryWrapper);
    }

    /**
     * 销售订单明细分页。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    public IPage<SalesOrderDetailReportVO> salesOrderDetail(
            IPage<SalesOrderDetailReportVO> page, Wrapper<SalesOrderDetailReportVO> queryWrapper) {
        return salesReportMapper.salesOrderDetail(page, queryWrapper);
    }

    /**
     * 销售订单明细全量（导出用）。
     *
     * @param queryWrapper 查询条件
     * @return 明细列表
     */
    public List<SalesOrderDetailReportVO> salesOrderDetailList(Wrapper<SalesOrderDetailReportVO> queryWrapper) {
        return salesReportMapper.salesOrderDetailList(queryWrapper);
    }
}
