package cn.breeze.controller.manager.goods;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.vos.CategoryVO;
import cn.breeze.modules.goods.service.CategoryBrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,分类品牌接口
 *
 * @author pikachu
 * @since 2020-02-27 15:18:56
 */
@RestController
@Tag(name = "管理端,分类品牌接口")
@RequestMapping("/manager/goods/categoryBrand")
@RequiredArgsConstructor
public class CategoryBrandManagerController {

    /**
     * 规格品牌管理
     */
    private final CategoryBrandService categoryBrandService;

    @Operation(summary = "根据品牌ID获取分类列表")
    @Parameter(name = "brandId", description = "品牌ID", required = true)
    @GetMapping("/{brandId}")
    public ResultMessage<List<CategoryVO>> getBrandCategory(@PathVariable String brandId) {
        return ResultUtil.data(categoryBrandService.getBrandCategoryList(brandId).stream()
                .map(GoodsConvertMapper.INSTANCE::toCategoryVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(summary = "保存品牌分类关联")
    @Parameter(name = "brandId", description = "品牌ID", required = true)
    @PostMapping("/{brandId}")
    public ResultMessage<Object> saveBrandCategory(
            @PathVariable String brandId, @RequestBody List<String> categoryIds) {
        categoryBrandService.saveBrandCategoryList(brandId, categoryIds);
        return ResultUtil.success();
    }
}
