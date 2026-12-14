package cn.breeze.modules.payment.kit;

import cn.breeze.common.utils.SpringContextUtil;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.order.service.StoreFlowService;
import cn.breeze.modules.payment.entity.RefundLog;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import cn.breeze.modules.payment.repository.RefundLogRepository;
import cn.breeze.modules.payment.service.RefundLogService;
import cn.breeze.modules.promotion.service.GiftCardCashService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 退款支持
 *
 * @author Chopper
 * @since 2020-12-19 09:25
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RefundSupport {
    /**
     * 店铺流水
     */
    private final StoreFlowService storeFlowService;
    /**
     * 订单
     */
    private final OrderService orderService;

    private final GiftCardCashService giftCardCashService;

    /**
     * 退款流水：用于同一售后单的重复退款兜底
     */
    private final RefundLogService refundLogService;

    private final RefundLogRepository refundLogRepository;

    /**
     * 售后退款
     *
     * @param afterSale
     */
    public void refund(AfterSale afterSale) {
        // 同一售后单只允许成功退款一次。售后状态流转已经加了行锁，
        // 这里再挡一层：不同入口（售后审核、定时补偿、人工重试）都走这个方法。
        if (refundLogRepository.existsRefundedByAfterSaleNo(afterSale.getSn())) {
            log.warn("售后单[{}]已存在成功退款流水，跳过重复退款", afterSale.getSn());
            return;
        }
        Order order = orderService.getBySn(afterSale.getOrderSn());
        BigDecimal channelRefund = giftCardCashService.resolveChannelRefundAfterGiftCardForAfterSale(afterSale);
        double channelRefundAmount = channelRefund.doubleValue();
        if (channelRefundAmount <= 0D) {
            // 全额回卡，不调用第三方退款通道，仅记录退款流水
            storeFlowService.refundOrder(afterSale);
            return;
        }
        RefundLog refundLog = RefundLog.builder()
                .isRefund(false)
                .totalAmount(channelRefundAmount)
                .payPrice(channelRefundAmount)
                .memberId(afterSale.getMemberId())
                .paymentName(order.getPaymentMethod())
                .afterSaleNo(afterSale.getSn())
                .paymentReceivableNo(order.getReceivableNo())
                .outOrderNo("AF" + afterSale.getSn())
                .orderSn(afterSale.getOrderSn())
                .refundReason(afterSale.getReason())
                .build();
        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.paymentNameOf(order.getPaymentMethod());
        if (paymentMethodEnum == null) {
            throw new cn.breeze.common.exception.ServiceException(cn.breeze.common.enums.ResultCode.PAY_NOT_SUPPORT);
        }
        Payment payment = (Payment) SpringContextUtil.getBean(paymentMethodEnum.getPlugin());
        payment.refund(refundLog);

        // 记录退款流水
        storeFlowService.refundOrder(afterSale);
    }

    /**
     * 退款通知
     *
     * @param paymentMethodEnum 支付渠道
     */
    public void notify(PaymentMethodEnum paymentMethodEnum, HttpServletRequest request) {

        // 获取支付插件
        Payment payment = (Payment) SpringContextUtil.getBean(paymentMethodEnum.getPlugin());
        payment.refundNotify(request);
    }
}
