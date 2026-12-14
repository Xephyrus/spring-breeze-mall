package cn.breeze.modules.member.entity.vo;

import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.StoreDepartment;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门VO
 *
 * @author Chopper
 * @since 2020-11-23 18:48
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class StoreDepartmentVO implements Serializable {

    private String storeId;
    private String title;
    private String parentId;
    private Double sortOrder;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private List<StoreDepartmentVO> children = new ArrayList<>();

    public StoreDepartmentVO() {}

    public StoreDepartmentVO(StoreDepartment storeDepartment) {
        MemberConvertMapper.INSTANCE.copyStoreDepartment(storeDepartment, this);
    }
}
