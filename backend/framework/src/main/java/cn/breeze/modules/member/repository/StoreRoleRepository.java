package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.StoreRole;
import cn.breeze.modules.member.mapper.StoreRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * StoreRole 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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

    /**
     * 按主键查询角色。
     *
     * @param id 主键
     * @return 角色（不存在时为空）
     */
    public java.util.Optional<StoreRole> findById(String id) {
        return java.util.Optional.ofNullable(storeRoleMapper.selectById(id));
    }

    /**
     * 新增角色。
     *
     * @param storeRole 角色
     * @return 是否成功
     */
    public boolean insert(StoreRole storeRole) {
        return storeRoleMapper.insert(storeRole) > 0;
    }

    /**
     * 按主键更新角色。
     *
     * @param storeRole 角色
     * @return 是否成功
     */
    public boolean updateById(StoreRole storeRole) {
        return storeRoleMapper.updateById(storeRole) > 0;
    }

    /**
     * 按主键批量删除角色。
     *
     * @param ids 主键集合
     * @return 是否删除了至少一行
     */
    public boolean deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return storeRoleMapper.deleteByIds(ids) > 0;
    }

    /**
     * 角色分页（条件由查询对象提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<StoreRole> pageRoles(
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<StoreRole> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<StoreRole> wrapper) {
        return storeRoleMapper.selectPage(page, wrapper);
    }
}
