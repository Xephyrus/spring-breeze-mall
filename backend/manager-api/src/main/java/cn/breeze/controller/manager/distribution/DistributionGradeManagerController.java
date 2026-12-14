package cn.breeze.controller.manager.distribution;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.distribution.convert.DistributionConvertMapper;
import cn.breeze.modules.distribution.entity.dos.DistributionGrade;
import cn.breeze.modules.distribution.entity.vos.DistributionGradeVO;
import cn.breeze.modules.distribution.service.DistributionGradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端,分销等级接口
 *
 * @author Bulbasaur
 * @since 2026-07-28
 */
@RestController
@Tag(name = "管理端,分销等级接口")
@RequestMapping("/manager/distribution/grade")
@RequiredArgsConstructor
public class DistributionGradeManagerController {

    private final DistributionGradeService distributionGradeService;

    @Operation(summary = "等级列表")
    @GetMapping
    public ResultMessage<List<DistributionGradeVO>> list() {
        return ResultUtil.data(distributionGradeService.listGrades().stream()
                .map(DistributionConvertMapper.INSTANCE::toDistributionGradeVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @PreventDuplicateSubmissions
    @Operation(summary = "批量保存等级")
    @PutMapping("/batch")
    public ResultMessage<Object> saveAll(@Valid @RequestBody List<DistributionGrade> grades) {
        distributionGradeService.saveAllGrades(grades);
        return ResultUtil.success();
    }

    @PreventDuplicateSubmissions
    @Operation(summary = "删除等级")
    @DeleteMapping("/{id}")
    public ResultMessage<Object> delete(@PathVariable String id) {
        distributionGradeService.deleteGrade(id);
        return ResultUtil.success();
    }
}
