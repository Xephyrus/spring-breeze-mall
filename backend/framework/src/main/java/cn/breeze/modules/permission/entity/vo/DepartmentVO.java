package cn.breeze.modules.permission.entity.vo;

import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.dos.Department;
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
public class DepartmentVO implements Serializable {

    private String title;
    private String parentId;
    private Double sortOrder;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private List<DepartmentVO> children = new ArrayList<>();

    public DepartmentVO() {}

    public DepartmentVO(Department department) {
        PermissionConvertMapper.INSTANCE.copyDepartment(department, this);
    }
}
