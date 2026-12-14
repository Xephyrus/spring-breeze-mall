package cn.breeze.modules.procurement.repository;

import cn.breeze.modules.procurement.entity.dos.ProcurementInboundItem;
import cn.breeze.modules.procurement.mapper.ProcurementInboundItemMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 采购入库明细数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class ProcurementInboundItemRepository {

    private final ProcurementInboundItemMapper procurementInboundItemMapper;

    /**
     * 批量写入入库明细。
     *
     * @param list 明细列表
     * @return 是否全部成功
     */
    /**
     * 按入库单查明细。
     *
     * @param inboundId 入库单 ID
     * @return 明细列表
     */
    public List<ProcurementInboundItem> listByInboundId(String inboundId) {
        return procurementInboundItemMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ProcurementInboundItem>()
                        .eq(ProcurementInboundItem::getInboundId, inboundId));
    }

    public boolean saveBatch(List<ProcurementInboundItem> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (ProcurementInboundItem item : list) {
            inserted += procurementInboundItemMapper.insert(item);
        }
        return inserted == list.size();
    }
}
