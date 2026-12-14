package cn.breeze.controller.seller.distribution;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.distribution.convert.DistributionConvertMapper;
import cn.breeze.modules.distribution.entity.dos.DistributionGoods;
import cn.breeze.modules.distribution.entity.dto.DistributionGoodsBatchCheckDTO;
import cn.breeze.modules.distribution.entity.dto.DistributionGoodsSearchParams;
import cn.breeze.modules.distribution.entity.vos.DistributionGoodsVO;
import cn.breeze.modules.distribution.service.DistributionGoodsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,分销商品接口
 *
 * @author Bulbasaur
 * @since 2020/11/16 10:06 下午
 */
@RestController
@Tag(name = "店铺端,分销商品接口")
@RequestMapping("/store/distribution/goods")
@RequiredArgsConstructor
@Validated
public class DistributionGoodsStoreController {

    /**
     * 分销商品
     */
    private final DistributionGoodsService distributionGoodsService;

    @Operation(description = "获取分销员商品列表")
    @GetMapping
    public ResultMessage<IPage<DistributionGoodsVO>> distributionGoods(
            DistributionGoodsSearchParams distributionGoodsSearchParams) {

        return ResultUtil.data(distributionGoodsService.goodsPage(distributionGoodsSearchParams));
    }

    @Operation(description = "选择商品参与分销")
    @Parameter(name = "skuId", description = "规格ID", required = true)
    @PutMapping("/checked/{skuId}")
    public ResultMessage<DistributionGoodsVO> distributionCheckGoods(
            @NotNull(message = "规格ID不能为空") @PathVariable String skuId,
            @NotNull(message = "佣金金额不能为空") @RequestParam Double commission) {

        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionGoodsVO(
                distributionGoodsService.checked(skuId, commission, storeId)));
    }

    @Operation(description = "批量选择商品参与分销")
    @PostMapping("/checked/batch")
    public ResultMessage<List<DistributionGoodsVO>> distributionBatchCheckGoods(
            @Valid @RequestBody DistributionGoodsBatchCheckDTO batchDTO) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return ResultUtil.data(distributionGoodsService.batchChecked(batchDTO, storeId).stream()
                .map(DistributionConvertMapper.INSTANCE::toDistributionGoodsVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(description = "修改分销商品佣金")
    @Parameter(name = "id", description = "分销商品ID", required = true)
    @PutMapping("/{id}/commission")
    public ResultMessage<DistributionGoodsVO> updateCommission(
            @NotNull @PathVariable String id, @NotNull(message = "佣金金额不能为空") @RequestParam Double commission) {
        DistributionGoods distributionGoods =
                OperationalJudgment.judgment(distributionGoodsService.getById(id), o -> null, o -> o.getStoreId());
        return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionGoodsVO(
                distributionGoodsService.updateCommission(distributionGoods, commission)));
    }

    @Operation(description = "取消分销商品")
    @Parameter(name = "id", description = "分销员商品ID", required = true)
    @DeleteMapping("/cancel/{id}")
    public ResultMessage<Object> cancel(@NotNull @PathVariable String id) {
        OperationalJudgment.judgment(distributionGoodsService.getById(id), o -> null, o -> o.getStoreId());
        distributionGoodsService.removeById(id);
        return ResultUtil.success();
    }
}
