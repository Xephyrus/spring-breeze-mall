package cn.breeze.controller.seller.permission;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.vo.StoreMenuVO;
import cn.breeze.modules.member.service.StoreMenuService;
import io.swagger.v3.oas.annotations.Operation;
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
@Tag(name = "店铺端,菜单管理接口")
@RequestMapping("/store/menu")
@RequiredArgsConstructor
public class StoreMenuController {

    private final StoreMenuService storeMenuService;

    @Operation(description = "获取所有菜单")
    @GetMapping("/tree")
    public ResultMessage<List<StoreMenuVO>> getAllMenuList() {
        return ResultUtil.data(storeMenuService.tree());
    }

    @Operation(description = "获取所有菜单---根据当前用户角色")
    @GetMapping("/memberMenu")
    public ResultMessage<List<StoreMenuVO>> memberMenu() {
        return ResultUtil.data(storeMenuService.findUserTree());
    }
}
