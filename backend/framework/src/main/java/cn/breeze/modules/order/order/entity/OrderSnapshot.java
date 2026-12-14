package cn.breeze.modules.order.order.entity;

/**
 * 订单快照只读视图。
 *
 * <p>供「只读取订单状态类字段」的内部工具方法使用：{@code Order} 实体与
 * {@code OrderBaseVO} 扁平视图都实现它，这样卡密履约、订单类型判定等逻辑
 * 不必为了一个 VO 再复制一份方法，也不必把实体重新塞回服务层。
 *
 * @author Bulishi
 */
public interface OrderSnapshot {

    /**
     * 订单编号
     *
     * @return 订单编号
     */
    String getSn();

    /**
     * 订单类型
     *
     * @return 订单类型
     */
    String getOrderType();

    /**
     * 订单状态
     *
     * @return 订单状态
     */
    String getOrderStatus();

    /**
     * 支付状态
     *
     * @return 支付状态
     */
    String getPayStatus();

    /**
     * 订单促销类型
     *
     * @return 订单促销类型
     */
    String getOrderPromotionType();

    /**
     * 父订单编号
     *
     * @return 父订单编号
     */
    String getParentOrderSn();

    /**
     * 取消原因
     *
     * @return 取消原因
     */
    String getCancelReason();

    /**
     * 店铺ID
     *
     * @return 店铺ID
     */
    String getStoreId();
}
