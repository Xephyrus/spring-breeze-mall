package cn.breeze.modules.distribution.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分销提现申请
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class DistributionCashVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "提现单号")
    private String sn;

    @Schema(description = "分销员ID")
    private String distributionId;

    @Schema(description = "分销员名称")
    private String distributionName;

    @Schema(description = "提现金额")
    private Double price;

    @Schema(description = "支付时间")
    private Date payTime;

    @Schema(description = "提现状态")
    private String distributionCashStatus;

    @Schema(description = "收款人姓名")
    private String name;

    @Schema(description = "身份证号（脱敏）")
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.USERNAME)
    private String idNumber;

    @Schema(description = "开户行名称")
    private String settlementBankAccountName;

    @Schema(description = "银行账号（脱敏）")
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.BANK_CARD)
    private String settlementBankAccountNum;

    @Schema(description = "开户行支行")
    private String settlementBankBranchName;
}
