package cn.breeze.modules.procurement.service;

import cn.breeze.modules.procurement.entity.dos.ProcurementInboundItem;

/**
 * 采购入库明细业务接口
 * 定义入库明细的基础操作能力
 * @author Bulbasaur
 * @since 2025-12-18
 */
public interface ProcurementInboundItemService {

    /**
     * 批量写入入库明细。
     *
     * @param list 明细列表
     * @return 是否全部成功
     */
    boolean saveBatch(java.util.List<ProcurementInboundItem> list);

    /**
     * 按入库单查明细。
     *
     * @param inboundId 入库单 ID
     * @return 明细列表
     */
    java.util.List<ProcurementInboundItem> listByInboundId(String inboundId);
}
