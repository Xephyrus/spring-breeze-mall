package cn.lili.modules.permission.repository;

import cn.lili.modules.permission.entity.dos.Role;
import cn.lili.modules.permission.mapper.RoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 角色数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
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
}
