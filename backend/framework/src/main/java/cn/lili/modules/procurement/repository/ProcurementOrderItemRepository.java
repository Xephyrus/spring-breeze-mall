package cn.lili.modules.procurement.repository;

import cn.lili.modules.procurement.entity.dos.ProcurementOrderItem;
import cn.lili.modules.procurement.mapper.ProcurementOrderItemMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 采购单明细数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class ProcurementOrderItemRepository {

    private final ProcurementOrderItemMapper procurementOrderItemMapper;

    /**
     * 查采购单的明细。
     *
     * @param procurementOrderId 采购单主键
     * @return 明细列表
     */
    public List<ProcurementOrderItem> listByOrderId(String procurementOrderId) {
        return procurementOrderItemMapper.selectList(new LambdaQueryWrapper<ProcurementOrderItem>()
                .eq(ProcurementOrderItem::getProcurementOrderId, procurementOrderId));
    }
}
