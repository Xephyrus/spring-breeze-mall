package cn.breeze.modules.member.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.member.entity.dos.Clerk;
import cn.breeze.modules.member.entity.dos.StoreMenu;
import cn.breeze.modules.member.entity.vo.StoreMenuVO;
import cn.breeze.modules.member.entity.vo.StoreUserMenuVO;
import cn.breeze.modules.member.service.ClerkService;
import cn.breeze.modules.member.service.StoreMenuRoleService;
import cn.breeze.modules.member.service.StoreMenuService;
import cn.breeze.modules.permission.entity.dto.MenuSearchParams;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 权限业务层实现
 * 角色菜单服务仅使用存储查询菜单，不回调本服务，删除菜单时可正常注入检查角色占用。
 *
 * @author Chopper
 * @since 2020/11/17 3:49 下午
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StoreMenuServiceImpl implements StoreMenuService {
    private final StoreMenuRoleService storeMenuRoleService;

    private final Cache<Object> cache;

    /**
     * 店员
     */
    private final ClerkService clerkService;

    private final cn.breeze.modules.member.repository.StoreMenuRepository storeMenuRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteIds(List<String> ids) {
        // 如果已有角色绑定菜单，则不能直接删除
        if (storeMenuRoleService.countByMenuIds(ids) > 0) {
            throw new ServiceException(ResultCode.PERMISSION_MENU_ROLE_ERROR);
        }
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.STORE));
        cache.vagueDel(CachePrefix.STORE_USER_MENU.getPrefix());
        storeMenuRepository.deleteByIds(ids);
    }

    @Override
    public List<StoreMenuVO> findUserTree() {
        AuthUser authUser = Objects.requireNonNull(UserContext.getCurrentUser());
        if (Boolean.TRUE.equals(authUser.getIsSuper())) {
            return this.tree();
        }
        // 获取当前登录用户的店员信息
        Clerk clerk = clerkService.getByMemberId(authUser.getId());
        // 获取当前店员角色的菜单列表
        List<StoreMenu> userMenus = this.findUserList(authUser.getId(), clerk.getId());
        return this.tree(userMenus);
    }

    @Override
    public List<StoreMenu> findUserList(String userId, String clerkId) {
        String cacheKey = CachePrefix.STORE_USER_MENU.getPrefix() + userId;
        List<StoreMenu> menuList = cache.get(cacheKey);
        if (menuList == null || menuList.isEmpty()) {
            menuList = storeMenuRepository.listByUserId(clerkId);
            cache.put(cacheKey, menuList);
        }
        return menuList;
    }

    /**
     * 添加更新菜单
     *
     * @param storeMenu 菜单数据
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateMenu(StoreMenu storeMenu) {
        // 有主键即更新，否则新增（等价于原 saveOrUpdate 语义）
        boolean saved = storeMenu.getId() == null
                ? storeMenuRepository.insert(storeMenu)
                : storeMenuRepository.updateById(storeMenu);
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.STORE));
        cache.vagueDel(CachePrefix.STORE_USER_MENU.getPrefix());
        return saved;
    }

    @Override
    public List<StoreUserMenuVO> getUserRoleMenu(String clerkId) {
        return storeMenuRepository.listUserRoleMenus(clerkId);
    }

    @Override
    public List<StoreMenu> findByRoleIds(String roleId) {
        QueryWrapper<StoreMenu> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_id", roleId);
        return storeMenuRepository.listMatching(queryWrapper);
    }

    @Override
    public List<StoreMenu> searchList(MenuSearchParams menuSearchParams) {
        // title 需要特殊处理
        String title = null;
        if (Strings.isNotEmpty(menuSearchParams.getTitle())) {
            title = menuSearchParams.getTitle();
            menuSearchParams.setTitle(null);
        }
        QueryWrapper<StoreMenu> queryWrapper = PageUtil.initWrapper(menuSearchParams, new SearchVO());
        if (Strings.isNotEmpty(title)) {
            queryWrapper.like("title", title);
        }
        queryWrapper.orderByDesc("sort_order");
        return storeMenuRepository.listMatching(queryWrapper);
    }

    @Override
    public List<StoreMenuVO> tree() {
        try {
            List<StoreMenu> menus = storeMenuRepository.listAll();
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
    private List<StoreMenuVO> tree(List<StoreMenu> menus) {
        List<StoreMenuVO> tree = new ArrayList<>();
        menus.forEach(item -> {
            if (item.getLevel() == 0) {
                StoreMenuVO treeItem = new StoreMenuVO(item);
                initChild(treeItem, menus);
                tree.add(treeItem);
            }
        });
        // 对一级菜单排序
        tree.sort(Comparator.comparing(StoreMenuVO::getSortOrder));
        return tree;
    }

    /**
     * 递归初始化子树
     *
     * @param tree  树结构
     * @param menus 数据库对象集合
     */
    private void initChild(StoreMenuVO tree, List<StoreMenu> menus) {
        if (menus == null) {
            return;
        }
        menus.stream().filter(item -> (item.getParentId().equals(tree.getId()))).forEach(child -> {
            StoreMenuVO childTree = new StoreMenuVO(child);
            initChild(childTree, menus);
            tree.getChildren().add(childTree);
        });
    }
}
