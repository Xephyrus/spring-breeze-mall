package cn.breeze.modules.permission.repository;

import cn.breeze.modules.permission.entity.dos.Department;
import cn.breeze.modules.permission.mapper.DepartmentMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 部门数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class DepartmentRepository {

    private final DepartmentMapper departmentMapper;

    /**
     * 查询全部部门（部门是组织架构字典，量级小）。
     *
     * @return 部门列表
     */
    public List<Department> listAll() {
        return departmentMapper.selectList(null);
    }

    /**
     * 按条件查询部门。
     *
     * <p>接口上的 `tree(QueryWrapper)` 是历史公开签名（控制器直接传 wrapper），
     * 所以这里保留一个「透传 wrapper」的方法，属于**已记录的例外**，不再扩散。
     *
     * @param wrapper 查询条件
     * @return 部门列表
     */
    public List<Department> listByCondition(Wrapper<Department> wrapper) {
        return departmentMapper.selectList(wrapper);
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 部门（不存在时为空）
     */
    public Optional<Department> findById(String id) {
        return Optional.ofNullable(departmentMapper.selectById(id));
    }

    /**
     * 新增部门。
     *
     * @param department 部门
     * @return 是否成功
     */
    public boolean insert(Department department) {
        return departmentMapper.insert(department) > 0;
    }

    /**
     * 按主键更新。
     *
     * @param department 部门
     * @return 是否成功
     */
    public boolean updateById(Department department) {
        return departmentMapper.updateById(department) > 0;
    }

    /**
     * 按主键集合批量删除。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return departmentMapper.deleteByIds(ids);
    }
}
