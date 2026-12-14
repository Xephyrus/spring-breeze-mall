package cn.breeze.modules.distribution.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分销员银行卡
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class DistributionBankCardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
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
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.BANK_CARD)
    private String cardNo;

    @Schema(description = "是否默认")
    private Boolean isDefault;
}
