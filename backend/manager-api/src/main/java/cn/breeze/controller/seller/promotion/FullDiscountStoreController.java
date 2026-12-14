package cn.breeze.controller.seller.promotion;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.order.cart.entity.vo.FullDiscountVO;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.FullDiscount;
import cn.breeze.modules.promotion.entity.dto.search.FullDiscountSearchParams;
import cn.breeze.modules.promotion.service.FullDiscountService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Collections;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,满额活动接口
 *
 * @author paulG
 * @since 2020/8/19
 **/
@RestController
@Tag(name = "店铺端,满额活动接口")
@RequestMapping("/store/promotion/fullDiscount")
@RequiredArgsConstructor
public class FullDiscountStoreController {

    private final FullDiscountService fullDiscountService;

    @Operation(description = "新增满优惠活动")
    @PostMapping(consumes = "application/json", produces = "application/json")
    public ResultMessage<FullDiscountVO> addFullDiscount(@Valid @RequestBody FullDiscountVO fullDiscountVO) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        fullDiscountVO.setStoreId(currentUser.getStoreId());
        fullDiscountVO.setStoreName(currentUser.getStoreName());
        if (!fullDiscountService.savePromotions(PromotionConvertMapper.INSTANCE.toFullDiscount(fullDiscountVO))) {
            return ResultUtil.error(ResultCode.GROUP_BUY_ADD_ERROR);
        }
        return ResultUtil.data(fullDiscountVO);
    }

    @Operation(description = "通过id获取")
    @Parameter(name = "id", description = "满优惠活动ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<FullDiscountVO> get(@PathVariable String id) {
        FullDiscountVO fullDiscount =
                OperationalJudgment.judgment(fullDiscountService.getFullDiscount(id), o -> null, o -> o.getStoreId());
        return ResultUtil.data(fullDiscount);
    }

    @Operation(description = "根据条件分页查询满优惠活动")
    @Parameter(name = "searchParams", description = "满优惠活动查询参数")
    @Parameter(name = "page", description = "分页参数")
    @GetMapping
    public ResultMessage<IPage<FullDiscountVO>> getFullDiscountByPage(
            FullDiscountSearchParams searchParams, PageVO page) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        searchParams.setStoreId(storeId);
        IPage<FullDiscount> fullDiscountByPage = fullDiscountService.pageFindAll(searchParams, page);
        return ResultUtil.data(fullDiscountByPage.convert(FullDiscountVO::new));
    }

    @Operation(description = "修改满优惠活动")
    @Parameter(name = "fullDiscountVO", description = "满优惠活动VO", required = true)
    @PutMapping(consumes = "application/json", produces = "application/json")
    public ResultMessage<String> editFullDiscount(@Valid @RequestBody FullDiscountVO fullDiscountVO) {
        OperationalJudgment.judgment(
                fullDiscountService.getFullDiscount(fullDiscountVO.getId()), o -> null, o -> o.getStoreId());
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        fullDiscountVO.setStoreId(currentUser.getStoreId());
        fullDiscountVO.setStoreName(currentUser.getStoreName());
        if (!fullDiscountService.updatePromotions(PromotionConvertMapper.INSTANCE.toFullDiscount(fullDiscountVO))) {
            return ResultUtil.error(ResultCode.GROUP_BUY_EDIT_ERROR);
        }
        return ResultUtil.success(ResultCode.FULL_DISCOUNT_EDIT_SUCCESS);
    }

    @Operation(description = "删除满优惠活动")
    @Parameter(name = "id", description = "满优惠活动ID", required = true)
    @DeleteMapping("/{id}")
    public ResultMessage<String> deleteFullDiscount(@PathVariable String id) {
        OperationalJudgment.judgment(fullDiscountService.getById(id), o -> null, o -> o.getStoreId());
        fullDiscountService.removePromotions(Collections.singletonList(id));
        return ResultUtil.success(ResultCode.FULL_DISCOUNT_EDIT_DELETE);
    }

    @Operation(description = "修改满额活动状态")
    @Parameter(name = "id", description = "满额活动ID", required = true)
    @Parameter(name = "startTime", description = "开始时间", required = true)
    @Parameter(name = "endTime", description = "结束时间", required = true)
    @PutMapping("/status/{id}")
    public ResultMessage<Object> updateCouponStatus(@PathVariable String id, Long startTime, Long endTime) {
        OperationalJudgment.judgment(fullDiscountService.getFullDiscount(id), o -> null, o -> o.getStoreId());
        if (fullDiscountService.updateStatus(Collections.singletonList(id), startTime, endTime)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }
}
