package cn.breeze.modules.procurement.serviceimpl;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.finance.export.FinanceExportHelper;
import cn.breeze.modules.procurement.entity.dos.InventoryCountItem;
import cn.breeze.modules.procurement.repository.InventoryCountRepository;
import cn.breeze.modules.procurement.service.InventoryCountItemService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 盘点单明细业务实现
 * 提供按盘点单ID分页及列表查询
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Service
@RequiredArgsConstructor
public class InventoryCountItemServiceImpl implements InventoryCountItemService {

    private final InventoryCountRepository inventoryCountRepository;

    @Override
    public IPage<InventoryCountItem> pageByCountId(String countId, Page<InventoryCountItem> page, String goodsName) {
        return inventoryCountRepository.pageItemsByCountId(page, countId, goodsName);
    }

    @Override
    public List<InventoryCountItem> listByCountId(String countId) {
        return inventoryCountRepository.listItemsByCountId(countId);
    }

    @Override
    public void exportExcel(String countId, String sn, HttpServletResponse response) {
        List<InventoryCountItem> items = listByCountId(countId);
        FinanceExportHelper.checkRowLimit(items.size());
        List<String> headers = List.of("商品名称", "规格", "SKU ID", "上架状态", "库存数量");
        List<List<Object>> rows = new ArrayList<>();
        for (InventoryCountItem item : items) {
            List<Object> row = new ArrayList<>();
            row.add(item.getGoodsName() == null ? "" : item.getGoodsName());
            row.add(item.getSkuName() == null ? "" : item.getSkuName());
            row.add(item.getSkuId() == null ? "" : item.getSkuId());
            row.add(marketEnableText(item.getMarketEnable()));
            row.add(item.getQuantity() == null ? 0 : item.getQuantity());
            rows.add(row);
        }
        String fileName = "盘点单_" + (Strings.isNotEmpty(sn) ? sn : countId);
        FinanceExportHelper.writeExcel(
                response, fileName, writer -> FinanceExportHelper.writeSheet(writer, "盘点明细", headers, rows));
    }

    private String marketEnableText(String marketEnable) {
        if ("UPPER".equals(marketEnable)) {
            return "上架";
        }
        if ("DOWN".equals(marketEnable)) {
            return "下架";
        }
        return marketEnable == null ? "" : marketEnable;
    }
}
