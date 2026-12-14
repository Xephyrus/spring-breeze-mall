package cn.breeze.modules.permission.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.permission.entity.dos.RoleMenu;
import cn.breeze.modules.permission.repository.RoleMenuRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 角色菜单更新：不允许「删掉了旧权限、新权限只写进去一部分」还当成功。
 *
 * <p>这段逻辑是「先删后插」：一旦插入阶段失败却被吞掉，角色会**丢掉全部菜单权限**，
 * 而事务因为异常没抛出照常提交——线上表现为「某角色突然什么都看不到」，
 * 而且日志里只有一条 error。所以这里必须保证失败会抛出去、让整笔回滚。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
class RoleMenuServiceImplTest {

    private static final String ROLE_ID = "ROLE-1";

    private RoleMenuRepository roleMenuRepository;
    private Cache<Object> cache;
    private RoleMenuServiceImpl service;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        roleMenuRepository = mock(RoleMenuRepository.class);
        cache = mock(Cache.class);
        service = new RoleMenuServiceImpl(cache, roleMenuRepository);
    }

    @Test
    @DisplayName("保存成功时删除旧关系、写入新关系并失效缓存")
    void updateSavesAndInvalidatesCache() {
        when(roleMenuRepository.saveBatch(org.mockito.ArgumentMatchers.anyList()))
                .thenReturn(true);

        service.updateRoleMenu(ROLE_ID, List.of(roleMenu("M-1"), roleMenu("M-2")));

        verify(roleMenuRepository).deleteByRoleId(ROLE_ID);
        verify(roleMenuRepository).saveBatch(org.mockito.ArgumentMatchers.anyList());
        // 删除旧关系时也会失效一次缓存，所以这里用 atLeastOnce
        verify(cache, org.mockito.Mockito.atLeastOnce()).vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
        verify(cache, org.mockito.Mockito.atLeastOnce())
                .vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
    }

    @Test
    @DisplayName("部分写入（saveBatch 返回 false）时抛异常，让事务回滚")
    void partialSaveThrows() {
        when(roleMenuRepository.saveBatch(org.mockito.ArgumentMatchers.anyList()))
                .thenReturn(false);

        assertThatThrownBy(() -> service.updateRoleMenu(ROLE_ID, List.of(roleMenu("M-1"))))
                .isInstanceOf(ServiceException.class);

        // 关键：异常必须抛出去，否则事务不会回滚
        verify(roleMenuRepository).deleteByRoleId(ROLE_ID);
        verify(roleMenuRepository).saveBatch(org.mockito.ArgumentMatchers.anyList());
    }

    @Test
    @DisplayName("仓储抛异常时原样传播，不被吞掉")
    void repositoryFailurePropagates() {
        when(roleMenuRepository.saveBatch(org.mockito.ArgumentMatchers.anyList()))
                .thenThrow(new IllegalStateException("db down"));

        assertThatThrownBy(() -> service.updateRoleMenu(ROLE_ID, List.of(roleMenu("M-1"))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("db down");
    }

    @Test
    @DisplayName("查询按角色过滤")
    void findByRoleIdDelegates() {
        when(roleMenuRepository.listByRoleId(ROLE_ID)).thenReturn(List.of(roleMenu("M-1")));

        assertThat(service.findByRoleId(ROLE_ID)).hasSize(1);
    }

    private RoleMenu roleMenu(String menuId) {
        RoleMenu roleMenu = new RoleMenu();
        roleMenu.setRoleId(ROLE_ID);
        roleMenu.setMenuId(menuId);
        return roleMenu;
    }
}
