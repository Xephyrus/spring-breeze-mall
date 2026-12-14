package cn.breeze.modules.distribution.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分销招募申请
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class DistributionRecruitApplicationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "招募计划ID")
    private String planId;

    @Schema(description = "计划版本")
    private Integer planVersion;

    @Schema(description = "申请来源")
    private String applySource;

    @Schema(description = "审核模式")
    private String auditMode;

    @Schema(description = "申请状态")
    private String applicationStatus;

    @Schema(description = "招募令牌")
    private String recruitToken;

    @Schema(description = "招募邀请人ID")
    private String recruitInviterId;

    @Schema(description = "绑定分销员ID")
    private String boundDistributorId;

    @Schema(description = "协议接受时间")
    private Date agreementAcceptTime;

    @Schema(description = "条件快照")
    private String conditionSnapshot;

    @Schema(description = "申请表单快照")
    private String applyFormSnapshot;

    @Schema(description = "审核人ID")
    private String auditUserId;

    @Schema(description = "审核时间")
    private Date auditTime;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "驳回原因")
    private String rejectReason;

    @Schema(description = "分销员ID")
    private String distributionId;
}
