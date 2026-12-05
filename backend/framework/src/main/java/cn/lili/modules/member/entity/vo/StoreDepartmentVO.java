package cn.lili.modules.member.entity.vo;

import cn.lili.modules.member.convert.MemberConvertMapper;
import cn.lili.modules.member.entity.dos.StoreDepartment;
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
public class StoreDepartmentVO extends StoreDepartment {

    private List<StoreDepartmentVO> children = new ArrayList<>();

    public StoreDepartmentVO() {}

    public StoreDepartmentVO(StoreDepartment storeDepartment) {
        MemberConvertMapper.INSTANCE.copyStoreDepartment(storeDepartment, this);
    }
}
