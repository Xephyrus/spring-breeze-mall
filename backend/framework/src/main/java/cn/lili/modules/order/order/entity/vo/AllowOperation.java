package cn.lili.modules.order.order.entity.vo;

import cn.lili.common.utils.Strings;
import cn.lili.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.lili.modules.order.order.entity.dos.Order;
import cn.lili.modules.order.order.entity.enums.DeliverStatusEnum;
import cn.lili.modules.order.order.entity.enums.OrderStatusEnum;
import cn.lili.modules.order.order.entity.enums.OrderTypeEnum;
import cn.lili.modules.order.order.entity.enums.PayStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * 订单可进行的操作
 *
 * @author Chopper
 * @since 2020/11/17 7:29 下午
 */
@Data
public class AllowOperation implements Serializable {

    private static final long serialVersionUID = -5109440403955543227L;

    @Schema(description = "可以取消")
    private Boolean cancel = false;

    @Schema(description = "可以支付")
    private Boolean pay = false;

    @Schema(description = "可以发货")
    private Boolean ship = false;

    @Schema(description = "可以收货")
    private Boolean rog = false;

    @Schema(description = "是否允许查看物流信息")
    private Boolean showLogistics = false;

    @Schema(description = "是否允许更改收货人信息")
    private Boolean editConsignee = false;

    @Schema(description = "是否允许更改价格")
    private Boolean editPrice = false;

    @Schema(description = "是否可以进行核销")
    private Boolean take = false;

    @Schema(description = "是否允许整单发货")
    private Boolean fulfillWhole = false;

    @Schema(description = "是否允许拆单发货")
    private Boolean fulfillSplit = false;

    @Schema(description = "是否允许无需配送发货")
    private Boolean fulfillNoDelivery = false;

    /**
     * 根据各种状态构建对象（订单详情，实体入口）。
     *
     * @param order 订单实体
     */
    public AllowOperation(Order order) {
        this(
                order.getOrderType(),
                order.getOrderStatus(),
                order.getPayStatus(),
                order.getDeliverStatus(),
                order.getDeliveryMethod(),
                true);
    }

    /**
     * 根据各种状态构建对象（订单详情，扁平 VO 入口）。
     *
     * @param order 订单视图
     */
    public AllowOperation(OrderBaseVO order) {
        this(
                order.getOrderType(),
                order.getOrderStatus(),
                order.getPayStatus(),
                order.getDeliverStatus(),
                order.getDeliveryMethod(),
                true);
    }

    /**
     * 根据各种状态构建对象（订单列表）。
     *
     * @param order 列表订单
     */
    public AllowOperation(OrderSimpleVO order) {
        this(
                order.getOrderType(),
                order.getOrderStatus(),
                order.getPayStatus(),
                order.getDeliverStatus(),
                order.getDeliveryMethod(),
                false);
    }

    /**
     * 统一的状态判定。
     *
     * <p>detail 为 true 时按详情场景判定（更严格的取消/改收件人规则、自提单可核销），
     * 为 false 时按列表场景判定（规则更简单）。历史上这里是两份几乎相同的长方法，已合并。
     *
     * @param orderType      订单类型
     * @param orderStatus    订单状态
     * @param payStatus      支付状态
     * @param deliverStatus  发货状态
     * @param deliveryMethod 配送方式
     * @param detail         是否详情场景
     */
    private AllowOperation(
            String orderType,
            String orderStatus,
            String payStatus,
            String deliverStatus,
            String deliveryMethod,
            boolean detail) {
        // APPOINTMENT：未支付可取消/支付；已支付不可取消（走售后）；无物流/核销
        if (OrderTypeEnum.APPOINTMENT.name().equals(orderType)) {
            boolean unpaid = PayStatusEnum.UNPAID.name().equals(payStatus)
                    && OrderStatusEnum.UNPAID.name().equals(orderStatus);
            this.cancel = unpaid;
            this.pay = unpaid;
            return;
        }

        // E_COUPON：仅 UNPAID 可取消/支付；无物流/核销/改价
        if (OrderTypeEnum.E_COUPON.name().equals(orderType)) {
            boolean unpaid = OrderStatusEnum.UNPAID.name().equals(orderStatus)
                    && PayStatusEnum.UNPAID.name().equals(payStatus);
            this.cancel = unpaid;
            this.pay = unpaid;
            return;
        }

        // 编辑订单价格：未付款并且是新订单
        if (PayStatusEnum.UNPAID.name().equals(payStatus)
                && OrderStatusEnum.UNPAID.name().equals(orderStatus)) {
            this.editPrice = true;
        }

        // 可取消状态：详情允许已自提/已核销取消，列表不允许
        if (detail) {
            this.cancel = Strings.equalsAny(
                    orderStatus,
                    OrderStatusEnum.UNPAID.name(),
                    OrderStatusEnum.PAID.name(),
                    OrderStatusEnum.UNDELIVERED.name(),
                    OrderStatusEnum.STAY_PICKED_UP.name(),
                    OrderStatusEnum.TAKE.name());
        } else {
            this.cancel = Strings.equalsAny(
                    orderStatus,
                    OrderStatusEnum.UNPAID.name(),
                    OrderStatusEnum.PAID.name(),
                    OrderStatusEnum.UNDELIVERED.name(),
                    OrderStatusEnum.PARTS_DELIVERED.name());
        }

        // 允许支付
        this.pay = detail
                ? OrderStatusEnum.UNPAID.name().equals(orderStatus)
                        && PayStatusEnum.UNPAID.name().equals(payStatus)
                : OrderStatusEnum.UNPAID.name().equals(orderStatus);

        // 可编辑收件人：实物订单 && 未发货或部分发货
        this.editConsignee = OrderTypeEnum.NORMAL.name().equals(orderType)
                && (DeliverStatusEnum.UNDELIVERED.name().equals(deliverStatus)
                        || DeliverStatusEnum.PARTS_DELIVERED.name().equals(deliverStatus));
        if (detail) {
            // 详情场景额外要求：未取消，且不是自提
            this.editConsignee = this.editConsignee
                    && !OrderStatusEnum.CANCELLED.name().equals(orderStatus)
                    && !DeliveryMethodEnum.SELF_PICK_UP.name().equals(deliveryMethod);
        }

        // 是否允许被发货
        boolean partiallyDelivered = detail
                ? DeliverStatusEnum.PARTS_DELIVERED.name().equals(deliverStatus)
                : OrderStatusEnum.PARTS_DELIVERED.name().equals(orderStatus);
        this.ship =
                this.editConsignee && (OrderStatusEnum.UNDELIVERED.name().equals(orderStatus) || partiallyDelivered);

        // 发货模式
        if (Boolean.TRUE.equals(this.ship)) {
            if (OrderStatusEnum.UNDELIVERED.name().equals(orderStatus)) {
                this.fulfillWhole = true;
                this.fulfillSplit = true;
                this.fulfillNoDelivery = true;
            } else if (OrderStatusEnum.PARTS_DELIVERED.name().equals(orderStatus)
                    || DeliverStatusEnum.PARTS_DELIVERED.name().equals(deliverStatus)) {
                this.fulfillSplit = true;
            }
        }

        // 是否允许被收货
        this.rog = OrderStatusEnum.DELIVERED.name().equals(orderStatus);

        // 是否允许查看物流信息（含无需配送说明页）
        this.showLogistics = (DeliverStatusEnum.DELIVERED.name().equals(deliverStatus)
                        || DeliverStatusEnum.PARTS_DELIVERED.name().equals(deliverStatus))
                && (OrderStatusEnum.DELIVERED.name().equals(orderStatus)
                        || OrderStatusEnum.PARTS_DELIVERED.name().equals(orderStatus));

        // 核销：虚拟订单可核销；详情场景自提单也可核销
        boolean virtualTake = OrderTypeEnum.VIRTUAL.name().equals(orderType)
                && OrderStatusEnum.TAKE.name().equals(orderStatus);
        boolean pickupTake = detail
                && DeliveryMethodEnum.SELF_PICK_UP.name().equals(deliveryMethod)
                && OrderStatusEnum.STAY_PICKED_UP.name().equals(orderStatus);
        this.take = virtualTake || pickupTake;
    }
}
