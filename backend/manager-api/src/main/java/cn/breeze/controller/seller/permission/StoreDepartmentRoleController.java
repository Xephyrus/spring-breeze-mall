package cn.breeze.controller.seller.permission;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.dos.StoreDepartmentRole;
import cn.breeze.modules.member.service.StoreDepartmentRoleService;
import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.vo.DepartmentRoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,部门角色接口
 *
 * @author Chopper
 * @since 2020/11/22 14:05
 */
@RestController
@Tag(name = "店铺端,部门角色接口")
@RequestMapping("/store/departmentRole")
@RequiredArgsConstructor
public class StoreDepartmentRoleController {
    private final StoreDepartmentRoleService storeDepartmentRoleService;

    @GetMapping("/{departmentId}")
    @Operation(description = "查看部门拥有的角色")
    @Parameter(name = "departmentId", description = "部门ID", required = true)
    public ResultMessage<List<DepartmentRoleVO>> get(@PathVariable String departmentId) {
        return ResultUtil.data(storeDepartmentRoleService.listByDepartmentId(departmentId).stream()
                .map(PermissionConvertMapper.INSTANCE::toStoreDepartmentRoleVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @PutMapping("/{departmentId}")
    @Operation(description = "更新部门角色")
    @Parameter(name = "departmentId", description = "部门ID", required = true)
    @Parameter(name = "storeDepartmentRoles", description = "部门角色列表", required = true)
    public ResultMessage<Object> update(
            @PathVariable String departmentId, @RequestBody List<StoreDepartmentRole> storeDepartmentRoles) {
        storeDepartmentRoleService.updateByDepartmentId(departmentId, storeDepartmentRoles);
        return ResultUtil.success();
    }
}
