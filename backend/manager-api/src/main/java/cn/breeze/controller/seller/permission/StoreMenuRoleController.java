package cn.breeze.controller.seller.permission;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.StoreMenuRole;
import cn.breeze.modules.member.entity.vo.StoreMenuRoleVO;
import cn.breeze.modules.member.service.StoreMenuRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,角色菜单接口
 *
 * @author Chopper
 * @since 2020/11/22 11:40
 */
@RestController
@Tag(name = "店铺端,角色菜单接口")
@RequestMapping("/store/roleMenu")
@RequiredArgsConstructor
public class StoreMenuRoleController {
    private final StoreMenuRoleService storeMenuRoleService;

    @Operation(description = "查看某角色拥有到菜单")
    @Parameter(name = "roleId", description = "角色ID", required = true)
    @GetMapping("/{roleId}")
    public ResultMessage<List<StoreMenuRoleVO>> get(@PathVariable String roleId) {
        return ResultUtil.data(storeMenuRoleService.findByRoleId(roleId).stream()
                .map(MemberConvertMapper.INSTANCE::toStoreMenuRoleVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(description = "保存角色菜单")
    @Parameter(name = "roleId", description = "角色ID", required = true)
    @PostMapping("/{roleId}")
    public ResultMessage<Object> save(@PathVariable String roleId, @RequestBody List<StoreMenuRole> roleMenus) {
        storeMenuRoleService.updateRoleMenu(roleId, roleMenus);
        return ResultUtil.success();
    }
}
