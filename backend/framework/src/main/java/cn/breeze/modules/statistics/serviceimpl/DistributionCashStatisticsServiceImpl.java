package cn.breeze.modules.statistics.serviceimpl;

import cn.breeze.modules.statistics.repository.StatisticsCountRepository;
import cn.breeze.modules.statistics.service.DistributionCashStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 分销佣金统计层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：计数由 {@link StatisticsCountRepository} 收口。
 *
 * @author pikachu
 * @since 2020-03-126 18:04:56
 */
@Service
@RequiredArgsConstructor
public class DistributionCashStatisticsServiceImpl implements DistributionCashStatisticsService {

    private final StatisticsCountRepository statisticsCountRepository;

    @Override
    public long newDistributionCash() {
        return statisticsCountRepository.countApplyingDistributionCash();
    }
}
