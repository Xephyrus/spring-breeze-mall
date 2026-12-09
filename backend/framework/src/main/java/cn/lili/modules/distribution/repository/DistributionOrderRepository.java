package cn.lili.modules.distribution.repository;

import cn.lili.modules.distribution.entity.dos.DistributionOrder;
import cn.lili.modules.distribution.mapper.DistributionOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销订单数据访问。
 *
 * <p>分销订单以「订单明细」为粒度（一个主订单下每个明细一条），所以按单号查询分成两种：
 * 按主订单号查多条、按明细号查唯一一条。方法名把粒度写在里面。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DistributionOrderRepository {

    private final DistributionOrderMapper distributionOrderMapper;

    /**
     * 按订单明细编号查分销订单。
     *
     * @param orderItemSn 订单明细编号
     * @return 分销订单（不存在时为空）
     */
    public Optional<DistributionOrder> findByItemSn(String orderItemSn) {
        return Optional.ofNullable(distributionOrderMapper.selectOne(new LambdaQueryWrapper<DistributionOrder>()
                .eq(DistributionOrder::getOrderItemSn, orderItemSn)
                .last("LIMIT 1")));
    }

    /**
     * 查主订单下已写入的分销订单明细编号。
     *
     * @param orderSn 主订单编号
     * @return 明细编号列表
     */
    public List<DistributionOrder> listItemSnsByOrderSn(String orderSn) {
        return distributionOrderMapper.selectList(new LambdaQueryWrapper<DistributionOrder>()
                .eq(DistributionOrder::getOrderSn, orderSn)
                .select(DistributionOrder::getOrderItemSn));
    }

    /**
     * 查主订单下的全部分销订单。
     *
     * @param orderSn 主订单编号
     * @return 分销订单列表
     */
    public List<DistributionOrder> listByOrderSn(String orderSn) {
        return distributionOrderMapper.selectList(
                new LambdaQueryWrapper<DistributionOrder>().eq(DistributionOrder::getOrderSn, orderSn));
    }

    /**
     * 查主订单下「未完成结算」的分销订单（取消红包/退款时召回用）。
     *
     * @param orderSn 主订单编号
     * @param status  未完成状态
     * @return 分销订单列表
     */
    public List<DistributionOrder> listByOrderSnAndStatus(String orderSn, String status) {
        return distributionOrderMapper.selectList(new LambdaQueryWrapper<DistributionOrder>()
                .eq(DistributionOrder::getOrderSn, orderSn)
                .eq(DistributionOrder::getDistributionOrderStatus, status));
    }

    /**
     * 判断主订单是否已产生过分销订单（不按结算状态过滤）。
     *
     * @param orderSn 主订单编号
     * @return 是否存在
     */
    public boolean existsByOrderSn(String orderSn) {
        return distributionOrderMapper.selectCount(
                        new LambdaQueryWrapper<DistributionOrder>().eq(DistributionOrder::getOrderSn, orderSn))
                > 0;
    }

    /**
     * 抢结算：把「未完成」条件更新为「已完成」。
     *
     * <p>返回 true 的调用方才去结算钱包。订单完成消息可能重复投递，没有这个条件更新的话，
     * 第二次执行会重复结算并重复累计等级指标（佣金增量被算两次）。
     *
     * @param orderItemSn 订单明细编号
     * @param fromStatus  抢占前状态
     * @param toStatus    抢占后状态
     * @param settleTime  结算时间
     * @return true 表示本次抢占成功
     */
    public boolean claimSettlement(String orderItemSn, String fromStatus, String toStatus, Date settleTime) {
        return distributionOrderMapper.update(
                        null,
                        new LambdaUpdateWrapper<DistributionOrder>()
                                .eq(DistributionOrder::getOrderItemSn, orderItemSn)
                                .eq(DistributionOrder::getDistributionOrderStatus, fromStatus)
                                .set(DistributionOrder::getDistributionOrderStatus, toStatus)
                                .set(DistributionOrder::getSettleTime, settleTime))
                > 0;
    }
    /**
     * 查时间区间内「非退款」的分销订单（佣金汇总用；时间参数为 null 表示不限时间）。
     *
     * <p>只排除 `REFUND` 状态：未完成结算的订单也要计入已产生佣金，否则「累计佣金」
     * 会在订单完成前显示为 0。
     *
     * @param start 起始时间，可为 null
     * @param end   结束时间，可为 null
     * @param refundStatus 退款状态
     * @return 分销订单列表
     */
    public List<DistributionOrder> listNonRefundedBetween(Date start, Date end, String refundStatus) {
        return distributionOrderMapper.selectList(new LambdaQueryWrapper<DistributionOrder>()
                .between(start != null && end != null, DistributionOrder::getCreateTime, start, end)
                .ne(DistributionOrder::getDistributionOrderStatus, refundStatus));
    }
}
