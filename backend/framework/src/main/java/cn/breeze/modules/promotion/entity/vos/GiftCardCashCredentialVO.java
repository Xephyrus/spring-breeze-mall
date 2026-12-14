package cn.breeze.modules.promotion.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 礼品卡卡密视图。
 *
 * <p>**不再继承 {@code GiftCardCashCredential}**：实体里有 `cardSecret`（兑换卡密），
 * 继承会让卡密跟着列表接口出去；原来靠 `vo.setCardSecret(null)` 手工补救。
 * 现在卡密在类型上不存在。
 *
 * @author Bulishi
 */
@Data
@NoArgsConstructor
public class GiftCardCashCredentialVO implements Serializable {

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

    @Schema(description = "会员手机号")
    private String memberMobile;

    @Schema(description = "会员昵称")
    private String memberNickName;
}
