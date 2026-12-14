package cn.breeze.controller.manager.promotion;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dto.BargainActivityGoodsDTO;
import cn.breeze.modules.promotion.entity.dto.BargainActivityGoodsOperationDTO;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivityGoodsParams;
import cn.breeze.modules.promotion.service.BargainActivityGoodsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,促销接口
 *
 * @author qiuqiu
 * @since 2021/7/2
 **/
@RestController
@Tag(name = "管理端,砍价促销接口")
@RequestMapping("/manager/promotion/bargain-goods")
@RequiredArgsConstructor
public class BargainActivityGoodsManagerController {

    private final BargainActivityGoodsService bargainActivityGoodsService;

    @Operation(description = "添加砍价活动")
    @Parameter(name = "bargainActivityGoodsOperationDTO", description = "砍价活动商品操作DTO", required = true)
    @PostMapping
    public ResultMessage<Object> add(@RequestBody BargainActivityGoodsOperationDTO bargainActivityGoodsOperationDTO) {
        bargainActivityGoodsService.add(bargainActivityGoodsOperationDTO);
        return ResultUtil.success();
    }

    @Operation(description = "获取砍价活动分页")
    @Parameter(name = "bargainParams", description = "砍价活动查询参数")
    @Parameter(name = "page", description = "分页参数")
    @GetMapping
    public ResultMessage<IPage<BargainActivityGoodsDTO>> getBargainActivityPage(
            BargainActivityGoodsParams bargainParams, PageVO page) {
        return ResultUtil.data(bargainActivityGoodsService
                .pageFindAll(bargainParams, page)
                .convert(PromotionConvertMapper.INSTANCE::toBargainActivityGoodsDTO));
    }

    @Operation(description = "获取砍价活动商品详情")
    @Parameter(name = "id", description = "砍价活动商品ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<Object> getPointsGoodsDetail(@PathVariable("id") String goodsId) {
        BargainActivityGoodsDTO bargainActivityGoodsDTO = bargainActivityGoodsService.getBargainGoodsDetail(goodsId);
        return ResultUtil.data(bargainActivityGoodsDTO);
    }

    @Operation(description = "修改砍价商品")
    @Parameter(name = "bargainActivityGoodsDTO", description = "砍价活动商品DTO", required = true)
    @PutMapping
    public ResultMessage<Object> updatePointsGoods(
            @Valid @RequestBody BargainActivityGoodsDTO bargainActivityGoodsDTO) {
        if (!bargainActivityGoodsService.updateBargainActivityGoods(bargainActivityGoodsDTO)) {
            return ResultUtil.error(ResultCode.BARGAIN_GOODS_UPDATE_ERROR);
        }
        return ResultUtil.success();
    }

    @Operation(description = "删除砍价商品")
    @Parameter(name = "ids", description = "砍价活动商品ID列表，多个用逗号分隔", required = true)
    @DeleteMapping("/{ids}")
    public ResultMessage<Object> delete(@PathVariable String ids) {
        if (bargainActivityGoodsService.removePromotions(Arrays.asList(ids.split(",")))) {
            return ResultUtil.success();
        }
        throw new ServiceException(ResultCode.BARGAIN_GOODS_DELETE_ERROR);
    }
}
