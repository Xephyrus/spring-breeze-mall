package cn.breeze.controller.manager.distribution;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.context.ThreadContextHolder;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.distribution.convert.DistributionConvertMapper;
import cn.breeze.modules.distribution.entity.vos.DistributionCashSearchParams;
import cn.breeze.modules.distribution.entity.vos.DistributionCashVO;
import cn.breeze.modules.distribution.service.DistributionCashService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,分销佣金管理接口
 *
 * @author pikachu
 * @since 2020-03-14 23:04:56
 */
@RestController
@Tag(name = "管理端,分销佣金管理接口")
@RequestMapping("/manager/distribution/cash")
@RequiredArgsConstructor
@Validated
public class DistributionCashManagerController {

    private final DistributionCashService distributorCashService;

    @Operation(summary = "通过id获取分销佣金详情")
    @GetMapping("/get/{id}")
    public ResultMessage<DistributionCashVO> get(
            @Parameter(description = "分销佣金ID", required = true) @PathVariable String id) {
        return ResultUtil.data(
                DistributionConvertMapper.INSTANCE.toDistributionCashVO(distributorCashService.getById(id)));
    }

    @Operation(summary = "分页获取")
    @GetMapping("/getByPage")
    public ResultMessage<IPage<DistributionCashVO>> getByPage(
            DistributionCashSearchParams distributionCashSearchParams) {

        return ResultUtil.data(distributorCashService
                .getDistributionCash(distributionCashSearchParams)
                .convert(DistributionConvertMapper.INSTANCE::toDistributionCashVO));
    }

    @PreventDuplicateSubmissions
    @Operation(summary = "审核")
    @PostMapping("/audit/{id}")
    public ResultMessage<DistributionCashVO> audit(
            @Parameter(description = "分销佣金ID", required = true) @PathVariable String id,
            @Parameter(description = "处理结果", required = true) @NotNull String result) {
        return ResultUtil.data(
                DistributionConvertMapper.INSTANCE.toDistributionCashVO(distributorCashService.audit(id, result)));
    }

    @Operation(summary = "查询分销提现导出列表")
    @GetMapping("/queryExport")
    public void queryExport(DistributionCashSearchParams distributionCashSearchParams) {
        HttpServletResponse response = ThreadContextHolder.getHttpResponse();
        distributorCashService.queryExport(response, distributionCashSearchParams);
    }
}
