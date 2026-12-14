package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.common.utils.DateUtil;
import cn.breeze.modules.statistics.repository.StatisticsCountRepository;
import cn.breeze.modules.statistics.service.StoreStatisticsService;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 店铺统计。
 *
 * <p>不再继承 {@code ServiceImpl}：计数由 {@link StatisticsCountRepository} 收口。
 *
 * @author Bulbasaur
 * @since 2020/12/9 11:30
 */
@Service
@RequiredArgsConstructor
public class StoreStatisticsServiceImpl implements StoreStatisticsService {

    private final StatisticsCountRepository statisticsCountRepository;

    @Override
    public long auditNum() {
        return statisticsCountRepository.countStores(StoreStatusEnum.APPLYING, null);
    }

    @Override
    public long storeNum() {
        return statisticsCountRepository.countStores(StoreStatusEnum.OPEN, null);
    }

    @Override
    public long todayStoreNum() {
        return statisticsCountRepository.countStores(StoreStatusEnum.OPEN, DateUtil.beginOfDay(new Date()));
    }
}
