package cn.breeze.controller.seller.procurement;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.procurement.convert.ProcurementConvertMapper;
import cn.breeze.modules.procurement.entity.dos.DamageReport;
import cn.breeze.modules.procurement.entity.dto.DamageReportCreateDTO;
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
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端报损单接口
 * 提供报损单的创建、提交、审核、作废、完成等操作
 * @author Bulbasaur
 * @since 2025-12-18
 */
@RestController
@Tag(name = "店铺端,报损单接口")
@RequestMapping("/store/procurement/damage-report")
@RequiredArgsConstructor
public class DamageReportStoreController {

    private final DamageReportService damageReportService;
    private final DamageReportItemService damageReportItemService;

    @Operation(summary = "新建报损单")
    @PostMapping
    public ResultMessage<DamageReportVO> create(@RequestBody DamageReportCreateDTO dto) {
        return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toDamageReportVO(damageReportService.create(dto)));
    }

    @Operation(summary = "提交报损单")
    @Parameter(name = "id", description = "报损单ID", required = true)
    @PutMapping("/{id}/submit")
    public ResultMessage<DamageReportVO> submit(@PathVariable String id) {
        return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toDamageReportVO(damageReportService.submit(id)));
    }

    @Operation(summary = "审核通过")
    @Parameter(name = "id", description = "报损单ID", required = true)
    @PutMapping("/{id}/approve")
    public ResultMessage<DamageReportVO> approve(@PathVariable String id) {
        return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toDamageReportVO(damageReportService.approve(id)));
    }

    @Operation(summary = "审核驳回")
    @Parameter(name = "id", description = "报损单ID", required = true)
    @Parameter(name = "remark", description = "驳回备注", required = true)
    @PutMapping("/{id}/reject")
    public ResultMessage<DamageReportVO> reject(@PathVariable String id, @RequestParam String remark) {
        return ResultUtil.data(
                ProcurementConvertMapper.INSTANCE.toDamageReportVO(damageReportService.reject(id, remark)));
    }

    @Operation(summary = "作废报损单")
    @Parameter(name = "id", description = "报损单ID", required = true)
    @PutMapping("/{id}/cancel")
    public ResultMessage<DamageReportVO> cancel(@PathVariable String id) {
        return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toDamageReportVO(damageReportService.cancel(id)));
    }

    @Operation(summary = "完成报损并扣减库存")
    @Parameter(name = "id", description = "报损单ID", required = true)
    @PutMapping("/{id}/complete")
    public ResultMessage<DamageReportVO> complete(@PathVariable String id) {
        return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toDamageReportVO(damageReportService.complete(id)));
    }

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
            @RequestParam(required = false) String status,
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) Date endDate) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return ResultUtil.data(damageReportService
                .pageByCondition(page, storeId, status, startDate, endDate)
                .convert(ProcurementConvertMapper.INSTANCE::toDamageReportVO));
    }

    @Operation(summary = "报损单各状态数量")
    @GetMapping("/status-count")
    public ResultMessage<Map<String, Long>> statusCount(
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(required = false) Date endDate) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return ResultUtil.data(damageReportService.statusCount(storeId, startDate, endDate));
    }
}
