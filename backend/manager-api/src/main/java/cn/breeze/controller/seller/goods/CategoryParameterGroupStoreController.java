package cn.breeze.controller.seller.goods;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.vos.GoodsParamsVO;
import cn.breeze.modules.goods.service.ParametersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺端,分类绑定参数管理接口
 *
 * @author pikachu
 * @since 2020-02-18 15:18:56
 */
@RestController
@Tag(name = "店铺端,分类绑定参数管理接口")
@RequestMapping("/store/goods/categoryParameters")
@RequiredArgsConstructor
public class CategoryParameterGroupStoreController {

    private final ParametersService parametersService;

    @Operation(summary = "查询某分类下绑定的参数信息")
    @GetMapping("/{category_id}")
    @Parameter(name = "category_id", description = "分类id", required = true)
    public ResultMessage<List<GoodsParamsVO>> getCategoryParam(@PathVariable("category_id") String categoryId) {
        return ResultUtil.data(parametersService.getParametersByCategoryId(categoryId).stream()
                .map(GoodsConvertMapper.INSTANCE::toGoodsParamsVO)
                .collect(java.util.stream.Collectors.toList()));
    }
}
