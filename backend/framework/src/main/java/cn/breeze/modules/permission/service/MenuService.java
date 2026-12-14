package cn.breeze.modules.permission.service;

import cn.breeze.modules.permission.entity.dos.Menu;
import cn.breeze.modules.permission.entity.dto.MenuSearchParams;
import cn.breeze.modules.permission.entity.vo.MenuVO;
import cn.breeze.modules.permission.entity.vo.UserMenuVO;
import java.util.List;
import org.springframework.cache.annotation.CacheConfig;

/**
 * 权限业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:45 下午
 */
@CacheConfig(cacheNames = "{menu}")
public interface MenuService {

    /**
     * 按主键查询菜单。
     *
     * @param id 主键
     * @return 菜单，不存在时返回 null
     */
    Menu getById(String id);

    /**
     * 新增或更新菜单。
     *
     * @param menu 菜单
     * @return 是否成功
     */
    boolean saveOrUpdate(Menu menu);

    /**
     * 通过用户的菜单权限
     *
     * @return
     */
    List<MenuVO> findUserTree();

    /**
     * 通过用户id获取
     *
     * @param userId
     * @return
     */
    List<Menu> findUserList(String userId);

    /**
     * 根据角色id获取菜单集合
     *
     * @param roleIds
     * @return
     */
    List<Menu> findByRoleIds(String roleIds);

    /**
     * 树形结构
     *
     * @return
     */
    List<MenuVO> tree();

    /**
     * 查询列表
     *
     * @param menuSearchParams
     * @return
     */
    List<Menu> searchList(MenuSearchParams menuSearchParams);

    /**
     * 批量删除
     *
     * @param ids
     */
    void deleteIds(List<String> ids);

    /**
     * 添加更新菜单
     *
     * @param menu 菜单数据
     * @return 是否成功
     */
    boolean saveOrUpdateMenu(Menu menu);

    /**
     * 根据角色集合获取拥有的菜单具体权限
     *
     * @param userId
     * @return
     */
    List<UserMenuVO> findAllMenu(String userId);
}
