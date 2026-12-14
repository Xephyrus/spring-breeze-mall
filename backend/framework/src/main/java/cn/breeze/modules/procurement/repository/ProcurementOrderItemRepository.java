package cn.breeze.modules.procurement.repository;

import cn.breeze.modules.procurement.entity.dos.ProcurementOrderItem;
import cn.breeze.modules.procurement.mapper.ProcurementOrderItemMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 采购单明细数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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
    /**
     * 批量写入采购单明细。
     *
     * @param list 明细列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<ProcurementOrderItem> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (ProcurementOrderItem item : list) {
            inserted += procurementOrderItemMapper.insert(item);
        }
        return inserted == list.size();
    }

    /**
     * 按商品名模糊查明细（采购单列表按商品名筛选时用）。
     *
     * @param goodsName 商品名
     * @return 明细列表
     */
    public List<ProcurementOrderItem> listByGoodsName(String goodsName) {
        return procurementOrderItemMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ProcurementOrderItem>()
                        .like(ProcurementOrderItem::getGoodsName, goodsName));
    }

    /**
     * 按主键更新明细。
     *
     * @param item 明细
     * @return 是否成功
     */
    public boolean updateById(ProcurementOrderItem item) {
        return procurementOrderItemMapper.updateById(item) > 0;
    }

    public List<ProcurementOrderItem> listByOrderId(String procurementOrderId) {
        return procurementOrderItemMapper.selectList(new LambdaQueryWrapper<ProcurementOrderItem>()
                .eq(ProcurementOrderItem::getProcurementOrderId, procurementOrderId));
    }
}
