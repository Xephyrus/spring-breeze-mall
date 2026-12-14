package cn.breeze.modules.order.trade.repository;

import cn.breeze.modules.order.trade.entity.dos.OrderLog;
import cn.breeze.modules.order.trade.mapper.OrderLogMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 订单日志数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class OrderLogRepository {

    private final OrderLogMapper orderLogMapper;

    /**
     * 按主键查询订单日志。
     *
     * @param id 主键
     * @return 日志（不存在时为空）
     */
    public java.util.Optional<OrderLog> findById(String id) {
        return java.util.Optional.ofNullable(orderLogMapper.selectById(id));
    }

    /**
     * 批量记录订单日志。
     *
     * @param orderLogs 日志列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<OrderLog> orderLogs) {
        if (orderLogs == null || orderLogs.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (OrderLog orderLog : orderLogs) {
            inserted += orderLogMapper.insert(orderLog);
        }
        return inserted == orderLogs.size();
    }

    /**
     * 新增订单日志。
     *
     * @param orderLog 日志
     * @return 是否成功
     */
    public boolean insert(OrderLog orderLog) {
        return orderLogMapper.insert(orderLog) > 0;
    }

    /**
     * 按条件查询订单日志。
     *
     * @param wrapper 查询条件
     * @return 日志列表
     */
    public java.util.List<OrderLog> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<OrderLog> wrapper) {
        return orderLogMapper.selectList(wrapper);
    }

    /**
     * 订单日志分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<OrderLog> pageMatching(
            IPage<OrderLog> page, com.baomidou.mybatisplus.core.conditions.Wrapper<OrderLog> wrapper) {
        return orderLogMapper.selectPage(page, wrapper);
    }
}
