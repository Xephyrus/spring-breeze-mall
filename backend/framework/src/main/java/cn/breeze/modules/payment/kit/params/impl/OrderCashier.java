package cn.breeze.modules.payment.kit.params.impl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.entity.vo.OrderDetailVO;
import cn.breeze.modules.order.order.service.OrderService;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 订单支付信息获取
 *
 * @author Chopper
 * @since 2021-01-25 20:00
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCashier implements CashierExecute {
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
        return CashierEnum.ORDER;
    }

    @Override
    public CashierParam getPaymentParams(PayParam payParam) {
        if (payParam.getOrderType().equals(CashierEnum.ORDER.name())) {
            // 准备返回的数据
            CashierParam cashierParam = new CashierParam();
            // 订单信息获取
            OrderDetailVO order = orderService.queryDetail(payParam.getSn());
            CashierMemberGuard.requireOwnedByCurrentMember(order.getOrder().getMemberId());

            // 如果订单已支付，则不能发器支付
            if (order.getOrder().getPayStatus().equals(PayStatusEnum.PAID.name())) {
                throw new ServiceException(ResultCode.PAY_DOUBLE_ERROR);
            }
            // 如果订单状态不是待付款，则抛出异常
            if (!order.getOrder().getOrderStatus().equals(OrderStatusEnum.UNPAID.name())) {
                throw new ServiceException(ResultCode.PAY_BAN);
            }
            cashierParam.setPrice(order.getOrder().getFlowPrice());

            try {
                BaseSetting baseSetting = JsonUtil.parseObject(
                        settingService.get(SettingEnum.BASE_SETTING.name()).getSettingValue(), BaseSetting.class);
                cashierParam.setTitle(baseSetting.getSiteName());
            } catch (Exception e) {
                // 标题兜底文案，不影响支付金额
                cashierParam.setTitle("多用户商城，在线支付");
            }

            List<OrderItem> orderItemList = order.getOrderItems();
            StringBuilder subject = new StringBuilder();
            for (OrderItem orderItem : orderItemList) {
                subject.append(orderItem.getGoodsName()).append(";");
            }

            cashierParam.setDetail(subject.toString());

            cashierParam.setOrderSns(payParam.getSn());
            cashierParam.setCreateTime(order.getOrder().getCreateTime());
            cashierParam.setOrderPromotionType(order.getOrder().getOrderPromotionType());
            return cashierParam;
        }

        return null;
    }

    @Override
    public void paymentSuccess(PaymentSuccessParams paymentSuccessParams) {

        PayParam payParam = paymentSuccessParams.getPayParam();
        if (payParam.getOrderType().equals(CashierEnum.ORDER.name())) {
            orderService.payOrder(
                    payParam.getSn(),
                    paymentSuccessParams.getPaymentMethod(),
                    paymentSuccessParams.getReceivableNo(),
                    paymentSuccessParams.getPrice());
            log.info(
                    "订单{}支付成功,金额{},方式{}",
                    payParam.getSn(),
                    paymentSuccessParams.getPaymentMethod(),
                    paymentSuccessParams.getReceivableNo());
        }
    }

    @Override
    public Boolean paymentResult(PayParam payParam) {
        if (payParam.getOrderType().equals(CashierEnum.ORDER.name())) {
            Order order = orderService.getBySn(payParam.getSn());
            if (order != null) {
                CashierMemberGuard.requireOwnedByCurrentMember(order.getMemberId());
                return PayStatusEnum.PAID.name().equals(order.getPayStatus());
            } else {
                throw new ServiceException(ResultCode.PAY_NOT_EXIST_ORDER);
            }
        }
        return false;
    }

    @Override
    public boolean isSamePayment(PaymentSuccessParams paymentSuccessParams) {
        PayParam payParam = paymentSuccessParams.getPayParam();
        if (CashierEnum.ORDER.name().equals(payParam.getOrderType())) {
            Order order = orderService.getBySn(payParam.getSn());
            if (order != null && PayStatusEnum.PAID.name().equals(order.getPayStatus())) {
                return Strings.isNotEmpty(order.getReceivableNo())
                        && order.getReceivableNo().equals(paymentSuccessParams.getReceivableNo())
                        && paymentSuccessParams.getPaymentMethod() != null
                        && paymentSuccessParams.getPaymentMethod().equals(order.getPaymentMethod());
            }
        }
        return false;
    }

    @Override
    public void refundDuplicatePayment(PaymentSuccessParams paymentSuccessParams) {
        PayParam payParam = paymentSuccessParams.getPayParam();
        if (CashierEnum.ORDER.name().equals(payParam.getOrderType())) {
            Order order = orderService.getBySn(payParam.getSn());
            if (order != null) {
                orderService.refundDuplicatePayment(
                        order, paymentSuccessParams.getPaymentMethod(), paymentSuccessParams.getReceivableNo());
            }
        }
    }
}
