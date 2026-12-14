package cn.breeze.controller.seller.statistics;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.entity.vo.RefundOrderStatisticsDataVO;
import cn.breeze.modules.statistics.service.RefundOrderStatisticsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺端,退款统计接口
 *
 * @author Bulbasaur
 * @since 2020/12/9 19:04
 */
@Tag(name = "店铺端,退款统计接口")
@RestController
@RequestMapping("/store/statistics/refundOrder")
@RequiredArgsConstructor
public class RefundOrderStatisticsStoreController {

    private final RefundOrderStatisticsService refundOrderStatisticsService;

    @Operation(description = "获取退款统计列表")
    @Parameter(name = "pageVO", description = "分页参数", required = true)
    @Parameter(name = "statisticsQueryParam", description = "退款统计查询参数", required = true)
    @GetMapping("/getByPage")
    public ResultMessage<IPage<RefundOrderStatisticsDataVO>> getByPage(
            PageVO pageVO, StatisticsQueryParam statisticsQueryParam) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        statisticsQueryParam.setStoreId(storeId);
        return ResultUtil.data(refundOrderStatisticsService.getRefundOrderStatisticsData(pageVO, statisticsQueryParam));
    }

    @Operation(description = "获取退款统计金额")
    @Parameter(name = "statisticsQueryParam", description = "退款统计查询参数", required = true)
    @GetMapping("/getPrice")
    public ResultMessage<Object> getPrice(StatisticsQueryParam statisticsQueryParam) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        statisticsQueryParam.setStoreId(storeId);
        Double price = refundOrderStatisticsService.getRefundOrderStatisticsPrice(statisticsQueryParam);
        return ResultUtil.data(price);
    }
}
