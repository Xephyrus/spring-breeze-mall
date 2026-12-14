package cn.breeze.modules.procurement.serviceimpl;

import cn.breeze.modules.procurement.entity.dos.ProcurementOrderItem;
import cn.breeze.modules.procurement.service.ProcurementOrderItemService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 采购单明细业务实现
 * 提供采购明细的批量保存与初始化
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Service
@lombok.RequiredArgsConstructor
public class ProcurementOrderItemServiceImpl implements ProcurementOrderItemService {

    private final cn.breeze.modules.procurement.repository.ProcurementOrderItemRepository
            procurementOrderItemRepository;

    @Override
    public List<ProcurementOrderItem> listByOrderId(String orderId) {
        return procurementOrderItemRepository.listByOrderId(orderId);
    }

    @Override
    public List<ProcurementOrderItem> listByGoodsName(String goodsName) {
        return procurementOrderItemRepository.listByGoodsName(goodsName);
    }

    @Override
    public boolean updateById(ProcurementOrderItem item) {
        return procurementOrderItemRepository.updateById(item);
    }

    @Override
    public boolean saveBatch(List<ProcurementOrderItem> list) {
        return procurementOrderItemRepository.saveBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveItems(String orderId, List<ProcurementOrderItem> items) {
        for (ProcurementOrderItem item : items) {
            item.setProcurementOrderId(orderId);
            if (item.getReceivedQuantity() == null) {
                item.setReceivedQuantity(0);
            }
        }
        return procurementOrderItemRepository.saveBatch(items);
    }
}
