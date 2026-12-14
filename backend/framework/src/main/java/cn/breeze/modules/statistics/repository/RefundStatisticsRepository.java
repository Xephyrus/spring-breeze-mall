package cn.breeze.modules.statistics.repository;

import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.modules.order.order.entity.dos.StoreFlow;
import cn.breeze.modules.order.order.entity.enums.FlowTypeEnum;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.entity.enums.TimeTypeEnum;
import cn.breeze.modules.statistics.entity.vo.RefundOrderStatisticsDataVO;
import cn.breeze.modules.statistics.mapper.RefundOrderStatisticsMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 退款订单统计的数据访问。
 *
 * <p>统计条件（时间区间 + 店铺 + 只算退款流水）在这里组装一次，
 * 分页明细与合计金额共用同一套条件——避免两处各写一遍导致口径不一致。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class RefundStatisticsRepository {

    private final RefundOrderStatisticsMapper refundOrderStatisticsMapper;

    /**
     * 退款统计分页（明细行带订单/商品/金额）。
     *
     * @param page  分页参数
     * @param param 统计条件
     * @return 分页结果
     */
    public IPage<RefundOrderStatisticsDataVO> pageRefundStatistics(
            IPage<RefundOrderStatisticsDataVO> page, StatisticsQueryParam param) {
        return refundOrderStatisticsMapper.getRefundStatisticsData(page, buildWrapper(param));
    }

    /**
     * 退款金额合计。
     *
     * @param param 统计条件
     * @return 合计金额；没有数据时为空
     */
    public Optional<Double> sumRefundPrice(StatisticsQueryParam param) {
        QueryWrapper<StoreFlow> wrapper = buildWrapper(param);
        wrapper.select("SUM(final_price) AS price");
        Map<String, Object> row = refundOrderStatisticsMapper.selectMaps(wrapper).stream()
                .findFirst()
                .orElse(null);
        if (row == null || row.get("price") == null) {
            return Optional.empty();
        }
        return Optional.of(Double.parseDouble(row.get("price").toString()));
    }

    /**
     * 组装统计条件：按年/月取时间区间，限定店铺，只统计退款流水。
     *
     * @param param 统计条件
     * @return 查询条件
     */
    private <T> QueryWrapper<T> buildWrapper(StatisticsQueryParam param) {
        QueryWrapper<T> wrapper = Wrappers.query();
        if (TimeTypeEnum.MONTH.name().equals(param.getTimeType())) {
            wrapper.between(
                    "create_time",
                    DateUtil.getBeginTime(param.getYear(), param.getMonth()),
                    DateUtil.getEndTime(param.getYear(), param.getMonth()));
        } else {
            wrapper.between(
                    "create_time", DateUtil.getBeginTime(param.getYear(), 1), DateUtil.getEndTime(param.getYear(), 12));
        }
        wrapper.eq(!StringUtils.isEmpty(param.getStoreId()), "store_id", param.getStoreId());
        wrapper.eq("flow_type", FlowTypeEnum.REFUND);
        return wrapper;
    }
}
