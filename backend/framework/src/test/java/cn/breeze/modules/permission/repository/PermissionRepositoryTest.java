package cn.breeze.modules.permission.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.permission.entity.dos.AdminUser;
import cn.breeze.modules.permission.entity.dos.DepartmentRole;
import cn.breeze.modules.permission.entity.dos.Role;
import cn.breeze.modules.permission.entity.dos.RoleMenu;
import cn.breeze.modules.permission.entity.dos.UserRole;
import cn.breeze.modules.permission.mapper.AdminUserMapper;
import cn.breeze.modules.permission.mapper.DepartmentRoleMapper;
import cn.breeze.modules.permission.mapper.RoleMapper;
import cn.breeze.modules.permission.mapper.RoleMenuMapper;
import cn.breeze.modules.permission.mapper.UserRoleMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 权限域关联表的条件断言。
 *
 * <p>删除角色前的两道占用校验（部门占用、管理员占用）如果条件写错，会变成---
 * 有部门还在用时角色被删，部门失去权限且无提示；或管理员还挂着角色时角色被删，
 * 该管理员登录后菜单一片空白。所以这里断言的是**关联列与参数值**。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class PermissionRepositoryTest {

    private final RoleMapper roleMapper = mock(RoleMapper.class);
    private final RoleMenuMapper roleMenuMapper = mock(RoleMenuMapper.class);
    private final DepartmentRoleMapper departmentRoleMapper = mock(DepartmentRoleMapper.class);
    private final UserRoleMapper userRoleMapper = mock(UserRoleMapper.class);
    private final AdminUserMapper adminUserMapper = mock(AdminUserMapper.class);

    private final RoleRepository roleRepository = new RoleRepository(roleMapper);
    private final RoleMenuRepository roleMenuRepository = new RoleMenuRepository(roleMenuMapper);
    private final DepartmentRoleRepository departmentRoleRepository =
            new DepartmentRoleRepository(departmentRoleMapper);
    private final UserRoleRepository userRoleRepository = new UserRoleRepository(userRoleMapper);
    private final AdminUserRepository adminUserRepository = new AdminUserRepository(adminUserMapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Role.class);
        TableInfoHelper.initTableInfo(assistant, RoleMenu.class);
        TableInfoHelper.initTableInfo(assistant, DepartmentRole.class);
        TableInfoHelper.initTableInfo(assistant, UserRole.class);
        TableInfoHelper.initTableInfo(assistant, AdminUser.class);
    }

    /** 默认角色按 `default_role = true` 查（新增管理员时自动继承）。 */
    @Test
    void findDefaultsFiltersByDefaultFlag() {
        when(roleMapper.selectList(any())).thenReturn(List.of());

        roleRepository.findDefaults();

        AbstractWrapper<Role, ?, ?> wrapper = capturedSelectList(roleMapper);
        assertThat(wrapper.getSqlSegment()).contains("default_role");
    }

    /**
     * 删除角色前的「部门占用」校验必须按 role_id 而且是 IN 语义。
     *
     * <p>参数传进来是一批角色；只按第一个角色校验会放过其余被占用的角色。
     */
    @Test
    void departmentRoleCountChecksAllRoleIds() {
        when(departmentRoleMapper.selectCount(any())).thenReturn(2L);

        long count = departmentRoleRepository.countByRoleIds(List.of("R1", "R2"));

        assertThat(count).isEqualTo(2L);
        AbstractWrapper<DepartmentRole, ?, ?> wrapper = captured(departmentRoleMapper, false);
        assertThat(wrapper.getSqlSegment()).contains("role_id").contains("IN");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("R1", "R2");
    }

    /** 「管理员占用」校验同理，且必须落在 user_role 表（不是 admin_user）。 */
    @Test
    void userRoleCountChecksAllRoleIds() {
        when(userRoleMapper.selectCount(any())).thenReturn(1L);

        assertThat(userRoleRepository.countByRoleIds(List.of("R1", "R2"))).isEqualTo(1L);

        AbstractWrapper<UserRole, ?, ?> wrapper = captured(userRoleMapper, false);
        assertThat(wrapper.getSqlSegment()).contains("role_id").contains("IN");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("R1", "R2");
    }

    /** 删除角色后清理菜单关联：按 role_id 批量删，不是只删一个。 */
    @Test
    void deleteRoleMenuByRoleIdsUsesIn() {
        when(roleMenuMapper.delete(any())).thenReturn(3);

        assertThat(roleMenuRepository.deleteByRoleIds(List.of("R1", "R2"))).isEqualTo(3);

        AbstractWrapper<RoleMenu, ?, ?> wrapper = captured(roleMenuMapper, true);
        assertThat(wrapper.getSqlSegment()).contains("role_id").contains("IN");
    }

    /** 删除菜单前的占用校验按 menu_id 查 role_menu（不是按 role_id）。 */
    @Test
    void roleMenuCountUsesMenuId() {
        when(roleMenuMapper.selectCount(any())).thenReturn(1L);

        assertThat(roleMenuRepository.countByMenuIds(List.of("M1", "M2"))).isEqualTo(1L);

        AbstractWrapper<RoleMenu, ?, ?> wrapper = captured(roleMenuMapper, false);
        assertThat(wrapper.getSqlSegment()).contains("menu_id").doesNotContain("role_id");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("M1", "M2");
    }

    /** 删除部门前校验部门下是否还有管理员（按 department_id）。 */
    @Test
    void adminUserCountUsesDepartmentId() {
        when(adminUserMapper.selectCount(any())).thenReturn(1L);

        assertThat(adminUserRepository.countByDepartmentIds(List.of("D1"))).isEqualTo(1L);

        AbstractWrapper<AdminUser, ?, ?> wrapper = captured(adminUserMapper, false);
        assertThat(wrapper.getSqlSegment()).contains("department_id");
    }

    /** 空集合不生成 `IN ()` 这类无效 SQL。 */
    @Test
    void emptyCollectionsSkipSql() {
        assertThat(roleMenuRepository.deleteByRoleIds(List.of())).isZero();
        assertThat(departmentRoleRepository.countByRoleIds(List.of())).isZero();
        assertThat(userRoleRepository.countByRoleIds(List.of())).isZero();
        assertThat(adminUserRepository.countByDepartmentIds(List.of())).isZero();
    }

    @SuppressWarnings("unchecked")
    private <T> AbstractWrapper<T, ?, ?> capturedSelectList(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper) {
        ArgumentCaptor<Wrapper<T>> captor =
                (ArgumentCaptor<Wrapper<T>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectList(captor.capture());
        return (AbstractWrapper<T, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private <T> AbstractWrapper<T, ?, ?> captured(
            com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper, boolean isDelete) {
        ArgumentCaptor<Wrapper<T>> captor =
                (ArgumentCaptor<Wrapper<T>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        if (isDelete) {
            verify(mapper).delete(captor.capture());
        } else {
            verify(mapper, org.mockito.Mockito.atLeastOnce()).selectCount(captor.capture());
        }
        return (AbstractWrapper<T, ?, ?>) captor.getValue();
    }
}
