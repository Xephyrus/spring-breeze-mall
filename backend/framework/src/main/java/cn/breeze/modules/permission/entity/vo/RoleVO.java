package cn.breeze.modules.permission.entity.vo;

import cn.breeze.modules.permission.entity.dos.RoleMenu;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * RoleVO
 *
 * @author Chopper
 * @since 2020-11-22 17:42
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class RoleVO implements Serializable {

    private String name;
    private Boolean defaultRole;
    private String description;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = 8625345346785692513L;

    @Schema(description = "拥有权限")
    private List<RoleMenu> roleMenus;
}
