package cn.breeze.controller.manager.goods;

import cn.breeze.common.aop.annotation.DemoSite;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.dos.Category;
import cn.breeze.modules.goods.entity.dto.CategorySearchParams;
import cn.breeze.modules.goods.entity.vos.CategoryVO;
import cn.breeze.modules.goods.service.CategoryService;
import cn.breeze.modules.goods.service.GoodsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,商品分类接口
 *
 * @author pikachu
 * @since 2020-02-27 15:18:56
 */
@RestController
@Tag(name = "管理端,商品分类接口")
@RequestMapping("/manager/goods/category")
@CacheConfig(cacheNames = "category")
@RequiredArgsConstructor
@Validated
public class CategoryManagerController {

    /**
     * 分类
     */
    private final CategoryService categoryService;

    /**
     * 商品
     */
    private final GoodsService goodsService;

    @Operation(summary = "查询某分类下的全部子分类列表")
    @Parameter(description = "父id，顶级为0", required = true)
    @GetMapping("/{parentId}/all-children")
    public ResultMessage<List<CategoryVO>> list(@PathVariable String parentId) {
        return ResultUtil.data(this.categoryService.dbList(parentId).stream()
                .map(GoodsConvertMapper.INSTANCE::toCategoryVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(summary = "查询全部分类列表")
    @GetMapping("/allChildren")
    public ResultMessage<List<CategoryVO>> list(CategorySearchParams categorySearchParams) {
        return ResultUtil.data(this.categoryService.listAllChildren(categorySearchParams));
    }

    @Operation(summary = "添加商品分类")
    @PostMapping
    @DemoSite
    public ResultMessage<CategoryVO> saveCategory(@Valid Category category) {
        // 非顶级分类
        if (category.getParentId() != null && !"0".equals(category.getParentId())) {
            Category parent = categoryService.getById(category.getParentId());
            if (parent == null) {
                throw new ServiceException(ResultCode.CATEGORY_PARENT_NOT_EXIST);
            }
            if (category.getLevel() >= 4) {
                throw new ServiceException(ResultCode.CATEGORY_BEYOND_THREE);
            }
        }
        if (categoryService.saveCategory(category)) {
            return ResultUtil.data(GoodsConvertMapper.INSTANCE.toCategoryVO(category));
        }
        throw new ServiceException(ResultCode.CATEGORY_SAVE_ERROR);
    }

    @Operation(summary = "修改商品分类")
    @PutMapping
    @DemoSite
    public ResultMessage<CategoryVO> updateCategory(@Valid CategoryVO category) {
        Category catTemp = categoryService.getById(category.getId());
        if (catTemp == null) {
            throw new ServiceException(ResultCode.CATEGORY_NOT_EXIST);
        }

        categoryService.updateCategory(category);
        return ResultUtil.data(category);
    }

    @Operation(summary = "通过id删除分类")
    @Parameter(description = "分类ID", required = true)
    @DeleteMapping("/{id}")
    @DemoSite
    public ResultMessage<Object> delAllByIds(@NotNull @PathVariable String id) {
        Category category = new Category();
        category.setParentId(id);
        List<Category> list = categoryService.findByAllBySortOrder(category);
        if (list != null && !list.isEmpty()) {
            throw new ServiceException(ResultCode.CATEGORY_HAS_CHILDREN);
        }
        // 查询某商品分类的商品数量
        long count = goodsService.getGoodsCountByCategory(id);
        if (count > 0) {
            throw new ServiceException(ResultCode.CATEGORY_HAS_GOODS);
        }
        categoryService.delete(id);
        return ResultUtil.success();
    }

    @Operation(summary = "后台 禁用/启用 分类")
    @Parameter(name = "goodsId", description = "分类ID", required = true)
    @Parameter(name = "enableOperations", description = "是否启用", required = true)
    @PutMapping("/disable/{id}")
    @DemoSite
    public ResultMessage<Object> disable(@PathVariable String id, @RequestParam Boolean enableOperations) {

        Category category = categoryService.getById(id);
        if (category == null) {
            throw new ServiceException(ResultCode.CATEGORY_NOT_EXIST);
        }
        categoryService.updateCategoryStatus(id, enableOperations);
        return ResultUtil.success();
    }
}
