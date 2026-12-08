package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.StoreDepartmentRole;
import cn.lili.modules.member.mapper.StoreDepartmentRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreDepartmentRole 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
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
}
