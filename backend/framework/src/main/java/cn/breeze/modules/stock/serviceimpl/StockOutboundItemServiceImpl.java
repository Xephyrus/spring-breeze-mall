package cn.breeze.modules.stock.serviceimpl;

import cn.breeze.modules.stock.entity.dos.StockOutboundItem;
import cn.breeze.modules.stock.service.StockOutboundItemService;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商家出库单明细业务实现类
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
@Service
@lombok.RequiredArgsConstructor
public class StockOutboundItemServiceImpl implements StockOutboundItemService {

    private final cn.breeze.modules.stock.repository.StockOutboundRepository stockOutboundRepository;

    @Override
    public boolean saveBatch(List<StockOutboundItem> items) {
        return stockOutboundRepository.saveItems(items);
    }

    @Override
    public List<StockOutboundItem> listByOutboundId(String outboundId) {
        if (outboundId == null || outboundId.isBlank()) {
            return Collections.emptyList();
        }
        return stockOutboundRepository.listItemsByOutboundId(outboundId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByOutboundId(String outboundId) {
        if (outboundId == null || outboundId.isBlank()) {
            return false;
        }
        return stockOutboundRepository.deleteItemsByOutboundId(outboundId) > 0;
    }
}
