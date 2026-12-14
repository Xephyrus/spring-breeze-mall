package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.StoreClerkRole;
import cn.breeze.modules.member.mapper.StoreClerkRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreClerkRole 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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

    /**
     * 查某店员的全部角色关联。
     *
     * @param clerkId 店员 ID
     * @return 角色关联列表
     */
    public java.util.List<StoreClerkRole> listByClerkId(String clerkId) {
        return storeClerkRoleMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StoreClerkRole>()
                        .eq(StoreClerkRole::getClerkId, clerkId));
    }

    /**
     * 批量保存店员角色关联。
     *
     * @param roles 关联列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<StoreClerkRole> roles) {
        if (roles == null || roles.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (StoreClerkRole role : roles) {
            inserted += storeClerkRoleMapper.insert(role);
        }
        return inserted == roles.size();
    }
}
