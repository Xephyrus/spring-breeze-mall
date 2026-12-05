package cn.lili.modules.member.entity.vo;

import cn.lili.modules.member.convert.MemberConvertMapper;
import cn.lili.modules.member.entity.dos.Clerk;
import cn.lili.modules.member.entity.dos.StoreMenu;
import cn.lili.modules.member.entity.dos.StoreRole;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 管理员VO
 *
 * @author Chopper
 * @since 2020-11-22 09:17
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ClerkVO extends Clerk {

    private static final long serialVersionUID = -2378384199695839312L;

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
