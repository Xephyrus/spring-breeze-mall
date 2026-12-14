package cn.breeze.modules.stock.service;

import cn.breeze.modules.stock.entity.dos.StockOutboundItem;
import java.util.List;

/**
 * 商家出库单明细服务接口
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
public interface StockOutboundItemService {

    /**
     * 批量写入出库明细。
     *
     * @param items 明细列表
     * @return 是否全部成功
     */
    boolean saveBatch(List<StockOutboundItem> items);

    /**
     * 根据出库单ID查询所有明细项
     *
     * @param outboundId 出库单ID
     * @return 明细项列表
     */
    List<StockOutboundItem> listByOutboundId(String outboundId);

    /**
     * 根据出库单ID删除所有明细项（用于编辑覆盖重插）
     *
     * @param outboundId 出库单ID
     * @return 是否成功
     */
    boolean deleteByOutboundId(String outboundId);
}
