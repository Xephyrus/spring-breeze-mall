package cn.breeze.controller.distribution;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.distribution.convert.DistributionConvertMapper;
import cn.breeze.modules.distribution.entity.dos.Distribution;
import cn.breeze.modules.distribution.entity.vos.DistributionCashVO;
import cn.breeze.modules.distribution.entity.vos.DistributionWalletLogVO;
import cn.breeze.modules.distribution.service.DistributionCashService;
import cn.breeze.modules.distribution.service.DistributionService;
import cn.breeze.modules.distribution.service.DistributionWalletLogService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,分销商品佣金提现接口
 *
 * @author pikachu
 * @since 2020/11/16 10:03 下午
 */
@RestController
@Tag(name = "买家端,分销商品佣金提现接口")
@RequestMapping("/buyer/distribution/cash")
@Validated
@RequiredArgsConstructor
public class DistributionCashBuyerController {

    /**
     * 分销佣金
     */
    private final DistributionCashService distributionCashService;
    /**
     * 分销员提现
     */
    private final DistributionCashService distributorCashService;

    private final DistributionService distributionService;

    private final DistributionWalletLogService walletLogService;

    @PreventDuplicateSubmissions
    @Operation(summary = "分销员提现")
    @Parameters({@Parameter(name = "price", description = "申请金额", required = true)})
    @PostMapping
    public ResultMessage<Object> cash(
            @Validated
                    @Max(value = 9999, message = "提现金额单次最多允许提现9999元")
                    @Min(value = 1, message = "提现金额单次最少提现金额为1元")
                    @NotNull
                    Double price) {
        if (Boolean.TRUE.equals(distributionCashService.cash(price))) {
            return ResultUtil.success();
        }
        throw new ServiceException(ResultCode.ERROR);
    }

    @Operation(summary = "分销员提现历史")
    @GetMapping
    public ResultMessage<IPage<DistributionCashVO>> casHistory(PageVO page) {
        return ResultUtil.data(distributorCashService
                .getDistributionCash(page)
                .convert(DistributionConvertMapper.INSTANCE::toDistributionCashVO));
    }

    @Operation(summary = "分销钱包流水分页")
    @GetMapping("/walletLog")
    public ResultMessage<IPage<DistributionWalletLogVO>> walletLog(PageVO page) {
        Distribution distribution = distributionService.getDistribution();
        if (distribution == null || distributionService.isRetreated(distribution.getMemberId())) {
            return ResultUtil.data(null);
        }
        return ResultUtil.data(walletLogService
                .pageByDistribution(distribution.getId(), null, null, page)
                .convert(DistributionConvertMapper.INSTANCE::toDistributionWalletLogVO));
    }
}
