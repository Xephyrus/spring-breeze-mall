package cn.breeze.modules.order.order.service;

import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dto.OrderItemOperationDTO;
import cn.breeze.modules.order.order.entity.enums.CommentStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderComplaintStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderItemAfterSaleStatusEnum;
import java.util.Date;
import java.util.List;

/**
 * 子订单业务层
 *
 * @author Chopper
 * @since 2020/11/17 7:36 下午
 */
public interface OrderItemService {

    /**
     * 批量更新子订单。
     *
     * @param orderItems 子订单列表
     * @return 是否全部成功
     */
    boolean updateBatchById(java.util.List<OrderItem> orderItems);

    /**
     * 批量新增子订单（下单落库）。
     *
     * @param orderItems 子订单列表
     * @return 是否全部成功
     */
    boolean saveBatch(java.util.List<OrderItem> orderItems);

    /**
     * 查时间区间内未全额退款的子订单（统计运费/分销佣金用）。
     *
     * @param start 起始时间
     * @param end   结束时间
     * @return 子订单列表
     */
    java.util.List<OrderItem> listNotRefundedBetween(java.util.Date start, java.util.Date end);

    /**
     * 查付款时间内且未全额退款的子订单（可按店铺过滤）。
     *
     * @param start   起始时间
     * @param end     结束时间
     * @param storeId 店铺 ID，可为空
     * @return 子订单列表
     */
    java.util.List<OrderItem> listPaidNotRefunded(java.util.Date start, java.util.Date end, String storeId);

    /**
     * 虚拟订单核销后，把子订单重置为「可售后 / 可投诉」。
     *
     * @param orderSn 订单号
     * @return 受影响行数
     */
    int resetAfterVerification(String orderSn);

    /**
     * 把子订单的投诉状态批量置为过期。
     *
     * @param orderItemIds 子订单主键集合
     * @return 受影响行数
     */
    int markComplainExpired(java.util.Collection<String> orderItemIds);

    /**
     * 按订单号集合查询子订单（统计用）。
     *
     * @param orderSns 订单号集合
     * @return 子订单列表
     */
    java.util.List<OrderItem> listByOrderSns(java.util.Collection<String> orderSns);

    /**
     * 更新评论状态
     *
     * @param orderItemSn       子订单编号
     * @param commentStatusEnum 评论状态枚举
     */
    void updateCommentStatus(String orderItemSn, CommentStatusEnum commentStatusEnum);

    /**
     * 把「未评价」条件更新为「已评价」。
     *
     * <p>评价创建是「查状态 → 写评价 → 改状态」，并发提交（用户手点 + 系统自动好评）会各自写一条评价。
     * 用这个条件更新做抢占：只有抢到的请求才算评价成功，其余回滚。
     *
     * @param orderItemSn 子订单编号
     * @return true 表示本次抢占成功
     */
    boolean markCommentFinished(String orderItemSn);

    /**
     * 更新可申请售后状态
     *
     * @param orderItemSn                  子订单编号
     * @param orderItemAfterSaleStatusEnum 售后状态枚举
     */
    void updateAfterSaleStatus(String orderItemSn, OrderItemAfterSaleStatusEnum orderItemAfterSaleStatusEnum);

    /**
     * 更新售后状态
     * @param orderItem
     */
    void updateByAfterSale(OrderItem orderItem);

    /**
     * 更新订单可投诉状态
     *
     * @param orderSn            订单sn
     * @param skuId              商品skuId
     * @param complainId         订单交易投诉ID
     * @param complainStatusEnum 修改状态
     */
    void updateOrderItemsComplainStatus(
            String orderSn, String skuId, String complainId, OrderComplaintStatusEnum complainStatusEnum);

    /**
     * 根据子订单编号获取子订单信息
     *
     * @param sn 子订单编号
     * @return 子订单
     */
    OrderItem getBySn(String sn);

    /**
     * 根据订单编号获取子订单列表
     *
     * @param orderSn 订单编号
     * @return 子订单列表
     */
    List<OrderItem> getByOrderSn(String orderSn);

    /**
     * 子订单查询
     *
     * @param orderSn 订单编号
     * @param skuId   skuid
     * @return 子订单
     */
    OrderItem getByOrderSnAndSkuId(String orderSn, String skuId);

    /**
     * 查询待操作的子订单
     * @param orderItemOperationDTO 订单查询参数
     * @return 待操作的子订单列表
     */
    List<OrderItem> waitOperationOrderItem(OrderItemOperationDTO orderItemOperationDTO);
    /**
     * 更新子订单售后状态为过期
     * @param expiredTime 过期时间
     */
    void expiredAfterSaleStatus(Date expiredTime);
}
