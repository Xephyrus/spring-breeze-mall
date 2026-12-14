package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员收货地址视图（接口出参）。
 *
 * <p>不直接返回 {@code MemberAddress} 实体：实体带持久化字段与内部标记，
 * 出参用独立 VO 后，加字段/改类型不会顺带改接口契约。
 *
 * @author Bulishi
 */
@Data
@NoArgsConstructor
public class MemberAddressVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "地址ID")
    private String id;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "收货人姓名")
    private String name;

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

    @Schema(description = "创建时间")
    private Date createTime;
}
