package cn.breeze.controller.manager.promotion;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dto.search.CouponSearchParams;
import cn.breeze.modules.promotion.entity.dto.search.MemberCouponSearchParams;
import cn.breeze.modules.promotion.entity.vos.CouponVO;
import cn.breeze.modules.promotion.entity.vos.MemberCouponVO;
import cn.breeze.modules.promotion.service.CouponService;
import cn.breeze.modules.promotion.service.MemberCouponService;
import cn.breeze.modules.promotion.tools.PromotionTools;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,优惠券接口
 *
 * @author paulG
 * @since 2020/10/9
 **/
@RestController
@Tag(name = "管理端,优惠券接口")
@RequestMapping("/manager/promotion/coupon")
@RequiredArgsConstructor
public class CouponManagerController {
    private final CouponService couponService;
    private final MemberCouponService memberCouponService;

    @Operation(description = "获取优惠券列表")
    @Parameter(name = "queryParam", description = "查询参数", required = true)
    @Parameter(name = "page", description = "分页参数", required = true)
    @GetMapping
    public ResultMessage<IPage<CouponVO>> getCouponList(CouponSearchParams queryParam, PageVO page) {
        if (queryParam.getStoreId() == null) {
            queryParam.setStoreId(PromotionTools.PLATFORM_ID);
        }
        return ResultUtil.data(couponService.pageVOFindAll(queryParam, page));
    }

    @Operation(description = "获取优惠券详情")
    @Parameter(name = "couponId", description = "优惠券ID", required = true)
    @GetMapping("/{couponId}")
    public ResultMessage<CouponVO> getCoupon(@PathVariable String couponId) {
        CouponVO coupon = couponService.getDetail(couponId);
        return ResultUtil.data(coupon);
    }

    @Operation(description = "添加优惠券")
    @Parameter(name = "couponVO", description = "优惠券参数", required = true)
    @PostMapping(consumes = "application/json", produces = "application/json")
    public ResultMessage<CouponVO> addCoupon(@Valid @RequestBody CouponVO couponVO) {
        this.setStoreInfo(couponVO);
        couponService.savePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO));
        return ResultUtil.data(couponVO);
    }

    @Operation(description = "修改优惠券")
    @Parameter(name = "couponVO", description = "优惠券参数", required = true)
    @PutMapping(consumes = "application/json", produces = "application/json")
    public ResultMessage<CouponVO> updateCoupon(@Valid @RequestBody CouponVO couponVO) {
        this.setStoreInfo(couponVO);

        couponService.updatePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO));
        return ResultUtil.data(couponVO);
    }

    @Operation(description = "修改优惠券状态")
    @Parameter(name = "couponIds", description = "优惠券ID", required = true)
    @Parameter(name = "startTime", description = "开始时间", required = true)
    @Parameter(name = "endTime", description = "结束时间", required = true)
    @PutMapping("/status")
    public ResultMessage<Object> updateCouponStatus(String couponIds, Long startTime, Long endTime) {
        String[] split = couponIds.split(",");
        if (couponService.updateStatus(Arrays.asList(split), startTime, endTime)) {
            return ResultUtil.success(ResultCode.COUPON_EDIT_STATUS_SUCCESS);
        }
        throw new ServiceException(ResultCode.COUPON_EDIT_STATUS_ERROR);
    }

    @Operation(description = "批量删除")
    @Parameter(name = "ids", description = "优惠券ID", required = true)
    @DeleteMapping("/{ids}")
    public ResultMessage<Object> delAllByIds(@PathVariable List<String> ids) {
        couponService.removePromotions(ids);
        return ResultUtil.success();
    }

    @Operation(description = "客户优惠券作废")
    @Parameter(name = "id", description = "客户优惠券ID", required = true)
    @PutMapping("/member/cancellation/{id}")
    public ResultMessage<Object> cancellation(@PathVariable String id) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        memberCouponService.cancellation(currentUser.getId(), id);
        return ResultUtil.success(ResultCode.COUPON_CANCELLATION_SUCCESS);
    }

    @Operation(description = "根据优惠券id券分页获取客户领详情")
    @Parameter(name = "id", description = "优惠券ID", required = true)
    @Parameter(name = "page", description = "分页参数", required = true)
    @GetMapping("/member/{id}")
    public ResultMessage<IPage<MemberCouponVO>> getByPage(@PathVariable String id, PageVO page) {
        return ResultUtil.data(memberCouponService
                .pageByCouponId(id, page)
                .convert(PromotionConvertMapper.INSTANCE::toMemberCouponVO));
    }

    @Operation(description = "获取优惠券领取详情")
    @Parameter(name = "searchParams", description = "查询参数", required = true)
    @Parameter(name = "page", description = "分页参数", required = true)
    @GetMapping("/received")
    public ResultMessage<IPage<MemberCouponVO>> getReceiveByPage(MemberCouponSearchParams searchParams, PageVO page) {
        IPage<MemberCouponVO> result = memberCouponService.getMemberCouponsPage(PageUtil.initPage(page), searchParams);
        return ResultUtil.data(result);
    }

    private void setStoreInfo(CouponVO couponVO) {
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        couponVO.setStoreId(PromotionTools.PLATFORM_ID);
        couponVO.setStoreName(PromotionTools.PLATFORM_NAME);
    }
}
