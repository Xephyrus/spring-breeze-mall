package cn.lili.modules.stock.serviceimpl;

import cn.lili.modules.stock.entity.dos.StockOutboundItem;
import cn.lili.modules.stock.mapper.StockOutboundItemMapper;
import cn.lili.modules.stock.service.StockOutboundItemService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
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
public class StockOutboundItemServiceImpl extends ServiceImpl<StockOutboundItemMapper, StockOutboundItem>
        implements StockOutboundItemService {

    private final cn.lili.modules.stock.repository.StockOutboundRepository stockOutboundRepository;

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
