package cn.breeze.modules.procurement.serviceimpl;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.procurement.entity.dos.DamageReportItem;
import cn.breeze.modules.procurement.repository.DamageReportRepository;
import cn.breeze.modules.procurement.service.DamageReportItemService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 报损单明细业务实现
 * 提供按报损单ID查询明细
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Service
@RequiredArgsConstructor
public class DamageReportItemServiceImpl implements DamageReportItemService {

    private final GoodsSkuService goodsSkuService;

    private final DamageReportRepository damageReportRepository;

    @Override
    public boolean saveBatch(List<DamageReportItem> items) {
        return damageReportRepository.saveItems(items);
    }

    @Override
    public List<DamageReportItem> listByReportId(String reportId) {
        List<DamageReportItem> items = damageReportRepository.listItemsByReportId(reportId);
        items.forEach(this::fillGoodsNameIfMissing);
        return items;
    }

    private void fillGoodsNameIfMissing(DamageReportItem item) {
        if (Strings.isNotEmpty(item.getGoodsName()) || Strings.isEmpty(item.getSkuId())) {
            return;
        }
        GoodsSku sku = goodsSkuService.getGoodsSkuByIdFromCache(item.getSkuId());
        if (sku != null) {
            item.setGoodsName(sku.getGoodsName());
        }
    }
}
