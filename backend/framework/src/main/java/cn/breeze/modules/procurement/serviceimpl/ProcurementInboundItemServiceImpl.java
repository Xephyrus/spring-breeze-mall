package cn.breeze.modules.procurement.serviceimpl;

import cn.breeze.modules.procurement.entity.dos.ProcurementInboundItem;
import cn.breeze.modules.procurement.repository.ProcurementInboundItemRepository;
import cn.breeze.modules.procurement.service.ProcurementInboundItemService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 采购入库明细业务实现。
 *
 * <p>不再继承 {@code ServiceImpl}：批量写入由 {@link ProcurementInboundItemRepository} 收口。
 *
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Service
@RequiredArgsConstructor
public class ProcurementInboundItemServiceImpl implements ProcurementInboundItemService {

    private final ProcurementInboundItemRepository procurementInboundItemRepository;

    @Override
    public List<ProcurementInboundItem> listByInboundId(String inboundId) {
        return procurementInboundItemRepository.listByInboundId(inboundId);
    }

    @Override
    public boolean saveBatch(List<ProcurementInboundItem> list) {
        return procurementInboundItemRepository.saveBatch(list);
    }
}
