package cn.breeze.controller.manager.permission;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.dos.Role;
import cn.breeze.modules.permission.entity.vo.RoleVO;
import cn.breeze.modules.permission.service.RoleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,角色管理接口
 *
 * @author Chopper
 * @since 2020/11/20 18:50
 */
@RestController
@Tag(name = "管理端,角色管理接口")
@RequestMapping("/manager/permission/role")
@RequiredArgsConstructor
public class RoleManagerController {
    private final RoleService roleService;

    @Operation(description = "添加角色")
    @PostMapping
    public ResultMessage<RoleVO> add(Role role) {
        roleService.save(role);
        return ResultUtil.data(PermissionConvertMapper.INSTANCE.toRoleVO(role));
    }

    @Operation(description = "查询角色")
    @GetMapping
    @Parameter(name = "pageVo", description = "分页参数")
    @Parameter(name = "role", description = "查询参数")
    public ResultMessage<IPage<RoleVO>> add(PageVO pageVo, Role role) {
        Page<Role> page = roleService.getRolePage(pageVo, role);
        return ResultUtil.data(page.convert(PermissionConvertMapper.INSTANCE::toRoleVO));
    }

    @Operation(description = "编辑角色")
    @PutMapping("/{roleId}")
    @Parameter(name = "roleId", description = "角色ID")
    @Parameter(name = "role", description = "角色信息")
    public ResultMessage<RoleVO> edit(@PathVariable String roleId, Role role) {
        role.setId(roleId);
        roleService.updateById(role);
        return ResultUtil.data(PermissionConvertMapper.INSTANCE.toRoleVO(role));
    }

    @Operation(description = "删除角色")
    @DeleteMapping("/{ids}")
    @Parameter(name = "ids", description = "角色ID列表")
    public ResultMessage<Object> delByIds(@PathVariable List<String> ids) {
        roleService.deleteRoles(ids);
        return ResultUtil.success();
    }
}
