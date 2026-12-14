package cn.breeze.modules.permission.entity.vo;

import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.dos.Menu;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单VO 展示模型
 *
 * @author Chopper
 * @since 2020/11/20 15:38
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MenuVO implements Serializable {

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

    @Schema(description = "子菜单")
    private List<MenuVO> children = new ArrayList<>();

    public MenuVO() {}

    public MenuVO(Menu menu) {
        PermissionConvertMapper.INSTANCE.copyMenu(menu, this);
    }

    public List<MenuVO> getChildren() {
        if (children != null) {
            children.sort(new Comparator<MenuVO>() {
                @Override
                public int compare(MenuVO o1, MenuVO o2) {
                    return o1.getSortOrder().compareTo(o2.getSortOrder());
                }
            });
            return children;
        }
        return null;
    }
}
