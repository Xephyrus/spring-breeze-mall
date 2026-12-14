package cn.breeze.modules.procurement.service;

import cn.breeze.modules.procurement.entity.dos.DamageReportItem;
import java.util.List;

/**
 * 报损单明细业务接口
 * 提供按报损单ID查询明细
 * @author Bulbasaur
 * @since 2025-12-18
 */
public interface DamageReportItemService {

    /**
     * 批量写入报损明细。
     *
     * @param items 明细列表
     * @return 是否全部成功
     */
    boolean saveBatch(List<DamageReportItem> items);
    /**
     * 按报损单ID查询明细列表
     * @param reportId 报损单ID
     * @return 报损明细列表
     */
    List<DamageReportItem> listByReportId(String reportId);
}
