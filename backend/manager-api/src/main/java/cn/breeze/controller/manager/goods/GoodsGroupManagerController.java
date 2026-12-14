/**
 * 作者：mike
 * 日期：2026-03-30
 */
package cn.breeze.controller.manager.goods;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.dos.GoodsGroup;
import cn.breeze.modules.goods.entity.dto.GoodsSearchParams;
import cn.breeze.modules.goods.entity.vos.GoodsGroupVO;
import cn.breeze.modules.goods.entity.vos.GoodsVO;
import cn.breeze.modules.goods.service.GoodsGroupGoodsService;
import cn.breeze.modules.goods.service.GoodsGroupService;
import cn.breeze.modules.goods.service.GoodsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端：商品分组接口。
 * <p>
 * 提供分组的增删改查，以及对分组与商品关联关系的维护与查询。
 * </p>
 *
 * @author mike
 * @date 2026-03-30
 */
@RestController
@Tag(name = "管理端,商品分组接口")
@RequestMapping("/manager/goods/goodsGroup")
@RequiredArgsConstructor
public class GoodsGroupManagerController {

    private final GoodsGroupService goodsGroupService;

    private final GoodsGroupGoodsService goodsGroupGoodsService;

    private final GoodsService goodsService;

    /**
     * 通过ID获取商品分组。
     *
     * @param id 商品分组ID
     * @return 商品分组详情
     */
    @Operation(description = "通过id获取商品分组")
    @Parameter(name = "id", description = "商品分组ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<GoodsGroupVO> get(@PathVariable String id) {
        return ResultUtil.data(GoodsConvertMapper.INSTANCE.toGoodsGroupVO(goodsGroupService.getById(id)));
    }

    @Operation(description = "获取商品分组分页")
    @Parameter(name = "page", description = "分页参数")
    @GetMapping("/getByPage")
    public ResultMessage<IPage<GoodsGroupVO>> getByPage(PageVO page) {
        return ResultUtil.data(goodsGroupService.getByPage(page).convert(GoodsConvertMapper.INSTANCE::toGoodsGroupVO));
    }

    @Operation(description = "添加商品分组")
    @Parameter(name = "goodsGroup", description = "商品分组")
    @PostMapping
    public ResultMessage<Object> add(@Validated GoodsGroup goodsGroup) {
        if (goodsGroupService.save(goodsGroup)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }

    @Operation(description = "修改商品分组")
    @Parameter(name = "id", description = "商品分组ID", required = true)
    @Parameter(name = "goodsGroup", description = "商品分组")
    @PutMapping("/update/{id}")
    public ResultMessage<Object> update(@PathVariable String id, GoodsGroup goodsGroup) {
        goodsGroup.setId(id);
        if (goodsGroupService.updateById(goodsGroup)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }

    @Operation(description = "删除商品分组")
    @Parameter(name = "id", description = "商品分组ID", required = true)
    @DeleteMapping("/delete/{id}")
    public ResultMessage<Object> delete(@PathVariable String id) {
        long count = goodsGroupGoodsService.countByGroupId(id);
        if (count > 0) {
            return ResultUtil.error(ResultCode.ERROR.code(), "请先移除分组下的商品后再删除");
        }
        if (goodsGroupService.removeById(id)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }

    @Operation(description = "给分组添加商品")
    @Parameter(name = "groupId", description = "商品分组ID", required = true)
    @Parameter(name = "goodsIds", description = "商品ID列表，逗号分隔", required = true)
    @PostMapping("/{groupId}/goods")
    public ResultMessage<Object> addGoods(
            @PathVariable String groupId, @RequestParam(required = false) String goodsIds) {
        List<String> goodsIdList = parseIds(goodsIds);
        if (goodsGroupGoodsService.updateGroupGoods(groupId, goodsIdList)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }

    @Operation(description = "按分组分页查询商品")
    @Parameter(name = "groupId", description = "商品分组ID", required = true)
    @GetMapping("/{groupId}/goods/getByPage")
    public ResultMessage<IPage<GoodsVO>> getGoodsByGroup(
            @PathVariable String groupId, GoodsSearchParams goodsSearchParams) {
        goodsSearchParams.setGroupId(groupId);
        return ResultUtil.data(
                goodsService.queryByParams(goodsSearchParams).convert(GoodsConvertMapper.INSTANCE::toGoodsVO));
    }

    /**
     * 将逗号分隔的字符串解析为商品ID列表。
     *
     * @param ids 逗号分隔的ID字符串（如：1,2,3）
     * @return 去重后的ID列表；空白输入返回空列表
     */
    private List<String> parseIds(String ids) {
        if (Strings.isBlank(ids)) {
            return Collections.emptyList();
        }
        return Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(Strings::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }
}
