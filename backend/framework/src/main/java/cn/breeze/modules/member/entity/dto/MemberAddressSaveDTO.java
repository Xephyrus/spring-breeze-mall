package cn.breeze.modules.member.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import lombok.Data;

/**
 * 会员收货地址保存参数。
 *
 * <p>用于替代直接接收 {@code MemberAddress} 实体：实体里的 `memberId`、审计字段
 * 不允许由请求体决定（否则买家可以构造别人的地址）。买家端由 Controller 用当前登录人覆盖
 * `memberId`，管理端要求显式传 `memberId`。
 *
 * @author Bulishi
 */
@Data
public class MemberAddressSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "地址ID（修改时必填）")
    private String id;

    @Schema(description = "会员ID（管理端必填；买家端由服务端覆盖）")
    private String memberId;

    @NotBlank(message = "收货人姓名不能为空")
    @Schema(description = "收货人姓名")
    private String name;

    @NotBlank(message = "收货人手机不能为空")
    @Schema(description = "收货人手机")
    private String mobile;

    @Schema(description = "地址名称，','分割")
    private String consigneeAddressPath;

    @Schema(description = "地址id，','分割")
    private String consigneeAddressIdPath;

    @Schema(description = "详细地址")
    private String detail;

    @Schema(description = "是否为默认地址")
    private Boolean isDefault;

    @Schema(description = "地址别名")
    private String alias;

    @Schema(description = "经度")
    private String lon;

    @Schema(description = "纬度")
    private String lat;
}
