package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员经验值流水
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MemberExperienceLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "会员手机号（脱敏）")
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.PHONE)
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
    private String content;
}
