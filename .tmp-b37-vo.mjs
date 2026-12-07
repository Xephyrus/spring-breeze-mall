import fs from 'node:fs'

function writeVo(name, doc, fields) {
  const dir = 'backend/framework/src/main/java/cn/lili/modules/distribution/entity/vos'
  fs.writeFileSync(`${dir}/${name}.java`, `package cn.lili.modules.distribution.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ${doc}
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class ${name} implements Serializable {

    private static final long serialVersionUID = 1L;

${fields}
}
`, 'utf8')
  console.log('  ✓ ' + name)
}

writeVo('DistributionBankCardVO', '分销员银行卡', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "分销员ID")
    private String distributionId;

    @Schema(description = "持卡人姓名")
    private String holderName;

    @Schema(description = "开户行")
    private String bankName;

    @Schema(description = "卡号（脱敏）")
    @cn.lili.common.security.sensitive.Sensitive(
            strategy = cn.lili.common.security.sensitive.enums.SensitiveStrategy.BANK_CARD)
    private String cardNo;

    @Schema(description = "是否默认")
    private Boolean isDefault;`)

writeVo('DistributionGradeVO', '分销等级', `    @Schema(description = "ID")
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
    private BigDecimal inviteCommissionRate;`)

writeVo('DistributionImportBatchVO', '分销导入批次', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "总条数")
    private Integer totalCount;

    @Schema(description = "成功条数")
    private Integer successCount;

    @Schema(description = "失败条数")
    private Integer failCount;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "操作人")
    private String operatorName;

    @Schema(description = "备注")
    private String remark;`)

writeVo('DistributionImportItemVO', '分销导入明细', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "批次ID")
    private String batchId;

    @Schema(description = "行号")
    private Integer rowNum;

    @Schema(description = "手机号（脱敏）")
    @cn.lili.common.security.sensitive.Sensitive(
            strategy = cn.lili.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String mobile;

    @Schema(description = "openId")
    private String openId;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "邀请人手机号（脱敏）")
    @cn.lili.common.security.sensitive.Sensitive(
            strategy = cn.lili.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String inviterMobile;

    @Schema(description = "邀请人 openId")
    private String inviterOpenId;

    @Schema(description = "等级排序")
    private Integer gradeSort;

    @Schema(description = "分销员ID")
    private String distributionId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "失败原因")
    private String failReason;`)

writeVo('DistributionRecruitApplicationVO', '分销招募申请', `    @Schema(description = "ID")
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
    private String distributionId;`)
