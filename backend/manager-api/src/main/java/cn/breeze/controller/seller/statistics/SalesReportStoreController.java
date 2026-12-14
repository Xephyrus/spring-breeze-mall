package cn.breeze.controller.seller.statistics;

import cn.breeze.common.context.ThreadContextHolder;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.statistics.entity.dto.SalesReportQueryParam;
import cn.breeze.modules.statistics.entity.vo.GoodsComparisonReportVO;
import cn.breeze.modules.statistics.entity.vo.GoodsSalesSummaryReportVO;
import cn.breeze.modules.statistics.entity.vo.SalesOrderDetailReportVO;
import cn.breeze.modules.statistics.entity.vo.StorePerformanceReportVO;
import cn.breeze.modules.statistics.service.SalesReportService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺端销售报表
 *
 * @author Bulbasaur
 * @since 2026/07/20
 */
@Tag(name = "店铺端,销售报表")
@RestController
@RequestMapping("/store/statistics/report")
@RequiredArgsConstructor
public class SalesReportStoreController {

    private final SalesReportService salesReportService;

    @Operation(summary = "店铺业绩报表")
    @GetMapping("/store-performance")
    public ResultMessage<IPage<StorePerformanceReportVO>> storePerformance(SalesReportQueryParam param, PageVO pageVO) {
        applyStoreScope(param);
        return ResultUtil.data(salesReportService.storePerformance(param, pageVO));
    }

    @Operation(summary = "导出店铺业绩报表")
    @GetMapping(value = "/store-performance/export", produces = "application/octet-stream")
    public void exportStorePerformance(SalesReportQueryParam param) {
        applyStoreScope(param);
        salesReportService.exportStorePerformance(ThreadContextHolder.getHttpResponse(), param);
    }

    @Operation(summary = "商品同比环比报表")
    @GetMapping("/goods-comparison")
    public ResultMessage<IPage<GoodsComparisonReportVO>> goodsComparison(SalesReportQueryParam param, PageVO pageVO) {
        applyStoreScope(param);
        return ResultUtil.data(salesReportService.goodsComparison(param, pageVO));
    }

    @Operation(summary = "导出商品同比环比报表")
    @GetMapping(value = "/goods-comparison/export", produces = "application/octet-stream")
    public void exportGoodsComparison(SalesReportQueryParam param) {
        applyStoreScope(param);
        salesReportService.exportGoodsComparison(ThreadContextHolder.getHttpResponse(), param);
    }

    @Operation(summary = "销售订单明细报表")
    @GetMapping("/sales-order-detail")
    public ResultMessage<IPage<SalesOrderDetailReportVO>> salesOrderDetail(SalesReportQueryParam param, PageVO pageVO) {
        applyStoreScope(param);
        return ResultUtil.data(salesReportService.salesOrderDetail(param, pageVO));
    }

    @Operation(summary = "导出销售订单明细报表")
    @GetMapping(value = "/sales-order-detail/export", produces = "application/octet-stream")
    public void exportSalesOrderDetail(SalesReportQueryParam param) {
        applyStoreScope(param);
        salesReportService.exportSalesOrderDetail(ThreadContextHolder.getHttpResponse(), param);
    }

    @Operation(summary = "商品销售汇总报表")
    @GetMapping("/goods-sales-summary")
    public ResultMessage<IPage<GoodsSalesSummaryReportVO>> goodsSalesSummary(
            SalesReportQueryParam param, PageVO pageVO) {
        applyStoreScope(param);
        return ResultUtil.data(salesReportService.goodsSalesSummary(param, pageVO));
    }

    @Operation(summary = "导出商品销售汇总报表")
    @GetMapping(value = "/goods-sales-summary/export", produces = "application/octet-stream")
    public void exportGoodsSalesSummary(SalesReportQueryParam param) {
        applyStoreScope(param);
        salesReportService.exportGoodsSalesSummary(ThreadContextHolder.getHttpResponse(), param);
    }

    private void applyStoreScope(SalesReportQueryParam param) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        param.setStoreId(storeId);
    }
}
