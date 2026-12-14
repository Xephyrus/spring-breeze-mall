package cn.breeze.modules.permission.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 部门角色关联
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class DepartmentRoleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "角色ID")
    private String roleId;

    @Schema(description = "部门ID")
    private String departmentId;
}
