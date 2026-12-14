package cn.breeze.controller.manager.procurement;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.procurement.convert.ProcurementConvertMapper;
import cn.breeze.modules.procurement.entity.dos.ProcurementInbound;
import cn.breeze.modules.procurement.entity.params.ProcurementInboundSearchParams;
import cn.breeze.modules.procurement.entity.vos.ProcurementInboundItemVO;
import cn.breeze.modules.procurement.entity.vos.ProcurementInboundVO;
import cn.breeze.modules.procurement.service.ProcurementInboundItemService;
import cn.breeze.modules.procurement.service.ProcurementInboundService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端,采购入库接口
 * 提供入库单分页、详情与明细查询
 *
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Tag(name = "管理端,采购入库接口")
@RestController
@RequestMapping("/manager/procurement/inbound")
@RequiredArgsConstructor
public class ProcurementInboundManagerController {

    private final ProcurementInboundService procurementInboundService;
    private final ProcurementInboundItemService procurementInboundItemService;

    @Operation(summary = "入库单分页")
    @GetMapping
    public ResultMessage<IPage<ProcurementInboundVO>> page(ProcurementInboundSearchParams params) {
        return ResultUtil.data(procurementInboundService
                .page(params)
                .convert(ProcurementConvertMapper.INSTANCE::toProcurementInboundVO));
    }

    @Operation(summary = "入库单详情")
    @Parameter(name = "id", description = "入库单ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<ProcurementInboundVO> detail(@PathVariable String id) {
        return ResultUtil.data(
                ProcurementConvertMapper.INSTANCE.toProcurementInboundVO(procurementInboundService.getDetail(id)));
    }

    @Operation(summary = "入库单明细列表")
    @Parameter(name = "id", description = "入库单ID", required = true)
    @GetMapping("/{id}/items")
    public ResultMessage<List<ProcurementInboundItemVO>> items(@PathVariable String id) {
        ProcurementInbound inbound =
                OperationalJudgment.judgment(procurementInboundService.getById(id), o -> null, o -> o.getStoreId());
        return ResultUtil.data(procurementInboundItemService.listByInboundId(inbound.getId()).stream()
                .map(ProcurementConvertMapper.INSTANCE::toProcurementInboundItemVO)
                .collect(java.util.stream.Collectors.toList()));
    }
}
