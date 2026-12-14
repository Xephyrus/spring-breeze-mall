package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 店铺角色
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class StoreRoleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "角色名称")
    private String name;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "是否默认角色")
    private Boolean defaultRole;

    @Schema(description = "描述")
    private String description;
}
