package cn.breeze.modules.procurement.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 报损单视图。
 *
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Data
@NoArgsConstructor
@Schema(description = "报损单")
public class DamageReportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "报损单号")
    private String sn;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "报损日期")
    private Date damageDate;

    @Schema(description = "报损原因ID")
    private String damageReasonId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "凭证")
    private String evidence;

    @Schema(description = "总数量")
    private Integer totalQuantity;

    @Schema(description = "总金额")
    private Double totalAmount;

    @Schema(description = "制单人ID")
    private String makerId;

    @Schema(description = "制单人")
    private String makerName;

    @Schema(description = "审核时间")
    private Date auditTime;

    @Schema(description = "审核人ID")
    private String auditorId;

    @Schema(description = "审核人")
    private String auditorName;
}
