package cn.breeze.controller.live;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.live.entity.vos.LivePollingDataVO;
import cn.breeze.modules.live.service.LivePollingDataCacheService;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dto.search.MemberCouponSearchParams;
import cn.breeze.modules.promotion.entity.vos.MemberCouponVO;
import cn.breeze.modules.promotion.service.MemberCouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Slf4j
@Validated
@RestController
@Tag(name = "直播流接口")
@RequestMapping("/buyer/live/room/polling")
@RequiredArgsConstructor
public class LivePollingBuyerController {

    private final LivePollingDataCacheService livePollingDataCacheService;

    private final MemberCouponService memberCouponService;

    @Operation(summary = "获取直播轮询聚合数据")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResultMessage<LivePollingDataVO> pollingData(@PathVariable("id") String id) {
        // 先读取公共缓存数据（无用户维度），显著降低高并发时的数据库压力。
        LivePollingDataVO globalData = livePollingDataCacheService.getGlobalPollingData(id);
        if (globalData == null) {
            globalData = new LivePollingDataVO();
        }

        List<MemberCouponVO> liveCouponReceives = Collections.emptyList();
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser != null) {
            MemberCouponSearchParams param = new MemberCouponSearchParams();
            param.setMemberId(currentUser.getId());
            param.setLiveRoomId(id);
            liveCouponReceives = memberCouponService.getMemberCoupons(param).stream()
                    .map(PromotionConvertMapper.INSTANCE::toMemberCouponVO)
                    .toList();
        }

        // 构造响应副本，避免把用户维度数据写回缓存对象。
        LivePollingDataVO response = LivePollingDataVO.builder()
                .liveDetail(globalData.getLiveDetail())
                .goodsList(globalData.getGoodsList())
                .liveCoupon(globalData.getLiveCoupon())
                .liveCouponReceives(liveCouponReceives)
                .build();
        return ResultUtil.data(response);
    }
}
