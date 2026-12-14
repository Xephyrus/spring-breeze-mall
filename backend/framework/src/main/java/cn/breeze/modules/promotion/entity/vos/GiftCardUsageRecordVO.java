package cn.breeze.modules.promotion.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 礼品卡使用记录展示对象（含会员、活动、余额等扩展字段）。
 *
 * <p>**不继承 {@code OrderGiftCardRecord}**：接口出参用独立类型，
 * 实体加字段不会顺带出现在响应里；会员手机号按脱敏策略输出。
 *
 * @author Bulbasaur
 * @since 2026-05-22
 */
@Data
@NoArgsConstructor
@Schema(description = "礼品卡使用记录")
public class GiftCardUsageRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "交易编号")
    private String tradeSn;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "卡密ID")
    private String credentialId;

    @Schema(description = "卡号")
    private String cardNo;

    @Schema(description = "扣减金额")
    private BigDecimal deductAmount;

    @Schema(description = "找零金额")
    private BigDecimal changeAmount;

    @Schema(description = "扣减后余额")
    private BigDecimal balanceAfter;

    @Schema(description = "流水类型")
    private String flowType;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务单号")
    private String bizSn;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "客户名称")
    private String memberName;

    @Schema(description = "客户手机号（脱敏）")
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String memberMobile;

    @Schema(description = "礼品卡名称")
    private String giftCardName;

    @Schema(description = "面额")
    private BigDecimal faceValue;

    @Schema(description = "当前余额")
    private BigDecimal balance;
}
