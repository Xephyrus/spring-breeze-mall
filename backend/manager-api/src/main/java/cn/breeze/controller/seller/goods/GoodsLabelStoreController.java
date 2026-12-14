package cn.breeze.controller.seller.goods;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.dos.StoreGoodsLabel;
import cn.breeze.modules.goods.entity.vos.StoreGoodsLabelVO;
import cn.breeze.modules.goods.service.StoreGoodsLabelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,店铺分类接口
 *
 * @author Bulbasaur
 * @since 2020/11/17 2:32 下午
 */
@Tag(name = "店铺端,店铺分类接口")
@RestController
@RequestMapping("/store/goods/label")
@RequiredArgsConstructor
public class GoodsLabelStoreController {

    /**
     * 店铺分类
     */
    private final StoreGoodsLabelService storeGoodsLabelService;

    @Operation(summary = "获取当前店铺商品分类列表")
    @GetMapping
    public ResultMessage<List<StoreGoodsLabelVO>> list() {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return ResultUtil.data(storeGoodsLabelService.listByStoreId(storeId));
    }

    @Parameter(name = "id", description = "店铺商品分类ID", required = true)
    @Operation(summary = "获取店铺商品分类详情")
    @GetMapping("/get/{id}")
    public ResultMessage<StoreGoodsLabelVO> getStoreGoodsLabel(@PathVariable String id) {
        return ResultUtil.data(GoodsConvertMapper.INSTANCE.toStoreGoodsLabelVO(
                OperationalJudgment.judgment(storeGoodsLabelService.getById(id), o -> null, o -> o.getStoreId())));
    }

    @Operation(summary = "添加店铺商品分类")
    @PostMapping
    public ResultMessage<StoreGoodsLabelVO> add(@Validated StoreGoodsLabel storeGoodsLabel) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        storeGoodsLabel.setStoreId(storeId);
        return ResultUtil.data(GoodsConvertMapper.INSTANCE.toStoreGoodsLabelVO(
                storeGoodsLabelService.addStoreGoodsLabel(storeGoodsLabel)));
    }

    @Operation(summary = "修改店铺商品分类")
    @PutMapping
    public ResultMessage<StoreGoodsLabelVO> edit(@Validated StoreGoodsLabel storeGoodsLabel) {
        OperationalJudgment.judgment(
                storeGoodsLabelService.getById(storeGoodsLabel.getId()), o -> null, o -> o.getStoreId());
        return ResultUtil.data(GoodsConvertMapper.INSTANCE.toStoreGoodsLabelVO(
                storeGoodsLabelService.editStoreGoodsLabel(storeGoodsLabel)));
    }

    @Parameter(name = "id", description = "店铺商品分类ID", required = true)
    @Operation(summary = "删除店铺商品分类")
    @DeleteMapping("/{id}")
    public ResultMessage<Object> delete(@PathVariable String id) {
        OperationalJudgment.judgment(storeGoodsLabelService.getById(id), o -> null, o -> o.getStoreId());
        storeGoodsLabelService.removeStoreGoodsLabel(id);
        return ResultUtil.success();
    }
}
