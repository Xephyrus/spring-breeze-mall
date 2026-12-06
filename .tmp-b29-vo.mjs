import fs from 'node:fs'

function writeVo(name, doc, fields) {
  const dir = 'backend/framework/src/main/java/cn/lili/modules/member/entity/vo'
  fs.writeFileSync(`${dir}/${name}.java`, `package cn.lili.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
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

writeVo('MemberBenefitVO', '会员权益', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "权益名称")
    private String benefitName;

    @Schema(description = "权益图标")
    private String benefitLogo;

    @Schema(description = "权益类型")
    private String benefitType;

    @Schema(description = "权益描述")
    private String benefitDesc;

    @Schema(description = "排序")
    private Integer benefitSort;

    @Schema(description = "状态")
    private String benefitState;

    @Schema(description = "权益配置")
    private String benefitConfig;`)

writeVo('MemberGroupVO', '会员分组', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "分组名称")
    private String groupName;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "会员数量")
    private Long memberCount;`)

writeVo('MemberNoticeVO', '会员通知', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "是否已读")
    private Boolean isRead;

    @Schema(description = "接收时间")
    private Long receiveTime;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;`)

writeVo('MemberWithdrawApplyVO', '会员提现申请', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "申请金额")
    private Double applyMoney;

    @Schema(description = "申请状态")
    private String applyStatus;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "审核备注")
    private String inspectRemark;

    @Schema(description = "审核时间")
    private Date inspectTime;

    @Schema(description = "提现单号")
    private String sn;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "联系电话（脱敏）")
    @cn.lili.common.security.sensitive.Sensitive(
            strategy = cn.lili.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String connectNumber;

    @Schema(description = "失败原因")
    private String errorMessage;

    @Schema(description = "微信转账单号")
    private String outBillNo;`)

writeVo('MemberSignVO', '会员签到', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "连续签到天数")
    private Integer signDay;

    @Schema(description = "签到日")
    private Integer day;`)

writeVo('MemberExperienceLogVO', '会员经验值流水', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "会员手机号（脱敏）")
    @cn.lili.common.security.sensitive.Sensitive(
            strategy = cn.lili.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String memberMobile;

    @Schema(description = "规则键")
    private String ruleKey;

    @Schema(description = "业务ID")
    private String bizId;

    @Schema(description = "当前经验值")
    private Long experience;

    @Schema(description = "变动前经验值")
    private Long beforeExperience;

    @Schema(description = "变动值")
    private Long variableExperience;

    @Schema(description = "描述")
    private String content;`)

writeVo('MemberGroupUserVO', '分组成员', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "分组ID")
    private String groupId;

    @Schema(description = "会员ID")
    private String memberId;`)

writeVo('MemberStatisticsDataVO', '会员统计', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "统计日期")
    private Date createDate;

    @Schema(description = "会员总数")
    private Long memberCount;

    @Schema(description = "新增会员数")
    private Long newlyAdded;

    @Schema(description = "活跃会员数")
    private Long activeQuantity;`)
