package cn.breeze.modules.search.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.modules.search.entity.dos.HotWordsHistory;
import cn.breeze.modules.search.entity.dto.HotWordsDTO;
import cn.breeze.modules.search.service.HotWordsService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

/**
 * HotWordsServiceImpl
 *
 * @author Chopper
 * @version v1.0
 * 2022-04-14 09:35
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HotWordsServiceImpl implements HotWordsService {

    /**
     * 缓存
     */
    private final Cache<Object> cache;

    @Override
    public List<String> getHotWords(Integer count) {
        if (count == null) {
            count = 0;
        }
        List<String> hotWords = new ArrayList<>();
        // redis 排序中，下标从0开始，所以这里需要 -1 处理
        count = count - 1;
        Set<ZSetOperations.TypedTuple<Object>> set =
                cache.reverseRangeWithScores(CachePrefix.HOT_WORD.getPrefix(), count);
        if (set == null || set.isEmpty()) {
            return new ArrayList<>();
        }
        for (ZSetOperations.TypedTuple<Object> defaultTypedTuple : set) {
            hotWords.add(Objects.requireNonNull(defaultTypedTuple.getValue()).toString());
        }
        return hotWords;
    }

    @Override
    public List<HotWordsHistory> getHotWordsVO(Integer count) {
        if (count == null) {
            count = 50;
        }
        List<HotWordsHistory> hotWords = new ArrayList<>();
        // redis 排序中，下标从0开始，所以这里需要 -1 处理
        count = count - 1;
        Set<ZSetOperations.TypedTuple<Object>> set =
                cache.reverseRangeWithScores(CachePrefix.HOT_WORD.getPrefix(), count);
        if (set == null || set.isEmpty()) {
            return new ArrayList<>();
        }
        for (ZSetOperations.TypedTuple<Object> defaultTypedTuple : set) {
            try {
                // ZSet 里可能残留 value 为 null 的元素（脏数据），跳过而不是 NPE
                if (defaultTypedTuple == null) {
                    continue;
                }
                Object value = defaultTypedTuple.getValue();
                if (value == null) {
                    continue;
                }
                // score 在极端情况下可能为 null（ZSet 被外部写入过），按 0 处理
                Double score = defaultTypedTuple.getScore();
                hotWords.add(new HotWordsHistory(value.toString(), score == null ? 0 : score.intValue()));
            } catch (Exception e) {
                log.error("读取热词错误", e);
            }
        }

        Collections.sort(hotWords);
        return hotWords;
    }

    @Override
    public void setHotWords(HotWordsDTO hotWords) {
        cache.incrementScore(CachePrefix.HOT_WORD.getPrefix(), hotWords.getKeywords(), hotWords.getPoint());
    }

    /**
     * 删除热门关键词
     *
     * @param keywords 热词
     */
    @Override
    public void deleteHotWords(String keywords) {
        cache.zRemove(CachePrefix.HOT_WORD.getPrefix(), keywords);
    }
}
