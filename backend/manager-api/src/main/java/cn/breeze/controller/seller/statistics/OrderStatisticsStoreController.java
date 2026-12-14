package cn.breeze.controller.seller.statistics;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.order.aftersale.convert.AfterSaleConvertMapper;
import cn.breeze.modules.order.aftersale.entity.vo.AfterSaleVO;
import cn.breeze.modules.order.order.entity.vo.OrderSimpleVO;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.entity.vo.OrderOverviewVO;
import cn.breeze.modules.statistics.entity.vo.OrderStatisticsDataVO;
import cn.breeze.modules.statistics.service.AfterSaleStatisticsService;
import cn.breeze.modules.statistics.service.OrderStatisticsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺端,订单统计接口
 *
 * @author Bulbasaur
 * @since 2020/12/9 19:04
 */
@Slf4j
@Tag(name = "店铺端,订单统计接口")
@RestController
@RequestMapping("/store/statistics/order")
@RequiredArgsConstructor
public class OrderStatisticsStoreController {

    /**
     * 售后
     */
    private final AfterSaleStatisticsService afterSaleStatisticsService;
    /**
     * 订单统计
     */
    private final OrderStatisticsService orderStatisticsService;

    @Operation(description = "订单概览统计")
    @Parameter(name = "statisticsQueryParam", description = "订单统计查询参数", required = true)
    @GetMapping("/overview")
    public ResultMessage<OrderOverviewVO> overview(StatisticsQueryParam statisticsQueryParam) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        try {
            statisticsQueryParam.setStoreId(storeId);
            return ResultUtil.data(orderStatisticsService.overview(statisticsQueryParam));
        } catch (Exception e) {
            log.error("订单概览统计错误", e);
        }
        return null;
    }

    @Operation(description = "订单图表统计")
    @Parameter(name = "statisticsQueryParam", description = "订单统计查询参数", required = true)
    @GetMapping
    public ResultMessage<List<OrderStatisticsDataVO>> statisticsChart(StatisticsQueryParam statisticsQueryParam) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        try {
            statisticsQueryParam.setStoreId(storeId);
            return ResultUtil.data(orderStatisticsService.statisticsChart(statisticsQueryParam));
        } catch (Exception e) {
            log.error("订单图表统计错误", e);
        }
        return null;
    }

    @Operation(description = "订单统计")
    @Parameter(name = "statisticsQueryParam", description = "订单统计查询参数", required = true)
    @Parameter(name = "pageVO", description = "分页参数", required = true)
    @GetMapping("/order")
    public ResultMessage<IPage<OrderSimpleVO>> order(StatisticsQueryParam statisticsQueryParam, PageVO pageVO) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        try {
            statisticsQueryParam.setStoreId(storeId);
            return ResultUtil.data(orderStatisticsService.getStatistics(statisticsQueryParam, pageVO));
        } catch (Exception e) {
            log.error("订单统计错误", e);
        }
        return null;
    }

    @Operation(description = "退单统计")
    @Parameter(name = "statisticsQueryParam", description = "订单统计查询参数", required = true)
    @Parameter(name = "pageVO", description = "分页参数", required = true)
    @GetMapping("/refund")
    public ResultMessage<IPage<AfterSaleVO>> refund(StatisticsQueryParam statisticsQueryParam, PageVO pageVO) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        statisticsQueryParam.setStoreId(storeId);
        return ResultUtil.data(afterSaleStatisticsService
                .getStatistics(statisticsQueryParam, pageVO)
                .convert(AfterSaleConvertMapper.INSTANCE::toVO));
    }
}
