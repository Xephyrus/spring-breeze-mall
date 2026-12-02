package cn.lili.controller.promotion;

import cn.hutool.core.text.CharSequenceUtil;
import cn.lili.common.aop.annotation.PreventDuplicateSubmissions;
import cn.lili.common.enums.ResultUtil;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.vo.PageVO;
import cn.lili.common.vo.ResultMessage;
import cn.lili.modules.promotion.entity.dos.BargainActivity;
import cn.lili.modules.promotion.entity.dos.BargainActivityLog;
import cn.lili.modules.promotion.entity.dto.search.BargainActivityLogQuery;
import cn.lili.modules.promotion.entity.dto.search.BargainActivityGoodsParams;
import cn.lili.modules.promotion.entity.dto.search.BargainActivityQuery;
import cn.lili.modules.promotion.entity.dto.search.BargainActivitySearchParams;
import cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.lili.modules.promotion.entity.vos.bargain.BargainActivityGoodsListVO;
import cn.lili.modules.promotion.entity.vos.bargain.BargainActivityGoodsVO;
import cn.lili.modules.promotion.entity.vos.bargain.BargainActivityVO;
import cn.lili.modules.promotion.service.BargainActivityGoodsService;
import cn.lili.modules.promotion.service.BargainActivityLogService;
import cn.lili.modules.promotion.service.BargainActivityService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 买家端,砍价活动商品
 *
 * @author qiuqiu
 * @date 2021/7/12
 **/
@RestController
@Tag(name = "买家端,砍价商品接口")
@RequestMapping("/buyer/promotion/kanjiaGoods")
public class BargainGoodsActivityBuyerController {

    /**
     * 砍价活动商品
     */
    @Autowired
    private BargainActivityGoodsService kanJiaActivityGoodsService;
    /**
     * 帮砍记录
     */
    @Autowired
    private BargainActivityLogService kanJiaActivityLogService;
    /**
     * 砍价活动
     */
    @Autowired
    private BargainActivityService kanJiaActivityService;

    @GetMapping
    @Operation(summary = "分页获取砍价商品")
    public ResultMessage<IPage<BargainActivityGoodsListVO>> kanjiaActivityGoodsPage(BargainActivityGoodsParams kanjiaActivityGoodsParams, PageVO page) {
        // 客户端查询到的肯定是已经开始的活动商品
        kanjiaActivityGoodsParams.setPromotionStatus(PromotionsStatusEnum.START.name());
//        kanjiaActivityGoodsParams.setStartTime(System.currentTimeMillis());
//        kanjiaActivityGoodsParams.setEndTime(System.currentTimeMillis());
        return ResultUtil.data(kanJiaActivityGoodsService.kanjiaGoodsVOPage(kanjiaActivityGoodsParams, page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取砍价活动商品")
    @Parameter(name = "id", description = "砍价活动商品ID", required = true)
    public ResultMessage<BargainActivityGoodsVO> getKanjiaActivityGoods(@PathVariable String id) {
        return ResultUtil.data(kanJiaActivityGoodsService.getKanJiaGoodsVO(id));
    }

    @GetMapping("/getKanjiaActivity/logs")
    @Operation(summary = "分页获取砍价活动-帮砍记录")
    public ResultMessage<IPage<BargainActivityLog>> getKanjiaActivityLog(BargainActivityLogQuery kanJiaActivityLogQuery, PageVO page) {
        return ResultUtil.data(kanJiaActivityLogService.getForPage(kanJiaActivityLogQuery, page));
    }

    @PostMapping("/getKanjiaActivity")
    @Operation(summary = "获取砍价活动")
    public ResultMessage<BargainActivityVO> getKanJiaActivity(BargainActivitySearchParams kanjiaActivitySearchParams) {
        //如果是非被邀请关系则填写客户ID
        if (CharSequenceUtil.isEmpty(kanjiaActivitySearchParams.getKanjiaActivityId())) {
            kanjiaActivitySearchParams.setMemberId(UserContext.getCurrentUser().getId());
        }
        return ResultUtil.data(kanJiaActivityService.getKanjiaActivityVO(kanjiaActivitySearchParams));
    }

    @PostMapping
    @Parameter(name = "id", description = "砍价活动商品ID", required = true)
    @PreventDuplicateSubmissions
    @Operation(summary = "发起砍价活动")
    public ResultMessage<BargainActivityLog> launchKanJiaActivity(String id) {
        BargainActivityLog kanjiaActivityLog = kanJiaActivityService.add(id);
        return ResultUtil.data(kanjiaActivityLog);
    }

    @PostMapping("/help/{kanjiaActivityId}")
    @Parameter(name = "kanJiaActivityId", description = "砍价活动ID", required = true)
    @PreventDuplicateSubmissions
    @Operation(summary = "帮砍一刀")
    public ResultMessage<BargainActivityLog> helpKanJia(@PathVariable String kanjiaActivityId) {
        BargainActivityLog kanjiaActivityLog = kanJiaActivityService.helpKanJia(kanjiaActivityId);
        return ResultUtil.data(kanjiaActivityLog);
    }

    @GetMapping("/kanjiaActivity/mine/")
    @Operation(summary = "分页获取已参与的砍价活动")
    public ResultMessage<IPage<BargainActivity>> getPointsGoodsPage(BargainActivityQuery kanjiaActivityQuery, PageVO page) {
        // 客户端查询到的肯定是已经开始的活动商品
        kanjiaActivityQuery.setMemberId(UserContext.getCurrentUser().getId());
        IPage<BargainActivity> kanjiaActivity = kanJiaActivityService.getForPage(kanjiaActivityQuery, page);
        return ResultUtil.data(kanjiaActivity);
    }

}
