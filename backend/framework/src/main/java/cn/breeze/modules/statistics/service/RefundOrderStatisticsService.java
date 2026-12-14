package cn.breeze.modules.statistics.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.entity.vo.RefundOrderStatisticsDataVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 退款订单统计业务层
 *
 * @author Bulbasaur
 * @since 2020/12/9 11:06
 */
public interface RefundOrderStatisticsService {

    /**
     * 查询订单统计分页
     *
     * @param statisticsQueryParam 查询参数
     * @param pageVO               分页
     * @return 退款统计
     */
    IPage<RefundOrderStatisticsDataVO> getRefundOrderStatisticsData(
            PageVO pageVO, StatisticsQueryParam statisticsQueryParam);

    /**
     * 查询退款订单统计金额
     *
     * @param statisticsQueryParam 查询参数
     * @return 退款统计金额
     */
    Double getRefundOrderStatisticsPrice(StatisticsQueryParam statisticsQueryParam);
}
