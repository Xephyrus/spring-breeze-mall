package cn.breeze.controller.manager.procurement;

import cn.breeze.common.context.ThreadContextHolder;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.procurement.convert.ProcurementConvertMapper;
import cn.breeze.modules.procurement.entity.dos.InventoryCount;
import cn.breeze.modules.procurement.entity.dos.InventoryCountItem;
import cn.breeze.modules.procurement.entity.vos.InventoryCountItemVO;
import cn.breeze.modules.procurement.entity.vos.InventoryCountVO;
import cn.breeze.modules.procurement.service.InventoryCountItemService;
import cn.breeze.modules.procurement.service.InventoryCountService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端,盘点单接口
 * 提供盘点单分页、详情、明细分页与下载
 *
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Tag(name = "管理端,盘点单接口")
@RestController
@RequestMapping("/manager/procurement/inventory-count")
@RequiredArgsConstructor
public class InventoryCountManagerController {

    private final InventoryCountService inventoryCountService;
    private final InventoryCountItemService inventoryCountItemService;

    @Operation(summary = "盘点单分页列表")
    @GetMapping("/page")
    public ResultMessage<IPage<InventoryCountVO>> page(PageVO pageVO) {
        return ResultUtil.data(
                inventoryCountService.page(pageVO).convert(ProcurementConvertMapper.INSTANCE::toInventoryCountVO));
    }

    @Operation(summary = "获取盘点单详情")
    @Parameter(name = "id", description = "盘点单ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<InventoryCountVO> get(@PathVariable String id) {
        return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toInventoryCountVO(
                OperationalJudgment.judgment(inventoryCountService.getById(id), o -> null, o -> o.getStoreId())));
    }

    @Operation(summary = "分页查看盘点单明细")
    @Parameter(name = "id", description = "盘点单ID", required = true)
    @GetMapping("/{id}/items/page")
    public ResultMessage<IPage<InventoryCountItemVO>> itemsPage(
            @PathVariable String id, PageVO pageVO, @RequestParam(required = false) String goodsName) {
        InventoryCount count =
                OperationalJudgment.judgment(inventoryCountService.getById(id), o -> null, o -> o.getStoreId());
        Page<InventoryCountItem> page = new Page<>(pageVO.getPageNumber(), pageVO.getPageSize());
        return ResultUtil.data(inventoryCountItemService
                .pageByCountId(count.getId(), page, goodsName)
                .convert(ProcurementConvertMapper.INSTANCE::toInventoryCountItemVO));
    }

    @Operation(summary = "下载盘点单明细")
    @Parameter(name = "id", description = "盘点单ID", required = true)
    @GetMapping("/{id}/download")
    public ResultMessage<List<InventoryCountItemVO>> download(@PathVariable String id) {
        InventoryCount count =
                OperationalJudgment.judgment(inventoryCountService.getById(id), o -> null, o -> o.getStoreId());
        return ResultUtil.data(inventoryCountItemService.listByCountId(count.getId()).stream()
                .map(ProcurementConvertMapper.INSTANCE::toInventoryCountItemVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(summary = "导出盘点单明细 Excel")
    @Parameter(name = "id", description = "盘点单ID", required = true)
    @GetMapping("/{id}/export")
    public void export(@PathVariable String id) {
        InventoryCount count =
                OperationalJudgment.judgment(inventoryCountService.getById(id), o -> null, o -> o.getStoreId());
        inventoryCountItemService.exportExcel(count.getId(), count.getSn(), ThreadContextHolder.getHttpResponse());
    }
}
