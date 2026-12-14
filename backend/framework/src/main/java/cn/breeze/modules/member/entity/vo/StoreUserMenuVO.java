package cn.breeze.modules.member.entity.vo;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * RoleMenuVO
 *
 * @author Chopper
 * @since 2020-11-24 11:45
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class StoreUserMenuVO implements Serializable {

    private String title;
    private String name;
    private String path;
    private Integer level;
    private String frontRoute;
    private String parentId;
    private Double sortOrder;
    private String permission;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = -7478870595109016162L;

    /**
     * 是否是超级管理员
     */
    private Boolean isSuper;

    public Boolean getSuper() {
        if (this.isSuper == null) {
            return false;
        }
        return isSuper;
    }
}
