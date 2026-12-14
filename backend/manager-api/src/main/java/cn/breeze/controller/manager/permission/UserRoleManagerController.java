package cn.breeze.controller.manager.permission;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.dos.UserRole;
import cn.breeze.modules.permission.entity.vo.UserRoleVO;
import cn.breeze.modules.permission.service.UserRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,管理员角色接口
 *
 * @author Chopper
 * @since 2020/11/22 11:53
 */
@RestController
@Tag(name = "管理端,管理员角色接口")
@RequestMapping("/manager/permission/userRole")
@RequiredArgsConstructor
public class UserRoleManagerController {
    private final UserRoleService userRoleService;

    @Operation(description = "查看管理员角色")
    @Parameter(name = "userId", description = "管理员ID", required = true)
    @GetMapping("/{userId}")
    public ResultMessage<UserRoleVO> get(@PathVariable String userId) {
        UserRole userRole = userRoleService.getById(userId);
        return ResultUtil.data(PermissionConvertMapper.INSTANCE.toUserRoleVO(userRole));
    }

    @Operation(description = "更新角色菜单")
    @Parameter(name = "userId", description = "管理员ID", required = true)
    @PutMapping("/{userId}")
    public ResultMessage<Object> update(@PathVariable String userId, List<UserRole> userRole) {
        userRoleService.updateUserRole(userId, userRole);
        return ResultUtil.success();
    }
}
