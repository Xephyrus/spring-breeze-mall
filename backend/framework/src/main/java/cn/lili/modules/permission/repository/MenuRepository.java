package cn.lili.modules.permission.repository;

import cn.lili.modules.permission.entity.dos.Menu;
import cn.lili.modules.permission.mapper.MenuMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 菜单数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class MenuRepository {

    private final MenuMapper menuMapper;

    /**
     * 按角色查菜单。
     *
     * <p>注意这里按字符串列 {@code role_id} 过滤，**不是** lambda：{@code Menu} 实体上没有
     * roleId 字段，原实现就是这么写的。查询语义沿用原实现，不做"归一化"改造——
     * 这个查询在 `li_menu` 表上是否存在对应列，需要单独确认（见 S4 遗留清单）。
     *
     * @param roleId 角色主键
     * @return 菜单列表
     */
    public List<Menu> listByRoleId(String roleId) {
        return menuMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Menu>().eq("role_id", roleId));
    }
}
