package cn.breeze.controller.manager.promotion;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.GroupBuy;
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
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,平台拼团接口
 *
 * @author paulG
 * @since 2020/10/9
 **/
@RestController
@Tag(name = "管理端,平台拼团接口")
@RequestMapping("/manager/promotion/group-buy")
@RequiredArgsConstructor
public class GroupBuyManagerController {
    private final GroupBuyService groupBuyService;
    private final PromotionGoodsService promotionGoodsService;

    @Operation(summary = "通过id获取")
    @Parameter(name = "id", description = "拼团活动ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<GroupBuyVO> get(@PathVariable String id) {
        GroupBuyVO groupBuy = groupBuyService.getGroupBuyVO(id);
        return ResultUtil.data(groupBuy);
    }

    @Operation(summary = "根据条件分页查询拼团活动列表")
    @Parameter(name = "queryParam", description = "拼团活动查询参数")
    @Parameter(name = "pageVo", description = "分页参数")
    @GetMapping
    public ResultMessage<IPage<GroupBuyVO>> getGroupBuyByPage(GroupBuySearchParams queryParam, PageVO pageVo) {
        IPage<GroupBuy> groupBuyIPage = groupBuyService.pageFindAll(queryParam, pageVo);
        return ResultUtil.data(groupBuyIPage.convert(PromotionConvertMapper.INSTANCE::toGroupBuyVO));
    }

    @Operation(summary = "根据条件分页查询拼团活动商品列表")
    @Parameter(name = "groupBuyId", description = "拼团活动ID", required = true)
    @Parameter(name = "pageVo", description = "分页参数")
    @GetMapping("/goods/{groupBuyId}")
    public ResultMessage<IPage<PromotionGoodsDTO>> getGroupBuyGoodsByPage(
            @PathVariable String groupBuyId, PageVO pageVo) {
        PromotionGoodsSearchParams searchParams = new PromotionGoodsSearchParams();
        searchParams.setPromotionId(groupBuyId);
        searchParams.setPromotionType(PromotionTypeEnum.GROUP_BUY.name());
        return ResultUtil.data(promotionGoodsService
                .pageFindAll(searchParams, pageVo)
                .convert(PromotionConvertMapper.INSTANCE::toPromotionGoodsDTO));
    }

    @Operation(summary = "操作拼团活动状态")
    @Parameter(name = "groupBuyIds", description = "拼团活动ID列表，多个ID用逗号分隔", required = true)
    @Parameter(name = "startTime", description = "拼团开始时间")
    @Parameter(name = "endTime", description = "拼团结束时间")
    @PutMapping("/status/{groupBuyIds}")
    public ResultMessage<String> openGroupBuy(@PathVariable String groupBuyIds, Long startTime, Long endTime) {
        if (groupBuyService.updateStatus(Arrays.asList(groupBuyIds.split(",")), startTime, endTime)) {
            return ResultUtil.success(ResultCode.GROUP_BUY_MANUAL_OPEN_SUCCESS);
        }
        throw new ServiceException(ResultCode.GROUP_BUY_MANUAL_OPEN_ERROR);
    }
}
