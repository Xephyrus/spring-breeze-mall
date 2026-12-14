package cn.breeze.controller.manager.permission;

import cn.breeze.common.aop.annotation.DemoSite;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.dos.Menu;
import cn.breeze.modules.permission.entity.dto.MenuSearchParams;
import cn.breeze.modules.permission.entity.vo.MenuVO;
import cn.breeze.modules.permission.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,菜单管理接口
 *
 * @author Chopper
 * @since 2020/11/20 12:07
 */
@Slf4j
@RestController
@Tag(name = "管理端,菜单管理接口")
@RequestMapping("/manager/permission/menu")
@RequiredArgsConstructor
public class MenuManagerController {

    private final MenuService menuService;

    @Operation(description = "搜索菜单")
    @Parameter(name = "searchParams", description = "查询参数")
    @GetMapping
    public ResultMessage<List<MenuVO>> searchPermissionList(MenuSearchParams searchParams) {
        return ResultUtil.data(menuService.searchList(searchParams).stream()
                .map(PermissionConvertMapper.INSTANCE::toMenuVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(description = "添加菜单")
    @Parameter(name = "menu", description = "菜单参数", required = true)
    @PostMapping
    @DemoSite
    public ResultMessage<MenuVO> add(Menu menu) {
        try {
            menuService.saveOrUpdateMenu(menu);
        } catch (Exception e) {
            log.error("添加菜单错误", e);
        }
        return ResultUtil.data(PermissionConvertMapper.INSTANCE.toMenuVO(menu));
    }

    @Operation(description = "编辑菜单")
    @Parameter(name = "id", description = "菜单ID", required = true)
    @PutMapping("/{id}")
    @DemoSite
    public ResultMessage<MenuVO> edit(@PathVariable String id, Menu menu) {
        menu.setId(id);
        menuService.saveOrUpdateMenu(menu);
        return ResultUtil.data(PermissionConvertMapper.INSTANCE.toMenuVO(menu));
    }

    @Operation(description = "批量删除菜单")
    @Parameter(name = "ids", description = "菜单ID列表", required = true)
    @DeleteMapping("/{ids}")
    @DemoSite
    public ResultMessage<Object> delByIds(@PathVariable List<String> ids) {
        menuService.deleteIds(ids);
        return ResultUtil.success();
    }

    @Operation(description = "获取所有菜单")
    @GetMapping("/tree")
    public ResultMessage<List<MenuVO>> getAllMenuList() {
        return ResultUtil.data(menuService.tree());
    }

    @Operation(description = "获取所有菜单--根据当前用户角色")
    @GetMapping("/memberMenu")
    public ResultMessage<List<MenuVO>> memberMenu() {
        return ResultUtil.data(menuService.findUserTree());
    }
}
