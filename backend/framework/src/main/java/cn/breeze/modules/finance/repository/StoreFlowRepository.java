package cn.breeze.modules.finance.repository;

import cn.breeze.modules.order.order.entity.dos.StoreFlow;
import cn.breeze.modules.order.order.mapper.StoreFlowMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺流水读取（导出专用）。
 *
 * <p>导出分两步：先 `countExport` 判行数上限，再 `pageExport` 分批取。
 * 两步用同一组条件，所以条件构造是私有方法——**不让 `Wrapper` 穿过方法边界**，
 * 调用方只能拿到「条件 + 分页」的结果。
 *
 * <p>**只提供导出用的条件读**：`StoreFlowMapper` 本身有接受 `Wrapper` 的统计方法（报表参数），
 * 那些属于固定的结构性例外，不搬到这里。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class StoreFlowRepository {

    private final StoreFlowMapper storeFlowMapper;

    /**
     * 导出前的总行数（用于行数上限校验）。
     *
     * @param storeId   店铺主键，可为空
     * @param flowType  流水类型，可为空
     * @param startTime 起始时间（Date），可为空
     * @param endTime   结束时间（Date），可为空
     * @param startDate 起始日期（字符串），可为空
     * @param endDate   结束日期（字符串），可为空
     * @return 总行数
     */
    public long countExport(
            String storeId, String flowType, Date startTime, Date endTime, String startDate, String endDate) {
        return storeFlowMapper.selectCount(condition(storeId, flowType, startTime, endTime, startDate, endDate));
    }

    /**
     * 导出的分页查询。
     *
     * @param page      分页参数
     * @param storeId   店铺主键，可为空
     * @param flowType  流水类型，可为空
     * @param startTime 起始时间（Date），可为空
     * @param endTime   结束时间（Date），可为空
     * @param startDate 起始日期（字符串），可为空
     * @param endDate   结束日期（字符串），可为空
     * @return 分页结果
     */
    public IPage<StoreFlow> pageExport(
            IPage<StoreFlow> page,
            String storeId,
            String flowType,
            Date startTime,
            Date endTime,
            String startDate,
            String endDate) {
        return storeFlowMapper.selectPage(page, condition(storeId, flowType, startTime, endTime, startDate, endDate));
    }

    /**
     * 条件构造：`startTime/endTime`（Date）优先，都为空才退回 `startDate/endDate`（字符串）。
     *
     * <p>只有起止都有才加 between，单边不生效——导出场景单边边界容易导致全表扫描。
     */
    private LambdaQueryWrapper<StoreFlow> condition(
            String storeId, String flowType, Date startTime, Date endTime, String startDate, String endDate) {
        LambdaQueryWrapper<StoreFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(storeId != null && !storeId.isEmpty(), StoreFlow::getStoreId, storeId);
        wrapper.eq(flowType != null && !flowType.isEmpty(), StoreFlow::getFlowType, flowType);
        if (startTime != null && endTime != null) {
            wrapper.between(StoreFlow::getCreateTime, startTime, endTime);
        } else if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
            wrapper.between(StoreFlow::getCreateTime, startDate, endDate);
        }
        wrapper.orderByDesc(StoreFlow::getCreateTime);
        return wrapper;
    }

    /**
     * 新增一条流水。
     *
     * @param storeFlow 流水
     * @return 是否成功
     */
    public boolean insert(StoreFlow storeFlow) {
        return storeFlowMapper.insert(storeFlow) > 0;
    }

    /**
     * 批量新增流水。
     *
     * @param storeFlows 流水列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<StoreFlow> storeFlows) {
        if (storeFlows == null || storeFlows.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (StoreFlow storeFlow : storeFlows) {
            inserted += storeFlowMapper.insert(storeFlow);
        }
        return inserted == storeFlows.size();
    }

    /**
     * 按主键更新流水。
     *
     * @param storeFlow 流水
     * @return 是否成功
     */
    public boolean updateById(StoreFlow storeFlow) {
        return storeFlowMapper.updateById(storeFlow) > 0;
    }

    /**
     * 按条件查询流水列表。
     *
     * @param wrapper 查询条件
     * @return 流水列表
     */
    public List<StoreFlow> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<StoreFlow> wrapper) {
        return storeFlowMapper.selectList(wrapper);
    }

    /**
     * 按条件统计流水数。
     *
     * @param wrapper 查询条件
     * @return 数量
     */
    public long countMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<StoreFlow> wrapper) {
        return storeFlowMapper.selectCount(wrapper);
    }

    /**
     * 店铺改名后同步更新流水里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return storeFlowMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<StoreFlow>lambdaUpdate()
                        .eq(StoreFlow::getStoreId, storeId)
                        .set(StoreFlow::getStoreName, storeName));
    }

    /**
     * 流水分页（条件由查询 DTO 生成的 wrapper 提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<StoreFlow> pageMatching(
            IPage<StoreFlow> page, com.baomidou.mybatisplus.core.conditions.Wrapper<StoreFlow> wrapper) {
        return storeFlowMapper.selectPage(page, wrapper);
    }

    /**
     * 加行锁查某订单明细的支付流水（售后并发串行化用）。
     *
     * @param orderItemSn 订单明细号
     * @param flowType    流水类型
     * @return 流水（不存在时为空）
     */
    public java.util.Optional<StoreFlow> findForUpdate(String orderItemSn, String flowType) {
        return java.util.Optional.ofNullable(
                storeFlowMapper.selectOne(com.baomidou.mybatisplus.core.toolkit.Wrappers.<StoreFlow>lambdaQuery()
                        .eq(StoreFlow::getOrderItemSn, orderItemSn)
                        .eq(StoreFlow::getFlowType, flowType)
                        .last("FOR UPDATE")));
    }

    /**
     * 统计某退款单已生成的冲回流水数（幂等校验）。
     *
     * @param refundSn 退款单号
     * @param flowType 流水类型
     * @return 数量
     */
    public long countByRefundSnAndType(String refundSn, String flowType) {
        return storeFlowMapper.selectCount(com.baomidou.mybatisplus.core.toolkit.Wrappers.<StoreFlow>lambdaQuery()
                .eq(StoreFlow::getRefundSn, refundSn)
                .eq(StoreFlow::getFlowType, flowType));
    }

    /**
     * 按条件查单条流水。
     *
     * @param wrapper 查询条件
     * @return 流水（不存在时为空）
     */
    public java.util.Optional<StoreFlow> findOneMatching(
            com.baomidou.mybatisplus.core.conditions.Wrapper<StoreFlow> wrapper) {
        return java.util.Optional.ofNullable(storeFlowMapper.selectOne(wrapper));
    }

    /**
     * 订单取消：把该订单的流水标记为整单退款、分账取消。
     *
     * @param orderSn 订单号
     * @param billTime 入账时间
     * @param profitSharingStatus 分账状态
     * @return 受影响行数
     */
    public int markOrderCancelled(String orderSn, Date billTime, String profitSharingStatus) {
        return storeFlowMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<StoreFlow>lambdaUpdate()
                        .eq(StoreFlow::getOrderSn, orderSn)
                        .set(StoreFlow::getBillTime, billTime)
                        .set(StoreFlow::getProfitSharingStatus, profitSharingStatus)
                        .set(StoreFlow::getFullRefund, true));
    }

    /**
     * 把指定流水从 WAIT_COMPLETE 推进到 PROCESSING（结算任务用）。
     *
     * @param flowIds 流水主键集合
     * @param fromStatus 期望的当前状态
     * @param toStatus 目标状态
     * @param billTime 入账时间
     * @return 受影响行数
     */
    public int markCompleted(java.util.Collection<String> flowIds, String fromStatus, String toStatus, Date billTime) {
        if (flowIds == null || flowIds.isEmpty()) {
            return 0;
        }
        return storeFlowMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<StoreFlow>lambdaUpdate()
                        .in(StoreFlow::getId, flowIds)
                        .eq(StoreFlow::getProfitSharingStatus, fromStatus)
                        .set(StoreFlow::getProfitSharingStatus, toStatus)
                        .set(StoreFlow::getBillTime, billTime));
    }

    /**
     * 查该订单明细已发生的退款笔数。
     *
     * @param orderItemSn 订单明细号
     * @return 退款笔数
     */
    public Integer refundCount(String orderItemSn) {
        return storeFlowMapper.getRefundNum(orderItemSn);
    }

    /**
     * 查待结算的流水（定时结算任务用）。
     *
     * @return 流水列表
     */
    public List<StoreFlow> listComplete() {
        return storeFlowMapper.completeList();
    }

    /**
     * 导出：收款流水视图。
     *
     * @param wrapper 查询条件
     * @return 视图列表
     */
    public List<cn.breeze.modules.store.entity.vos.StoreFlowPayDownloadVO> listPayDownload(
            com.baomidou.mybatisplus.core.conditions.Wrapper<StoreFlow> wrapper) {
        return storeFlowMapper.getStoreFlowPayDownloadVO(wrapper);
    }

    /**
     * 导出：退款流水视图。
     *
     * @param wrapper 查询条件
     * @return 视图列表
     */
    public List<cn.breeze.modules.store.entity.vos.StoreFlowRefundDownloadVO> listRefundDownload(
            com.baomidou.mybatisplus.core.conditions.Wrapper<StoreFlow> wrapper) {
        return storeFlowMapper.getStoreFlowRefundDownloadVO(wrapper);
    }

    /**
     * 查退款单（按条件）。
     *
     * @param wrapper 查询条件
     * @return 退款单
     */
    public cn.breeze.modules.store.entity.dos.Bill getRefundBill(
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<cn.breeze.modules.store.entity.dos.Bill>
                    wrapper) {
        return storeFlowMapper.getRefundBill(wrapper);
    }

    /**
     * 查订单结算单（按条件）。
     *
     * @param wrapper 查询条件
     * @return 结算单
     */
    public cn.breeze.modules.store.entity.dos.Bill getOrderBill(
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<cn.breeze.modules.store.entity.dos.Bill>
                    wrapper) {
        return storeFlowMapper.getOrderBill(wrapper);
    }
}
