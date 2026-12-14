package cn.breeze.modules.system.entity.vo;

import cn.breeze.modules.system.convert.SystemConvertMapper;
import cn.breeze.modules.system.entity.dos.Region;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 地区VO
 *
 * @author Chopper
 * @since 2021-02-08 09:49
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class RegionVO implements Serializable {

    private String parentId;
    private String adCode;
    private String cityCode;
    private String center;
    private String level;
    private String name;
    private String path;
    private Integer orderNum;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    /**
     * 子信息
     */
    private List<RegionVO> children;

    public RegionVO(Region region) {
        SystemConvertMapper.INSTANCE.copyRegion(region, this);
        this.children = new ArrayList<>();
    }
}
