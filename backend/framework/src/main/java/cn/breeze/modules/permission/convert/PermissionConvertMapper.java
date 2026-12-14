package cn.breeze.modules.permission.convert;

import cn.breeze.modules.permission.entity.dos.AdminUser;
import cn.breeze.modules.permission.entity.dos.Department;
import cn.breeze.modules.permission.entity.dos.DepartmentRole;
import cn.breeze.modules.permission.entity.dos.Menu;
import cn.breeze.modules.permission.entity.dos.Role;
import cn.breeze.modules.permission.entity.dos.RoleMenu;
import cn.breeze.modules.permission.entity.dos.SystemLog;
import cn.breeze.modules.permission.entity.dos.UserRole;
import cn.breeze.modules.permission.entity.dto.AdminUserDTO;
import cn.breeze.modules.permission.entity.vo.AdminUserVO;
import cn.breeze.modules.permission.entity.vo.DepartmentRoleVO;
import cn.breeze.modules.permission.entity.vo.DepartmentVO;
import cn.breeze.modules.permission.entity.vo.MenuVO;
import cn.breeze.modules.permission.entity.vo.RoleMenuVO;
import cn.breeze.modules.permission.entity.vo.RoleVO;
import cn.breeze.modules.permission.entity.vo.SystemLogVO;
import cn.breeze.modules.permission.entity.vo.UserRoleVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 权限域转换：管理员/部门/菜单/系统日志
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝；
 * 视图/DTO 由业务补充的字段不参与映射，故用 {@code unmappedTargetPolicy = IGNORE}。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PermissionConvertMapper {

    /** 静态实例 */
    PermissionConvertMapper INSTANCE = Mappers.getMapper(PermissionConvertMapper.class);

    /**
     * 管理员 → 管理员视图。
     *
     * @param user   管理员
     * @param target 目标视图
     */
    void copyAdminUser(AdminUser user, @MappingTarget AdminUserVO target);

    /**
     * 管理员参数 → 管理员实体。
     *
     * @param dto    管理员参数
     * @param target 目标实体
     */
    void applyAdminUserDTO(AdminUserDTO dto, @MappingTarget AdminUser target);

    /**
     * 部门 → 部门视图。
     *
     * @param department 部门
     * @param target     目标视图
     */
    void copyDepartment(Department department, @MappingTarget DepartmentVO target);

    /**
     * 菜单 → 菜单视图。
     *
     * @param menu   菜单
     * @param target 目标视图
     */
    void copyMenu(Menu menu, @MappingTarget MenuVO target);

    /**
     * 系统日志 → 日志视图。
     *
     * @param entity 日志实体
     * @param target 目标视图
     */
    void copySystemLog(SystemLog entity, @MappingTarget SystemLogVO target);

    /**
     * 日志视图 → 日志实体。
     *
     * @param vo     日志视图
     * @param target 目标实体
     */
    void toSystemLog(SystemLogVO vo, @MappingTarget SystemLog target);
    /**
     * 部门视图 → 部门实体（构建树时复用原有构造器）。
     *
     * @param vo 部门视图
     * @return 部门实体
     */
    Department toDepartment(DepartmentVO vo);
    /**
     * 菜单实体 → 菜单视图。
     *
     * @param menu 菜单实体
     * @return 菜单视图
     */
    MenuVO toMenuVO(Menu menu);

    /**
     * 角色实体 → 角色视图。
     *
     * @param role 角色实体
     * @return 角色视图
     */
    RoleVO toRoleVO(Role role);
    /**
     * 部门角色关联 → 视图。
     *
     * @param departmentRole 关联
     * @return 视图
     */
    DepartmentRoleVO toDepartmentRoleVO(DepartmentRole departmentRole);
    /**
     * 部门实体 → 视图。
     *
     * @param department 部门实体
     * @return 部门视图
     */
    DepartmentVO toDepartmentVO(Department department);
    /**
     * 店铺部门角色关联 → 视图。
     *
     * @param role 店铺部门角色
     * @return 视图
     */
    DepartmentRoleVO toStoreDepartmentRoleVO(cn.breeze.modules.member.entity.dos.StoreDepartmentRole role);
    /**
     * 角色菜单关联 → 视图。
     *
     * @param rm 关联
     * @return 视图
     */
    RoleMenuVO toRoleMenuVO(RoleMenu rm);

    /**
     * 用户角色关联 → 视图。
     *
     * @param ur 关联
     * @return 视图
     */
    UserRoleVO toUserRoleVO(UserRole ur);
}
