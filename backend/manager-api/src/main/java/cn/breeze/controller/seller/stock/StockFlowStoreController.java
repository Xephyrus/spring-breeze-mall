package cn.breeze.controller.seller.stock;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.stock.convert.StockConvertMapper;
import cn.breeze.modules.stock.entity.params.StockFlowSearchParams;
import cn.breeze.modules.stock.entity.vos.StockFlowVO;
import cn.breeze.modules.stock.service.StockFlowService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商家端库存流水控制器
 * 提供按商品、SKU、变动类型、方向及时间范围的分页台账查询
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
@Tag(name = "店铺端,库存流水接口")
@RestController
@RequestMapping("/store/stock/flow")
@RequiredArgsConstructor
public class StockFlowStoreController {

    private final StockFlowService stockFlowService;

    @Operation(summary = "库存流水分页列表")
    @GetMapping
    public ResultMessage<IPage<StockFlowVO>> page(StockFlowSearchParams params) {
        AuthUser user = Objects.requireNonNull(UserContext.getCurrentUser());
        params.setStoreId(user.getStoreId());
        return ResultUtil.data(stockFlowService.page(params).convert(StockConvertMapper.INSTANCE::toStockFlowVO));
    }
}
