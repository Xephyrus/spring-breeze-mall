package cn.breeze.controller.promotion;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.BargainActivity;
import cn.breeze.modules.promotion.entity.dos.BargainActivityLog;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivityGoodsParams;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivityLogQuery;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivityQuery;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivitySearchParams;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.entity.vos.BargainActivityLogVO;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityGoodsListVO;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityGoodsVO;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityVO;
import cn.breeze.modules.promotion.service.BargainActivityGoodsService;
import cn.breeze.modules.promotion.service.BargainActivityLogService;
import cn.breeze.modules.promotion.service.BargainActivityService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 买家端,砍价活动商品
 *
 * @author qiuqiu
 * @date 2021/7/12
 **/
@RestController
@Tag(name = "买家端,砍价商品接口")
@RequestMapping("/buyer/promotion/bargain-goods")
@RequiredArgsConstructor
public class BargainGoodsActivityBuyerController {

    /**
     * 砍价活动商品
     */
    private final BargainActivityGoodsService bargainActivityGoodsService;
    /**
     * 帮砍记录
     */
    private final BargainActivityLogService bargainActivityLogService;
    /**
     * 砍价活动
     */
    private final BargainActivityService bargainActivityService;

    @GetMapping
    @Operation(summary = "分页获取砍价商品")
    public ResultMessage<IPage<BargainActivityGoodsListVO>> bargainActivityGoodsPage(
            BargainActivityGoodsParams bargainActivityGoodsParams, PageVO page) {
        // 客户端查询到的肯定是已经开始的活动商品
        bargainActivityGoodsParams.setPromotionStatus(PromotionsStatusEnum.START.name());
        //        bargainActivityGoodsParams.setStartTime(System.currentTimeMillis());
        //        bargainActivityGoodsParams.setEndTime(System.currentTimeMillis());
        return ResultUtil.data(bargainActivityGoodsService.bargainGoodsVOPage(bargainActivityGoodsParams, page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取砍价活动商品")
    @Parameter(name = "id", description = "砍价活动商品ID", required = true)
    public ResultMessage<BargainActivityGoodsVO> getBargainActivityGoods(@PathVariable String id) {
        return ResultUtil.data(bargainActivityGoodsService.getBargainGoodsVO(id));
    }

    @GetMapping("/getBargainActivity/logs")
    @Operation(summary = "分页获取砍价活动-帮砍记录")
    public ResultMessage<IPage<BargainActivityLogVO>> getBargainActivityLog(
            BargainActivityLogQuery bargainActivityLogQuery, PageVO page) {
        return ResultUtil.data(bargainActivityLogService
                .getForPage(bargainActivityLogQuery, page)
                .convert(PromotionConvertMapper.INSTANCE::toBargainActivityLogVO));
    }

    @PostMapping("/getBargainActivity")
    @Operation(summary = "获取砍价活动")
    public ResultMessage<BargainActivityVO> getBargainActivity(
            BargainActivitySearchParams bargainActivitySearchParams) {
        // 如果是非被邀请关系则填写客户ID
        if (Strings.isEmpty(bargainActivitySearchParams.getBargainActivityId())) {
            bargainActivitySearchParams.setMemberId(UserContext.getCurrentUser().getId());
        }
        return ResultUtil.data(bargainActivityService.getBargainActivityVO(bargainActivitySearchParams));
    }

    @PostMapping
    @Parameter(name = "id", description = "砍价活动商品ID", required = true)
    @PreventDuplicateSubmissions
    @Operation(summary = "发起砍价活动")
    public ResultMessage<BargainActivityLogVO> launchBargainActivity(String id) {
        BargainActivityLog bargainActivityLog = bargainActivityService.add(id);
        return ResultUtil.data(PromotionConvertMapper.INSTANCE.toBargainActivityLogVO(bargainActivityLog));
    }

    @PostMapping("/help/{bargainActivityId}")
    @Parameter(name = "bargainActivityId", description = "砍价活动ID", required = true)
    @PreventDuplicateSubmissions
    @Operation(summary = "帮砍一刀")
    public ResultMessage<BargainActivityLogVO> helpBargain(@PathVariable String bargainActivityId) {
        BargainActivityLog bargainActivityLog = bargainActivityService.helpBargain(bargainActivityId);
        return ResultUtil.data(PromotionConvertMapper.INSTANCE.toBargainActivityLogVO(bargainActivityLog));
    }

    @GetMapping("/bargainActivity/mine/")
    @Operation(summary = "分页获取已参与的砍价活动")
    public ResultMessage<IPage<BargainActivityVO>> getPointsGoodsPage(
            BargainActivityQuery bargainActivityQuery, PageVO page) {
        // 客户端查询到的肯定是已经开始的活动商品
        bargainActivityQuery.setMemberId(UserContext.getCurrentUser().getId());
        IPage<BargainActivity> bargainActivity = bargainActivityService.getForPage(bargainActivityQuery, page);
        return ResultUtil.data(bargainActivity.convert(PromotionConvertMapper.INSTANCE::toBargainActivityVO));
    }
}
