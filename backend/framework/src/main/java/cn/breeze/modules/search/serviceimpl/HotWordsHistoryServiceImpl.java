package cn.breeze.modules.search.serviceimpl;

import cn.breeze.modules.search.entity.dos.HotWordsHistory;
import cn.breeze.modules.search.entity.dto.HotWordsSearchParams;
import cn.breeze.modules.search.repository.HotWordsHistoryRepository;
import cn.breeze.modules.search.repository.SearchWordRepository;
import cn.breeze.modules.search.service.HotWordsHistoryService;
import cn.breeze.modules.search.service.HotWordsService;
import cn.breeze.modules.statistics.entity.enums.SearchTypeEnum;
import cn.breeze.modules.statistics.util.StatisticsDateUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 历史热词。
 *
 * <p>不再继承 {@code ServiceImpl}：聚合查询与批量落库分别由
 * {@link HotWordsHistoryRepository} 与 {@link SearchWordRepository} 收口。
 *
 * @author paulG
 * @since 2020/10/15
 **/
@Service
@RequiredArgsConstructor
public class HotWordsHistoryServiceImpl implements HotWordsHistoryService {

    private final HotWordsService hotWordsService;

    private final SearchWordRepository searchWordRepository;

    private final HotWordsHistoryRepository hotWordsHistoryRepository;

    /**
     * 热词数量上限，避免前端传入超大值造成全表扫描
     */
    private static final int MAX_TOP = 500;

    private static final int DEFAULT_TOP = 50;

    @Override
    public List<HotWordsHistory> statistics(HotWordsSearchParams hotWordsSearchParams) {
        int top = limitTop(hotWordsSearchParams.getTop());
        if (SearchTypeEnum.TODAY.name().equals(hotWordsSearchParams.getSearchType())) {
            return hotWordsService.getHotWordsVO(top);
        }
        QueryWrapper<HotWordsHistory> queryWrapper = hotWordsSearchParams.queryWrapper();

        queryWrapper.groupBy("keywords");
        queryWrapper.orderByDesc("score");
        queryWrapper.last("limit " + top);
        return hotWordsHistoryRepository.statistics(queryWrapper);
    }

    private int limitTop(Integer top) {
        if (top == null || top <= 0) {
            return DEFAULT_TOP;
        }
        return Math.min(top, MAX_TOP);
    }

    @Override
    public List<HotWordsHistory> queryByDay(Date queryTime) {
        Date[] dates = StatisticsDateUtil.getDateArray(queryTime);
        return searchWordRepository.listByCreateTimeBetween(dates[0], dates[1]);
    }

    @Override
    public int saveBatch(List<HotWordsHistory> list) {
        return hotWordsHistoryRepository.saveBatch(list);
    }
}
