package cn.breeze.controller.manager.procurement;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.procurement.convert.ProcurementConvertMapper;
import cn.breeze.modules.procurement.entity.dos.DamageReport;
import cn.breeze.modules.procurement.entity.vos.DamageReportItemVO;
import cn.breeze.modules.procurement.entity.vos.DamageReportVO;
import cn.breeze.modules.procurement.service.DamageReportItemService;
import cn.breeze.modules.procurement.service.DamageReportService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端,报损单接口
 * 提供报损单分页、详情与明细查询
 *
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Tag(name = "管理端,报损单接口")
@RestController
@RequestMapping("/manager/procurement/damage-report")
@RequiredArgsConstructor
public class DamageReportManagerController {

    private final DamageReportService damageReportService;
    private final DamageReportItemService damageReportItemService;

    @Operation(summary = "获取报损单详情")
    @Parameter(name = "id", description = "报损单ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<DamageReportVO> get(@PathVariable String id) {
        return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toDamageReportVO(
                OperationalJudgment.judgment(damageReportService.getById(id), o -> null, o -> o.getStoreId())));
    }

    @Operation(summary = "获取报损单明细")
    @Parameter(name = "id", description = "报损单ID", required = true)
    @GetMapping("/{id}/items")
    public ResultMessage<List<DamageReportItemVO>> items(@PathVariable String id) {
        DamageReport report =
                OperationalJudgment.judgment(damageReportService.getById(id), o -> null, o -> o.getStoreId());
        return ResultUtil.data(damageReportItemService.listByReportId(report.getId()).stream()
                .map(ProcurementConvertMapper.INSTANCE::toDamageReportItemVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(summary = "分页查询报损单")
    @GetMapping("/page")
    public ResultMessage<IPage<DamageReportVO>> page(
            PageVO page,
            @RequestParam(required = false) String storeId,
            @RequestParam(required = false) String status,
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) Date endDate) {
        return ResultUtil.data(damageReportService
                .pageByCondition(page, storeId, status, startDate, endDate)
                .convert(ProcurementConvertMapper.INSTANCE::toDamageReportVO));
    }
}
