package cn.breeze.modules.permission.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.permission.entity.dos.UserRole;
import cn.breeze.modules.permission.repository.UserRoleRepository;
import cn.breeze.modules.permission.service.UserRoleService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户权限业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 3:52 下午
 */
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

    private final Cache<Object> cache;

    private final UserRoleRepository userRoleRepository;

    @Override
    public List<UserRole> listByUserId(String userId) {
        return userRoleRepository.listByUserId(userId);
    }

    @Override
    public UserRole getById(String id) {
        return userRoleRepository.findById(id).orElse(null);
    }

    @Override
    public List<String> listId(String userId) {
        List<UserRole> userRoleList = this.listByUserId(userId);
        List<String> strings = new ArrayList<>();
        userRoleList.forEach(item -> strings.add(item.getRoleId()));
        return strings;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserRole(String userId, List<UserRole> userRoles) {

        // 删除
        userRoleRepository.deleteByUserId(userId);

        // 保存
        userRoleRepository.saveBatch(userRoles);
        cache.vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
    }
}
