package cn.breeze.controller.manager.permission;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.dos.RoleMenu;
import cn.breeze.modules.permission.entity.vo.RoleMenuVO;
import cn.breeze.modules.permission.service.RoleMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,角色菜单接口
 *
 * @author Chopper
 * @since 2020/11/22 11:40
 */
@RestController
@Tag(name = "管理端,角色菜单接口")
@RequestMapping("/manager/permission/roleMenu")
@RequiredArgsConstructor
public class RoleMenuManagerController {
    private final RoleMenuService roleMenuService;

    @Operation(description = "查看某角色拥有到菜单")
    @GetMapping("/{roleId}")
    @Parameter(name = "roleId", description = "角色ID")
    public ResultMessage<List<RoleMenuVO>> get(@PathVariable String roleId) {
        return ResultUtil.data(roleMenuService.findByRoleId(roleId).stream()
                .map(PermissionConvertMapper.INSTANCE::toRoleMenuVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(description = "保存角色菜单")
    @PostMapping("/{roleId}")
    @Parameter(name = "roleId", description = "角色ID")
    @Parameter(name = "roleMenus", description = "角色菜单列表")
    public ResultMessage<Object> save(@PathVariable String roleId, @RequestBody List<RoleMenu> roleMenus) {
        roleMenuService.updateRoleMenu(roleId, roleMenus);
        return ResultUtil.success();
    }
}
