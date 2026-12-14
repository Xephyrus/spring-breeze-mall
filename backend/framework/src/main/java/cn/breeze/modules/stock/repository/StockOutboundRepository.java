package cn.breeze.modules.stock.repository;

import cn.breeze.modules.stock.entity.dos.StockOutbound;
import cn.breeze.modules.stock.entity.dos.StockOutboundItem;
import cn.breeze.modules.stock.mapper.StockOutboundItemMapper;
import cn.breeze.modules.stock.mapper.StockOutboundMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 出库单与其明细的数据访问。
 *
 * <p>出库单是**状态机**：草稿/已驳回 → 待审核 → 已完成/已驳回，草稿/待审核 → 已取消。
 * 所有状态推进都用「条件更新 + allowedFrom」，返回 false 表示状态已被别人改过，
 * 调用方必须抛错而不是继续扣库存——否则会重复出库。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class StockOutboundRepository {

    private final StockOutboundMapper stockOutboundMapper;
    private final StockOutboundItemMapper stockOutboundItemMapper;

    /**
     * 修改草稿（仅草稿/已驳回可改）。
     *
     * @param id            出库单主键
     * @param reasonId      原因主键
     * @param reasonName    原因名称
     * @param remark        备注
     * @param totalQuantity 总数量
     * @param allowedFrom   允许修改的当前状态
     * @return true 表示修改成功
     */
    /**
     * 按主键查询出库单。
     *
     * @param id 主键
     * @return 出库单（不存在时为空）
     */
    public java.util.Optional<StockOutbound> findById(String id) {
        return java.util.Optional.ofNullable(stockOutboundMapper.selectById(id));
    }

    /**
     * 新增出库单。
     *
     * @param outbound 出库单
     * @return 是否成功
     */
    public boolean insert(StockOutbound outbound) {
        return stockOutboundMapper.insert(outbound) > 0;
    }

    public boolean updateDraft(
            String id,
            String reasonId,
            String reasonName,
            String remark,
            Integer totalQuantity,
            Collection<String> allowedFrom) {
        return stockOutboundMapper.update(
                        null,
                        new LambdaUpdateWrapper<StockOutbound>()
                                .set(StockOutbound::getReasonId, reasonId)
                                .set(StockOutbound::getReasonName, reasonName)
                                .set(StockOutbound::getRemark, remark)
                                .set(StockOutbound::getTotalQuantity, totalQuantity)
                                .eq(StockOutbound::getId, id)
                                .in(StockOutbound::getStatus, allowedFrom))
                > 0;
    }

    /**
     * 提交审核：清空上一次的审核痕迹（驳回后重新提交时不能残留旧审核人）。
     *
     * @param id          出库单主键
     * @param auditing    待审核状态
     * @param allowedFrom 允许提交的当前状态
     * @return true 表示提交成功
     */
    public boolean markAuditing(String id, String auditing, Collection<String> allowedFrom) {
        return stockOutboundMapper.update(
                        null,
                        new LambdaUpdateWrapper<StockOutbound>()
                                .set(StockOutbound::getStatus, auditing)
                                .set(StockOutbound::getAuditBy, null)
                                .set(StockOutbound::getAuditTime, null)
                                .set(StockOutbound::getAuditRemark, null)
                                .eq(StockOutbound::getId, id)
                                .in(StockOutbound::getStatus, allowedFrom))
                > 0;
    }

    /**
     * 审核通过并完成出库（仅「待审核」可推进）。
     *
     * @param id         出库单主键
     * @param completed  已完成状态
     * @param auditing   待审核状态
     * @param operator   审核人
     * @param now        审核时间与完成时间
     * @param auditRemark 审核备注
     * @return true 表示推进成功
     */
    public boolean markCompleted(
            String id, String completed, String auditing, String operator, Date now, String auditRemark) {
        return stockOutboundMapper.update(
                        null,
                        new LambdaUpdateWrapper<StockOutbound>()
                                .set(StockOutbound::getStatus, completed)
                                .set(StockOutbound::getAuditBy, operator)
                                .set(StockOutbound::getAuditTime, now)
                                .set(StockOutbound::getAuditRemark, auditRemark)
                                .set(StockOutbound::getCompleteTime, now)
                                .eq(StockOutbound::getId, id)
                                .eq(StockOutbound::getStatus, auditing))
                > 0;
    }

    /**
     * 审核驳回（仅「待审核」可驳回）。
     *
     * @param id          出库单主键
     * @param rejected    已驳回状态
     * @param auditing    待审核状态
     * @param operator    审核人
     * @param now         审核时间
     * @param auditRemark 审核备注
     * @return true 表示驳回成功
     */
    public boolean markRejected(
            String id, String rejected, String auditing, String operator, Date now, String auditRemark) {
        return stockOutboundMapper.update(
                        null,
                        new LambdaUpdateWrapper<StockOutbound>()
                                .set(StockOutbound::getStatus, rejected)
                                .set(StockOutbound::getAuditBy, operator)
                                .set(StockOutbound::getAuditTime, now)
                                .set(StockOutbound::getAuditRemark, auditRemark)
                                .eq(StockOutbound::getId, id)
                                .eq(StockOutbound::getStatus, auditing))
                > 0;
    }

    /**
     * 取消出库单（草稿/待审核可取消）。
     *
     * @param id          出库单主键
     * @param cancelled   已取消状态
     * @param allowedFrom 允许取消的当前状态
     * @return true 表示取消成功
     */
    public boolean markCancelled(String id, String cancelled, Collection<String> allowedFrom) {
        return stockOutboundMapper.update(
                        null,
                        new LambdaUpdateWrapper<StockOutbound>()
                                .set(StockOutbound::getStatus, cancelled)
                                .eq(StockOutbound::getId, id)
                                .in(StockOutbound::getStatus, allowedFrom))
                > 0;
    }

    /**
     * 查出库单的明细，按主键升序（保持录入顺序）。
     *
     * @param outboundId 出库单主键
     * @return 明细列表
     */
    /**
     * 批量写入出库明细。
     *
     * @param items 明细列表
     * @return 是否全部成功
     */
    public boolean saveItems(List<StockOutboundItem> items) {
        if (items == null || items.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (StockOutboundItem item : items) {
            inserted += stockOutboundItemMapper.insert(item);
        }
        return inserted == items.size();
    }

    public List<StockOutboundItem> listItemsByOutboundId(String outboundId) {
        return stockOutboundItemMapper.selectList(new LambdaQueryWrapper<StockOutboundItem>()
                .eq(StockOutboundItem::getOutboundId, outboundId)
                .orderByAsc(StockOutboundItem::getId));
    }

    /**
     * 删除出库单的明细。
     *
     * @param outboundId 出库单主键
     * @return 影响行数
     */
    public int deleteItemsByOutboundId(String outboundId) {
        return stockOutboundItemMapper.delete(
                new LambdaQueryWrapper<StockOutboundItem>().eq(StockOutboundItem::getOutboundId, outboundId));
    }

    /**
     * 出库单分页（筛选条件全部可选），创建时间倒序。
     *
     * @param page      分页参数
     * @param storeId   店铺主键，可为空
     * @param outboundSn 出库单号模糊条件，可为空
     * @param status    状态，可为空
     * @param startTime 起始时间，可为空
     * @param endTime   结束时间，可为空
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<StockOutbound> pageByCondition(
            com.baomidou.mybatisplus.core.metadata.IPage<StockOutbound> page,
            String storeId,
            String outboundSn,
            String status,
            Date startTime,
            Date endTime) {
        return stockOutboundMapper.selectPage(
                page,
                new LambdaQueryWrapper<StockOutbound>()
                        .eq(storeId != null && !storeId.isEmpty(), StockOutbound::getStoreId, storeId)
                        .like(outboundSn != null && !outboundSn.isEmpty(), StockOutbound::getOutboundSn, outboundSn)
                        .eq(status != null && !status.isEmpty(), StockOutbound::getStatus, status)
                        .ge(startTime != null, StockOutbound::getCreateTime, startTime)
                        .le(endTime != null, StockOutbound::getCreateTime, endTime)
                        .orderByDesc(StockOutbound::getCreateTime));
    }
}
