package cn.breeze.controller.manager.goods;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.dos.GoodsUnit;
import cn.breeze.modules.goods.entity.vos.GoodsUnitVO;
import cn.breeze.modules.goods.service.GoodsUnitService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,商品计量单位接口
 *
 * @author Bulbasaur
 * @since 2020/11/26 16:15
 */
@RestController
@Tag(name = "管理端,商品计量单位接口")
@RequestMapping("/manager/goods/goodsUnit")
@RequiredArgsConstructor
@Validated
public class GoodsUnitManagerController {

    private final GoodsUnitService goodsUnitService;

    @Operation(summary = "分页获取商品计量单位")
    @GetMapping
    public ResultMessage<IPage<GoodsUnitVO>> getByPage(PageVO pageVO) {
        return ResultUtil.data(
                goodsUnitService.page(PageUtil.initPage(pageVO)).convert(GoodsConvertMapper.INSTANCE::toGoodsUnitVO));
    }

    @Operation(summary = "获取商品计量单位")
    @Parameter(name = "id", description = "计量单位ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<GoodsUnitVO> getById(@NotNull @PathVariable String id) {
        return ResultUtil.data(GoodsConvertMapper.INSTANCE.toGoodsUnitVO(goodsUnitService.getById(id)));
    }

    @Operation(summary = "添加商品计量单位")
    @PostMapping
    public ResultMessage<GoodsUnitVO> save(@Valid GoodsUnit goodsUnit) {
        goodsUnitService.save(goodsUnit);
        return ResultUtil.data(GoodsConvertMapper.INSTANCE.toGoodsUnitVO(goodsUnit));
    }

    @Operation(summary = "编辑商品计量单位")
    @Parameter(name = "id", description = "计量单位ID", required = true)
    @PutMapping("/{id}")
    public ResultMessage<GoodsUnitVO> update(@NotNull @PathVariable String id, @Valid GoodsUnit goodsUnit) {
        goodsUnit.setId(id);
        goodsUnitService.updateById(goodsUnit);
        return ResultUtil.data(GoodsConvertMapper.INSTANCE.toGoodsUnitVO(goodsUnit));
    }

    @Operation(summary = "删除商品计量单位")
    @Parameter(name = "ids", description = "计量单位ID", required = true)
    @DeleteMapping("/delete/{ids}")
    public ResultMessage<Object> delete(@NotNull @PathVariable List<String> ids) {
        goodsUnitService.removeByIds(ids);
        return ResultUtil.success();
    }
}
