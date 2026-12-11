package cn.lili.modules.payment.kit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * 支付参数
 *
 * @author Chopper
 * @since 2020/12/19 11:46
 */
@Data
@ToString
public class PayParam {


    @NotNull
    @Schema(description = "交易类型", allowableValues = "TRADE,ORDER,RECHARGE,PAID_MEMBER")
    private String orderType;

    @NotNull
    @Schema(description = "订单号")
    private String sn;

    @NotNull
    @Schema(description = "客户端类型")
    private String clientType;

    /**
     * 支付密码（仅余额支付使用，md5 后的 32 位串）。
     *
     * <p>余额支付是资金流出，必须二次确认；不参与落库，只在本次请求内校验。
     */
    private String walletPassword;


}
