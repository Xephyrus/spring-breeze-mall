package cn.breeze.controller.promotion;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dto.PromotionGoodsDTO;
import cn.breeze.modules.promotion.entity.dto.search.PromotionGoodsSearchParams;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.entity.vos.GroupBuyMemberVO;
import cn.breeze.modules.promotion.entity.vos.GroupBuyShareVO;
import cn.breeze.modules.promotion.service.GroupBuyService;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,拼团接口
 *
 * @author paulG
 * @since 2021/2/20
 **/
@Tag(name = "买家端,拼团接口")
@RestController
@RequestMapping("/buyer/promotion/group-buy")
@RequiredArgsConstructor
public class GroupBuyBuyerController {
    private final PromotionGoodsService promotionGoodsService;
    private final GroupBuyService groupBuyService;

    @Operation(summary = "获取拼团商品")
    @GetMapping
    public ResultMessage<IPage<PromotionGoodsDTO>> getGroupBuyCategory(
            String goodsName, String categoryPath, PageVO pageVo) {
        PromotionGoodsSearchParams searchParams = new PromotionGoodsSearchParams();
        searchParams.setGoodsName(goodsName);
        searchParams.setPromotionType(PromotionTypeEnum.GROUP_BUY.name());
        searchParams.setPromotionStatus(PromotionsStatusEnum.START.name());
        searchParams.setCategoryPath(categoryPath);
        return ResultUtil.data(promotionGoodsService
                .pageFindAll(searchParams, pageVo)
                .convert(PromotionConvertMapper.INSTANCE::toPromotionGoodsDTO));
    }

    @Operation(summary = "获取当前拼团活动的未成团的客户")
    @GetMapping("/{groupBuyId}/members")
    public ResultMessage<List<GroupBuyMemberVO>> getGroupBuyMember(@PathVariable String groupBuyId) {
        return ResultUtil.data(groupBuyService.getGroupBuyMember(groupBuyId));
    }

    @Operation(summary = "获取当前拼团订单的拼团分享信息")
    @GetMapping("/share")
    public ResultMessage<GroupBuyShareVO> share(String parentOrderSn, String skuId) {
        return ResultUtil.data(groupBuyService.getGroupBuyShareInfo(parentOrderSn, skuId));
    }
}
