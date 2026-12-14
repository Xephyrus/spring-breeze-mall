package cn.breeze.controller.seller.permission;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.StoreDepartment;
import cn.breeze.modules.member.entity.vo.StoreDepartmentVO;
import cn.breeze.modules.member.service.StoreDepartmentService;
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
@Tag(name = "店铺端,部门管理接口")
@RequestMapping("/store/department")
@RequiredArgsConstructor
public class StoreDepartmentController {
    private final StoreDepartmentService storeDepartmentService;

    @GetMapping("/{id}")
    @Operation(description = "查看部门详情")
    @Parameter(name = "id", description = "部门ID", required = true)
    public ResultMessage<StoreDepartmentVO> get(@PathVariable String id) {
        // 部门详情必须校验归属：只按 id 查会让任意店铺读到别家的部门结构（storeId / 名称 / 层级）
        StoreDepartment storeDepartment =
                OperationalJudgment.judgment(storeDepartmentService.getById(id), o -> null, o -> o.getStoreId());
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toStoreDepartmentVO(storeDepartment));
    }

    @GetMapping
    @Operation(description = "获取树状结构")
    public ResultMessage<List<StoreDepartmentVO>> getByPage(StoreDepartment entity, SearchVO searchVo) {
        entity.setStoreId(UserContext.getCurrentUser().getStoreId());
        return ResultUtil.data(storeDepartmentService.tree(entity, searchVo));
    }

    @PostMapping
    @Operation(description = "新增部门")
    @Parameter(name = "storeDepartment", description = "部门信息", required = true)
    public ResultMessage<StoreDepartmentVO> save(@Validated StoreDepartment storeDepartment) {
        storeDepartment.setStoreId(UserContext.getCurrentUser().getStoreId());
        storeDepartmentService.save(storeDepartment);
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toStoreDepartmentVO(storeDepartment));
    }

    @PutMapping("/{id}")
    @Operation(description = "更新部门")
    @Parameter(name = "id", description = "部门ID", required = true)
    public ResultMessage<StoreDepartmentVO> update(@PathVariable String id, StoreDepartment storeDepartment) {
        storeDepartment.setId(id);
        // 请求体里的 storeId 不可信：不覆盖的话可以把部门改到别的店铺名下
        // （服务层只校验「原部门属于我」，不校验新 storeId）
        storeDepartment.setStoreId(UserContext.getCurrentUser().getStoreId());
        storeDepartmentService.update(storeDepartment);
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toStoreDepartmentVO(storeDepartment));
    }

    @DeleteMapping("/{ids}")
    @Operation(description = "删除部门")
    @Parameter(name = "ids", description = "部门ID列表", required = true)
    public ResultMessage<Object> delAllByIds(@PathVariable List<String> ids) {
        storeDepartmentService.deleteByIds(ids);
        return ResultUtil.success();
    }
}
