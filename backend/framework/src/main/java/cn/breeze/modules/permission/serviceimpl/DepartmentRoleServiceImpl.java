package cn.breeze.modules.permission.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.permission.entity.dos.DepartmentRole;
import cn.breeze.modules.permission.repository.DepartmentRoleRepository;
import cn.breeze.modules.permission.service.DepartmentRoleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 部门角色业务层实现
 *
 * @author Chopper
 * @since 2020/11/22 12:08
 */
@Service
@RequiredArgsConstructor
public class DepartmentRoleServiceImpl implements DepartmentRoleService {

    private final Cache<Object> cache;

    private final DepartmentRoleRepository departmentRoleRepository;

    @Override
    public List<DepartmentRole> listByDepartmentId(String departmentId) {
        return departmentRoleRepository.listByDepartmentId(departmentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateByDepartmentId(String departmentId, List<DepartmentRole> departmentRoles) {
        departmentRoleRepository.deleteByDepartmentId(departmentId);

        departmentRoleRepository.saveBatch(departmentRoles);
        cache.vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
    }

    @Override
    public void deleteByDepartment(List<String> ids) {
        departmentRoleRepository.deleteByDepartmentIds(ids);
        cache.vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
    }
}
