package cn.breeze.modules.store.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商家结算单
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class BillVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "结算单号")
    private String sn;

    @Schema(description = "开始时间")
    private Date startTime;

    @Schema(description = "结束时间")
    private Date endTime;

    @Schema(description = "结算状态")
    private String billStatus;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "支付时间")
    private Date payTime;

    @Schema(description = "银行开户名")
    private String bankAccountName;

    @Schema(description = "银行账号（脱敏）")
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.BANK_CARD)
    private String bankAccountNumber;

    @Schema(description = "开户行")
    private String bankName;

    @Schema(description = "开户行编码")
    private String bankCode;

    @Schema(description = "订单金额")
    private Double orderPrice;

    @Schema(description = "退款金额")
    private Double refundPrice;

    @Schema(description = "佣金")
    private Double commissionPrice;

    @Schema(description = "退款佣金")
    private Double refundCommissionPrice;

    @Schema(description = "分销佣金")
    private Double distributionCommission;

    @Schema(description = "分销退款佣金")
    private Double distributionRefundCommission;

    @Schema(description = "平台优惠券佣金")
    private Double siteCouponCommission;

    @Schema(description = "平台优惠券退款佣金")
    private Double siteCouponRefundCommission;

    @Schema(description = "积分结算价")
    private Double pointSettlementPrice;

    @Schema(description = "积分退款结算价")
    private Double pointRefundSettlementPrice;

    @Schema(description = "砍价结算价")
    private Double bargainSettlementPrice;

    @Schema(description = "砍价退款结算价")
    private Double bargainRefundSettlementPrice;

    @Schema(description = "礼品卡补贴")
    private Double giftCardSubsidy;

    @Schema(description = "礼品卡退款补贴")
    private Double giftCardRefundSubsidy;

    @Schema(description = "结算金额")
    private Double billPrice;
}
