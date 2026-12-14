package cn.breeze.modules.wallet.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 充值记录
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class RechargeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "充值单号")
    private String rechargeSn;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "充值金额")
    private Double rechargeMoney;

    @Schema(description = "充值方式")
    private String rechargeWay;

    @Schema(description = "支付状态")
    private String payStatus;

    @Schema(description = "支付插件")
    private String paymentPluginId;

    @Schema(description = "收款单号")
    private String receivableNo;

    @Schema(description = "支付时间")
    private Date payTime;
}
