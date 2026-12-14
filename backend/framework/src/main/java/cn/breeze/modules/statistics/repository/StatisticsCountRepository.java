package cn.breeze.modules.statistics.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionCash;
import cn.breeze.modules.member.entity.dos.MemberEvaluation;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.aftersale.entity.enums.ComplaintStatusEnum;
import cn.breeze.modules.order.order.entity.dos.OrderComplaint;
import cn.breeze.modules.order.trade.entity.enums.AfterSaleStatusEnum;
import cn.breeze.modules.promotion.entity.dos.Seckill;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.tools.PromotionTools;
import cn.breeze.modules.statistics.mapper.AfterSaleStatisticsMapper;
import cn.breeze.modules.statistics.mapper.BillStatisticsMapper;
import cn.breeze.modules.statistics.mapper.DistributionCashStatisticsMapper;
import cn.breeze.modules.statistics.mapper.MemberEvaluationStatisticsMapper;
import cn.breeze.modules.statistics.mapper.OrderComplaintStatisticsMapper;
import cn.breeze.modules.statistics.mapper.SeckillStatisticsMapper;
import cn.breeze.modules.statistics.mapper.StoreStatisticsMapper;
import cn.breeze.modules.store.entity.dos.Bill;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.enums.BillStatusEnum;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import cn.breeze.modules.wallet.entity.enums.WithdrawStatusEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 统计计数数据访问。
 *
 * <p>统计模块只有「按条件数一数」这一类读操作，且分散在 6 张表上。
 * 按实体各建一个只含一个 `count` 方法的 Repository 只会制造空壳，
 * 所以这里沿用 {@code SystemSettingRepository} 的做法：
 * **同一类读需求（计数）共用一个 Repository，方法名表达业务含义**。
 *
 * <p>门店范围（storeId）由业务层从登录上下文取好后传入，Repository 不读 {@code UserContext}。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class StatisticsCountRepository {

    private final AfterSaleStatisticsMapper afterSaleStatisticsMapper;
    private final BillStatisticsMapper billStatisticsMapper;
    private final DistributionCashStatisticsMapper distributionCashStatisticsMapper;
    private final SeckillStatisticsMapper seckillStatisticsMapper;
    private final OrderComplaintStatisticsMapper orderComplaintStatisticsMapper;
    private final StoreStatisticsMapper storeStatisticsMapper;
    private final MemberEvaluationStatisticsMapper memberEvaluationStatisticsMapper;

    /**
     * 统计指定状态的结算单数量。
     *
     * @param status  结算单状态
     * @param storeId 店铺 ID，为空表示不限制（平台端）
     * @return 数量
     */
    public long countBills(BillStatusEnum status, String storeId) {
        LambdaQueryWrapper<Bill> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Bill::getBillStatus, status.name());
        wrapper.eq(storeId != null, Bill::getStoreId, storeId);
        return billStatisticsMapper.selectCount(wrapper);
    }

    /**
     * 统计待审核的分销佣金提现申请数量。
     *
     * @return 数量
     */
    public long countApplyingDistributionCash() {
        QueryWrapper<DistributionCash> wrapper = Wrappers.query();
        wrapper.eq("distribution_cash_status", WithdrawStatusEnum.APPLY.name());
        return distributionCashStatisticsMapper.selectCount(wrapper);
    }

    /**
     * 统计可申请的秒杀活动数量（申请截止时间未过且活动进行中）。
     *
     * @return 数量
     */
    public long countApplicableSeckill() {
        QueryWrapper<Seckill> wrapper = Wrappers.query();
        // 用 new Date() 而不是 hutool：架构规则禁止业务代码直接依赖 cn.hutool
        wrapper.ge("apply_end_time", new Date());
        wrapper.and(PromotionTools.queryPromotionStatus(PromotionsStatusEnum.START));
        return seckillStatisticsMapper.selectCount(wrapper);
    }

    /**
     * 统计未完成的交易投诉数量。
     *
     * @param storeId 店铺 ID，为空表示不限制（平台端）
     * @return 数量
     */
    public long countPendingComplaints(String storeId) {
        QueryWrapper<OrderComplaint> wrapper = Wrappers.query();
        wrapper.ne("complain_status", ComplaintStatusEnum.COMPLETE.name());
        wrapper.eq(storeId != null, "store_id", storeId);
        return orderComplaintStatisticsMapper.selectCount(wrapper);
    }

    /**
     * 统计指定状态的店铺数量，可选「创建时间不早于某时刻」。
     *
     * @param status      店铺状态
     * @param createdFrom 创建时间下限，为空表示不限
     * @return 数量
     */
    public long countStores(StoreStatusEnum status, Date createdFrom) {
        LambdaQueryWrapper<Store> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Store::getStoreDisable, status.name());
        wrapper.ge(createdFrom != null, Store::getCreateTime, createdFrom);
        return storeStatisticsMapper.selectCount(wrapper);
    }

    /**
     * 统计某时刻之后的商品评价数量。
     *
     * @param from 时间下限
     * @return 数量
     */
    public long countEvaluationsSince(Date from) {
        return memberEvaluationStatisticsMapper.selectCount(
                new LambdaQueryWrapper<MemberEvaluation>().ge(MemberEvaluation::getCreateTime, from));
    }

    /**
     * 统计待回复的商品评价数量。
     *
     * @param storeId 店铺 ID，为空表示不限制（平台端）
     * @return 数量
     */
    public long countUnrepliedEvaluations(String storeId) {
        QueryWrapper<MemberEvaluation> wrapper = Wrappers.query();
        wrapper.eq(storeId != null, "store_id", storeId);
        wrapper.eq("reply_status", false);
        return memberEvaluationStatisticsMapper.selectCount(wrapper);
    }

    /**
     * 统计待处理的售后申请数量。
     *
     * @param serviceType 售后类型，为空表示不限
     * @param storeId     店铺 ID，为空表示不限制（平台端）
     * @return 数量
     */
    public long countApplyingAfterSales(String serviceType, String storeId) {
        LambdaQueryWrapper<AfterSale> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AfterSale::getServiceStatus, AfterSaleStatusEnum.APPLY.name());
        wrapper.eq(serviceType != null && !serviceType.isEmpty(), AfterSale::getServiceType, serviceType);
        wrapper.eq(storeId != null, AfterSale::getStoreId, storeId);
        return afterSaleStatisticsMapper.selectCount(wrapper);
    }

    /**
     * 售后统计分页（按创建时间区间 + 店铺过滤）。
     *
     * @param page    分页参数
     * @param start   起始时间
     * @param end     结束时间
     * @param storeId 店铺 ID，为空表示不限制
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<AfterSale> pageAfterSales(
            com.baomidou.mybatisplus.core.metadata.IPage<AfterSale> page,
            java.util.Date start,
            java.util.Date end,
            String storeId) {
        LambdaQueryWrapper<AfterSale> wrapper = Wrappers.lambdaQuery();
        wrapper.between(AfterSale::getCreateTime, start, end);
        wrapper.eq(storeId != null && !storeId.isEmpty(), AfterSale::getStoreId, storeId);
        return afterSaleStatisticsMapper.selectPage(page, wrapper);
    }
}
