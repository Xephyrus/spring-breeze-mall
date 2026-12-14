package cn.breeze.controller.seller.statistics;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.statistics.entity.dto.GoodsStatisticsQueryParam;
import cn.breeze.modules.statistics.entity.vo.GoodsStatisticsDataVO;
import cn.breeze.modules.statistics.service.StoreFlowStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺端,商品统计接口
 *
 * @author Bulbasaur
 * @since 2020/11/22 14:23
 */
@Tag(name = "店铺端,商品统计接口")
@RestController
@RequestMapping("/store/statistics/goods")
@RequiredArgsConstructor
public class GoodsStatisticsStoreController {

    /**
     * 商品统计
     */
    private final StoreFlowStatisticsService storeFlowStatisticsService;

    @Operation(description = "获取统计列表,排行前一百的数据")
    @Parameter(name = "statisticsQueryParam", description = "商品统计查询参数", required = true)
    @GetMapping
    public ResultMessage<List<GoodsStatisticsDataVO>> getByPage(GoodsStatisticsQueryParam statisticsQueryParam) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        statisticsQueryParam.setStoreId(storeId);
        return ResultUtil.data(storeFlowStatisticsService.getGoodsStatisticsData(statisticsQueryParam, 100));
    }
}
