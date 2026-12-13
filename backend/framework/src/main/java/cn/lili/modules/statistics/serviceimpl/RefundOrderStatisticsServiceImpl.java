package cn.lili.modules.statistics.serviceimpl;

import cn.lili.common.vo.PageVO;
import cn.lili.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.lili.modules.statistics.entity.vo.RefundOrderStatisticsDataVO;
import cn.lili.modules.statistics.repository.RefundStatisticsRepository;
import cn.lili.modules.statistics.service.RefundOrderStatisticsService;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 退款订单统计业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：统计条件与 SQL 由 {@link RefundStatisticsRepository} 收口。
 *
 * @author Bulbasaur
 * @since 2020/12/10 11:30
 */
@Service
@RequiredArgsConstructor
public class RefundOrderStatisticsServiceImpl implements RefundOrderStatisticsService {

    private final RefundStatisticsRepository refundStatisticsRepository;

    @Override
    public IPage<RefundOrderStatisticsDataVO> getRefundOrderStatisticsData(
            PageVO pageVO, StatisticsQueryParam statisticsQueryParam) {
        return refundStatisticsRepository.pageRefundStatistics(PageUtil.initPage(pageVO), statisticsQueryParam);
    }

    @Override
    public Double getRefundOrderStatisticsPrice(StatisticsQueryParam statisticsQueryParam) {
        // 原来直接 getMap(...).get("price").toString()：无数据时 NPE，现改为 0
        return refundStatisticsRepository.sumRefundPrice(statisticsQueryParam).orElse(0D);
    }
}
