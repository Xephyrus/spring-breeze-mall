package cn.breeze.controller.seller.promotion;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.Seckill;
import cn.breeze.modules.promotion.entity.dos.SeckillApply;
import cn.breeze.modules.promotion.entity.dto.search.SeckillSearchParams;
import cn.breeze.modules.promotion.entity.vos.SeckillApplyVO;
import cn.breeze.modules.promotion.entity.vos.SeckillVO;
import cn.breeze.modules.promotion.service.SeckillApplyService;
import cn.breeze.modules.promotion.service.SeckillService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,秒杀活动接口
 *
 * @author paulG
 * @since 2020/8/26
 **/
@RestController
@Tag(name = "店铺端,秒杀活动接口")
@RequestMapping("/store/promotion/seckill")
@RequiredArgsConstructor
public class SeckillStoreController {
    private final SeckillService seckillService;
    private final SeckillApplyService seckillApplyService;
    private final GoodsSkuService goodsSkuService;

    @GetMapping
    @Operation(description = "获取秒杀活动列表")
    public ResultMessage<IPage<SeckillVO>> getSeckillPage(SeckillSearchParams queryParam, PageVO pageVo) {
        IPage<Seckill> seckillPage = seckillService.pageFindAll(queryParam, pageVo);
        return ResultUtil.data(seckillPage.convert(PromotionConvertMapper.INSTANCE::toSeckillVO));
    }

    @GetMapping("/apply")
    @Operation(description = "获取秒杀活动申请列表")
    public ResultMessage<IPage<SeckillApplyVO>> getSeckillApplyPage(SeckillSearchParams queryParam, PageVO pageVo) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        queryParam.setStoreId(storeId);
        IPage<SeckillApply> seckillPage = seckillApplyService.getSeckillApplyPage(queryParam, pageVo);
        List<String> skuIds = seckillPage.getRecords().stream()
                .map(SeckillApply::getSkuId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!skuIds.isEmpty()) {
            Map<String, GoodsSku> skuMap = goodsSkuService.getGoodsSkuByIdFromCache(skuIds).stream()
                    .collect(Collectors.toMap(GoodsSku::getId, sku -> sku, (a, b) -> a));
            seckillPage.getRecords().forEach(item -> {
                GoodsSku sku = skuMap.get(item.getSkuId());
                if (sku != null) {
                    item.setSn(sku.getSn());
                    item.setSimpleSpecs(sku.getSimpleSpecs());
                    item.setThumbnail(sku.getThumbnail());
                }
            });
        }
        return ResultUtil.data(seckillPage.convert(PromotionConvertMapper.INSTANCE::toSeckillApplyVO));
    }

    @GetMapping("/{seckillId}")
    @Operation(description = "获取秒杀活动信息")
    public ResultMessage<SeckillVO> getSeckill(@PathVariable String seckillId) {
        return ResultUtil.data(PromotionConvertMapper.INSTANCE.toSeckillVO(seckillService.getById(seckillId)));
    }

    @GetMapping("/apply/{seckillApplyId}")
    @Operation(description = "获取秒杀活动申请")
    public ResultMessage<SeckillApplyVO> getSeckillApply(@PathVariable String seckillApplyId) {
        SeckillApply seckillApply = OperationalJudgment.judgment(
                seckillApplyService.getById(seckillApplyId), o -> null, o -> o.getStoreId());
        return ResultUtil.data(PromotionConvertMapper.INSTANCE.toSeckillApplyVO(seckillApply));
    }

    @PostMapping(path = "/apply/{seckillId}", consumes = "application/json", produces = "application/json")
    @Operation(description = "添加秒杀活动申请")
    public ResultMessage<String> addSeckillApply(
            @PathVariable String seckillId, @RequestBody List<SeckillApplyVO> applyVos) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        seckillApplyService.addSeckillApply(seckillId, storeId, applyVos);
        return ResultUtil.success();
    }

    @DeleteMapping("/apply/{seckillId}/{id}")
    @Operation(description = "删除秒杀活动商品")
    public ResultMessage<String> deleteSeckillApply(@PathVariable String seckillId, @PathVariable String id) {
        OperationalJudgment.judgment(seckillApplyService.getById(id), o -> null, o -> o.getStoreId());
        seckillApplyService.removeSeckillApply(seckillId, id);
        return ResultUtil.success();
    }
}
