import fs from 'node:fs'

function writeVo(dir, pkg, name, doc, fields) {
  fs.mkdirSync(dir, { recursive: true })
  fs.writeFileSync(`${dir}/${name}.java`, `package ${pkg};

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ${doc}
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class ${name} implements Serializable {

    private static final long serialVersionUID = 1L;

${fields}
}
`, 'utf8')
  console.log('  ✓ ' + name)
}

writeVo('backend/framework/src/main/java/cn/lili/modules/permission/entity/vo', 'cn.lili.modules.permission.entity.vo', 'RoleMenuVO', '角色菜单关联', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "角色ID")
    private String roleId;

    @Schema(description = "菜单ID")
    private String menuId;

    @Schema(description = "是否超级管理员")
    private Boolean isSuper;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/permission/entity/vo', 'cn.lili.modules.permission.entity.vo', 'UserRoleVO', '用户角色关联', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "角色ID")
    private String roleId;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/member/entity/vo', 'cn.lili.modules.member.entity.vo', 'StoreMenuRoleVO', '店铺角色菜单关联', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "角色ID")
    private String roleId;

    @Schema(description = "菜单ID")
    private String menuId;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "是否超级管理员")
    private Boolean isSuper;`)
