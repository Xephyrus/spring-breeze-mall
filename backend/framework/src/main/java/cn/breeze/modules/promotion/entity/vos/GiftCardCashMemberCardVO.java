package cn.breeze.modules.promotion.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员礼品卡分页展示对象（含活动名称与可用状态）。
 *
 * <p>**不继承 {@code GiftCardCashCredential}**：实体带 `cardSecret`（兑换卡密），
 * 继承会把卡密带进会员卡列表/详情。
 *
 * @author Bulbasaur
 * @since 2026-05-22
 */
@Data
@NoArgsConstructor
@Schema(description = "会员礼品卡分页VO")
public class GiftCardCashMemberCardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "活动ID")
    private String activityId;

    @Schema(description = "创建批次ID")
    private String createBatchId;

    @Schema(description = "发放批次ID")
    private String issueBatchId;

    @Schema(description = "卡号")
    private String cardNo;

    @Schema(description = "卡类型")
    private String cardType;

    @Schema(description = "核销交易号")
    private String pickupTradeSn;

    @Schema(description = "面值")
    private BigDecimal faceValue;

    @Schema(description = "绑定会员ID")
    private String memberId;

    @Schema(description = "绑定时间")
    private Date bindTime;

    @Schema(description = "激活会员ID")
    private String activateMemberId;

    @Schema(description = "激活时间")
    private Date activateTime;

    @Schema(description = "过期时间")
    private Date expireTime;

    @Schema(description = "余额")
    private BigDecimal balance;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "礼品卡名称")
    private String giftCardName;

    @Schema(description = "提货卡兑换方式：ONE、ALL、ANY")
    private String pickupMode;

    @Schema(description = "本卡一次应兑换的 SKU 种数，每种一件")
    private Integer pickupCount;

    @Schema(description = "会员礼品卡状态：AVAILABLE/UNAVAILABLE/PENDING_ACTIVATION")
    private String memberCardStatus;
}
