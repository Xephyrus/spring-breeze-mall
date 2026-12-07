package cn.lili.controller.seller.procurement;

import cn.lili.common.enums.ResultUtil;
import cn.lili.common.security.OperationalJudgment;
import cn.lili.common.vo.ResultMessage;
import cn.lili.modules.procurement.convert.ProcurementConvertMapper;
import cn.lili.modules.procurement.entity.dos.ProcurementInbound;
import cn.lili.modules.procurement.entity.dos.ProcurementInboundItem;
import cn.lili.modules.procurement.entity.dto.ProcurementInboundCreateDTO;
import cn.lili.modules.procurement.entity.params.ProcurementInboundSearchParams;
import cn.lili.modules.procurement.entity.vos.ProcurementInboundItemVO;
import cn.lili.modules.procurement.entity.vos.ProcurementInboundVO;
import cn.lili.modules.procurement.service.ProcurementInboundItemService;
import cn.lili.modules.procurement.service.ProcurementInboundService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端采购入库接口
 * 支持创建入库单、分页与详情查询
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Tag(name = "店铺端,采购入库接口")
@RestController
@RequestMapping("/store/procurement/inbound")
@RequiredArgsConstructor
public class ProcurementInboundStoreController {

    private final ProcurementInboundService procurementInboundService;
    private final ProcurementInboundItemService procurementInboundItemService;

    @Operation(summary = "创建入库单")
    @PostMapping
    public ResultMessage<ProcurementInboundVO> create(@RequestBody ProcurementInboundCreateDTO dto) {
        return ResultUtil.data(
                ProcurementConvertMapper.INSTANCE.toProcurementInboundVO(procurementInboundService.createInbound(dto)));
    }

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
        return ResultUtil.data(procurementInboundItemService
                .list(Wrappers.<ProcurementInboundItem>lambdaQuery()
                        .eq(ProcurementInboundItem::getInboundId, inbound.getId()))
                .stream()
                .map(ProcurementConvertMapper.INSTANCE::toProcurementInboundItemVO)
                .collect(java.util.stream.Collectors.toList()));
    }
}
