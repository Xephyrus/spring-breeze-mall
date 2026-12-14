package cn.breeze.controller.manager.permission;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.dos.Department;
import cn.breeze.modules.permission.entity.vo.DepartmentVO;
import cn.breeze.modules.permission.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,部门管理接口
 *
 * @author Chopper
 * @since 2020/11/22 12:06
 */
@RestController
@Tag(name = "管理端,部门管理接口")
@RequestMapping("/manager/permission/department")
@RequiredArgsConstructor
public class DepartmentManagerController {
    private final DepartmentService departmentService;

    @Operation(description = "查看部门详情")
    @Parameter(name = "id", description = "部门ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<DepartmentVO> get(@PathVariable String id) {
        Department department = departmentService.getById(id);
        return ResultUtil.data(PermissionConvertMapper.INSTANCE.toDepartmentVO(department));
    }

    @Operation(description = "获取树状结构")
    @Parameter(name = "entity", description = "部门查询参数", required = false)
    @Parameter(name = "searchVo", description = "分页参数", required = false)
    @GetMapping
    public ResultMessage<List<DepartmentVO>> getByPage(Department entity, SearchVO searchVo) {
        return ResultUtil.data(departmentService.tree(entity, searchVo));
    }

    @PostMapping
    @Operation(description = "新增部门")
    @Parameter(name = "department", description = "部门参数", required = true)
    public ResultMessage<DepartmentVO> save(@Validated Department department) {
        departmentService.save(department);
        return ResultUtil.data(PermissionConvertMapper.INSTANCE.toDepartmentVO(department));
    }

    @PutMapping("/{id}")
    @Operation(description = "更新部门")
    @Parameter(name = "id", description = "部门ID", required = true)
    @Parameter(name = "department", description = "部门参数", required = true)
    public ResultMessage<DepartmentVO> update(@PathVariable String id, @Validated Department department) {
        departmentService.updateById(department);
        return ResultUtil.data(PermissionConvertMapper.INSTANCE.toDepartmentVO(department));
    }

    @DeleteMapping("/{ids}")
    @Operation(description = "删除部门")
    @Parameter(name = "ids", description = "部门ID列表", required = true)
    public ResultMessage<Object> delAllByIds(@PathVariable List<String> ids) {
        departmentService.deleteByIds(ids);
        return ResultUtil.success();
    }
}
