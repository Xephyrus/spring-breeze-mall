package cn.breeze.modules.search.service;

import cn.breeze.modules.search.entity.dos.HotWordsHistory;
import cn.breeze.modules.search.entity.dto.HotWordsSearchParams;
import java.util.Date;
import java.util.List;

/**
 * HotWordsService
 *
 * @author Chopper
 * @version v1.0
 * 2022-04-14 09:35
 */
public interface HotWordsHistoryService {

    /**
     * 热词统计
     *
     * @param hotWordsSearchParams
     * @return
     */
    List<HotWordsHistory> statistics(HotWordsSearchParams hotWordsSearchParams);

    /**
     * 根据时间查询
     *
     * @param queryTime 查询时间
     * @return
     */
    List<HotWordsHistory> queryByDay(Date queryTime);

    /**
     * 批量保存热词（每日任务使用）。
     *
     * @param list 热词列表
     * @return 实际插入行数
     */
    int saveBatch(List<HotWordsHistory> list);
}
