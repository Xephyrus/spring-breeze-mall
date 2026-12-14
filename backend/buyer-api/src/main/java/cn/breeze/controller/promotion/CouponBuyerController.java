package cn.breeze.controller.promotion;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.MemberCoupon;
import cn.breeze.modules.promotion.entity.dto.CouponActivityTrigger;
import cn.breeze.modules.promotion.entity.dto.search.CouponSearchParams;
import cn.breeze.modules.promotion.entity.dto.search.MemberCouponSearchParams;
import cn.breeze.modules.promotion.entity.enums.CouponActivityTypeEnum;
import cn.breeze.modules.promotion.entity.enums.CouponGetEnum;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.entity.vos.CouponPackageVO;
import cn.breeze.modules.promotion.entity.vos.CouponVO;
import cn.breeze.modules.promotion.entity.vos.MemberCouponVO;
import cn.breeze.modules.promotion.service.CouponActivityService;
import cn.breeze.modules.promotion.service.CouponService;
import cn.breeze.modules.promotion.service.MemberCouponService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,买家优惠券接口
 *
 * @author paulG
 * @since 2020/11/17 3:35 下午
 */
@RestController
@Tag(name = "买家端,买家优惠券接口")
@RequestMapping("/buyer/promotion/coupon")
@RequiredArgsConstructor
@Validated
public class CouponBuyerController {

    /**
     * 优惠券
     */
    private final CouponService couponService;

    /**
     * 优惠券活动
     */
    private final CouponActivityService couponActivityService;

    /**
     * 客户优惠券
     */
    private final MemberCouponService memberCouponService;

    @GetMapping("/activity")
    @Operation(summary = "自动领取优惠券")
    public ResultMessage<List<MemberCouponVO>> activity() {
        if (UserContext.getCurrentUser() == null) {
            return ResultUtil.success();
        }
        List<MemberCoupon> memberCouponList = couponActivityService.trigger(CouponActivityTrigger.builder()
                .couponActivityTypeEnum(CouponActivityTypeEnum.AUTO_COUPON)
                .nickName(UserContext.getCurrentUser().getNickName())
                .userId(UserContext.getCurrentUser().getId())
                .build());
        memberCouponList.addAll(couponActivityService.trigger(CouponActivityTrigger.builder()
                .couponActivityTypeEnum(CouponActivityTypeEnum.SPECIFY)
                .nickName(UserContext.getCurrentUser().getNickName())
                .userId(UserContext.getCurrentUser().getId())
                .build()));
        return ResultUtil.data(memberCouponList.stream()
                .map(PromotionConvertMapper.INSTANCE::toMemberCouponVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @GetMapping
    @Operation(summary = "获取可领取优惠券列表")
    public ResultMessage<IPage<CouponVO>> getCouponList(CouponSearchParams queryParam, PageVO page) {
        queryParam.setPromotionStatus(PromotionsStatusEnum.START.name());
        queryParam.setGetType(CouponGetEnum.FREE.name());
        IPage<CouponVO> canUseCoupons = couponService.pageVOFindAll(queryParam, page);
        return ResultUtil.data(canUseCoupons);
    }

    @Operation(summary = "获取当前客户的优惠券列表")
    @GetMapping("/getCoupons")
    public ResultMessage<IPage<MemberCouponVO>> getCoupons(MemberCouponSearchParams param, PageVO pageVo) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        param.setMemberId(currentUser.getId());
        return ResultUtil.data(memberCouponService
                .getMemberCoupons(param, pageVo)
                .convert(PromotionConvertMapper.INSTANCE::toMemberCouponVO));
    }

    @Operation(summary = "获取当前客户的对于当前商品可使用的优惠券列表")
    @GetMapping("/canUse")
    public ResultMessage<IPage<MemberCouponVO>> getCouponsByCanUse(
            MemberCouponSearchParams param, Double totalPrice, PageVO pageVo) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        param.setMemberId(currentUser.getId());
        return ResultUtil.data(memberCouponService
                .getMemberCouponsByCanUse(param, totalPrice, pageVo)
                .convert(PromotionConvertMapper.INSTANCE::toMemberCouponVO));
    }

    @Operation(summary = "获取当前客户可使用的优惠券数量")
    @GetMapping("/getCouponsNum")
    public ResultMessage<Object> getMemberCouponsNum() {
        return ResultUtil.data(memberCouponService.getMemberCouponsNum());
    }

    // 防重保证：防止买家端连击或并发请求突破优惠券限领数量
    @PreventDuplicateSubmissions
    @Operation(summary = "客户领取优惠券")
    @Parameters({@Parameter(name = "couponId", description = "优惠券ID", required = true)})
    @GetMapping("/receive/{couponId}")
    public ResultMessage<Object> receiveCoupon(
            @NotNull(message = "优惠券ID不能为空") @PathVariable("couponId") String couponId) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        memberCouponService.receiveBuyerCoupon(couponId, currentUser.getId(), currentUser.getNickName());
        return ResultUtil.success();
    }

    // 防重保证：防止直播间高并发领券产生超领超发
    @PreventDuplicateSubmissions
    @Operation(summary = "客户领取直播优惠券")
    @Parameters({
        @Parameter(name = "liveRoomId", description = "直播间ID", required = true),
        @Parameter(name = "couponId", description = "优惠券ID", required = true)
    })
    @GetMapping("/receive/live/{liveRoomId}/{couponId}")
    public ResultMessage<MemberCouponVO> receiveLiveCoupon(
            @NotNull(message = "直播间ID不能为空") @PathVariable("liveRoomId") String liveRoomId,
            @NotNull(message = "优惠券ID不能为空") @PathVariable("couponId") String couponId) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        MemberCoupon memberCoupon = memberCouponService.receiveLiveBuyerCoupon(
                couponId, liveRoomId, currentUser.getId(), currentUser.getNickName());
        return ResultUtil.data(PromotionConvertMapper.INSTANCE.toMemberCouponVO(memberCoupon));
    }

    @Operation(summary = "通过id获取")
    @Parameters({@Parameter(name = "id", description = "优惠券ID", required = true)})
    @GetMapping("/get/{id}")
    public ResultMessage<MemberCouponVO> get(@NotNull(message = "优惠券ID不能为空") @PathVariable("id") String id) {
        MemberCoupon memberCoupon = OperationalJudgment.judgment(
                memberCouponService.getById(id), o -> o.getMemberId(), o -> o.getStoreId());
        return ResultUtil.data(PromotionConvertMapper.INSTANCE.toMemberCouponVO(memberCoupon));
    }

    @Operation(summary = "获取优惠券礼包详情")
    @Parameters({@Parameter(name = "id", description = "券礼包活动ID", required = true)})
    @GetMapping("/package/{id}")
    public ResultMessage<CouponPackageVO> getCouponPackageDetail(
            @NotNull(message = "券礼包ID不能为空") @PathVariable("id") String id) {
        return ResultUtil.data(couponActivityService.getCouponPackageDetail(id));
    }

    @PreventDuplicateSubmissions
    @Operation(summary = "买家一键领取优惠券礼包")
    @Parameters({@Parameter(name = "id", description = "券礼包活动ID", required = true)})
    @PostMapping("/package/receive/{id}")
    public ResultMessage<List<MemberCouponVO>> receiveCouponPackage(
            @NotNull(message = "券礼包ID不能为空") @PathVariable("id") String id) {
        return ResultUtil.data(couponActivityService.receiveCouponPackage(id).stream()
                .map(PromotionConvertMapper.INSTANCE::toMemberCouponVO)
                .collect(java.util.stream.Collectors.toList()));
    }
}
