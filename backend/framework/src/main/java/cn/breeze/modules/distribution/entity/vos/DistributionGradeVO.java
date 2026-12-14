package cn.breeze.modules.distribution.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分销等级
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class DistributionGradeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "等级名称")
    private String gradeName;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "销售额门槛")
    private BigDecimal salesThreshold;

    @Schema(description = "佣金门槛")
    private BigDecimal commissionThreshold;

    @Schema(description = "邀请人数门槛")
    private Integer inviteThreshold;

    @Schema(description = "启用销售额条件")
    private Boolean enableSalesCondition;

    @Schema(description = "启用佣金条件")
    private Boolean enableCommissionCondition;

    @Schema(description = "启用邀请条件")
    private Boolean enableInviteCondition;

    @Schema(description = "商品佣金比例")
    private BigDecimal goodsCommissionRate;

    @Schema(description = "邀请佣金比例")
    private BigDecimal inviteCommissionRate;
}
