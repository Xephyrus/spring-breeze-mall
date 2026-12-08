package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.StoreMenuRole;
import cn.lili.modules.member.mapper.StoreMenuRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreMenuRole 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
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
}
