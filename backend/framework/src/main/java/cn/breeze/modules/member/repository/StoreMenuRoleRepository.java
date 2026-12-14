package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.StoreMenuRole;
import cn.breeze.modules.member.mapper.StoreMenuRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreMenuRole 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StoreMenuRoleRepository {

    private final StoreMenuRoleMapper storeMenuRoleMapper;

    /**
     * 按角色批量删除菜单关联（删除角色后清理）。
     *
     * @param roleIds 角色主键集合
     * @return 影响行数
     */
    public int deleteByRoleIds(Collection<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return 0;
        }
        return storeMenuRoleMapper.delete(
                new LambdaQueryWrapper<StoreMenuRole>().in(StoreMenuRole::getRoleId, roleIds));
    }

    /**
     * 统计这些菜单被多少角色绑定。
     *
     * @param menuIds 菜单 ID 集合
     * @return 绑定数量
     */
    public long countByMenuIds(java.util.Collection<String> menuIds) {
        if (menuIds == null || menuIds.isEmpty()) {
            return 0;
        }
        return storeMenuRoleMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StoreMenuRole>()
                        .in(StoreMenuRole::getMenuId, menuIds));
    }

    /**
     * 查某角色已绑定的菜单。
     *
     * @param roleId 角色 ID
     * @return 菜单-角色关联列表
     */
    public java.util.List<StoreMenuRole> listByRoleId(String roleId) {
        return storeMenuRoleMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StoreMenuRole>()
                        .eq(StoreMenuRole::getRoleId, roleId));
    }

    /**
     * 删除某角色已绑定的菜单。
     *
     * @param roleId 角色 ID
     * @return 删除行数
     */
    public int deleteByRoleId(String roleId) {
        return storeMenuRoleMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StoreMenuRole>()
                        .eq(StoreMenuRole::getRoleId, roleId));
    }

    /**
     * 批量保存菜单-角色关联。
     *
     * @param roleMenus 关联列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<StoreMenuRole> roleMenus) {
        if (roleMenus == null || roleMenus.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (StoreMenuRole roleMenu : roleMenus) {
            inserted += storeMenuRoleMapper.insert(roleMenu);
        }
        return inserted == roleMenus.size();
    }
}
