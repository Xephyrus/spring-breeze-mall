package cn.breeze.modules.permission.repository;

import cn.breeze.modules.permission.entity.dos.Role;
import cn.breeze.modules.permission.mapper.RoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 角色数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class RoleRepository {

    private final RoleMapper roleMapper;

    /**
     * 查全部默认角色（新增管理员时自动绑定）。
     *
     * @return 默认角色列表
     */
    public List<Role> findDefaults() {
        return roleMapper.selectList(new LambdaQueryWrapper<Role>().eq(Role::getDefaultRole, true));
    }

    /**
     * 查询全部角色。
     *
     * @return 角色列表
     */
    public List<Role> listAll() {
        return roleMapper.selectList(null);
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 角色（不存在时为空）
     */
    public Optional<Role> findById(String id) {
        return Optional.ofNullable(roleMapper.selectById(id));
    }

    /**
     * 新增角色。
     *
     * @param role 角色
     * @return 是否成功
     */
    public boolean insert(Role role) {
        return roleMapper.insert(role) > 0;
    }

    /**
     * 按主键更新。
     *
     * @param role 角色
     * @return 是否成功
     */
    public boolean updateById(Role role) {
        return roleMapper.updateById(role) > 0;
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
        return roleMapper.deleteByIds(ids);
    }

    /**
     * 按实体非空属性分页（沿用 PageUtil.initWrapper 语义）。
     *
     * @param page  分页参数
     * @param probe 查询条件载体
     * @return 分页结果
     */
    public Page<Role> pageMatching(Page<Role> page, Role probe) {
        return roleMapper.selectPage(page, cn.breeze.mybatis.util.PageUtil.initWrapper(probe));
    }
}
