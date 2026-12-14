package cn.breeze.controller.manager.permission;

import cn.breeze.common.aop.annotation.DemoSite;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.StoreMenu;
import cn.breeze.modules.member.entity.vo.StoreMenuVO;
import cn.breeze.modules.member.service.StoreMenuService;
import cn.breeze.modules.permission.entity.dto.MenuSearchParams;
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
@RequestMapping("/manager/permission/storeMenu")
@RequiredArgsConstructor
public class StoreMenuManagerController {

    private final StoreMenuService storeMenuService;

    @Operation(description = "搜索菜单")
    @Parameter(name = "searchParams", description = "菜单搜索参数")
    @GetMapping
    public ResultMessage<List<StoreMenuVO>> searchPermissionList(MenuSearchParams searchParams) {
        return ResultUtil.data(storeMenuService.searchList(searchParams).stream()
                .map(MemberConvertMapper.INSTANCE::toStoreMenuVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(description = "添加")
    @Parameter(name = "menu", description = "菜单对象")
    @PostMapping
    @DemoSite
    public ResultMessage<StoreMenuVO> add(StoreMenu menu) {
        try {
            storeMenuService.saveOrUpdateMenu(menu);
        } catch (Exception e) {
            log.error("添加菜单错误", e);
        }
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toStoreMenuVO(menu));
    }

    @Operation(description = "编辑")
    @Parameter(name = "id", description = "菜单ID", required = true)
    @Parameter(name = "menu", description = "菜单对象")
    @PutMapping("/{id}")
    @DemoSite
    public ResultMessage<StoreMenuVO> edit(@PathVariable String id, StoreMenu menu) {
        menu.setId(id);
        storeMenuService.saveOrUpdateMenu(menu);
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toStoreMenuVO(menu));
    }

    @Operation(description = "批量删除")
    @Parameter(name = "ids", description = "菜单ID列表", required = true)
    @DeleteMapping("/{ids}")
    @DemoSite
    public ResultMessage<Object> delByIds(@PathVariable List<String> ids) {
        storeMenuService.deleteIds(ids);
        return ResultUtil.success();
    }

    @Operation(description = "获取所有菜单")
    @GetMapping("/tree")
    public ResultMessage<List<StoreMenuVO>> getAllMenuList() {
        return ResultUtil.data(storeMenuService.tree());
    }
}
