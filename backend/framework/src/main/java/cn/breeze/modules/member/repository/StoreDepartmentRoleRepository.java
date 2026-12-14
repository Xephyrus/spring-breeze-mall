package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.StoreDepartmentRole;
import cn.breeze.modules.member.mapper.StoreDepartmentRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreDepartmentRole 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StoreDepartmentRoleRepository {

    private final StoreDepartmentRoleMapper storeDepartmentRoleMapper;

    /**
     * 统计引用了这些角色的部门关联数（删除角色前校验）。
     *
     * @param roleIds 角色主键集合
     * @return 关联数
     */
    public long countByRoleIds(Collection<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return 0;
        }
        return storeDepartmentRoleMapper.selectCount(
                new LambdaQueryWrapper<StoreDepartmentRole>().in(StoreDepartmentRole::getRoleId, roleIds));
    }

    /**
     * 查某店铺部门的全部角色关联。
     *
     * @param departmentId 店铺部门 ID
     * @return 角色关联列表
     */
    public java.util.List<StoreDepartmentRole> listByDepartmentId(String departmentId) {
        return storeDepartmentRoleMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StoreDepartmentRole>()
                        .eq(StoreDepartmentRole::getDepartmentId, departmentId));
    }

    /**
     * 按部门删除角色关联。
     *
     * @param departmentId 店铺部门 ID
     * @return 删除行数
     */
    public int deleteByDepartmentId(String departmentId) {
        return storeDepartmentRoleMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StoreDepartmentRole>()
                        .eq(StoreDepartmentRole::getDepartmentId, departmentId));
    }

    /**
     * 按部门集合批量删除角色关联。
     *
     * @param departmentIds 部门 ID 集合
     * @return 删除行数
     */
    public int deleteByDepartmentIds(java.util.Collection<String> departmentIds) {
        if (departmentIds == null || departmentIds.isEmpty()) {
            return 0;
        }
        return storeDepartmentRoleMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StoreDepartmentRole>()
                        .in(StoreDepartmentRole::getDepartmentId, departmentIds));
    }

    /**
     * 批量保存部门角色关联。
     *
     * @param roles 关联列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<StoreDepartmentRole> roles) {
        if (roles == null || roles.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (StoreDepartmentRole role : roles) {
            inserted += storeDepartmentRoleMapper.insert(role);
        }
        return inserted == roles.size();
    }
}
