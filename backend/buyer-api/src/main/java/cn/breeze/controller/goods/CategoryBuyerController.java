package cn.breeze.controller.goods;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.entity.vos.CategoryVO;
import cn.breeze.modules.goods.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,商品分类接口
 *
 * @author Chopper
 * @since 2020/11/16 10:05 下午
 */
@RestController
@Tag(name = "买家端,商品分类接口")
@RequestMapping("/buyer/goods/category")
@RequiredArgsConstructor
@Validated
public class CategoryBuyerController {
    /**
     * 商品分类
     */
    private final CategoryService categoryService;

    @Operation(summary = "获取商品分类列表")
    @Parameter(name = "parentId", description = "上级分类ID，全部分类为：0", required = true)
    @GetMapping("/get/{parentId}")
    public ResultMessage<List<CategoryVO>> list(@NotNull(message = "分类ID不能为空") @PathVariable String parentId) {

        return ResultUtil.data(categoryService.listAllChildren(parentId));
    }
}
