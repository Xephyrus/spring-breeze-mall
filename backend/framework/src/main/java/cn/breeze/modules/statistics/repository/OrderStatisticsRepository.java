package cn.breeze.modules.statistics.repository;

import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.vo.OrderSimpleVO;
import cn.breeze.modules.statistics.entity.vo.OrderStatisticsDataVO;
import cn.breeze.modules.statistics.mapper.OrderStatisticsMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.logging.LogFactory;
import org.springframework.stereotype.Repository;

/**
 * 订单统计聚合查询数据访问。
 *
 * <p>统计 SQL 集中在 {@link OrderStatisticsMapper}，这里只做意图命名与参数转发。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@Repository
@RequiredArgsConstructor
public class OrderStatisticsRepository {

    private final OrderStatisticsMapper orderStatisticsMapper;

    /**
     * 查付款订单数（按订单项条件统计去重后的订单号数）。
     *
     * @param queryWrapper 订单项查询条件
     * @return 付款订单数
     */
    public Long getPayOrderNum(Wrapper<OrderItem> queryWrapper) {
        return orderStatisticsMapper.getPayOrderNum(queryWrapper);
    }

    /**
     * 查付款金额（订单项流水价减退款价）。
     *
     * @param queryWrapper 订单项查询条件
     * @return 付款金额
     */
    public Double getPayOrderPrice(Wrapper<OrderItem> queryWrapper) {
        return orderStatisticsMapper.getPayOrderPrice(queryWrapper);
    }

    /**
     * 查商品金额合计。
     *
     * @param queryWrapper 订单项查询条件
     * @return 商品金额
     */
    public Double getGoodsPrice(Wrapper<OrderItem> queryWrapper) {
        return orderStatisticsMapper.getGoodsPrice(queryWrapper);
    }

    /**
     * 查退款金额合计。
     *
     * @param queryWrapper 订单项查询条件
     * @return 退款金额
     */
    public Double getRefundPrice(Wrapper<OrderItem> queryWrapper) {
        return orderStatisticsMapper.getRefundPrice(queryWrapper);
    }

    /**
     * 订单统计图数据（按天聚合）。
     *
     * @param queryWrapper 查询条件
     * @return 按天统计列表
     */
    public List<OrderStatisticsDataVO> getOrderStatisticsData(Wrapper<?> queryWrapper) {
        return orderStatisticsMapper.getOrderStatisticsData(queryWrapper);
    }

    /**
     * 订单分页明细。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 订单分页
     */
    public IPage<OrderSimpleVO> queryByParams(IPage<OrderSimpleVO> page, Wrapper<OrderSimpleVO> queryWrapper) {
        return orderStatisticsMapper.queryByParams(page, queryWrapper);
    }

    /**
     * 按天统计下单数/金额。
     *
     * @param queryWrapper 查询条件
     * @return 按天聚合结果
     */
    public List<Map<String, Object>> groupOrderByDay(Wrapper<?> queryWrapper) {
        return orderStatisticsMapper.groupOrderByDay(queryWrapper);
    }

    /**
     * 按天统计付款数/金额。
     *
     * @param queryWrapper 查询条件
     * @return 按天聚合结果
     */
    public List<Map<String, Object>> groupPaymentByDay(Wrapper<?> queryWrapper) {
        return orderStatisticsMapper.groupPaymentByDay(queryWrapper);
    }

    /**
     * 按天统计退款数/金额。
     *
     * @param queryWrapper 查询条件
     * @return 按天聚合结果
     */
    public List<Map<String, Object>> groupRefundByDay(Wrapper<?> queryWrapper) {
        return orderStatisticsMapper.groupRefundByDay(queryWrapper);
    }

    /**
     * 订单聚合查询取首行（沿用 IService.getMap 的空结果返 null、多行取首条规则）。
     *
     * @param queryWrapper 聚合条件
     * @return 首条聚合结果，无记录时为 null
     */
    public Map<String, Object> selectMap(QueryWrapper<Order> queryWrapper) {
        return SqlHelper.getObject(
                LogFactory.getLog(OrderStatisticsRepository.class), orderStatisticsMapper.selectMaps(queryWrapper));
    }
}
