package cn.lili.controller.seller.permission;

import cn.lili.common.enums.ResultUtil;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.vo.PageVO;
import cn.lili.common.vo.ResultMessage;
import cn.lili.modules.member.convert.MemberConvertMapper;
import cn.lili.modules.member.entity.dos.StoreRole;
import cn.lili.modules.member.entity.vo.StoreRoleVO;
import cn.lili.modules.member.service.StoreRoleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,角色管理接口
 *
 * @author Chopper
 * @since 2020/11/20 18:50
 */
@RestController
@Tag(name = "店铺端,店铺角色管理接口")
@RequestMapping("/store/role")
@RequiredArgsConstructor
public class StoreRoleController {
    private final StoreRoleService storeRoleService;

    @Operation(description = "添加角色")
    @PostMapping
    public ResultMessage<StoreRoleVO> add(StoreRole storeRole) {
        storeRoleService.saveStoreRole(storeRole);
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toStoreRoleVO(storeRole));
    }

    @Operation(description = "查询店铺角色")
    @GetMapping
    public ResultMessage<IPage<StoreRoleVO>> page(PageVO pageVo, StoreRole storeRole) {
        storeRole.setStoreId(UserContext.getCurrentUser().getStoreId());
        Page<StoreRole> page = storeRoleService.getRolePage(pageVo, storeRole);
        return ResultUtil.data(page.convert(MemberConvertMapper.INSTANCE::toStoreRoleVO));
    }

    @Operation(description = "编辑店铺角色")
    @Parameter(name = "roleId", description = "角色ID", required = true)
    @PutMapping("/{roleId}")
    public ResultMessage<StoreRoleVO> edit(@PathVariable String roleId, StoreRole storeRole) {
        storeRole.setId(roleId);
        storeRoleService.update(storeRole);
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toStoreRoleVO(storeRole));
    }

    @Operation(description = "批量删除店铺角色")
    @Parameter(name = "ids", description = "角色ID列表", required = true)
    @DeleteMapping("/{ids}")
    public ResultMessage<Object> delByIds(@PathVariable List<String> ids) {
        storeRoleService.deleteRoles(ids);
        return ResultUtil.success();
    }
}
