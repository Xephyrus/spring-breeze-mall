package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.MemberCoupon;
import cn.breeze.modules.promotion.mapper.MemberCouponMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员优惠券数据访问。
 *
 * <p>**这是全场唯一「一张券只能核销一次」的落点**。`markUsedCas` 是条件更新：
 * 只有仍是 `NEW` 且属于该会员时才改成 `USED`，返回 false 表示已被并发核销/关闭，
 * 调用方必须让整笔交易回滚——否则同一张券会被两个订单同时抵扣。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class MemberCouponRepository {

    private final MemberCouponMapper memberCouponMapper;

    /**
     * 该会员已领取的某张券数量（领券上限判断）。
     *
     * @param couponId 优惠券主键
     * @param memberId 会员主键
     * @return 已领数量
     */
    public long countByCouponIdAndMemberId(String couponId, String memberId) {
        return memberCouponMapper.selectCount(new LambdaQueryWrapper<MemberCoupon>()
                .eq(MemberCoupon::getCouponId, couponId)
                .eq(MemberCoupon::getMemberId, memberId));
    }

    /**
     * 当前会员在若干店铺（含平台）下可用、且满足门槛的券。
     *
     * <p>范围条件是**分组或**：`(scope_id like ? OR scope_type = ALL)`。
     * 拆成两个并列 eq/like 会让条件互斥，一张券都查不出来。
     *
     * @param page      分页参数
     * @param storeIds  店铺主键集合（含平台标识）
     * @param memberId  会员主键
     * @param scopeId   范围标识（模糊）
     * @param totalPrice 订单金额
     * @param now       当前时间（券未过期）
     * @return 分页结果
     */
    public IPage<MemberCoupon> pageUsable(
            IPage<MemberCoupon> page,
            Collection<String> storeIds,
            String memberId,
            String scopeId,
            Double totalPrice,
            Date now) {
        return memberCouponMapper.selectPage(
                page,
                new LambdaQueryWrapper<MemberCoupon>()
                        .in(MemberCoupon::getStoreId, storeIds)
                        .eq(MemberCoupon::getMemberId, memberId)
                        .and(i -> i.like(MemberCoupon::getScopeId, scopeId)
                                .or(j -> j.eq(MemberCoupon::getScopeType, "ALL")))
                        .eq(MemberCoupon::getMemberCouponStatus, "NEW")
                        .le(MemberCoupon::getConsumeThreshold, totalPrice)
                        .ge(MemberCoupon::getEndTime, now));
    }

    /**
     * 指定券里当前会员可用、且**限定了范围**的券（下单时算最优券）。
     *
     * @param memberId   会员主键
     * @param couponIds  优惠券主键集合
     * @param totalPrice 订单金额
     * @param now        当前时间
     * @param scopeTypeAll 全品类标识（用于排除）
     * @param newStatus  未使用状态
     * @return 券列表
     */
    public List<MemberCoupon> listCurrentGoodsCanUse(
            String memberId,
            Collection<String> couponIds,
            Double totalPrice,
            Date now,
            String scopeTypeAll,
            String newStatus) {
        return memberCouponMapper.selectList(new LambdaQueryWrapper<MemberCoupon>()
                .eq(MemberCoupon::getMemberId, memberId)
                .eq(MemberCoupon::getMemberCouponStatus, newStatus)
                .in(MemberCoupon::getCouponId, couponIds)
                .ne(MemberCoupon::getScopeType, scopeTypeAll)
                .le(MemberCoupon::getConsumeThreshold, totalPrice)
                .ge(MemberCoupon::getEndTime, now));
    }

    /**
     * 当前会员的全品类券（店铺范围或平台券）。
     *
     * @param memberId  会员主键
     * @param storeIds  店铺主键集合
     * @param now       当前时间
     * @param scopeTypeAll 全品类标识
     * @param newStatus 未使用状态
     * @return 券列表
     */
    public List<MemberCoupon> listAllScopeByMember(
            String memberId, Collection<String> storeIds, Date now, String scopeTypeAll, String newStatus) {
        return memberCouponMapper.selectList(new LambdaQueryWrapper<MemberCoupon>()
                .eq(MemberCoupon::getMemberId, memberId)
                .eq(MemberCoupon::getMemberCouponStatus, newStatus)
                .eq(MemberCoupon::getScopeType, scopeTypeAll)
                .ge(MemberCoupon::getEndTime, now)
                .and(i -> i.in(MemberCoupon::getStoreId, storeIds).or(j -> j.eq(MemberCoupon::getPlatformFlag, true))));
    }

    /**
     * 当前会员未使用的券张数（角标）。
     *
     * <p>显式带 `delete_flag = false`：作废的券会被打上删除标记但仍留在表里，
     * 不带这个条件会让角标虚高。
     *
     * @param memberId 会员主键
     * @param newStatus 未使用状态
     * @return 张数
     */
    public long countUnusedByMember(String memberId, String newStatus) {
        return memberCouponMapper.selectCount(new LambdaQueryWrapper<MemberCoupon>()
                .eq(MemberCoupon::getMemberId, memberId)
                .eq(MemberCoupon::getMemberCouponStatus, newStatus)
                .eq(MemberCoupon::getDeleteFlag, false));
    }

    /**
     * 核销一张券（CAS）：只有「属于该会员 + 仍是 NEW」才能改成 USED。
     *
     * @param id         会员券主键
     * @param memberId   会员主键
     * @param fromStatus 允许核销的当前状态
     * @param toStatus   核销后的状态
     * @param consumedAt 核销时间
     * @return true 表示本次抢到核销权
     */
    public boolean markUsedCas(String id, String memberId, String fromStatus, String toStatus, Date consumedAt) {
        return memberCouponMapper.update(
                        null,
                        new LambdaUpdateWrapper<MemberCoupon>()
                                .eq(MemberCoupon::getId, id)
                                .eq(MemberCoupon::getMemberId, memberId)
                                .eq(MemberCoupon::getMemberCouponStatus, fromStatus)
                                .set(MemberCoupon::getMemberCouponStatus, toStatus)
                                .set(MemberCoupon::getConsumptionTime, consumedAt))
                > 0;
    }

    /**
     * 作废单张券（置为关闭）。
     *
     * @param id     会员券主键
     * @param closed 关闭状态
     * @return 影响行数
     */
    public int markClosed(String id, String closed) {
        return memberCouponMapper.update(
                null,
                new LambdaUpdateWrapper<MemberCoupon>()
                        .eq(MemberCoupon::getId, id)
                        .set(MemberCoupon::getMemberCouponStatus, closed));
    }

    /**
     * 批量作废某几张券对应的所有会员券（券活动关闭时）。
     *
     * @param couponIds 优惠券主键集合
     * @param closed    关闭状态
     * @return 影响行数
     */
    public int closeByCouponIds(Collection<String> couponIds, String closed) {
        if (couponIds == null || couponIds.isEmpty()) {
            return 0;
        }
        return memberCouponMapper.update(
                null,
                new LambdaUpdateWrapper<MemberCoupon>()
                        .in(MemberCoupon::getCouponId, couponIds)
                        .set(MemberCoupon::getMemberCouponStatus, closed));
    }

    /**
     * 撤销核销：把券退回未使用并清空核销时间（订单取消/售后）。
     *
     * @param memberCouponIds 会员券主键集合
     * @param newStatus       未使用状态
     * @return 影响行数
     */
    public int recoverToNew(Collection<String> memberCouponIds, String newStatus) {
        if (memberCouponIds == null || memberCouponIds.isEmpty()) {
            return 0;
        }
        return memberCouponMapper.update(
                null,
                new LambdaUpdateWrapper<MemberCoupon>()
                        .in(MemberCoupon::getId, memberCouponIds)
                        .set(MemberCoupon::getMemberCouponStatus, newStatus)
                        .set(MemberCoupon::getConsumptionTime, null));
    }

    /**
     * 彻底作废某张优惠券下所有已领取的券（打删除标记）。
     *
     * @param couponId 优惠券主键
     * @param closed   关闭状态
     * @return 影响行数
     */
    public int voidByCouponId(String couponId, String closed) {
        return memberCouponMapper.update(
                null,
                new LambdaUpdateWrapper<MemberCoupon>()
                        .in(MemberCoupon::getCouponId, couponId)
                        .set(MemberCoupon::getMemberCouponStatus, closed)
                        .set(MemberCoupon::getDeleteFlag, true));
    }

    /**
     * 该会员持有某张券的数量。
     *
     * @param memberId 会员主键
     * @param couponId 优惠券主键
     * @return 数量
     */
    public long countByMemberAndCoupon(String memberId, String couponId) {
        return memberCouponMapper.selectCount(new LambdaQueryWrapper<MemberCoupon>()
                .eq(MemberCoupon::getMemberId, memberId)
                .eq(MemberCoupon::getCouponId, couponId));
    }

    /**
     * 某张券的领取记录分页。
     *
     * @param page     分页参数
     * @param couponId 优惠券主键
     * @return 分页结果
     */
    public IPage<MemberCoupon> pageByCouponId(IPage<MemberCoupon> page, String couponId) {
        return memberCouponMapper.selectPage(
                page, new LambdaQueryWrapper<MemberCoupon>().eq(MemberCoupon::getCouponId, couponId));
    }

    /**
     * 把已过期但仍是 NEW 的券置为过期（定时任务/进入我的优惠券时触发）。
     *
     * @param memberId 会员主键，可为空（空表示全量）
     * @param fromStatus 未使用状态
     * @param toStatus   过期状态
     * @param now        当前时间
     * @return 影响行数
     */
    public int markExpired(String memberId, String fromStatus, String toStatus, Date now) {
        return memberCouponMapper.update(
                null,
                new LambdaUpdateWrapper<MemberCoupon>()
                        .eq(memberId != null && !memberId.isEmpty(), MemberCoupon::getMemberId, memberId)
                        .eq(MemberCoupon::getMemberCouponStatus, fromStatus)
                        .le(MemberCoupon::getEndTime, now)
                        .set(MemberCoupon::getMemberCouponStatus, toStatus));
    }

    /**
     * 按主键查询客户优惠券。
     *
     * @param id 主键
     * @return 客户优惠券（不存在时为空）
     */
    public java.util.Optional<MemberCoupon> findById(String id) {
        return java.util.Optional.ofNullable(memberCouponMapper.selectById(id));
    }

    /**
     * 店铺改名后同步更新客户优惠券里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return memberCouponMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<MemberCoupon>lambdaUpdate()
                        .eq(MemberCoupon::getStoreId, storeId)
                        .set(MemberCoupon::getStoreName, storeName));
    }

    /**
     * 把已过期但状态仍为「未使用」的优惠券标记为过期。
     *
     * @param now 当前时间
     * @return 受影响行数
     */
    public int expireOverdue(java.util.Date now) {
        return memberCouponMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<MemberCoupon>lambdaUpdate()
                        .eq(
                                MemberCoupon::getMemberCouponStatus,
                                cn.breeze.modules.promotion.entity.enums.MemberCouponStatusEnum.NEW.name())
                        .le(MemberCoupon::getEndTime, now)
                        .set(
                                MemberCoupon::getMemberCouponStatus,
                                cn.breeze.modules.promotion.entity.enums.MemberCouponStatusEnum.EXPIRE.name()));
    }

    /**
     * 物理删除结束时间早于指定时间的优惠券。
     *
     * @param before 时间点
     * @return 删除行数
     */
    public int purgeEndedBefore(java.util.Date before) {
        return memberCouponMapper.delete(com.baomidou.mybatisplus.core.toolkit.Wrappers.<MemberCoupon>lambdaQuery()
                .le(MemberCoupon::getEndTime, before));
    }

    /**
     * 批量新增客户优惠券。
     *
     * @param list 客户优惠券列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<MemberCoupon> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (MemberCoupon item : list) {
            inserted += memberCouponMapper.insert(item);
        }
        return inserted == list.size();
    }

    /**
     * 按条件查单条客户优惠券（多行时不抛异常）。
     *
     * @param wrapper 查询条件
     * @return 客户优惠券（不存在时为空）
     */
    public java.util.Optional<MemberCoupon> findOneMatching(
            com.baomidou.mybatisplus.core.conditions.Wrapper<MemberCoupon> wrapper) {
        return java.util.Optional.ofNullable(memberCouponMapper.selectOne(wrapper, false));
    }

    /**
     * 按主键集合批量查询客户优惠券。
     *
     * @param ids 主键集合
     * @return 客户优惠券列表
     */
    public List<MemberCoupon> listByIds(java.util.Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return memberCouponMapper.selectByIds(ids);
    }

    /**
     * 客户优惠券分页（条件由搜索参数提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<MemberCoupon> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<MemberCoupon> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<MemberCoupon> wrapper) {
        return (com.baomidou.mybatisplus.extension.plugins.pagination.Page<MemberCoupon>)
                memberCouponMapper.selectPage(page, wrapper);
    }

    /**
     * 客户优惠券列表（条件由搜索参数提供）。
     *
     * @param wrapper 查询条件
     * @return 优惠券列表
     */
    public List<MemberCoupon> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<MemberCoupon> wrapper) {
        return memberCouponMapper.selectList(wrapper);
    }

    /**
     * 客户优惠券分页（联表优惠券信息）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<
                    cn.breeze.modules.promotion.entity.vos.MemberCouponVO>
            pageWithCoupon(
                    com.baomidou.mybatisplus.extension.plugins.pagination.Page<MemberCoupon> page,
                    com.baomidou.mybatisplus.core.conditions.Wrapper<
                                    cn.breeze.modules.promotion.entity.vos.MemberCouponVO>
                            wrapper) {
        return memberCouponMapper.getMemberCoupons(page, wrapper);
    }

    /**
     * 新增客户优惠券。
     *
     * @param memberCoupon 客户优惠券
     * @return 是否成功
     */
    public boolean insert(MemberCoupon memberCoupon) {
        return memberCouponMapper.insert(memberCoupon) > 0;
    }
}
