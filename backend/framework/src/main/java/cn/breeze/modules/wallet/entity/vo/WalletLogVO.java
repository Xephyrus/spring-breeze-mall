package cn.breeze.modules.wallet.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 钱包流水
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class WalletLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "金额")
    private Double money;

    @Schema(description = "业务类型")
    private String serviceType;

    @Schema(description = "详情")
    private String detail;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建时间")
    private Date createTime;
}
