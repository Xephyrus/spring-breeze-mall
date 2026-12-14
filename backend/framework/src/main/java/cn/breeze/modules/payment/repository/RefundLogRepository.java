package cn.breeze.modules.payment.repository;

import cn.breeze.modules.payment.entity.RefundLog;
import cn.breeze.modules.payment.mapper.RefundLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 退款流水数据访问。
 *
 * <p>**退款幂等判定全在这里**：同一售后单只能成功退款一次，不同入口（售后审核、定时补偿、
 * 人工重试）都会先查这里。所以这些方法返回的是「是否已存在成功退款」，而不是列表。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class RefundLogRepository {

    private final RefundLogMapper refundLogMapper;

    /**
     * 该售后单是否已有成功退款流水。
     *
     * @param afterSaleNo 售后单号
     * @return 是否已退款
     */
    public boolean existsRefundedByAfterSaleNo(String afterSaleNo) {
        return refundLogMapper.selectCount(new LambdaQueryWrapper<RefundLog>()
                        .eq(RefundLog::getAfterSaleNo, afterSaleNo)
                        .eq(RefundLog::getIsRefund, true))
                > 0;
    }

    /**
     * 该「订单 + 售后单」是否已有成功退款流水（余额退款用这个更细的口径）。
     *
     * <p>取消退款场景的售后单号固定为 ORDER_CANCEL，只按售后单号判重会误伤——
     * 同一订单的多次取消退款必须靠订单号区分。
     *
     * @param orderSn     订单号
     * @param afterSaleNo 售后单号
     * @return 是否已退款
     */
    public boolean existsRefundedByOrderSnAndAfterSaleNo(String orderSn, String afterSaleNo) {
        return refundLogMapper.selectCount(new LambdaQueryWrapper<RefundLog>()
                        .eq(RefundLog::getOrderSn, orderSn)
                        .eq(RefundLog::getAfterSaleNo, afterSaleNo)
                        .eq(RefundLog::getIsRefund, true))
                > 0;
    }

    /**
     * 按第三方退款交易号查退款流水（微信退款回调验签后用）。
     *
     * @param paymentReceivableNo 第三方交易号
     * @return 退款流水（不存在时为空）
     */
    public Optional<RefundLog> findByPaymentReceivableNo(String paymentReceivableNo) {
        return Optional.ofNullable(refundLogMapper.selectOne(
                new LambdaQueryWrapper<RefundLog>().eq(RefundLog::getPaymentReceivableNo, paymentReceivableNo)));
    }

    /**
     * 按售后单号查退款流水。
     *
     * @param afterSaleNo 售后单号
     * @return 退款流水（不存在时为空）
     */
    /**
     * 分页查询退款日志（条件由实体与搜索条件提供）。
     *
     * @param page  分页参数
     * @param probe 查询条件载体
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<RefundLog> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<RefundLog> page, RefundLog probe) {
        return refundLogMapper.selectPage(page, cn.breeze.mybatis.util.PageUtil.initWrapper(probe));
    }

    /**
     * 新增退款日志。
     *
     * @param refundLog 日志
     * @return 是否成功
     */
    public boolean insert(RefundLog refundLog) {
        return refundLogMapper.insert(refundLog) > 0;
    }

    /**
     * 新增或按主键更新退款日志。
     *
     * @param refundLog 日志
     * @return 是否成功
     */
    public boolean saveOrUpdate(RefundLog refundLog) {
        if (refundLog.getId() == null) {
            return refundLogMapper.insert(refundLog) > 0;
        }
        return refundLogMapper.updateById(refundLog) > 0;
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 日志（不存在时为空）
     */
    public Optional<RefundLog> findById(String id) {
        return Optional.ofNullable(refundLogMapper.selectById(id));
    }

    /**
     * 按条件计数（导出前判断数据量）。
     *
     * @param probe 查询条件载体
     * @return 数量
     */
    public long countMatching(RefundLog probe) {
        return refundLogMapper.selectCount(cn.breeze.mybatis.util.PageUtil.initWrapper(probe));
    }

    public Optional<RefundLog> findByAfterSaleNo(String afterSaleNo) {
        return Optional.ofNullable(refundLogMapper.selectOne(
                new LambdaQueryWrapper<RefundLog>().eq(RefundLog::getAfterSaleNo, afterSaleNo)));
    }
}
