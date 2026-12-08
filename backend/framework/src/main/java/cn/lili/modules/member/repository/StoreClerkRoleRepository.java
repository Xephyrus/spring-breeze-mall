package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.StoreClerkRole;
import cn.lili.modules.member.mapper.StoreClerkRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreClerkRole 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StoreClerkRoleRepository {

    private final StoreClerkRoleMapper storeClerkRoleMapper;

    /**
     * 清空某店员的角色关联（编辑店员时整体重建角色前调用）。
     *
     * @param clerkId 店员主键
     * @return 影响行数
     */
    public int deleteByClerkId(String clerkId) {
        return storeClerkRoleMapper.delete(
                new LambdaQueryWrapper<StoreClerkRole>().eq(StoreClerkRole::getClerkId, clerkId));
    }

    /**
     * 统计引用了这些角色的店员关联数（删除角色前校验）。
     *
     * @param roleIds 角色主键集合
     * @return 关联数
     */
    public long countByRoleIds(java.util.Collection<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return 0;
        }
        return storeClerkRoleMapper.selectCount(
                new LambdaQueryWrapper<StoreClerkRole>().in(StoreClerkRole::getRoleId, roleIds));
    }
}
