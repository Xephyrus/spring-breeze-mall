package cn.breeze.controller.seller.promotion;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.CollUtils;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.entity.dto.PromotionGoodsDTO;
import cn.breeze.modules.promotion.entity.dto.search.GroupBuySearchParams;
import cn.breeze.modules.promotion.entity.dto.search.PromotionGoodsSearchParams;
import cn.breeze.modules.promotion.entity.vos.GroupBuyVO;
import cn.breeze.modules.promotion.service.GroupBuyService;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,拼团管理接口
 *
 * @author paulG
 * @since 2020/10/9
 **/
@RestController
@Tag(name = "店铺端,拼团管理接口")
@RequestMapping("/store/promotion/group-buy")
@RequiredArgsConstructor
public class GroupBuyStoreController {

    private final GroupBuyService groupBuyService;
    private final PromotionGoodsService promotionGoodsService;
    private final GoodsSkuService goodsSkuService;

    @GetMapping
    @Operation(description = "根据条件分页查询拼团活动列表")
    @Parameter(name = "queryParam", description = "拼团活动查询参数")
    @Parameter(name = "pageVo", description = "分页参数")
    public ResultMessage<IPage<GroupBuyVO>> getGroupBuyByPage(GroupBuySearchParams queryParam, PageVO pageVo) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        queryParam.setStoreId(currentUser.getStoreId());
        return ResultUtil.data(
                groupBuyService.pageFindAll(queryParam, pageVo).convert(PromotionConvertMapper.INSTANCE::toGroupBuyVO));
    }

    @GetMapping("/{id}")
    @Operation(description = "通过id获取")
    @Parameter(name = "id", description = "拼团活动ID", required = true)
    public ResultMessage<GroupBuyVO> get(@PathVariable String id) {
        GroupBuyVO groupBuy =
                OperationalJudgment.judgment(groupBuyService.getGroupBuyVO(id), o -> null, o -> o.getStoreId());
        return ResultUtil.data(groupBuy);
    }

    @GetMapping("/goods/{groupBuyId}")
    @Operation(description = "根据条件分页查询拼团活动商品列表")
    @Parameter(name = "groupBuyId", description = "拼团活动ID", required = true)
    @Parameter(name = "pageVo", description = "分页参数")
    public ResultMessage<IPage<PromotionGoodsDTO>> getGroupBuyGoodsByPage(
            @PathVariable String groupBuyId, PageVO pageVo) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        PromotionGoodsSearchParams searchParams = new PromotionGoodsSearchParams();
        searchParams.setStoreId(currentUser.getStoreId());
        searchParams.setPromotionId(groupBuyId);
        searchParams.setPromotionType(PromotionTypeEnum.GROUP_BUY.name());
        IPage<PromotionGoods> page = promotionGoodsService.pageFindAll(searchParams, pageVo);
        List<String> skuIds = page.getRecords().stream()
                .map(PromotionGoods::getSkuId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!skuIds.isEmpty()) {
            Map<String, GoodsSku> skuMap = goodsSkuService.getGoodsSkuByIdFromCache(skuIds).stream()
                    .collect(Collectors.toMap(GoodsSku::getId, sku -> sku, (a, b) -> a));
            page.getRecords().forEach(item -> {
                GoodsSku sku = skuMap.get(item.getSkuId());
                if (sku != null) {
                    item.setSn(sku.getSn());
                    item.setSimpleSpecs(sku.getSimpleSpecs());
                }
            });
        }
        return ResultUtil.data(page.convert(PromotionConvertMapper.INSTANCE::toPromotionGoodsDTO));
    }

    @PostMapping(consumes = "application/json", produces = "application/json")
    @Operation(description = "添加拼团活动")
    @Parameter(name = "groupBuy", description = "拼团活动VO", required = true)
    public ResultMessage<String> addGroupBuy(@RequestBody @Validated GroupBuyVO groupBuy) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        groupBuy.setStoreId(currentUser.getStoreId());
        groupBuy.setStoreName(currentUser.getStoreName());
        if (groupBuyService.savePromotions(PromotionConvertMapper.INSTANCE.toGroupBuy(groupBuy))) {
            return ResultUtil.success(ResultCode.GROUP_BUY_ADD_SUCCESS);
        }
        throw new ServiceException(ResultCode.GROUP_BUY_ADD_ERROR);
    }

    @PutMapping(consumes = "application/json", produces = "application/json")
    @Operation(description = "修改拼团活动")
    @Parameter(name = "groupBuy", description = "拼团活动VO", required = true)
    public ResultMessage<String> editGroupBuy(@RequestBody @Validated GroupBuyVO groupBuy) {
        OperationalJudgment.judgment(groupBuyService.getById(groupBuy.getId()), o -> null, o -> o.getStoreId());
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        groupBuy.setStoreId(currentUser.getStoreId());
        groupBuy.setStoreName(currentUser.getStoreName());
        if (groupBuy.getPromotionGoodsList() != null
                && !groupBuy.getPromotionGoodsList().isEmpty()) {
            List<String> skuIds = groupBuy.getPromotionGoodsList().stream()
                    .map(PromotionGoods::getSkuId)
                    .collect(Collectors.toList());
            groupBuy.setScopeId(CollUtils.join(java.util.Arrays.asList(skuIds.toArray()), ","));
        } else {
            groupBuy.setScopeId(null);
        }
        if (groupBuyService.updatePromotions(PromotionConvertMapper.INSTANCE.toGroupBuy(groupBuy))) {
            return ResultUtil.success(ResultCode.GROUP_BUY_EDIT_SUCCESS);
        }
        throw new ServiceException(ResultCode.GROUP_BUY_EDIT_ERROR);
    }

    @PutMapping("/status/{groupBuyId}")
    @Operation(description = "操作拼团活动状态")
    @Parameter(name = "groupBuyId", description = "拼团活动ID", required = true)
    @Parameter(name = "startTime", description = "拼团开始时间")
    @Parameter(name = "endTime", description = "拼团结束时间")
    public ResultMessage<String> openGroupBuy(@PathVariable String groupBuyId, Long startTime, Long endTime) {
        OperationalJudgment.judgment(groupBuyService.getById(groupBuyId), o -> null, o -> o.getStoreId());
        if (groupBuyService.updateStatus(Collections.singletonList(groupBuyId), startTime, endTime)) {
            return ResultUtil.success(ResultCode.GROUP_BUY_MANUAL_OPEN_SUCCESS);
        }
        throw new ServiceException(ResultCode.GROUP_BUY_MANUAL_OPEN_ERROR);
    }

    @DeleteMapping("/{groupBuyId}")
    @Operation(description = "手动删除拼团活动")
    @Parameter(name = "groupBuyId", description = "拼团活动ID", required = true)
    public ResultMessage<String> deleteGroupBuy(@PathVariable String groupBuyId) {
        OperationalJudgment.judgment(groupBuyService.getById(groupBuyId), o -> null, o -> o.getStoreId());
        if (groupBuyService.removePromotions(Collections.singletonList(groupBuyId))) {
            return ResultUtil.success(ResultCode.GROUP_BUY_DELETE_SUCCESS);
        }
        throw new ServiceException(ResultCode.GROUP_BUY_DELETE_ERROR);
    }
}
