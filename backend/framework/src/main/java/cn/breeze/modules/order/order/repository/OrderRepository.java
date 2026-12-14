package cn.breeze.modules.order.order.repository;

import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 订单主表数据访问。
 *
 * <p>先收「按单号查」这一组高频意图：以前同一个「按单号查订单」在 20 多个地方各写一遍，
 * 有的带店铺/会员范围、有的不带，语义漂移没人发现。</p>
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}：方法名描述意图，
 * 不对外暴露 Wrapper；读返回实体/分页，写返回 void 或影响行数。</p>
 *
 * <p>本批只收 appointment 跨域需要的 4 个方法；订单域自身的状态流转查询
 * （条件更新、加锁查、归属字段子集等）留在后续批次，避免一次性改动过多构造器、
 * 牵连十几处测试装配。</p>
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Repository
@RequiredArgsConstructor
public class OrderRepository {

    private final OrderMapper orderMapper;

    /**
     * 按单号查订单（不过滤删除标记，与历史实现一致）。
     *
     * @param sn 订单号
     * @return 订单（不存在时为空）
     */
    public Optional<Order> findBySn(String sn) {
        return Optional.ofNullable(orderMapper.selectOne(new LambdaQueryWrapper<Order>().eq(Order::getSn, sn)));
    }

    /**
     * 按单号 + 店铺查订单，用于店铺维度的越权校验。
     *
     * @param sn      订单号
     * @param storeId 店铺 ID
     * @return 订单（不存在时为空）
     */
    public Optional<Order> findBySnAndStore(String sn, String storeId) {
        return Optional.ofNullable(orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getSn, sn).eq(Order::getStoreId, storeId)));
    }

    /**
     * 按单号 + 会员查订单，用于买家维度的越权校验。
     *
     * @param sn       订单号
     * @param memberId 会员 ID
     * @return 订单（不存在时为空）
     */
    public Optional<Order> findBySnAndMember(String sn, String memberId) {
        return Optional.ofNullable(orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getSn, sn).eq(Order::getMemberId, memberId)));
    }

    /**
     * 按单号批量查订单。
     *
     * @param sns 订单号集合
     * @return 订单列表
     */
    public List<Order> listBySns(Collection<String> sns) {
        if (sns == null || sns.isEmpty()) {
            return List.of();
        }
        return orderMapper.selectList(new LambdaQueryWrapper<Order>().in(Order::getSn, sns));
    }

    /**
     * 状态迁移：只允许从 {@code allowedFrom} 里的状态迁到 {@code target}。
     *
     * <p>把「合法旧状态」作为参数显式传进来，而不是在 Repository 里硬编码状态机——
     * 规则属于业务层，Repository 只负责把条件拼成一条 CAS UPDATE。
     *
     * @param sn          订单号
     * @param allowedFrom 允许的当前状态集合
     * @param target      目标状态
     * @return 影响行数；0 表示状态已被并发修改
     */
    public int transitionStatus(String sn, Collection<String> allowedFrom, String target) {
        if (allowedFrom == null || allowedFrom.isEmpty()) {
            return 0;
        }
        return orderMapper.update(
                null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getSn, sn)
                        .in(Order::getOrderStatus, allowedFrom)
                        .set(Order::getOrderStatus, target));
    }

    /**
     * 带订单类型校验的状态迁移（虚拟商品、预约单、电子券等专用流程）。
     *
     * @param sn          订单号
     * @param orderType   订单类型
     * @param allowedFrom 允许的当前状态集合
     * @param target      目标状态
     * @return 影响行数；0 表示类型不符或状态已被并发修改
     */
    public int transitionStatusIfType(String sn, String orderType, Collection<String> allowedFrom, String target) {
        if (allowedFrom == null || allowedFrom.isEmpty()) {
            return 0;
        }
        return orderMapper.update(
                null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getSn, sn)
                        .eq(Order::getOrderType, orderType)
                        .in(Order::getOrderStatus, allowedFrom)
                        .set(Order::getOrderStatus, target));
    }

    /**
     * 取消订单：只允许从 {@code allowedFrom} 里的状态取消，同时写入取消原因。
     *
     * @param sn          订单号
     * @param allowedFrom 允许的当前状态集合
     * @param reason      取消原因
     * @return 影响行数；0 表示状态已被并发修改
     */
    public int cancelWithReason(String sn, Collection<String> allowedFrom, String reason) {
        if (allowedFrom == null || allowedFrom.isEmpty()) {
            return 0;
        }
        return orderMapper.update(
                null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getSn, sn)
                        .in(Order::getOrderStatus, allowedFrom)
                        .set(Order::getOrderStatus, "CANCELLED")
                        .set(Order::getCancelReason, reason));
    }

    /**
     * 发货收尾：把订单置为已发货，同时写物流快照。
     *
     * <p>只允许从 {@code allowedFrom}（通常是 `UNDELIVERED` / `PARTS_DELIVERED`）迁移：
     * 之前这里是「无守卫 + 整实体 updateById」，并发下会把已取消订单写成已发货。
     *
     * @param sn            订单号
     * @param allowedFrom   允许的当前状态
     * @param logisticsCode 物流公司编码，可为 null
     * @param logisticsName 物流公司名称，可为 null
     * @param logisticsNo   物流单号，可为 null
     * @param logisticsTime 发货时间
     * @return 影响行数；0 表示状态已被并发修改
     */
    public int markDelivered(
            String sn,
            Collection<String> allowedFrom,
            String logisticsCode,
            String logisticsName,
            String logisticsNo,
            java.util.Date logisticsTime) {
        if (allowedFrom == null || allowedFrom.isEmpty()) {
            return 0;
        }
        return orderMapper.update(
                null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getSn, sn)
                        .in(Order::getOrderStatus, allowedFrom)
                        .set(Order::getOrderStatus, "DELIVERED")
                        .set(Order::getDeliverStatus, "DELIVERED")
                        .set(Order::getLogisticsCode, logisticsCode)
                        .set(Order::getLogisticsName, logisticsName)
                        .set(Order::getLogisticsNo, logisticsNo)
                        .set(Order::getLogisticsTime, logisticsTime));
    }

    /**
     * 部分发货：`UNDELIVERED` 且未发完时把订单置为部分发货。
     *
     * @param sn 订单号
     * @return 影响行数；0 表示状态已被并发修改
     */
    public int markPartsDelivered(String sn) {
        return orderMapper.update(
                null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getSn, sn)
                        .eq(Order::getOrderStatus, "UNDELIVERED")
                        .set(Order::getOrderStatus, "PARTS_DELIVERED")
                        .set(Order::getDeliverStatus, "PARTS_DELIVERED"));
    }

    /**
     * 订单完成：只允许从 {@code allowedFrom}（已发货 / 待核验 / 待自提）进入，同时写完成时间。
     *
     * <p>之前用的是 `notIn(CANCELLED, COMPLETED)`，等于放行 `UNPAID`、`PAID`、`UNDELIVERED`——
     * 上游校验一旦漏掉就会产生「没付钱却已完成」的订单。改成白名单后，非法状态影响行数为 0。
     *
     * @param sn          订单号
     * @param allowedFrom 允许的当前状态集合
     * @param completeTime 完成时间
     * @return 影响行数；0 表示状态不合法或已被并发修改
     */
    public int complete(String sn, Collection<String> allowedFrom, java.util.Date completeTime) {
        if (allowedFrom == null || allowedFrom.isEmpty()) {
            return 0;
        }
        return orderMapper.update(
                null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getSn, sn)
                        .in(Order::getOrderStatus, allowedFrom)
                        .set(Order::getOrderStatus, "COMPLETED")
                        .set(Order::getCompleteTime, completeTime));
    }

    /**
     * 支付记账：只有「未付款 + 待付款」的订单才允许被记成已支付。
     *
     * <p>条件里同时带 `order_status=UNPAID` 与 `pay_status=UNPAID`，保证重复支付回调只有第一次生效；
     * 返回 0 时调用方负责判定「并发期间已被别的流水记账」并走原路退款。
     *
     * @param sn            订单号
     * @param paymentTime   支付时间
     * @param paymentMethod 支付方式
     * @param receivableNo  支付流水号
     * @param canReturn     是否可退（提货卡订单与银行转账不可退）
     * @return 影响行数
     */
    public int markPaid(
            String sn, java.util.Date paymentTime, String paymentMethod, String receivableNo, boolean canReturn) {
        return orderMapper.update(
                null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getSn, sn)
                        .eq(Order::getOrderStatus, "UNPAID")
                        .eq(Order::getPayStatus, "UNPAID")
                        .set(Order::getPaymentTime, paymentTime)
                        .set(Order::getPaymentMethod, paymentMethod)
                        .set(Order::getPayStatus, "PAID")
                        .set(Order::getOrderStatus, "PAID")
                        .set(Order::getReceivableNo, receivableNo)
                        .set(Order::getCanReturn, canReturn));
    }

    /**
     * 只取订单归属字段（id / 会员 / 店铺），用于权限判断，避免把整单捞出来。
     *
     * @param sn 订单号
     * @return 订单（只填充归属字段，不存在时为空）
     */
    public Optional<Order> findOwnerBySn(String sn) {
        return Optional.ofNullable(orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .select(Order::getId, Order::getMemberId, Order::getStoreId)
                .eq(Order::getSn, sn)));
    }

    /**
     * 按核销码 + 店铺查**未删除**订单（核销前预览用）。
     *
     * @param verificationCode 核销码
     * @param storeId          店铺 ID
     * @return 订单（不存在时为空）
     */
    public Optional<Order> findActiveByVerificationCodeAndStore(String verificationCode, String storeId) {
        return Optional.ofNullable(orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getStoreId, storeId)
                .eq(Order::getVerificationCode, verificationCode)
                .eq(Order::getDeleteFlag, false)));
    }

    /**
     * 按核销码 + 店铺查「待核验 / 待自提」的订单（扫码提货用）。
     *
     * <p>状态条件必须一起收进来：只按核销码查会把已完成、已取消的单也捞进核销流程。
     *
     * @param storeId          店铺 ID
     * @param verificationCode 核销码
     * @return 订单（不存在时为空）
     */
    public Optional<Order> findTakeByVerificationCodeAndStore(String storeId, String verificationCode) {
        return Optional.ofNullable(orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .in(Order::getOrderStatus, "TAKE", "STAY_PICKED_UP")
                .eq(Order::getStoreId, storeId)
                .eq(Order::getVerificationCode, verificationCode)));
    }

    /**
     * 写订单完成时间（电子券履约收尾只更新时间，不改状态）。
     *
     * @param sn           订单号
     * @param completeTime 完成时间
     * @return 影响行数
     */
    public int markCompleteTime(String sn, java.util.Date completeTime) {
        return orderMapper.update(
                null, new LambdaUpdateWrapper<Order>().eq(Order::getSn, sn).set(Order::getCompleteTime, completeTime));
    }

    /**
     * 软删除订单。
     *
     * @param sn 订单号
     * @return 影响行数
     */
    public int markDeletedBySn(String sn) {
        return orderMapper.update(
                null, new LambdaUpdateWrapper<Order>().eq(Order::getSn, sn).set(Order::getDeleteFlag, true));
    }

    /**
     * 查某主单下的满赠电子卡券子单（详情页聚合用）。
     *
     * @param parentOrderSn 主单编号
     * @return 子单列表
     */
    public java.util.List<Order> listGiftECouponByParentSn(String parentOrderSn) {
        return orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getParentOrderSn, parentOrderSn)
                .eq(Order::getOrderPromotionType, "GIFT")
                .eq(Order::getOrderType, "E_COUPON"));
    }
    /**
     * 统计订单数（后台概览）：可选订单状态、店铺范围。
     *
     * @param orderStatus 订单状态，空不限制
     * @param storeId     店铺 ID，null 表示平台端看全部
     * @return 订单数
     */
    public long countForStatistics(String orderStatus, String storeId) {
        return orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(orderStatus != null && !orderStatus.isBlank(), Order::getOrderStatus, orderStatus)
                .eq(storeId != null, Order::getStoreId, storeId));
    }

    /**
     * 统计某时间区间内某支付方式的订单数。
     *
     * @param paymentMethod 支付方式，空不限制
     * @param start         起始时间
     * @param end           结束时间
     * @return 订单数
     */
    public long countByPaymentMethodBetween(String paymentMethod, java.util.Date start, java.util.Date end) {
        return orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(paymentMethod != null && !paymentMethod.isBlank(), Order::getPaymentMethod, paymentMethod)
                .between(Order::getCreateTime, start, end));
    }

    /**
     * 查会员全部指定支付状态的订单（招募条件统计自购金额与消费次数）。
     *
     * @param memberId  会员主键
     * @param payStatus 支付状态
     * @return 订单列表
     */
    public java.util.List<Order> listPaidByMember(String memberId, String payStatus) {
        return orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getMemberId, memberId).eq(Order::getPayStatus, payStatus));
    }
    /**
     * 按支付流水号查订单（同一笔微信支付可能拆成多个子订单）。
     *
     * @param receivableNo 支付流水号
     * @return 订单列表
     */
    public java.util.List<Order> listByReceivableNo(String receivableNo) {
        return orderMapper.selectList(new LambdaQueryWrapper<Order>().eq(Order::getReceivableNo, receivableNo));
    }
    /**
     * 回写订单渠道支付单号与支付方式（按订单号）。
     *
     * @param sn         订单号
     * @param payOrderNo 渠道支付单号
     * @param method     支付方式
     * @return 影响行数
     */
    public int updatePayOrderNoBySn(String sn, String payOrderNo, String method) {
        return orderMapper.update(
                null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getSn, sn)
                        .set(Order::getPayOrderNo, payOrderNo)
                        .set(Order::getPaymentMethod, method));
    }

    /**
     * 回写订单渠道支付单号与支付方式（按交易号，合并支付场景）。
     *
     * @param tradeSn    交易号
     * @param payOrderNo 渠道支付单号
     * @param method     支付方式
     * @return 影响行数
     */
    public int updatePayOrderNoByTradeSn(String tradeSn, String payOrderNo, String method) {
        return orderMapper.update(
                null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getTradeSn, tradeSn)
                        .set(Order::getPayOrderNo, payOrderNo)
                        .set(Order::getPaymentMethod, method));
    }

    /**
     * 查会员最近的已支付订单（支付成功页推荐去重用）。
     *
     * @param memberId  会员主键
     * @param payStatus 支付状态
     * @param limit     最多返回条数
     * @return 订单列表，创建时间倒序
     */
    public java.util.List<Order> listRecentPaidByMember(String memberId, String payStatus, int limit) {
        return orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMemberId, memberId)
                .eq(Order::getPayStatus, payStatus)
                .orderByDesc(Order::getCreateTime)
                .last("limit " + limit));
    }

    /**
     * 按交易号查订单（合并支付下一笔交易可能拆成多个子订单）。
     *
     * @param tradeSn 交易号
     * @return 订单列表
     */
    public java.util.List<Order> listByTradeSn(String tradeSn) {
        return orderMapper.selectList(new LambdaQueryWrapper<Order>().eq(Order::getTradeSn, tradeSn));
    }

    /**
     * 店铺改名后同步更新订单里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return orderMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<Order>lambdaUpdate()
                        .eq(Order::getStoreId, storeId)
                        .set(Order::getStoreName, storeName));
    }

    /**
     * 写入虚拟订单核销码。
     *
     * @param orderSn 订单号
     * @param code    核销码
     * @return 受影响行数
     */
    public int updateVerificationCode(String orderSn, String code) {
        return orderMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<Order>lambdaUpdate()
                        .eq(Order::getSn, orderSn)
                        .set(Order::getVerificationCode, code));
    }

    /**
     * 判断该店铺下核销码是否已被占用。
     *
     * @param storeId 店铺 ID
     * @param code    核销码
     * @return 是否已存在
     */
    public boolean existsVerificationCode(String storeId, String code) {
        return orderMapper.selectCount(com.baomidou.mybatisplus.core.toolkit.Wrappers.<Order>lambdaQuery()
                        .eq(Order::getStoreId, storeId)
                        .eq(Order::getVerificationCode, code))
                > 0;
    }

    /**
     * 批量新增订单。
     *
     * @param orders 订单列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (Order order : orders) {
            inserted += orderMapper.insert(order);
        }
        return inserted == orders.size();
    }

    /**
     * 按条件查询订单列表（定时任务/编辑器用）。
     *
     * @param wrapper 查询条件
     * @return 订单列表
     */
    public List<Order> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<Order> wrapper) {
        return orderMapper.selectList(wrapper);
    }

    /**
     * 新增订单。
     *
     * @param order 订单
     * @return 是否成功
     */
    public boolean insert(Order order) {
        return orderMapper.insert(order) > 0;
    }

    /**
     * 按主键更新订单。
     *
     * @param order 订单
     * @return 是否成功
     */
    public boolean updateById(Order order) {
        return orderMapper.updateById(order) > 0;
    }
}
