package cn.breeze.modules.permission.repository;

import cn.breeze.modules.permission.entity.dos.DepartmentRole;
import cn.breeze.modules.permission.mapper.DepartmentRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 部门-角色关联数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DepartmentRoleRepository {

    private final DepartmentRoleMapper departmentRoleMapper;

    /**
     * 查部门已绑定的角色。
     *
     * @param departmentId 部门主键
     * @return 关联列表
     */
    /**
     * 批量保存部门-角色关系。
     *
     * @param departmentRoles 关系列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<DepartmentRole> departmentRoles) {
        if (departmentRoles == null || departmentRoles.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (DepartmentRole departmentRole : departmentRoles) {
            inserted += departmentRoleMapper.insert(departmentRole);
        }
        return inserted == departmentRoles.size();
    }

    public List<DepartmentRole> listByDepartmentId(String departmentId) {
        return departmentRoleMapper.selectList(
                new LambdaQueryWrapper<DepartmentRole>().eq(DepartmentRole::getDepartmentId, departmentId));
    }

    /**
     * 清空单个部门的角色关联（重新分配前调用）。
     *
     * @param departmentId 部门主键
     * @return 影响行数
     */
    public int deleteByDepartmentId(String departmentId) {
        return departmentRoleMapper.delete(
                new LambdaQueryWrapper<DepartmentRole>().eq(DepartmentRole::getDepartmentId, departmentId));
    }

    /**
     * 批量清空部门的角色关联（删除部门时调用）。
     *
     * @param departmentIds 部门主键集合
     * @return 影响行数
     */
    public int deleteByDepartmentIds(Collection<String> departmentIds) {
        if (departmentIds == null || departmentIds.isEmpty()) {
            return 0;
        }
        return departmentRoleMapper.delete(
                new LambdaQueryWrapper<DepartmentRole>().in(DepartmentRole::getDepartmentId, departmentIds));
    }

    /**
     * 统计引用了这些角色的部门关联数（删除角色前校验）。
     *
     * <p>大于 0 说明角色仍被部门使用，直接删会让部门失去权限却没有任何提示。
     *
     * @param roleIds 角色主键集合
     * @return 关联数
     */
    public long countByRoleIds(Collection<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return 0;
        }
        return departmentRoleMapper.selectCount(
                new LambdaQueryWrapper<DepartmentRole>().in(DepartmentRole::getRoleId, roleIds));
    }
}
