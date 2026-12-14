package cn.breeze.modules.permission.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.security.support.LoginFailLimitSupport;
import cn.breeze.common.security.token.Token;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.dos.AdminUser;
import cn.breeze.modules.permission.entity.dos.Department;
import cn.breeze.modules.permission.entity.dos.Role;
import cn.breeze.modules.permission.entity.dos.UserRole;
import cn.breeze.modules.permission.entity.dto.AdminUserDTO;
import cn.breeze.modules.permission.entity.vo.AdminUserVO;
import cn.breeze.modules.permission.repository.AdminUserRepository;
import cn.breeze.modules.permission.repository.UserRoleRepository;
import cn.breeze.modules.permission.service.*;
import cn.breeze.modules.system.aspect.annotation.SystemLogPoint;
import cn.breeze.modules.system.token.ManagerTokenGenerate;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户业务层实现
 * 部门服务不反向依赖管理员服务，部门展示数据通过正常服务注入读取。
 *
 * @author Chopper
 * @since 2020/11/17 3:46 下午
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {
    /**
     * 角色长度
     */
    private final int rolesMaxSize = 10;

    private final UserRoleService userRoleService;
    private final RoleService roleService;
    private final DepartmentService departmentService;
    private final ManagerTokenGenerate managerTokenGenerate;
    private final Cache<Object> cache;
    private final LoginFailLimitSupport loginFailLimitSupport;

    private final AdminUserRepository adminUserRepository;

    private final UserRoleRepository userRoleRepository;

    @Override
    public IPage<AdminUserVO> adminUserPage(Page<AdminUser> initPage, QueryWrapper<AdminUser> initWrapper) {
        var adminUserPage = adminUserRepository.page(initPage, initWrapper);
        List<Role> roles = roleService.list();
        List<Department> departments = departmentService.list();

        List<AdminUserVO> result = new ArrayList<>();

        adminUserPage.getRecords().forEach(adminUser -> {
            AdminUserVO adminUserVO = new AdminUserVO(adminUser);
            if (!Strings.isEmpty(adminUser.getDepartmentId())) {
                try {
                    adminUserVO.setDepartmentTitle(departments.stream()
                            .filter(department -> department.getId().equals(adminUser.getDepartmentId()))
                            .collect(Collectors.toList())
                            .get(0)
                            .getTitle());
                } catch (Exception e) {
                    log.debug("权限部门信息异常", e);
                }
            }
            if (!Strings.isEmpty(adminUser.getRoleIds())) {
                try {
                    List<String> memberRoles =
                            Arrays.asList(adminUser.getRoleIds().split(","));
                    adminUserVO.setRoles(roles.stream()
                            .filter(role -> memberRoles.contains(role.getId()))
                            .map(PermissionConvertMapper.INSTANCE::toRoleVO)
                            .collect(Collectors.toList()));
                } catch (Exception e) {
                    log.debug("权限色信息异常", e);
                }
            }
            result.add(adminUserVO);
        });
        Page<AdminUserVO> pageResult =
                new Page<>(adminUserPage.getCurrent(), adminUserPage.getSize(), adminUserPage.getTotal());
        pageResult.setRecords(result);
        return pageResult;
    }

    @Override
    public IPage<AdminUserVO> adminUserPage(AdminUserDTO adminUserDTO, SearchVO searchVO, PageVO pageVO) {
        return adminUserPage(PageUtil.initPage(pageVO), PageUtil.initWrapper(adminUserDTO, searchVO));
    }

    @SystemLogPoint(description = "管理员登录", customerLog = "'管理员登录请求:'+#username")
    public Token login(String username, String password) {
        loginFailLimitSupport.checkLoginLock(UserEnums.MANAGER, username);
        AdminUser adminUser = findByUsername(username);

        // 账号不存在 / 已禁用 / 密码错误：三种情况返回同一个错误码。
        // 原实现在账号不存在时直接 adminUser.getPassword() —— 抛 NPE（500），
        // 既暴露了「该账号是否存在」，又让登录接口在异常路径上崩掉。
        if (adminUser == null
                || !Boolean.TRUE.equals(adminUser.getStatus())
                || !new BCryptPasswordEncoder().matches(password, adminUser.getPassword())) {
            loginFailLimitSupport.recordPasswordFail(UserEnums.MANAGER, username);
            throw new ServiceException(ResultCode.USER_PASSWORD_ERROR);
        }
        loginFailLimitSupport.clearLoginFail(UserEnums.MANAGER, username);
        try {
            return managerTokenGenerate.createToken(adminUser, false);
        } catch (Exception e) {
            log.error("管理员登录错误", e);
        }
        return null;
    }

    @Override
    public Token refreshToken(String refreshToken) {
        return managerTokenGenerate.refreshToken(refreshToken);
    }

    @Override
    public void logout(UserEnums userEnums) {
        String currentUserToken = UserContext.getCurrentUserToken();
        AuthUser authUser = UserContext.getAuthUser(currentUserToken);

        if (Strings.isNotEmpty(currentUserToken)) {
            cache.remove(CachePrefix.ACCESS_TOKEN.getPrefix(userEnums, authUser.getId()) + currentUserToken);
            cache.vagueDel(CachePrefix.REFRESH_TOKEN.getPrefix(userEnums, authUser.getId()));
        }
    }

    @Override
    public void logout(List<String> adminUserIds) {
        if (adminUserIds == null || adminUserIds.isEmpty()) {
            return;
        }
        adminUserIds.forEach(adminUserId -> {
            cache.vagueDel(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.MANAGER, adminUserId));
            cache.vagueDel(CachePrefix.REFRESH_TOKEN.getPrefix(UserEnums.MANAGER, adminUserId));
        });
    }

    @Override
    public AdminUser findByUsername(String username) {
        return adminUserRepository.findByUsername(username).orElse(null);
    }

    @Override
    public AdminUser getById(String id) {
        return adminUserRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(AdminUser adminUser) {
        return adminUserRepository.updateById(adminUser);
    }

    @Override
    @SystemLogPoint(description = "修改管理员", customerLog = "'修改管理员:'+#adminUser.username")
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAdminUser(AdminUser adminUser, List<String> roles) {

        if (roles != null && !roles.isEmpty()) {

            if (roles.size() > rolesMaxSize) {
                throw new ServiceException(ResultCode.PERMISSION_BEYOND_TEN);
            }
            adminUser.setRoleIds(Strings.join(",", roles));

            updateRole(adminUser.getId(), roles);
        } else {
            adminUser.setRoleIds("");
        }

        adminUserRepository.updateById(adminUser);
        return true;
    }

    @Override
    public void editPassword(String password, String newPassword) {
        AuthUser tokenUser = UserContext.getCurrentUser();
        AdminUser user = getById(tokenUser.getId());
        if (!new BCryptPasswordEncoder().matches(password, user.getPassword())) {
            throw new ServiceException(ResultCode.USER_OLD_PASSWORD_ERROR);
        }
        String newEncryptPass = new BCryptPasswordEncoder().encode(newPassword);
        user.setPassword(newEncryptPass);
        adminUserRepository.updateById(user);
        this.logout(Collections.singletonList(user.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(List<String> ids) {
        List<AdminUser> adminUsers = adminUserRepository.listByIds(ids);
        String password = StringUtils.md5("123456");
        String newEncryptPass = new BCryptPasswordEncoder().encode(password);
        if (null != adminUsers && !adminUsers.isEmpty()) {
            adminUsers.forEach(item -> {
                item.setPassword(newEncryptPass);
                loginFailLimitSupport.clearLoginFail(UserEnums.MANAGER, item.getUsername());
            });
            adminUserRepository.updateBatchById(adminUsers);
            this.logout(ids);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAdminUser(AdminUserDTO adminUser, List<String> roles) {
        AdminUser dbUser = new AdminUser();
        PermissionConvertMapper.INSTANCE.applyAdminUserDTO(adminUser, dbUser);
        dbUser.setPassword(new BCryptPasswordEncoder().encode(dbUser.getPassword()));
        if (roles.size() > rolesMaxSize) {
            throw new ServiceException(ResultCode.PERMISSION_BEYOND_TEN);
        }
        if (!roles.isEmpty()) {
            dbUser.setRoleIds(Strings.join(",", roles));
        }
        if (!adminUserRepository.insert(dbUser)) {
            throw new ServiceException(ResultCode.PARAMS_ERROR, "新增管理员失败");
        }
        // 重新读一次拿到主键再绑角色；读不到说明写入没生效，必须失败而不是 NPE
        dbUser = findByUsername(dbUser.getUsername());
        if (dbUser == null) {
            throw new ServiceException(ResultCode.PARAMS_ERROR, "新增管理员后未能读取到记录");
        }
        updateRole(dbUser.getId(), roles);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCompletely(List<String> ids) {
        // 彻底删除超级管理员
        adminUserRepository.deleteByIds(ids);

        // 删除管理员角色
        userRoleRepository.deleteByUserIds(ids);

        this.logout(ids);
    }

    /**
     * 更新用户角色
     *
     * @param userId 用户id
     * @param roles  角色id集合
     */
    private void updateRole(String userId, List<String> roles) {

        userRoleRepository.deleteByUserId(userId);

        if (roles.isEmpty()) {
            return;
        }
        List<UserRole> userRoles = new ArrayList<>(roles.size());
        roles.forEach(id -> userRoles.add(new UserRole(userId, id)));
        userRoleService.updateUserRole(userId, userRoles);
        cache.vagueDel(CachePrefix.USER_MENU.getPrefix(UserEnums.MANAGER));
        cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.MANAGER));
    }
}
