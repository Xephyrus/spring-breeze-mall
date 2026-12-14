package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.StoreMenu;
import cn.breeze.modules.member.entity.vo.StoreUserMenuVO;
import cn.breeze.modules.member.mapper.StoreMenuMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺菜单数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class StoreMenuRepository {

    private final StoreMenuMapper storeMenuMapper;

    /**
     * 查询全部菜单。
     *
     * @return 菜单列表
     */
    public List<StoreMenu> listAll() {
        return storeMenuMapper.selectList(null);
    }

    /**
     * 按条件查询菜单。
     *
     * @param wrapper 查询条件
     * @return 菜单列表
     */
    public List<StoreMenu> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<StoreMenu> wrapper) {
        return storeMenuMapper.selectList(wrapper);
    }

    /**
     * 查某员工可见的菜单（按角色与部门继承关系投影）。
     *
     * @param clerkId 店铺员工 ID
     * @return 菜单列表
     */
    public List<StoreMenu> listByUserId(String clerkId) {
        return storeMenuMapper.findByUserId(clerkId);
    }

    /**
     * 查某员工可见的菜单权限（前端菜单树用）。
     *
     * @param clerkId 店铺员工 ID
     * @return 菜单权限列表
     */
    public List<StoreUserMenuVO> listUserRoleMenus(String clerkId) {
        return storeMenuMapper.getUserRoleMenu(clerkId);
    }

    /**
     * 按主键集合批量删除菜单。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return storeMenuMapper.deleteByIds(ids);
    }

    /**
     * 新增菜单。
     *
     * @param storeMenu 菜单
     * @return 是否成功
     */
    public boolean insert(StoreMenu storeMenu) {
        return storeMenuMapper.insert(storeMenu) > 0;
    }

    /**
     * 按主键更新菜单。
     *
     * @param storeMenu 菜单
     * @return 是否成功
     */
    public boolean updateById(StoreMenu storeMenu) {
        return storeMenuMapper.updateById(storeMenu) > 0;
    }

    /**
     * 按父级查询菜单。
     *
     * @param parentId 父级 ID
     * @return 菜单列表
     */
    public List<StoreMenu> listByParentId(String parentId) {
        return storeMenuMapper.selectList(Wrappers.<StoreMenu>lambdaQuery().eq(StoreMenu::getParentId, parentId));
    }
}
