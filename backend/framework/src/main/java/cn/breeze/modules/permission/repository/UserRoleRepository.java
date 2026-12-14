package cn.breeze.modules.permission.repository;

import cn.breeze.modules.permission.entity.dos.UserRole;
import cn.breeze.modules.permission.mapper.UserRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 管理员-角色关联数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class UserRoleRepository {

    private final UserRoleMapper userRoleMapper;

    /**
     * 查管理员已绑定的角色。
     *
     * @param userId 管理员主键
     * @return 关联列表
     */
    /**
     * 批量保存用户-角色关系。
     *
     * @param userRoles 关系列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<UserRole> userRoles) {
        if (userRoles == null || userRoles.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (UserRole userRole : userRoles) {
            inserted += userRoleMapper.insert(userRole);
        }
        return inserted == userRoles.size();
    }

    /**
     * 按主键查询用户-角色关系。
     *
     * @param id 主键
     * @return 关系（不存在时为空）
     */
    public java.util.Optional<UserRole> findById(String id) {
        return java.util.Optional.ofNullable(userRoleMapper.selectById(id));
    }

    public List<UserRole> listByUserId(String userId) {
        return userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
    }

    /**
     * 清空管理员角色关联（重新分配前调用）。
     *
     * @param userId 管理员主键
     * @return 影响行数
     */
    public int deleteByUserId(String userId) {
        return userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
    }

    /**
     * 统计引用了这些角色的管理员数（删除角色前校验）。
     *
     * <p>大于 0 说明还有管理员挂着这个角色，直接删会让他们登录后没有任何菜单权限。
     *
     * @param roleIds 角色主键集合
     * @return 关联数
     */
    public long countByRoleIds(Collection<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return 0;
        }
        return userRoleMapper.selectCount(new LambdaQueryWrapper<UserRole>().in(UserRole::getRoleId, roleIds));
    }
    /**
     * 批量清空管理员角色关联（彻底删除管理员时调用）。
     *
     * @param userIds 管理员主键集合
     * @return 影响行数
     */
    public int deleteByUserIds(Collection<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return 0;
        }
        return userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().in(UserRole::getUserId, userIds));
    }
}
