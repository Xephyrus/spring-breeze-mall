package cn.breeze.modules.permission.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.security.support.LoginFailLimitSupport;
import cn.breeze.common.security.token.Token;
import cn.breeze.modules.permission.entity.dos.AdminUser;
import cn.breeze.modules.permission.entity.dto.AdminUserDTO;
import cn.breeze.modules.permission.repository.AdminUserRepository;
import cn.breeze.modules.permission.repository.UserRoleRepository;
import cn.breeze.modules.permission.service.DepartmentService;
import cn.breeze.modules.permission.service.RoleService;
import cn.breeze.modules.permission.service.UserRoleService;
import cn.breeze.modules.system.token.ManagerTokenGenerate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 管理员账号的安全边界：登录、改密、重置密码。
 *
 * <p>这几条路径一旦出错，后果不是「页面不对」而是「账号被绕过」或「改完密码没下线」，
 * 所以先钉住行为，再看结构。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
class AdminUserServiceImplTest {

    private static final String USERNAME = "admin";
    private static final String ADMIN_ID = "A-1";
    private static final String RAW_PASSWORD = "P@ssw0rd";

    private AdminUserRepository adminUserRepository;
    private UserRoleRepository userRoleRepository;
    private UserRoleService userRoleService;
    private RoleService roleService;
    private DepartmentService departmentService;
    private ManagerTokenGenerate managerTokenGenerate;
    private Cache<Object> cache;
    private LoginFailLimitSupport loginFailLimitSupport;
    private AdminUserServiceImpl service;
    private MockedStatic<UserContext> userContext;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        adminUserRepository = mock(AdminUserRepository.class);
        userRoleRepository = mock(UserRoleRepository.class);
        userRoleService = mock(UserRoleService.class);
        roleService = mock(RoleService.class);
        departmentService = mock(DepartmentService.class);
        managerTokenGenerate = mock(ManagerTokenGenerate.class);
        cache = mock(Cache.class);
        loginFailLimitSupport = mock(LoginFailLimitSupport.class);

        service = new AdminUserServiceImpl(
                userRoleService,
                roleService,
                departmentService,
                managerTokenGenerate,
                cache,
                loginFailLimitSupport,
                adminUserRepository,
                userRoleRepository);
        userContext = mockStatic(UserContext.class);
    }

    @AfterEach
    void tearDown() {
        userContext.close();
    }

    /* ------------------------------ 登录 ------------------------------ */

    @Test
    @DisplayName("账号不存在时抛业务异常，不抛 NPE 也不泄露账号是否存在")
    void loginRejectsUnknownUserWithoutNpe() {
        when(adminUserRepository.findByUsername(USERNAME)).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> service.login(USERNAME, RAW_PASSWORD))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_PASSWORD_ERROR);

        verify(loginFailLimitSupport).recordPasswordFail(UserEnums.MANAGER, USERNAME);
        verify(managerTokenGenerate, never()).createToken(any(), eq(false));
    }

    @Test
    @DisplayName("密码错误时记一次失败并抛业务异常")
    void loginRejectsWrongPassword() {
        when(adminUserRepository.findByUsername(USERNAME)).thenReturn(java.util.Optional.of(admin(RAW_PASSWORD, true)));

        assertThatThrownBy(() -> service.login(USERNAME, "wrong"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_PASSWORD_ERROR);

        verify(loginFailLimitSupport).recordPasswordFail(UserEnums.MANAGER, USERNAME);
        verify(loginFailLimitSupport, never()).clearLoginFail(any(), anyString());
    }

    @Test
    @DisplayName("账号被禁用时同样按密码错误处理")
    void loginRejectsDisabledUser() {
        when(adminUserRepository.findByUsername(USERNAME))
                .thenReturn(java.util.Optional.of(admin(RAW_PASSWORD, false)));

        assertThatThrownBy(() -> service.login(USERNAME, RAW_PASSWORD))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_PASSWORD_ERROR);
    }

    @Test
    @DisplayName("登录成功时清空失败计数并签发 token")
    void loginSucceedsAndClearsFailCount() {
        AdminUser adminUser = admin(RAW_PASSWORD, true);
        when(adminUserRepository.findByUsername(USERNAME)).thenReturn(java.util.Optional.of(adminUser));
        Token token = new Token();
        when(managerTokenGenerate.createToken(adminUser, false)).thenReturn(token);

        assertThat(service.login(USERNAME, RAW_PASSWORD)).isSameAs(token);
        verify(loginFailLimitSupport).clearLoginFail(UserEnums.MANAGER, USERNAME);
    }

    /* ------------------------------ 改密 ------------------------------ */

    @Test
    @DisplayName("旧密码错误时拒绝，且不写库")
    void editPasswordRejectsWrongOldPassword() {
        userContext.when(UserContext::getCurrentUser).thenReturn(authUser());
        when(adminUserRepository.findById(ADMIN_ID)).thenReturn(java.util.Optional.of(admin(RAW_PASSWORD, true)));

        assertThatThrownBy(() -> service.editPassword("wrong", "newPass"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_OLD_PASSWORD_ERROR);

        verify(adminUserRepository, never()).updateById(any(AdminUser.class));
    }

    @Test
    @DisplayName("改密成功后写库并踢下线")
    void editPasswordUpdatesAndLogsOut() {
        userContext.when(UserContext::getCurrentUser).thenReturn(authUser());
        AdminUser adminUser = admin(RAW_PASSWORD, true);
        when(adminUserRepository.findById(ADMIN_ID)).thenReturn(java.util.Optional.of(adminUser));

        service.editPassword(RAW_PASSWORD, "newPass");

        verify(adminUserRepository).updateById(adminUser);
        // 旧 token 必须失效，否则改完密码仍能继续用旧会话
        verify(cache).vagueDel(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.MANAGER, ADMIN_ID));
        verify(cache).vagueDel(CachePrefix.REFRESH_TOKEN.getPrefix(UserEnums.MANAGER, ADMIN_ID));
    }

    /* ------------------------------ 重置密码 ------------------------------ */

    @Test
    @DisplayName("重置密码会清空登录失败计数并踢下线")
    void resetPasswordClearsFailCountAndLogsOut() {
        List<String> ids = List.of(ADMIN_ID);
        when(adminUserRepository.listByIds(ids)).thenReturn(List.of(admin(RAW_PASSWORD, true)));

        service.resetPassword(ids);

        verify(adminUserRepository).updateBatchById(anyList());
        verify(loginFailLimitSupport).clearLoginFail(UserEnums.MANAGER, USERNAME);
        verify(cache).vagueDel(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.MANAGER, ADMIN_ID));
    }

    @Test
    @DisplayName("重置密码时用户不存在不报错")
    void resetPasswordToleratesMissingUsers() {
        when(adminUserRepository.listByIds(anyList())).thenReturn(List.of());

        service.resetPassword(List.of(ADMIN_ID));

        verify(adminUserRepository, never()).updateBatchById(anyList());
    }

    /* ------------------------------ 新增 ------------------------------ */

    @Test
    @DisplayName("新增管理员时角色超过 10 个被拒绝")
    void saveRejectsTooManyRoles() {
        List<String> roles = new ArrayList<>();
        for (int i = 0; i < 11; i++) {
            roles.add("R-" + i);
        }

        assertThatThrownBy(() -> service.saveAdminUser(new AdminUserDTO(), roles))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PERMISSION_BEYOND_TEN);
        verify(adminUserRepository, never()).insert(any(AdminUser.class));
    }

    @Test
    @DisplayName("新增管理员的密码以 BCrypt 存储，不是明文")
    void saveHashesPassword() {
        AdminUserDTO dto = new AdminUserDTO();
        dto.setUsername(USERNAME);
        dto.setPassword(RAW_PASSWORD);
        when(adminUserRepository.insert(any(AdminUser.class))).thenReturn(true);
        when(adminUserRepository.findByUsername(USERNAME)).thenReturn(java.util.Optional.of(admin(RAW_PASSWORD, true)));

        service.saveAdminUser(dto, List.of("R-1"));

        org.mockito.ArgumentCaptor<AdminUser> captor = org.mockito.ArgumentCaptor.forClass(AdminUser.class);
        verify(adminUserRepository).insert(captor.capture());
        String stored = captor.getValue().getPassword();
        assertThat(stored).isNotEqualTo(RAW_PASSWORD);
        assertThat(new BCryptPasswordEncoder().matches(RAW_PASSWORD, stored)).isTrue();
    }

    /* ------------------------------ 删除 ------------------------------ */

    @Test
    @DisplayName("彻底删除会清理角色关联并踢下线")
    void deleteCompletelyCleansRolesAndTokens() {
        List<String> ids = List.of(ADMIN_ID);

        service.deleteCompletely(ids);

        verify(adminUserRepository).deleteByIds(ids);
        verify(userRoleRepository).deleteByUserIds(ids);
        verify(cache, times(1)).vagueDel(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.MANAGER, ADMIN_ID));
    }

    private AdminUser admin(String rawPassword, boolean enabled) {
        AdminUser adminUser = new AdminUser();
        adminUser.setId(ADMIN_ID);
        adminUser.setUsername(USERNAME);
        adminUser.setPassword(new BCryptPasswordEncoder().encode(rawPassword));
        adminUser.setStatus(enabled);
        return adminUser;
    }

    private AuthUser authUser() {
        AuthUser user = new AuthUser();
        user.setId(ADMIN_ID);
        user.setUsername(USERNAME);
        user.setRole(UserEnums.MANAGER);
        return user;
    }
}
