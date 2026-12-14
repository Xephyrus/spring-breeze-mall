package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员提现申请
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class MemberWithdrawApplyVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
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
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String connectNumber;

    @Schema(description = "失败原因")
    private String errorMessage;

    @Schema(description = "微信转账单号")
    private String outBillNo;
}
