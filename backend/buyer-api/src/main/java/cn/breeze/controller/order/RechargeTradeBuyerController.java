package cn.breeze.controller.order;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.wallet.convert.WalletConvertMapper;
import cn.breeze.modules.wallet.entity.dos.Recharge;
import cn.breeze.modules.wallet.entity.vo.RechargeVO;
import cn.breeze.modules.wallet.service.RechargeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,预存款充值记录接口
 *
 * @author paulG
 * @since 2020/11/16 10:07 下午
 */
@RestController
@Tag(name = "买家端,预存款充值记录接口")
@RequestMapping("/buyer/trade/recharge")
@Validated
@RequiredArgsConstructor
public class RechargeTradeBuyerController {

    private final RechargeService rechargeService;

    @PreventDuplicateSubmissions
    @PostMapping
    @Operation(summary = "创建余额充值订单")
    @Parameters({@Parameter(name = "price", description = "充值金额", required = true)})
    public ResultMessage<RechargeVO> create(
            @Max(value = 10000, message = "充值金额单次最多允许充值10000元") @Min(value = 1, message = "充值金额单次最少充值金额为1元")
                    Double price) {
        Recharge recharge = this.rechargeService.recharge(price);
        return ResultUtil.data(WalletConvertMapper.INSTANCE.toRechargeVO(recharge));
    }
}
