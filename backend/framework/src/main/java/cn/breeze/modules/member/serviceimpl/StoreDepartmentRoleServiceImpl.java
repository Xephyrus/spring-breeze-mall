package cn.breeze.modules.member.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.member.entity.dos.StoreDepartmentRole;
import cn.breeze.modules.member.service.StoreDepartmentRoleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 部门角色业务层实现
 *
 * @author Chopper
 * @since 2020/11/22 12:08
 */
@Service
@RequiredArgsConstructor
public class StoreDepartmentRoleServiceImpl implements StoreDepartmentRoleService {

    private final cn.breeze.modules.member.repository.StoreDepartmentRoleRepository storeDepartmentRoleRepository;

    private final Cache<Object> cache;

    @Override
    public List<StoreDepartmentRole> listByDepartmentId(String storeDepartmentId) {
        return storeDepartmentRoleRepository.listByDepartmentId(storeDepartmentId);
    }

    @Override
    public void updateByDepartmentId(String storeDepartmentId, List<StoreDepartmentRole> storeDepartmentRoles) {
        if (!storeDepartmentRoles.isEmpty()) {
            storeDepartmentRoleRepository.deleteByDepartmentId(storeDepartmentId);
            storeDepartmentRoleRepository.saveBatch(storeDepartmentRoles);
            cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.STORE));
            cache.vagueDel(CachePrefix.STORE_USER_MENU.getPrefix());
        }
    }

    @Override
    public void deleteByDepartment(List<String> ids) {

        storeDepartmentRoleRepository.deleteByDepartmentIds(ids);
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.STORE));
        cache.vagueDel(CachePrefix.STORE_USER_MENU.getPrefix());
    }
}
