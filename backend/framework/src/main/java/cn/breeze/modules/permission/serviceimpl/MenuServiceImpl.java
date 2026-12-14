package cn.breeze.modules.permission.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.permission.entity.dos.Menu;
import cn.breeze.modules.permission.entity.dto.MenuSearchParams;
import cn.breeze.modules.permission.entity.vo.MenuVO;
import cn.breeze.modules.permission.entity.vo.UserMenuVO;
import cn.breeze.modules.permission.repository.MenuRepository;
import cn.breeze.modules.permission.repository.RoleMenuRepository;
import cn.breeze.modules.permission.service.MenuService;
import cn.breeze.modules.permission.service.RoleMenuService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 权限业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 3:49 下午
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {
    /**
     * 菜单角色
     */
    private final RoleMenuService roleMenuService;

    private final Cache<Object> cache;

    private final RoleMenuRepository roleMenuRepository;

    private final MenuRepository menuRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteIds(List<String> ids) {
        // 如果已有角色绑定菜单，则不能直接删除
        if (roleMenuRepository.countByMenuIds(ids) > 0) {
            throw new ServiceException(ResultCode.PERMISSION_MENU_ROLE_ERROR);
        }
        cache.vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
        menuRepository.deleteByIds(ids);
    }

    @Override
    public Menu getById(String id) {
        return menuRepository.findById(id).orElse(null);
    }

    @Override
    public boolean saveOrUpdate(Menu menu) {
        return menuRepository.saveOrUpdate(menu);
    }

    @Override
    public List<MenuVO> findUserTree() {
        AuthUser authUser = Objects.requireNonNull(UserContext.getCurrentUser());
        if (Boolean.TRUE.equals(authUser.getIsSuper())) {
            return tree();
        }
        List<Menu> userMenus = findUserList(authUser.getId());
        return tree(userMenus);
    }

    @Override
    public List<Menu> findUserList(String userId) {
        String cacheKey = CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER) + userId;
        List<Menu> menuList = cache.get(cacheKey);
        if (menuList == null) {
            menuList = menuRepository.listByUserId(userId);
            // 每5分钟重新确认用户权限
            cache.put(cacheKey, menuList, 300L);
        }
        return menuList;
    }

    /**
     * 添加更新菜单
     *
     * @param menu 菜单数据
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateMenu(Menu menu) {
        cache.vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
        return menuRepository.saveOrUpdate(menu);
    }

    @Override
    public List<UserMenuVO> findAllMenu(String userId) {
        return menuRepository.listUserRoleMenu(userId);
    }

    @Override
    public List<Menu> findByRoleIds(String roleId) {
        return menuRepository.listByRoleId(roleId);
    }

    @Override
    public List<Menu> searchList(MenuSearchParams menuSearchParams) {
        // 条件组装与 title 的特殊处理都收进 Repository，业务层只表达「检索」
        return menuRepository.search(menuSearchParams);
    }

    @Override
    public List<MenuVO> tree() {
        try {
            List<Menu> menus = menuRepository.listAll();
            return tree(menus);
        } catch (Exception e) {
            log.error("菜单树错误", e);
        }
        return Collections.emptyList();
    }

    /**
     * 传入自定义菜单集合
     *
     * @param menus 自定义菜单集合
     * @return 修改后的自定义菜单集合
     */
    private List<MenuVO> tree(List<Menu> menus) {
        List<MenuVO> tree = new ArrayList<>();
        menus.forEach(item -> {
            if (item.getLevel() == 0) {
                MenuVO treeItem = new MenuVO(item);
                initChild(treeItem, menus);
                tree.add(treeItem);
            }
        });
        // 对一级菜单排序
        tree.sort(Comparator.comparing(MenuVO::getSortOrder));
        return tree;
    }

    /**
     * 递归初始化子树
     *
     * @param tree  树结构
     * @param menus 数据库对象集合
     */
    private void initChild(MenuVO tree, List<Menu> menus) {
        if (menus == null) {
            return;
        }
        menus.stream().filter(item -> (item.getParentId().equals(tree.getId()))).forEach(child -> {
            MenuVO childTree = new MenuVO(child);
            initChild(childTree, menus);
            tree.getChildren().add(childTree);
        });
    }
}
