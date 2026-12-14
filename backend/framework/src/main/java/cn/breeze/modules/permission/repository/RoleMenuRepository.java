package cn.breeze.modules.permission.repository;

import cn.breeze.modules.permission.entity.dos.RoleMenu;
import cn.breeze.modules.permission.mapper.RoleMenuMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 角色-菜单关联数据访问。
 *
 * <p>关联表只有两个维度，删除一律按角色（菜单侧不主动删关联，菜单删除由调用方另行处理）。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class RoleMenuRepository {

    private final RoleMenuMapper roleMenuMapper;

    /**
     * 查角色已绑定的菜单。
     *
     * @param roleId 角色主键
     * @return 关联列表
     */
    /**
     * 批量保存角色-菜单关系。
     *
     * @param roleMenus 关系列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<RoleMenu> roleMenus) {
        if (roleMenus == null || roleMenus.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (RoleMenu roleMenu : roleMenus) {
            inserted += roleMenuMapper.insert(roleMenu);
        }
        return inserted == roleMenus.size();
    }

    public List<RoleMenu> listByRoleId(String roleId) {
        return roleMenuMapper.selectList(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, roleId));
    }

    /**
     * 清空单个角色的菜单关联（重新分配权限前调用）。
     *
     * @param roleId 角色主键
     * @return 影响行数
     */
    public int deleteByRoleId(String roleId) {
        return roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, roleId));
    }

    /**
     * 清空多个角色的菜单关联（删除角色后清理）。
     *
     * @param roleIds 角色主键集合
     * @return 影响行数
     */
    public int deleteByRoleIds(Collection<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return 0;
        }
        return roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>().in(RoleMenu::getRoleId, roleIds));
    }
    /**
     * 统计绑定了这些菜单的角色数（删除菜单前的占用校验）。
     *
     * <p>大于 0 说明菜单还挂在角色上，直接删会留下悬空引用：角色打开菜单时一片空白。
     *
     * @param menuIds 菜单主键集合
     * @return 关联数
     */
    public long countByMenuIds(Collection<String> menuIds) {
        if (menuIds == null || menuIds.isEmpty()) {
            return 0;
        }
        return roleMenuMapper.selectCount(new LambdaQueryWrapper<RoleMenu>().in(RoleMenu::getMenuId, menuIds));
    }
}
