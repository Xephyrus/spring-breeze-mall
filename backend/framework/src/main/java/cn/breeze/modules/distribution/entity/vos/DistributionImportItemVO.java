package cn.breeze.modules.distribution.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分销导入明细
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class DistributionImportItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "批次ID")
    private String batchId;

    @Schema(description = "行号")
    private Integer rowNum;

    @Schema(description = "手机号（脱敏）")
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String mobile;

    @Schema(description = "openId")
    private String openId;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "邀请人手机号（脱敏）")
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.PHONE)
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
    private String failReason;
}
