package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.modules.statistics.repository.StatisticsCountRepository;
import cn.breeze.modules.statistics.service.SeckillStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 秒杀活动统计。
 *
 * <p>不再继承 {@code ServiceImpl}：计数由 {@link StatisticsCountRepository} 收口。
 *
 * @author Chopper
 * @since 2020/8/21
 */
@Service
@RequiredArgsConstructor
public class SeckillStatisticsServiceImpl implements SeckillStatisticsService {

    private final StatisticsCountRepository statisticsCountRepository;

    @Override
    public long getApplyNum() {
        return statisticsCountRepository.countApplicableSeckill();
    }
}
