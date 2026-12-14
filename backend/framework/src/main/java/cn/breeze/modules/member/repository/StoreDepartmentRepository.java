package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.StoreDepartment;
import cn.breeze.modules.member.mapper.StoreDepartmentMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺部门数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class StoreDepartmentRepository {

    private final StoreDepartmentMapper storeDepartmentMapper;

    /**
     * 按条件查询部门（树结构由业务层组装）。
     *
     * @param wrapper 查询条件
     * @return 部门列表
     */
    public List<StoreDepartment> listMatching(Wrapper<StoreDepartment> wrapper) {
        return storeDepartmentMapper.selectList(wrapper);
    }

    /**
     * 查这些主键中属于该店铺的部门（用于删除前的归属校验）。
     *
     * @param ids     主键集合
     * @param storeId 店铺 ID
     * @return 命中的部门列表
     */
    public List<StoreDepartment> listByIdsAndStore(Collection<String> ids, String storeId) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return storeDepartmentMapper.selectList(Wrappers.<StoreDepartment>lambdaQuery()
                .in(StoreDepartment::getId, ids)
                .eq(StoreDepartment::getStoreId, storeId));
    }

    /**
     * 新增部门。
     *
     * @param department 部门
     * @return 是否成功
     */
    public boolean insert(StoreDepartment department) {
        return storeDepartmentMapper.insert(department) > 0;
    }

    /**
     * 按主键批量删除部门。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return storeDepartmentMapper.deleteByIds(ids);
    }

    /**
     * 按主键查询部门。
     *
     * @param id 主键
     * @return 部门（不存在时为空）
     */
    public Optional<StoreDepartment> findById(String id) {
        return Optional.ofNullable(storeDepartmentMapper.selectById(id));
    }

    /**
     * 按实体主键查询部门（业务层常直接传实体）。
     *
     * @param department 带主键的部门
     * @return 部门（不存在时为空）
     */
    public Optional<StoreDepartment> findById(StoreDepartment department) {
        return findById(department == null ? null : department.getId());
    }

    /**
     * 按主键更新部门。
     *
     * @param department 部门
     * @return 是否成功
     */
    public boolean updateById(StoreDepartment department) {
        return storeDepartmentMapper.updateById(department) > 0;
    }
}
