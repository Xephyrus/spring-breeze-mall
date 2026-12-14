package cn.breeze.modules.distribution.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分销钱包流水
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class DistributionWalletLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "分销员ID")
    private String distributionId;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务单号")
    private String bizSn;

    @Schema(description = "变动金额")
    private BigDecimal changeAmount;

    @Schema(description = "变动前可提现")
    private BigDecimal beforeCanRebate;

    @Schema(description = "变动后可提现")
    private BigDecimal afterCanRebate;

    @Schema(description = "变动前冻结佣金")
    private BigDecimal beforeCommissionFrozen;

    @Schema(description = "变动后冻结佣金")
    private BigDecimal afterCommissionFrozen;

    @Schema(description = "变动前提现冻结")
    private BigDecimal beforeWithdrawalFrozen;

    @Schema(description = "变动后提现冻结")
    private BigDecimal afterWithdrawalFrozen;

    @Schema(description = "变动前已提现总额")
    private BigDecimal beforeWithdrawnTotal;

    @Schema(description = "变动后已提现总额")
    private BigDecimal afterWithdrawnTotal;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "备注")
    private String remark;
}
