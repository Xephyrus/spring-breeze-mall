package cn.lili.modules.member.entity.vo;

import cn.lili.modules.member.convert.MemberConvertMapper;
import cn.lili.modules.member.entity.dos.Clerk;
import cn.lili.modules.member.entity.dos.StoreMenu;
import cn.lili.modules.member.entity.dos.StoreRole;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 店员视图。
 *
 * <p>**不再继承 {@code Clerk} 实体**：出参用独立类型，实体加字段不会顺带进响应。
 *
 * @author Chopper
 * @since 2020-11-22 09:17
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClerkVO implements Serializable {

    private static final long serialVersionUID = -2378384199695839312L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "店员名称")
    private String clerkName;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "部门ID")
    private String departmentId;

    @Schema(description = "角色ID")
    private String roleIds;

    @Schema(description = "是否店长")
    private Boolean shopkeeper;

    @Schema(description = "是否超级管理员")
    private Boolean isSuper;

    @Schema(description = "状态")
    private Boolean status;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "所属部门名称")
    private String departmentTitle;

    @Schema(description = "用户拥有角色")
    private List<StoreRole> roles;

    @Schema(description = "用户拥有的权限")
    private List<StoreMenu> menus;

    public ClerkVO(Clerk clerk) {
        MemberConvertMapper.INSTANCE.copyClerk(clerk, this);
    }
}
