package cn.breeze.controller.manager.permission;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.dos.DepartmentRole;
import cn.breeze.modules.permission.entity.vo.DepartmentRoleVO;
import cn.breeze.modules.permission.service.DepartmentRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,部门角色接口
 *
 * @author Chopper
 * @since 2020/11/22 14:05
 */
@RestController
@Tag(name = "管理端,部门角色接口")
@RequestMapping("/manager/permission/departmentRole")
@RequiredArgsConstructor
public class DepartmentRoleManagerController {
    private final DepartmentRoleService departmentRoleService;

    @Operation(description = "查看部门拥有的角色")
    @Parameter(name = "departmentId", description = "部门ID", required = true)
    @GetMapping("/{departmentId}")
    public ResultMessage<List<DepartmentRoleVO>> get(@PathVariable String departmentId) {
        return ResultUtil.data(departmentRoleService.listByDepartmentId(departmentId).stream()
                .map(PermissionConvertMapper.INSTANCE::toDepartmentRoleVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(description = "更新部门角色")
    @Parameter(name = "departmentId", description = "部门ID", required = true)
    @Parameter(name = "departmentRole", description = "部门角色参数", required = true)
    @PutMapping("/{departmentId}")
    public ResultMessage<Object> update(
            @PathVariable String departmentId, @RequestBody List<DepartmentRole> departmentRole) {

        departmentRoleService.updateByDepartmentId(departmentId, departmentRole);
        return ResultUtil.success();
    }
}
