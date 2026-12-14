package cn.breeze.modules.order.aftersale.support;

import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.modules.appointment.service.AppointmentService;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.OrderItemAfterSaleStatusEnum;
import cn.breeze.modules.order.order.entity.enums.RefundStatusEnum;
import cn.breeze.modules.order.order.repository.OrderItemRepository;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.trade.entity.enums.AfterSaleStatusEnum;
import org.springframework.stereotype.Component;

/**
 * 售后状态变更同步支持类，负责售后单状态流转后同步更新订单商品项的售后数量、
 * 退款金额与售后/退款状态标识，以及通知预约履约模块回补预约时段。
 *
 * @author Bulbasaur
 * @since 2026-11-13
 */
@Component
public class AfterSaleOrderItemSyncSupport {

    private final OrderItemService orderItemService;

    private final OrderItemRepository orderItemRepository;

    private final OrderService orderService;

    private final AppointmentService appointmentService;

    public AfterSaleOrderItemSyncSupport(
            OrderItemService orderItemService,
            OrderItemRepository orderItemRepository,
            OrderService orderService,
            AppointmentService appointmentService) {
        this.orderItemService = orderItemService;
        this.orderItemRepository = orderItemRepository;
        this.orderService = orderService;
        this.appointmentService = appointmentService;
    }

    /**
     * 根据售后单当前状态同步修改对应订单商品项的退货数量、已退金额及售后状态。
     *
     * @param afterSale 售后单
     */
    public void updateOrderItemAfterSaleStatus(AfterSale afterSale) {
        OrderItem orderItem = orderItemRepository
                .findByOrderSnAndSku(afterSale.getOrderSn(), afterSale.getSkuId())
                .orElseThrow(() -> new cn.breeze.common.exception.ServiceException("售后对应订单商品项不存在"));
        AfterSaleStatusEnum afterSaleStatusEnum = AfterSaleStatusEnum.valueOf(afterSale.getServiceStatus());

        switch (afterSaleStatusEnum) {
            case APPLY:
                orderItem.setReturnGoodsNumber(orderItem.getReturnGoodsNumber() + afterSale.getNum());
                orderItem.setRefundPrice(CurrencyUtil.add(orderItem.getRefundPrice(), afterSale.getApplyRefundPrice()));
                this.updateOrderItem(orderItem, afterSale);
                break;
            case REFUSE:
            case BUYER_CANCEL:
            case SELLER_TERMINATION:
                orderItem.setReturnGoodsNumber(orderItem.getReturnGoodsNumber() - afterSale.getNum());
                orderItem.setRefundPrice(CurrencyUtil.sub(orderItem.getRefundPrice(), afterSale.getApplyRefundPrice()));
                this.updateOrderItem(orderItem, afterSale);
                break;
            default:
                break;
        }
    }

    /**
     * 预约订单售后完成时通知履约服务：部分退不关单，退尽关单并回补预约时段。
     *
     * @param afterSale 售后单
     */
    public void notifyAppointmentRefundIfNeeded(AfterSale afterSale) {
        if (!AfterSaleStatusEnum.COMPLETE.name().equals(afterSale.getServiceStatus())) {
            return;
        }
        Order order = orderService.getBySn(afterSale.getOrderSn());
        if (!appointmentService.isAppointmentOrder(order)) {
            return;
        }
        double amount = afterSale.getActualRefundPrice() == null
                ? afterSale.getApplyRefundPrice()
                : afterSale.getActualRefundPrice();
        appointmentService.onRefundSuccess(afterSale.getOrderSn(), amount);
    }

    /**
     * 按售后单状态推导明细的退款标记；不在下列分支时保持原值（返回 null）。
     *
     * @param orderItem 订单商品项
     * @param afterSale 售后单
     * @return 退款标记，null 表示不更新
     */
    private String resolveRefundStatus(OrderItem orderItem, AfterSale afterSale) {
        if (AfterSaleStatusEnum.COMPLETE.name().equals(afterSale.getServiceStatus())) {
            return orderItem.getReturnGoodsNumber().equals(orderItem.getNum())
                    ? RefundStatusEnum.ALL_REFUND.name()
                    : RefundStatusEnum.PART_REFUND.name();
        }
        if (AfterSaleStatusEnum.APPLY.name().equals(afterSale.getServiceStatus())) {
            return RefundStatusEnum.REFUNDING.name();
        }
        if (AfterSaleStatusEnum.REFUSE.name().equals(afterSale.getServiceStatus())
                || AfterSaleStatusEnum.BUYER_CANCEL.name().equals(afterSale.getServiceStatus())
                || AfterSaleStatusEnum.SELLER_TERMINATION.name().equals(afterSale.getServiceStatus())) {
            return RefundStatusEnum.NO_REFUND.name();
        }
        return null;
    }

    /**
     * 刷新订单商品项的售后状态及退款状态字段。
     *
     * @param orderItem 订单商品项
     * @param afterSale 售后单
     */
    private void updateOrderItem(OrderItem orderItem, AfterSale afterSale) {
        OrderItemAfterSaleStatusEnum afterSaleTypeEnum =
                OrderItemAfterSaleStatusEnum.valueOf(orderItem.getAfterSaleStatus());
        switch (afterSaleTypeEnum) {
            case NOT_APPLIED:
            case NEW:
            case PART_AFTER_SALE:
            case ALREADY_APPLIED:
                if (orderItem.getReturnGoodsNumber().equals(orderItem.getNum())) {
                    orderItem.setAfterSaleStatus(OrderItemAfterSaleStatusEnum.ALREADY_APPLIED.name());
                } else if (orderItem.getReturnGoodsNumber().equals(0)) {
                    orderItem.setAfterSaleStatus(OrderItemAfterSaleStatusEnum.NOT_APPLIED.name());
                } else {
                    orderItem.setAfterSaleStatus(OrderItemAfterSaleStatusEnum.PART_AFTER_SALE.name());
                }
                break;
            default:
                break;
        }

        String isRefund = resolveRefundStatus(orderItem, afterSale);
        orderItemRepository.syncAfterSale(
                orderItem.getSn(),
                orderItem.getAfterSaleStatus(),
                orderItem.getReturnGoodsNumber(),
                orderItem.getRefundPrice(),
                isRefund);
    }
}
