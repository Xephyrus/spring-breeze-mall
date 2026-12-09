package cn.lili.modules.permission.repository;

import cn.lili.modules.permission.entity.dos.AdminUser;
import cn.lili.modules.permission.mapper.AdminUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 管理员数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class AdminUserRepository {

    private final AdminUserMapper adminUserMapper;

    /**
     * 按用户名查管理员（登录用）。
     *
     * <p>沿用原实现的 {@code selectOne(wrapper, false)}：用户名重复时取第一条而不是抛异常，
     * 因为用户名唯一性由业务层校验，登录入口不该因为脏数据直接 500。
     *
     * @param username 用户名
     * @return 管理员（不存在时为空）
     */
    public Optional<AdminUser> findByUsername(String username) {
        return Optional.ofNullable(adminUserMapper.selectOne(
                new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, username), false));
    }

    /**
     * 按主键集合查管理员（重置密码时批量取）。
     *
     * @param ids 管理员主键集合
     * @return 管理员列表
     */
    public List<AdminUser> listByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return adminUserMapper.selectList(new LambdaQueryWrapper<AdminUser>().in(AdminUser::getId, ids));
    }

    /**
     * 统计某部门下的管理员数（删除部门前校验）。
     *
     * @param departmentIds 部门主键集合
     * @return 管理员数
     */
    public long countByDepartmentIds(Collection<String> departmentIds) {
        if (departmentIds == null || departmentIds.isEmpty()) {
            return 0;
        }
        return adminUserMapper.selectCount(
                new LambdaQueryWrapper<AdminUser>().in(AdminUser::getDepartmentId, departmentIds));
    }
}
