package cn.lili.modules.order.order.repository;

import cn.lili.modules.order.order.entity.dos.OrderItem;
import cn.lili.modules.order.order.mapper.OrderItemMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 订单明细（子订单）数据访问。
 *
 * <p>订单明细的写入几乎都是「按订单号批量改某个状态」。以前这些条件散在
 * {@code OrderStatusSupport}、{@code OrderDeliverySupport}、{@code ECouponOrderLifecycleSupport}
 * 和售后相关类里，同一个「把整单明细置为不可售后」被写了三四遍。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}：方法名描述意图，
 * 不对外暴露 Wrapper；读返回实体，写返回影响行数。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class OrderItemRepository {

    private final OrderItemMapper orderItemMapper;

    /**
     * 按订单号查全部明细。
     *
     * @param orderSn 订单号
     * @return 明细列表
     */
    public List<OrderItem> listByOrderSn(String orderSn) {
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderSn, orderSn));
    }

    /**
     * 按订单号批量查明细（多单场景，如积分、分销、支付成功后的批量处理）。
     *
     * @param orderSns 订单号集合
     * @return 明细列表
     */
    public List<OrderItem> listByOrderSns(Collection<String> orderSns) {
        if (orderSns == null || orderSns.isEmpty()) {
            return List.of();
        }
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderSn, orderSns));
    }

    /**
     * 按明细号查单条明细。
     *
     * @param sn 明细号
     * @return 明细（不存在时为空）
     */
    public Optional<OrderItem> findBySn(String sn) {
        return Optional.ofNullable(
                orderItemMapper.selectOne(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getSn, sn)));
    }

    /**
     * 按订单号 + SKU 查明细（投诉、售后定位商品用）。
     *
     * @param orderSn 订单号
     * @param skuId   SKU ID
     * @return 明细（不存在时为空）
     */
    public Optional<OrderItem> findByOrderSnAndSku(String orderSn, String skuId) {
        return Optional.ofNullable(orderItemMapper.selectOne(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderSn, orderSn)
                .eq(OrderItem::getSkuId, skuId)));
    }

    /**
     * 按明细号更新评价状态。
     *
     * @param sn     明细号
     * @param status 评价状态
     * @return 影响行数
     */
    public int updateCommentStatusBySn(String sn, String status) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>().eq(OrderItem::getSn, sn).set(OrderItem::getCommentStatus, status));
    }

    /**
     * 按明细号把评价状态从未评价推进到已评价（CAS，重复提交只生效一次）。
     *
     * @param sn         明细号
     * @param fromStatus 期望的当前状态
     * @param toStatus   目标状态
     * @return 影响行数；0 表示状态已不是 {@code fromStatus}
     */
    public int transitionCommentStatus(String sn, String fromStatus, String toStatus) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>()
                        .eq(OrderItem::getSn, sn)
                        .eq(OrderItem::getCommentStatus, fromStatus)
                        .set(OrderItem::getCommentStatus, toStatus));
    }

    /**
     * 按明细号更新售后状态。
     *
     * @param sn     明细号
     * @param status 售后状态
     * @return 影响行数
     */
    public int updateAfterSaleStatusBySn(String sn, String status) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>()
                        .eq(OrderItem::getSn, sn)
                        .set(OrderItem::getAfterSaleStatus, status));
    }

    /**
     * 按明细号回写退款结果（是否退款 + 退款金额）。
     *
     * @param sn          明细号
     * @param isRefund    退款标记
     * @param refundPrice 退款金额
     * @return 影响行数
     */
    public int updateRefundBySn(String sn, String isRefund, Double refundPrice) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>()
                        .eq(OrderItem::getSn, sn)
                        .set(OrderItem::getIsRefund, isRefund)
                        .set(OrderItem::getRefundPrice, refundPrice));
    }

    /**
     * 整单明细置为「已完成评价前置状态」——订单完成时把 `comment_status` 置为未评价。
     *
     * @param orderSn 订单号
     * @param status  评价状态
     * @return 影响行数
     */
    public int updateCommentStatusByOrderSn(String orderSn, String status) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>()
                        .eq(OrderItem::getOrderSn, orderSn)
                        .set(OrderItem::getCommentStatus, status));
    }

    /**
     * 取消订单时整单明细的售后/投诉收尾。
     *
     * <p>已支付且非提货卡订单才把明细标为全额退款（`refund_price = flow_price`）；
     * 未支付订单只关掉售后与投诉入口。
     *
     * @param orderSn    订单号
     * @param markRefund 是否标记全额退款
     * @param isRefund   退款标记值
     * @param afterSale  售后状态
     * @param complain   投诉状态
     * @return 影响行数
     */
    public int closeItemsOnCancel(
            String orderSn, boolean markRefund, String isRefund, String afterSale, String complain) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>()
                        .eq(OrderItem::getOrderSn, orderSn)
                        .set(markRefund, OrderItem::getIsRefund, isRefund)
                        .setSql(markRefund, "refund_price = flow_price")
                        .set(OrderItem::getAfterSaleStatus, afterSale)
                        .set(OrderItem::getComplainStatus, complain));
    }

    /**
     * 发货收尾：整单明细的售后入口置为「可申请/已过期」。
     *
     * @param orderSn  订单号
     * @param afterSale 售后状态（提货卡订单为已过期，其余为未申请）
     * @param complain  投诉状态
     * @return 影响行数
     */
    public int markDeliveredItems(String orderSn, String afterSale, String complain) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>()
                        .eq(OrderItem::getOrderSn, orderSn)
                        .set(OrderItem::getAfterSaleStatus, afterSale)
                        .set(OrderItem::getComplainStatus, complain));
    }

    /**
     * 把整单明细的投诉状态置为指定值。
     *
     * @param orderSn 订单号
     * @param status  投诉状态
     * @return 影响行数
     */
    public int updateComplainStatusByOrderSn(String orderSn, String status) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>()
                        .eq(OrderItem::getOrderSn, orderSn)
                        .set(OrderItem::getComplainStatus, status));
    }

    /**
     * 订单软删除时同步软删除明细。
     *
     * @param orderSn 订单号
     * @return 影响行数
     */
    public int markDeletedByOrderSn(String orderSn) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>()
                        .eq(OrderItem::getOrderSn, orderSn)
                        .set(OrderItem::getDeleteFlag, true));
    }

    /**
     * 把整单明细标记为全额退款（电子券取消时使用）。
     *
     * @param orderSn  订单号
     * @param isRefund 退款标记
     * @return 影响行数
     */
    public int markAllItemsRefunded(String orderSn, String isRefund) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>()
                        .eq(OrderItem::getOrderSn, orderSn)
                        .set(OrderItem::getIsRefund, isRefund));
    }

    /**
     * 售后同步回写明细：退货数量、已退金额、售后状态，可选地同时更新退款标记。
     *
     * <p>售后流程里「退款标记」并非每次都要写（申请中保持原值），所以用一个可空参数表达，
     * 而不是让业务层再拼一次 Wrapper。
     *
     * @param sn               明细号
     * @param afterSaleStatus  售后状态
     * @param returnGoodsNumber 退货数量
     * @param refundPrice      已退金额
     * @param isRefund         退款标记，为 null 时不更新
     * @return 影响行数
     */
    public int syncAfterSale(
            String sn, String afterSaleStatus, Integer returnGoodsNumber, Double refundPrice, String isRefund) {
        return orderItemMapper.update(
                null,
                new LambdaUpdateWrapper<OrderItem>()
                        .eq(OrderItem::getSn, sn)
                        .set(OrderItem::getAfterSaleStatus, afterSaleStatus)
                        .set(OrderItem::getReturnGoodsNumber, returnGoodsNumber)
                        .set(OrderItem::getRefundPrice, refundPrice)
                        .set(isRefund != null, OrderItem::getIsRefund, isRefund));
    }
    /**
     * 查时间区间内「未整单退款」的订单项（优惠金额统计用）。
     *
     * @param start 起始时间
     * @param end   结束时间
     * @return 订单项列表
     */
    public java.util.List<OrderItem> listNotAllRefundedBetween(java.util.Date start, java.util.Date end) {
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .ne(OrderItem::getIsRefund, "ALL_REFUND")
                .between(OrderItem::getCreateTime, start, end));
    }
}
