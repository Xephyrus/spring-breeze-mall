package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.StoreRole;
import cn.lili.modules.member.mapper.StoreRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreRole 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StoreRoleRepository {

    private final StoreRoleMapper storeRoleMapper;

    /**
     * 查店铺全部角色（店员详情回显权限用）。
     *
     * @param storeId 店铺 ID
     * @return 角色列表
     */
    public List<StoreRole> listByStoreId(String storeId) {
        return storeRoleMapper.selectList(new LambdaQueryWrapper<StoreRole>().eq(StoreRole::getStoreId, storeId));
    }

    /**
     * 查全部默认角色。
     *
     * @return 默认角色列表
     */
    public List<StoreRole> findDefaults() {
        return storeRoleMapper.selectList(new LambdaQueryWrapper<StoreRole>().eq(StoreRole::getDefaultRole, true));
    }

    /**
     * 按主键集合查角色（删除前的归属校验）。
     *
     * @param ids 角色主键集合
     * @return 角色列表
     */
    public List<StoreRole> listByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return storeRoleMapper.selectList(new LambdaQueryWrapper<StoreRole>().in(StoreRole::getId, ids));
    }

    /**
     * 按主键集合 + 店铺查角色。
     *
     * @param ids     角色主键集合
     * @param storeId 店铺 ID
     * @return 角色列表
     */
    public List<StoreRole> listByIdsAndStore(Collection<String> ids, String storeId) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return storeRoleMapper.selectList(new LambdaQueryWrapper<StoreRole>()
                .eq(StoreRole::getStoreId, storeId)
                .in(StoreRole::getId, ids));
    }
}
