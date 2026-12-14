package cn.breeze.modules.procurement.service;

import cn.breeze.modules.procurement.entity.dos.ProcurementOrderItem;
import java.util.List;

/**
 * 采购单明细业务接口
 * 定义采购明细批量保存等能力
 * @author Bulbasaur
 * @since 2025-12-18
 */
public interface ProcurementOrderItemService {

    /**
     * 按采购单查明细。
     *
     * @param orderId 采购单 ID
     * @return 明细列表
     */
    List<ProcurementOrderItem> listByOrderId(String orderId);

    /**
     * 按商品名模糊查明细。
     *
     * @param goodsName 商品名
     * @return 明细列表
     */
    List<ProcurementOrderItem> listByGoodsName(String goodsName);

    /**
     * 按主键更新明细。
     *
     * @param item 明细
     * @return 是否成功
     */
    boolean updateById(ProcurementOrderItem item);

    /**
     * 批量写入采购单明细。
     *
     * @param list 明细列表
     * @return 是否全部成功
     */
    boolean saveBatch(List<ProcurementOrderItem> list);
    /**
     * 批量保存采购单明细
     * @param orderId 采购单ID
     * @param items 采购明细列表
     * @return 是否保存成功
     */
    boolean saveItems(String orderId, List<ProcurementOrderItem> items);
}
