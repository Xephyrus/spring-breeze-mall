package cn.lili.modules.permission.entity.vo;

import cn.lili.modules.permission.convert.PermissionConvertMapper;
import cn.lili.modules.permission.entity.dos.Department;
import java.util.ArrayList;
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
public class DepartmentVO extends Department {

    private List<DepartmentVO> children = new ArrayList<>();

    public DepartmentVO() {}

    public DepartmentVO(Department department) {
        PermissionConvertMapper.INSTANCE.copyDepartment(department, this);
    }
}
