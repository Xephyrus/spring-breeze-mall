package cn.breeze.modules.member.entity.vo;

import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.StoreMenu;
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
public class StoreMenuVO implements Serializable {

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
    private List<StoreMenuVO> children = new ArrayList<>();

    public StoreMenuVO() {}

    public StoreMenuVO(StoreMenu storeMenu) {
        MemberConvertMapper.INSTANCE.copyStoreMenu(storeMenu, this);
    }

    public List<StoreMenuVO> getChildren() {
        if (children != null) {
            children.sort(new Comparator<StoreMenuVO>() {
                @Override
                public int compare(StoreMenuVO o1, StoreMenuVO o2) {
                    return o1.getSortOrder().compareTo(o2.getSortOrder());
                }
            });
            return children;
        }
        return null;
    }
}
