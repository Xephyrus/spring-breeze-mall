package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionOrder;
import cn.breeze.modules.distribution.mapper.DistributionOrderMapper;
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
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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

    /**
     * 按主键查询分销订单。
     *
     * @param id 主键
     * @return 分销订单（不存在时为空）
     */
    public java.util.Optional<DistributionOrder> findById(String id) {
        return java.util.Optional.ofNullable(distributionOrderMapper.selectById(id));
    }

    /**
     * 店铺改名后同步更新分销订单里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return distributionOrderMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<DistributionOrder>lambdaUpdate()
                        .eq(DistributionOrder::getStoreId, storeId)
                        .set(DistributionOrder::getStoreName, storeName));
    }

    /**
     * 分页查分销订单。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<DistributionOrder> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<DistributionOrder> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<DistributionOrder> wrapper) {
        return distributionOrderMapper.selectPage(page, wrapper);
    }

    /**
     * 订单取消：把该订单下的分销订单标记为已退款。
     *
     * @param orderSn 订单号
     * @return 受影响行数
     */
    public int markRefundedByOrderSn(String orderSn) {
        return distributionOrderMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<DistributionOrder>lambdaUpdate()
                        .eq(DistributionOrder::getOrderSn, orderSn)
                        .set(
                                DistributionOrder::getDistributionOrderStatus,
                                cn.breeze.modules.distribution.entity.enums.DistributionOrderStatusEnum.REFUND.name()));
    }

    /**
     * 订单完成：把该订单明细的分销订单从「未完成」推进到「已完成」。
     *
     * @param orderItemSn 订单明细号
     * @return 受影响行数
     */
    public int markCompletedByOrderItemSn(String orderItemSn) {
        return distributionOrderMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<DistributionOrder>lambdaUpdate()
                        .eq(DistributionOrder::getOrderItemSn, orderItemSn)
                        .eq(
                                DistributionOrder::getDistributionOrderStatus,
                                cn.breeze.modules.distribution.entity.enums.DistributionOrderStatusEnum.NO_COMPLETED
                                        .name())
                        .set(
                                DistributionOrder::getDistributionOrderStatus,
                                cn.breeze.modules.distribution.entity.enums.DistributionOrderStatusEnum.COMPLETE
                                        .name()));
    }
}
