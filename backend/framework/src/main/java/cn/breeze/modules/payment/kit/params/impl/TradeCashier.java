package cn.breeze.modules.payment.kit.params.impl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.Trade;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.order.service.TradeService;
import cn.breeze.modules.payment.entity.enums.CashierEnum;
import cn.breeze.modules.payment.kit.CashierMemberGuard;
import cn.breeze.modules.payment.kit.dto.PayParam;
import cn.breeze.modules.payment.kit.dto.PaymentSuccessParams;
import cn.breeze.modules.payment.kit.params.CashierExecute;
import cn.breeze.modules.payment.kit.params.dto.CashierParam;
import cn.breeze.modules.system.entity.dto.BaseSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 整笔交易信息获取
 *
 * @author Chopper
 * @since 2021-01-25 20:00
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TradeCashier implements CashierExecute {

    /**
     * 交易
     */
    private final TradeService tradeService;
    /**
     * 订单
     */
    private final OrderService orderService;
    /**
     * 设置
     */
    private final SettingService settingService;

    @Override
    public CashierEnum cashierEnum() {
        return CashierEnum.TRADE;
    }

    @Override
    public CashierParam getPaymentParams(PayParam payParam) {
        if (payParam.getOrderType().equals(CashierEnum.TRADE.name())) {
            // 准备返回的数据
            CashierParam cashierParam = new CashierParam();
            // 订单信息获取
            Trade trade = tradeService.getBySn(payParam.getSn());
            CashierMemberGuard.requireOwnedByCurrentMember(trade.getMemberId());

            List<Order> orders = orderService.getByTradeSn(payParam.getSn());

            String orderSns = orders.stream().map(Order::getSn).collect(Collectors.joining(", "));
            cashierParam.setOrderSns(orderSns);

            for (Order order : orders) {
                // 如果订单已支付，则不能发器支付
                if (order.getPayStatus().equals(PayStatusEnum.PAID.name())) {
                    throw new ServiceException(ResultCode.PAY_DOUBLE_ERROR);
                }
                // 如果订单状态不是待付款，则抛出异常
                if (!order.getOrderStatus().equals(OrderStatusEnum.UNPAID.name())) {
                    throw new ServiceException(ResultCode.PAY_BAN);
                }
            }

            cashierParam.setPrice(trade.getFlowPrice());

            try {
                BaseSetting baseSetting = JsonUtil.parseObject(
                        settingService.get(SettingEnum.BASE_SETTING.name()).getSettingValue(), BaseSetting.class);
                cashierParam.setTitle(baseSetting.getSiteName());
            } catch (Exception e) {
                // 标题兜底文案，不影响支付金额
                cashierParam.setTitle("多用户商城，在线支付");
            }
            String subject = "在线支付";
            cashierParam.setDetail(subject);

            cashierParam.setCreateTime(trade.getCreateTime());
            if (!orders.isEmpty()) {
                cashierParam.setOrderPromotionType(orders.get(0).getOrderPromotionType());
            }
            return cashierParam;
        }

        return null;
    }

    @Override
    public void paymentSuccess(PaymentSuccessParams paymentSuccessParams) {
        if (paymentSuccessParams.getPayParam().getOrderType().equals(CashierEnum.TRADE.name())) {
            tradeService.payTrade(
                    paymentSuccessParams.getPayParam().getSn(),
                    paymentSuccessParams.getPaymentMethod(),
                    paymentSuccessParams.getReceivableNo(),
                    paymentSuccessParams.getPrice());
            log.info(
                    "交易{}支付成功,方式{},流水号{},",
                    paymentSuccessParams.getPayParam().getSn(),
                    paymentSuccessParams.getPaymentMethod(),
                    paymentSuccessParams.getReceivableNo());
        }
    }

    @Override
    public Boolean paymentResult(PayParam payParam) {

        if (payParam.getOrderType().equals(CashierEnum.TRADE.name())) {
            Trade trade = tradeService.getBySn(payParam.getSn());
            if (trade != null) {
                CashierMemberGuard.requireOwnedByCurrentMember(trade.getMemberId());
                return PayStatusEnum.PAID.name().equals(trade.getPayStatus());
            } else {
                throw new ServiceException(ResultCode.PAY_NOT_EXIST_ORDER);
            }
        }
        return false;
    }

    @Override
    public boolean isSamePayment(PaymentSuccessParams paymentSuccessParams) {
        PayParam payParam = paymentSuccessParams.getPayParam();
        if (CashierEnum.TRADE.name().equals(payParam.getOrderType())) {
            List<Order> orders = orderService.getByTradeSn(payParam.getSn());
            if (orders != null && !orders.isEmpty()) {
                return orders.stream()
                        .allMatch(order -> PayStatusEnum.PAID.name().equals(order.getPayStatus())
                                && Strings.isNotEmpty(order.getReceivableNo())
                                && order.getReceivableNo().equals(paymentSuccessParams.getReceivableNo())
                                && paymentSuccessParams.getPaymentMethod() != null
                                && paymentSuccessParams.getPaymentMethod().equals(order.getPaymentMethod()));
            }
        }
        return false;
    }

    @Override
    public void refundDuplicatePayment(PaymentSuccessParams paymentSuccessParams) {
        PayParam payParam = paymentSuccessParams.getPayParam();
        if (CashierEnum.TRADE.name().equals(payParam.getOrderType())) {
            tradeService.refundDuplicatePayment(
                    payParam.getSn(),
                    paymentSuccessParams.getPaymentMethod(),
                    paymentSuccessParams.getReceivableNo(),
                    paymentSuccessParams.getPrice());
        }
    }
}
