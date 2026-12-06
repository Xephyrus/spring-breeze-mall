package cn.lili.modules.permission.entity.vo;

import cn.lili.modules.permission.convert.PermissionConvertMapper;
import cn.lili.modules.permission.entity.dos.AdminUser;
import cn.lili.modules.permission.entity.dos.Menu;
import cn.lili.modules.permission.entity.dos.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理员视图。
 *
 * <p>**不再继承 {@code AdminUser} 实体**：实体带 `password`（BCrypt 哈希），
 * 继承会让管理端用户列表/详情把它一起序列化出去。这里只列展示字段，密码在类型上不存在。
 *
 * @author Chopper
 * @since 2020-11-22 09:17
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class AdminUserVO implements Serializable {

    private static final long serialVersionUID = -2378384199695839312L;

    @Schema(description = "唯一标识")
    private String id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickName;

    @Schema(description = "手机")
    private String mobile;

    @Schema(description = "邮件")
    private String email;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "是否超级管理员")
    private Boolean isSuper;

    @Schema(description = "状态")
    private Boolean status;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "部门ID")
    private String departmentId;

    @Schema(description = "角色ID")
    private String roleIds;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "所属部门名称")
    private String departmentTitle;

    @Schema(description = "用户拥有角色")
    private List<Role> roles;

    @Schema(description = "用户拥有的权限")
    private List<Menu> menus;

    public AdminUserVO() {}

    public AdminUserVO(AdminUser user) {
        PermissionConvertMapper.INSTANCE.copyAdminUser(user, this);
    }
}
