package cn.breeze.modules.permission.repository;

import cn.breeze.modules.permission.entity.dos.Menu;
import cn.breeze.modules.permission.mapper.MenuMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 菜单数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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
     * 这个查询在 `breeze_menu` 表上是否存在对应列，需要单独确认（见 S4 遗留清单）。
     *
     * @param roleId 角色主键
     * @return 菜单列表
     */
    public List<Menu> listByRoleId(String roleId) {
        return menuMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Menu>().eq("role_id", roleId));
    }

    /**
     * 查询全部菜单（菜单是界面字典，量级小）。
     *
     * @return 菜单列表
     */
    public List<Menu> listAll() {
        return menuMapper.selectList(null);
    }

    /**
     * 按主键查询菜单。
     *
     * @param id 主键
     * @return 菜单（不存在时为空）
     */
    public java.util.Optional<Menu> findById(String id) {
        return java.util.Optional.ofNullable(menuMapper.selectById(id));
    }

    /**
     * 新增或按主键更新菜单。
     *
     * @param menu 菜单
     * @return 是否成功
     */
    public boolean saveOrUpdate(Menu menu) {
        if (menu.getId() == null) {
            return menuMapper.insert(menu) > 0;
        }
        return menuMapper.updateById(menu) > 0;
    }

    /**
     * 按主键集合批量删除。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(java.util.Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return menuMapper.deleteByIds(ids);
    }

    /**
     * 查某个管理员可见的菜单（走 mapper 自定义 SQL）。
     *
     * @param userId 管理员 ID
     * @return 菜单列表
     */
    public List<Menu> listByUserId(String userId) {
        return menuMapper.findByUserId(userId);
    }

    /**
     * 查某个管理员的角色菜单（树形展示用，走 mapper 自定义 SQL）。
     *
     * @param userId 管理员 ID
     * @return 菜单视图列表
     */
    public List<cn.breeze.modules.permission.entity.vo.UserMenuVO> listUserRoleMenu(String userId) {
        return menuMapper.getUserRoleMenu(userId);
    }

    /**
     * 菜单检索（标题模糊 + 其余条件等值，按排序号倒序）。
     *
     * <p>原实现把 title 单独处理后再拼进 wrapper，这里保持同样的语义。
     *
     * @param params 检索条件
     * @return 菜单列表
     */
    public List<Menu> search(cn.breeze.modules.permission.entity.dto.MenuSearchParams params) {
        String title = params.getTitle();
        params.setTitle(null);
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Menu> queryWrapper =
                cn.breeze.mybatis.util.PageUtil.initWrapper(params, new cn.breeze.common.vo.SearchVO());
        if (cn.breeze.common.utils.Strings.isNotEmpty(title)) {
            queryWrapper.like("title", title);
        }
        queryWrapper.orderByDesc("sort_order");
        return menuMapper.selectList(queryWrapper);
    }
}
