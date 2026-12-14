package cn.breeze.modules.member.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 店铺角色菜单关联
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class StoreMenuRoleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "角色ID")
    private String roleId;

    @Schema(description = "菜单ID")
    private String menuId;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "是否超级管理员")
    private Boolean isSuper;
}
