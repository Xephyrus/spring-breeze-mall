package cn.breeze.modules.permission.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.permission.entity.dos.Role;
import cn.breeze.modules.permission.repository.DepartmentRoleRepository;
import cn.breeze.modules.permission.repository.RoleMenuRepository;
import cn.breeze.modules.permission.repository.RoleRepository;
import cn.breeze.modules.permission.repository.UserRoleRepository;
import cn.breeze.modules.permission.service.DepartmentRoleService;
import cn.breeze.modules.permission.service.RoleMenuService;
import cn.breeze.modules.permission.service.RoleService;
import cn.breeze.modules.permission.service.UserRoleService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 角色业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 3:50 下午
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    @Override
    public List<Role> list() {
        return roleRepository.listAll();
    }

    @Override
    public Role getById(String id) {
        return roleRepository.findById(id).orElse(null);
    }

    @Override
    public boolean save(Role role) {
        return roleRepository.insert(role);
    }

    @Override
    public boolean updateById(Role role) {
        return roleRepository.updateById(role);
    }

    /**
     * 部门角色
     */
    private final DepartmentRoleService departmentRoleService;
    /**
     * 用户权限
     */
    private final UserRoleService userRoleService;

    private final RoleMenuService roleMenuService;
    private final Cache<Object> cache;

    private final RoleRepository roleRepository;

    private final DepartmentRoleRepository departmentRoleRepository;

    private final UserRoleRepository userRoleRepository;

    private final RoleMenuRepository roleMenuRepository;

    @Override
    public List<Role> findByDefaultRole(Boolean defaultRole) {
        return roleRepository.findDefaults();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoles(List<String> roleIds) {
        if (departmentRoleRepository.countByRoleIds(roleIds) > 0) {
            throw new ServiceException(ResultCode.PERMISSION_DEPARTMENT_ROLE_ERROR);
        }
        if (userRoleRepository.countByRoleIds(roleIds) > 0) {
            throw new ServiceException(ResultCode.PERMISSION_USER_ROLE_ERROR);
        }
        // 删除角色
        roleRepository.deleteByIds(roleIds);
        // 删除角色与菜单关联
        roleMenuRepository.deleteByRoleIds(roleIds);
        cache.vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
    }

    @Override
    public Page<Role> getRolePage(PageVO pageVO, Role role) {
        return roleRepository.pageMatching(PageUtil.initPage(pageVO), role);
    }
}
