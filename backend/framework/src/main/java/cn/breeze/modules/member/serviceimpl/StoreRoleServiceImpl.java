package cn.breeze.modules.member.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.entity.dos.StoreRole;
import cn.breeze.modules.member.repository.StoreClerkRoleRepository;
import cn.breeze.modules.member.repository.StoreDepartmentRoleRepository;
import cn.breeze.modules.member.repository.StoreMenuRoleRepository;
import cn.breeze.modules.member.repository.StoreRoleRepository;
import cn.breeze.modules.member.service.StoreClerkRoleService;
import cn.breeze.modules.member.service.StoreDepartmentRoleService;
import cn.breeze.modules.member.service.StoreMenuRoleService;
import cn.breeze.modules.member.service.StoreRoleService;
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
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class StoreRoleServiceImpl implements StoreRoleService {

    /**
     * 部门角色
     */
    private final StoreDepartmentRoleService storeDepartmentRoleService;
    /**
     * 用户权限
     */
    private final StoreClerkRoleService storeClerkRoleService;

    private final StoreMenuRoleService storeMenuRoleService;

    private final Cache<Object> cache;

    private final StoreDepartmentRoleRepository storeDepartmentRoleRepository;

    private final StoreMenuRoleRepository storeMenuRoleRepository;

    private final StoreRoleRepository storeRoleRepository;

    private final StoreClerkRoleRepository storeClerkRoleRepository;

    @Override
    public List<StoreRole> findByDefaultRole(Boolean defaultRole) {
        return storeRoleRepository.findDefaults();
    }

    @Override
    public void deleteRoles(List<String> roleIds) {
        // 校验是否为当前店铺
        List<StoreRole> roles = storeRoleRepository.listByIds(roleIds);
        roles.forEach(role -> {
            if (!role.getStoreId().equals(UserContext.getCurrentUser().getStoreId())) {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
        });
        // 校验是否绑定店铺部门
        if (storeDepartmentRoleRepository.countByRoleIds(roleIds) > 0) {
            throw new ServiceException(ResultCode.PERMISSION_DEPARTMENT_ROLE_ERROR);
        }
        // 校验是否绑定店员
        if (storeClerkRoleRepository.countByRoleIds(roleIds) > 0) {
            throw new ServiceException(ResultCode.PERMISSION_USER_ROLE_ERROR);
        }
        // 删除角色
        storeRoleRepository.deleteByIds(roleIds);
        // 删除角色与菜单关联
        storeMenuRoleRepository.deleteByRoleIds(roleIds);
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.STORE));
        cache.vagueDel(CachePrefix.STORE_USER_MENU.getPrefix());
    }

    @Override
    public Boolean update(StoreRole storeRole) {
        StoreRole storeRoleTemp =
                storeRoleRepository.findById(storeRole.getId()).orElse(null);
        // 校验店铺角色是否存在
        if (storeRoleTemp == null) {
            throw new ServiceException(ResultCode.PERMISSION_ROLE_NOT_FOUND_ERROR);
        }
        // 校验店铺角色是否属于当前店铺
        if (!storeRoleTemp.getStoreId().equals(UserContext.getCurrentUser().getStoreId())) {
            throw new ServiceException(ResultCode.PERMISSION_ROLE_NOT_FOUND_ERROR);
        }
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.STORE));
        cache.vagueDel(CachePrefix.STORE_USER_MENU.getPrefix());
        return storeRoleRepository.updateById(storeRole);
    }

    @Override
    public Boolean saveStoreRole(StoreRole storeRole) {
        storeRole.setStoreId(UserContext.getCurrentUser().getStoreId());
        return storeRoleRepository.insert(storeRole);
    }

    @Override
    public List<StoreRole> list(List<String> ids) {
        return storeRoleRepository.listByIdsAndStore(
                ids, UserContext.getCurrentUser().getStoreId());
    }

    @Override
    public Page<StoreRole> getRolePage(PageVO pageVO, StoreRole storeRole) {
        return storeRoleRepository.pageRoles(PageUtil.initPage(pageVO), PageUtil.initWrapper(storeRole));
    }
}
