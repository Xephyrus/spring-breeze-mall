package cn.breeze.modules.order.order.entity.vo;

import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dos.Receipt;
import cn.breeze.modules.order.order.entity.enums.DeliverStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.trade.entity.dos.OrderLog;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单详情VO
 *
 * @author Chopper
 * @since 2020/11/17 7:29 下午
 */
@Data
@NoArgsConstructor
public class OrderDetailVO implements Serializable {

    private static final long serialVersionUID = -6293102172184734928L;

    /**
     * 订单
     */
    private OrderInfoVO order;

    /**
     * 子订单信息
     */
    private List<OrderItem> orderItems;

    /**
     * 订单状态
     */
    private String orderStatusValue;

    /**
     * 付款状态
     */
    private String payStatusValue;

    /**
     * 物流状态
     */
    private String deliverStatusValue;

    /**
     * 物流类型
     */
    private String deliveryMethodValue;

    /**
     * 支付类型
     */
    private String paymentMethodValue;

    /**
     * 发票
     */
    private Receipt receipt;

    /**
     * 获取订单日志
     */
    private List<OrderLog> orderLogs;

    /**
     * 满赠电子卡券赠品子单摘要（主单详情聚合，不含购买型 E_COUPON 主单自身卡密）
     */
    @Schema(description = "满赠电子卡券赠品子单")
    private List<GiftECouponOrderSummaryVO> giftECouponOrders;

    @Schema(description = "价格详情")
    private String priceDetail;

    public OrderDetailVO(OrderInfoVO order, List<OrderItem> orderItems, List<OrderLog> orderLogs, Receipt receipt) {
        this.order = order;
        this.orderItems = orderItems;
        this.orderLogs = orderLogs;
        this.receipt = receipt;
    }

    /**
     * 可操作类型
     */
    public AllowOperation getAllowOperationVO() {
        return new AllowOperation(this.order);
    }

    public String getOrderStatusValue() {
        String status = order.getOrderStatus();
        if (status == null) {
            return "";
        }
        try {
            return OrderStatusEnum.valueOf(status).description();
        } catch (IllegalArgumentException e) {
            // 纯展示字段：解析失败返回空串，不影响金额与状态计算
            return "";
        }
    }

    public String getPayStatusValue() {
        String status = order.getPayStatus();
        if (status == null) {
            return "";
        }
        try {
            return PayStatusEnum.valueOf(status).description();
        } catch (IllegalArgumentException e) {
            // 纯展示字段：解析失败返回空串，不影响金额与状态计算
            return "";
        }
    }

    /**
     * 物流状态文案。
     *
     * <p>只有「实物订单 + 物流配送」才有货运状态。虚拟单、预约单、卡券单、自提单的
     * {@code deliver_status} 停留在下单时的初始值 {@code UNDELIVERED}，直接展示会误导成「未发货」。
     * 这类订单返回空串，由前端按订单类型决定是否展示该字段。
     *
     * @return 物流状态描述；不适用时为空串
     */
    public String getDeliverStatusValue() {
        if (!OrderTypeEnum.NORMAL.name().equals(order.getOrderType())
                || !DeliveryMethodEnum.LOGISTICS.name().equals(order.getDeliveryMethod())) {
            return "";
        }
        String status = order.getDeliverStatus();
        if (status == null) {
            return "";
        }
        try {
            return DeliverStatusEnum.valueOf(status).getDescription();
        } catch (IllegalArgumentException e) {
            // 纯展示字段：解析失败返回空串，不影响金额与状态计算
            return "";
        }
    }

    public String getDeliveryMethodValue() {
        String method = order.getDeliveryMethod();
        if (method == null) {
            return "";
        }
        try {
            return DeliveryMethodEnum.valueOf(method).getDescription();
        } catch (IllegalArgumentException e) {
            // 纯展示字段：解析失败返回空串，不影响金额与状态计算
            return "";
        }
    }

    public String getPaymentMethodValue() {
        String method = order.getPaymentMethod();
        if (method == null) {
            return "";
        }
        try {
            return PaymentMethodEnum.valueOf(method).paymentName();
        } catch (IllegalArgumentException e) {
            // 纯展示字段：解析失败返回空串，不影响金额与状态计算
            return "";
        }
    }
}
