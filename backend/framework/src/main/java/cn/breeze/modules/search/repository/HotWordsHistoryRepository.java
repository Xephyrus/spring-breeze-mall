package cn.breeze.modules.search.repository;

import cn.breeze.modules.search.entity.dos.HotWordsHistory;
import cn.breeze.modules.search.mapper.HotWordsHistoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 历史热词数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.search.repository.SearchWordRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class HotWordsHistoryRepository {

    private final HotWordsHistoryMapper hotWordsHistoryMapper;

    /**
     * 聚合查询热词（按 keywords 分组、score 倒序，limit 由调用方在 wrapper 上限定）。
     *
     * @param queryWrapper 查询条件
     * @return 热词列表
     */
    public List<HotWordsHistory> statistics(QueryWrapper<HotWordsHistory> queryWrapper) {
        return hotWordsHistoryMapper.statistics(queryWrapper);
    }

    /**
     * 批量保存（每日任务落库）。
     *
     * <p>逐条 insert 而不是拼一条大 SQL：热词条数有上限（见 SERVICE 的 MAX_TOP），
     * 逐条失败也不会让整批全丢。
     *
     * @param list 热词列表
     * @return 实际插入行数
     */
    public int saveBatch(List<HotWordsHistory> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        int inserted = 0;
        for (HotWordsHistory hotWordsHistory : list) {
            inserted += hotWordsHistoryMapper.insert(hotWordsHistory);
        }
        return inserted;
    }
}
