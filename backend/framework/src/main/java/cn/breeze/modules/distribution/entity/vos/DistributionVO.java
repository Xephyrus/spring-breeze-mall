package cn.breeze.modules.distribution.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分销员
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class DistributionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "返利总额")
    private Double rebateTotal;

    @Schema(description = "可提现金额")
    private Double canRebate;

    @Schema(description = "冻结佣金")
    private Double commissionFrozen;

    @Schema(description = "分销订单数")
    private Integer distributionOrderCount;

    @Schema(description = "分销状态")
    private String distributionStatus;

    @Schema(description = "分销订单金额")
    private Double distributionOrderPrice;

    @Schema(description = "等级ID")
    private String gradeId;

    @Schema(description = "上级分销员ID")
    private String parentDistributionId;

    @Schema(description = "邀请码")
    private String inviteCode;

    @Schema(description = "加入时间")
    private Date joinTime;

    @Schema(description = "有效销售额")
    private BigDecimal validSalesAmount;

    @Schema(description = "有效佣金")
    private BigDecimal validCommissionAmount;

    @Schema(description = "有效客户数")
    private Integer validCustomerCount;

    @Schema(description = "邀请人数")
    private Integer inviteCount;

    @Schema(description = "提现冻结")
    private BigDecimal withdrawalFrozen;

    @Schema(description = "已提现总额")
    private BigDecimal withdrawnTotal;
}
