package cn.lili.modules.payment.kit;

import cn.lili.common.utils.SpringContextUtil;
import cn.lili.modules.order.aftersale.entity.dos.AfterSale;
import cn.lili.modules.order.order.entity.dos.Order;
import cn.lili.modules.order.order.service.OrderService;
import cn.lili.modules.order.order.service.StoreFlowService;
import cn.lili.modules.payment.entity.RefundLog;
import cn.lili.modules.payment.entity.enums.PaymentMethodEnum;
import cn.lili.modules.payment.service.RefundLogService;
import cn.lili.modules.promotion.service.GiftCardCashService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

/**
 * 退款支持
 *
 * @author Chopper
 * @since 2020-12-19 09:25
 */
@Component
@Slf4j
public class RefundSupport {
    /**
     * 店铺流水
     */
    @Autowired
    private StoreFlowService storeFlowService;
    /**
     * 订单
     */
    @Autowired
    private OrderService orderService;
    @Autowired
    private GiftCardCashService giftCardCashService;

    /**
     * 退款流水：用于同一售后单的重复退款兜底
     */
    @Autowired
    private RefundLogService refundLogService;

    /**
     * 售后退款
     *
     * @param afterSale
     */
    public void refund(AfterSale afterSale) {
        // 同一售后单只允许成功退款一次。售后状态流转已经加了行锁，
        // 这里再挡一层：不同入口（售后审核、定时补偿、人工重试）都走这个方法。
        long refundedCount = refundLogService.count(new LambdaQueryWrapper<RefundLog>()
                .eq(RefundLog::getAfterSaleNo, afterSale.getSn())
                .eq(RefundLog::getIsRefund, true));
        if (refundedCount > 0) {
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
            throw new cn.lili.common.exception.ServiceException(cn.lili.common.enums.ResultCode.PAY_NOT_SUPPORT);
        }
        Payment payment = (Payment) SpringContextUtil.getBean(paymentMethodEnum.getPlugin());
        payment.refund(refundLog);

        //记录退款流水
        storeFlowService.refundOrder(afterSale);
    }

    /**
     * 退款通知
     *
     * @param paymentMethodEnum 支付渠道
     */
    public void notify(PaymentMethodEnum paymentMethodEnum,
                       HttpServletRequest request) {

        //获取支付插件
        Payment payment = (Payment) SpringContextUtil.getBean(paymentMethodEnum.getPlugin());
        payment.refundNotify(request);
    }

}
