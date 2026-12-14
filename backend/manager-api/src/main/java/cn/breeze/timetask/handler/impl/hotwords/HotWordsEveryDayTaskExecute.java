package cn.breeze.timetask.handler.impl.hotwords;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.search.entity.dos.HotWordsHistory;
import cn.breeze.modules.search.service.HotWordsHistoryService;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.HotWordsSetting;
import cn.breeze.modules.system.entity.dto.HotWordsSettingItem;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.timetask.handler.EveryDayExecute;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

/**
 * @author paulG
 * @since 2021/3/11
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class HotWordsEveryDayTaskExecute implements EveryDayExecute {

    private final Cache<Object> cache;

    private final HotWordsHistoryService hotWordsHistoryService;
    private final SettingService settingService;

    /**
     * 执行每日任务
     */
    @Override
    public void execute() {
        // 获取大于0分的热词
        Set<ZSetOperations.TypedTuple<Object>> tuples =
                cache.zRangeByScore(CachePrefix.HOT_WORD.getPrefix(), 1, Integer.MAX_VALUE);
        // 如果任务不为空
        if (!CollectionUtils.isEmpty(tuples)) {

            // 因为是第二天统计第一天的数据，所以这里获取昨天凌晨的时间
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.DAY_OF_YEAR, calendar.get(Calendar.DAY_OF_YEAR) - 1);

            // 批量保存热词
            List<HotWordsHistory> hotWordsHistories = new ArrayList<>();
            for (ZSetOperations.TypedTuple<Object> tuple : tuples) {
                String keywords = (String) tuple.getValue();
                Double score = tuple.getScore();
                hotWordsHistories.add(new HotWordsHistory(keywords, score.intValue(), calendar.getTime()));
            }

            hotWordsHistoryService.saveBatch(hotWordsHistories);
        }
        // 移除昨日的热搜词
        cache.remove(CachePrefix.HOT_WORD.getPrefix());

        // 设置今日默认热词
        Setting setting = settingService.get(SettingEnum.HOT_WORDS.name());
        if (setting == null) {
            return;
        }
        HotWordsSetting hotWordsSetting = JsonUtil.parseObject(setting.getSettingValue(), HotWordsSetting.class);
        List<HotWordsSettingItem> hotWordsSettingItems = hotWordsSetting.getHotWordsSettingItems();
        if (hotWordsSettingItems != null && !hotWordsSettingItems.isEmpty()) {
            for (HotWordsSettingItem hotWordsSettingItem : hotWordsSettingItems) {
                cache.zAdd(
                        CachePrefix.HOT_WORD.getPrefix(),
                        hotWordsSettingItem.getScore(),
                        hotWordsSettingItem.getKeywords());
            }
        }
    }
}
