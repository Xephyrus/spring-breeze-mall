package cn.breeze.controller.promotion;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.PointsGoods;
import cn.breeze.modules.promotion.entity.dto.search.PointsGoodsSearchParams;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.entity.vos.PointsGoodsCategoryVO;
import cn.breeze.modules.promotion.entity.vos.PointsGoodsVO;
import cn.breeze.modules.promotion.service.PointsGoodsCategoryService;
import cn.breeze.modules.promotion.service.PointsGoodsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,积分商品接口
 *
 * @author paulG
 * @since 2021/1/19
 **/
@RestController
@Tag(name = "买家端,积分商品接口")
@RequestMapping("/buyer/promotion/pointsGoods")
@RequiredArgsConstructor
public class PointsGoodsBuyerController {
    private final PointsGoodsService pointsGoodsService;
    private final PointsGoodsCategoryService pointsGoodsCategoryService;

    @GetMapping
    @Operation(summary = "分页获取积分商品")
    public ResultMessage<IPage<PointsGoodsVO>> getPointsGoodsPage(PointsGoodsSearchParams searchParams, PageVO page) {
        searchParams.setPromotionStatus(PromotionsStatusEnum.START.name());
        IPage<PointsGoods> pointsGoodsByPage = pointsGoodsService.pageFindAll(searchParams, page);
        return ResultUtil.data(pointsGoodsByPage.convert(PromotionConvertMapper.INSTANCE::toPointsGoodsVO));
    }

    @GetMapping("/category")
    @Operation(summary = "获取积分商品分类分页")
    public ResultMessage<IPage<PointsGoodsCategoryVO>> page(String name, PageVO page) {
        return ResultUtil.data(pointsGoodsCategoryService.getCategoryByPage(name, page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取积分活动商品")
    @Parameter(name = "id", description = "积分商品ID", required = true)
    public ResultMessage<PointsGoodsVO> getPointsGoodsPage(@PathVariable String id) {
        return ResultUtil.data(pointsGoodsService.getPointsGoodsDetail(id));
    }
}
