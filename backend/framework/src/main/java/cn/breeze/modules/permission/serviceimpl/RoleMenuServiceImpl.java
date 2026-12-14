package cn.breeze.modules.permission.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.permission.entity.dos.RoleMenu;
import cn.breeze.modules.permission.repository.RoleMenuRepository;
import cn.breeze.modules.permission.service.RoleMenuService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 角色菜单业务层实现
 *
 * @author Chopper
 * @since 2020/11/22 11:43
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleMenuServiceImpl implements RoleMenuService {

    private final Cache<Object> cache;

    private final RoleMenuRepository roleMenuRepository;

    @Override
    public List<RoleMenu> findByRoleId(String roleId) {
        return roleMenuRepository.listByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRoleMenu(String roleId, List<RoleMenu> roleMenus) {
        try {
            // 删除角色已经绑定的菜单
            deleteRoleMenu(roleId);
            // 重新保存角色菜单关系：Repository 在部分写入时返回 false，
            // 这里必须当成失败处理——否则「删掉了旧权限、只写进去一部分」会被当成成功
            if (!roleMenuRepository.saveBatch(roleMenus)) {
                throw new ServiceException(ResultCode.PARAMS_ERROR, "角色菜单保存失败");
            }

            cache.vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
            cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
        } catch (RuntimeException e) {
            // 这里是「先删后插」：插入失败若被吞掉，角色会丢掉全部菜单权限且事务照常提交。
            // 记录 roleId 以便定位，然后**必须抛出**让整笔回滚。
            log.error("修改角色菜单失败，事务回滚：roleId={}", roleId, e);
            throw e;
        }
    }

    @Override
    public void deleteRoleMenu(String roleId) {
        // 删除
        cache.vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
        roleMenuRepository.deleteByRoleId(roleId);
    }

    @Override
    public void deleteRoleMenu(List<String> roleId) {
        // 删除
        cache.vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
        roleMenuRepository.deleteByRoleIds(roleId);
    }
}
