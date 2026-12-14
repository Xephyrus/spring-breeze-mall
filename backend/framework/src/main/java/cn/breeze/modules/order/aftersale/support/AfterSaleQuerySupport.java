package cn.breeze.modules.order.aftersale.support;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.modules.appointment.service.AppointmentService;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.aftersale.entity.vo.AfterSaleApplyVO;
import cn.breeze.modules.order.aftersale.entity.vo.AfterSaleNumVO;
import cn.breeze.modules.order.aftersale.entity.vo.AfterSaleSearchParams;
import cn.breeze.modules.order.aftersale.mapper.AfterSaleMapper;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.OrderItemAfterSaleStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.entity.enums.RefundStatusEnum;
import cn.breeze.modules.order.trade.entity.enums.AfterSaleRefundWayEnum;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * 售后查询与统计支持类，负责各状态售后单聚合计数及售后申请页视图组装。
 *
 * @author Bulbasaur
 * @since 2026-11-13
 */
@Component
public class AfterSaleQuerySupport {

    /**
     * 聚合查询并组装各状态售后单统计数量。
     *
     * @param afterSaleMapper  售后持久层映射器
     * @param saleSearchParams 查询条件
     * @return 各状态数量统计视图
     */
    public AfterSaleNumVO getAfterSaleNumVO(AfterSaleMapper afterSaleMapper, AfterSaleSearchParams saleSearchParams) {
        AfterSaleNumVO afterSaleNumVO = new AfterSaleNumVO();
        QueryWrapper<AfterSale> baseWrapper = saleSearchParams.queryWrapper();

        List<Map<String, Object>> results = afterSaleMapper.selectMaps(baseWrapper.select(
                "COUNT(CASE WHEN service_status = 'APPLY' THEN 1 END) as applyNum",
                "COUNT(CASE WHEN service_status = 'PASS' THEN 1 END) as passNum",
                "COUNT(CASE WHEN service_status = 'REFUSE' THEN 1 END) as refuseNum",
                "COUNT(CASE WHEN service_status = 'BUYER_RETURN' THEN 1 END) as buyerReturnNum",
                "COUNT(CASE WHEN service_status = 'SELLER_CONFIRM' THEN 1 END) as sellerConfirmNum",
                "COUNT(CASE WHEN service_status = 'SELLER_TERMINATION' THEN 1 END) as sellerTerminationNum",
                "COUNT(CASE WHEN service_status = 'BUYER_CANCEL' THEN 1 END) as buyerCancelNum",
                "COUNT(CASE WHEN service_status = 'WAIT_REFUND' THEN 1 END) as waitRefundNum",
                "COUNT(CASE WHEN service_status = 'COMPLETE' THEN 1 END) as completeNum"));

        if (!results.isEmpty()) {
            Map<String, Object> result = results.get(0);
            afterSaleNumVO.setApplyNum(((Number) result.get("applyNum")).intValue());
            afterSaleNumVO.setPassNum(((Number) result.get("passNum")).intValue());
            afterSaleNumVO.setRefuseNum(((Number) result.get("refuseNum")).intValue());
            afterSaleNumVO.setBuyerReturnNum(((Number) result.get("buyerReturnNum")).intValue());
            afterSaleNumVO.setSellerConfirmNum(((Number) result.get("sellerConfirmNum")).intValue());
            afterSaleNumVO.setSellerTerminationNum(((Number) result.get("sellerTerminationNum")).intValue());
            afterSaleNumVO.setBuyerCancelNum(((Number) result.get("buyerCancelNum")).intValue());
            afterSaleNumVO.setWaitRefundNum(((Number) result.get("waitRefundNum")).intValue());
            afterSaleNumVO.setCompleteNum(((Number) result.get("completeNum")).intValue());
        } else {
            afterSaleNumVO.setApplyNum(0);
            afterSaleNumVO.setPassNum(0);
            afterSaleNumVO.setRefuseNum(0);
            afterSaleNumVO.setBuyerReturnNum(0);
            afterSaleNumVO.setSellerConfirmNum(0);
            afterSaleNumVO.setSellerTerminationNum(0);
            afterSaleNumVO.setBuyerCancelNum(0);
            afterSaleNumVO.setWaitRefundNum(0);
            afterSaleNumVO.setCompleteNum(0);
        }

        return afterSaleNumVO;
    }

    /**
     * 校验订单与订单项是否允许售后，并构建售后申请页展示数据。
     *
     * @param orderItem          订单商品项
     * @param order              订单实体
     * @param appointmentService 预约履约服务
     * @param validationSupport  售后校验支持类
     * @return 售后申请视图对象
     */
    public AfterSaleApplyVO buildAfterSaleApplyVO(
            OrderItem orderItem,
            Order order,
            AppointmentService appointmentService,
            AfterSaleValidationSupport validationSupport) {
        AfterSaleApplyVO afterSaleApplyVO = new AfterSaleApplyVO();

        validationSupport.rejectECouponAfterSale(order);
        validationSupport.validateAppointmentAfterSale(order);

        if (appointmentService.isAppointmentOrder(order)
                && OrderItemAfterSaleStatusEnum.NEW.name().equals(orderItem.getAfterSaleStatus())) {
            orderItem.setAfterSaleStatus(OrderItemAfterSaleStatusEnum.NOT_APPLIED.name());
        }
        if (!orderItem.getAfterSaleStatus().equals(OrderItemAfterSaleStatusEnum.NOT_APPLIED.name())
                && !orderItem.getAfterSaleStatus().equals(OrderItemAfterSaleStatusEnum.PART_AFTER_SALE.name())) {
            throw new ServiceException(ResultCode.AFTER_SALES_BAN);
        }

        if (!order.getPayStatus().equals(PayStatusEnum.PAID.name())) {
            throw new ServiceException(ResultCode.AFTER_SALES_NOT_PAY_ERROR);
        }
        if (OrderStatusEnum.CANCELLED.name().equals(order.getOrderStatus())
                || RefundStatusEnum.ALL_REFUND.name().equals(orderItem.getIsRefund())) {
            throw new ServiceException(ResultCode.AFTER_SALES_BAN);
        }

        if (order.getPaymentMethod().equals(PaymentMethodEnum.BANK_TRANSFER.name())) {
            afterSaleApplyVO.setRefundWay(AfterSaleRefundWayEnum.OFFLINE.name());
        } else {
            afterSaleApplyVO.setRefundWay(AfterSaleRefundWayEnum.ORIGINAL.name());
        }

        if (order.getOrderType().equals(OrderTypeEnum.VIRTUAL.name())
                || OrderTypeEnum.APPOINTMENT.name().equals(order.getOrderType())) {
            afterSaleApplyVO.setReturnMoney(true);
            afterSaleApplyVO.setReturnGoods(false);
        } else {
            afterSaleApplyVO.setReturnMoney(true);
            afterSaleApplyVO.setReturnGoods(true);
        }

        afterSaleApplyVO.setAccountType(order.getPaymentMethod());
        if (OrderTypeEnum.APPOINTMENT.name().equals(order.getOrderType())) {
            afterSaleApplyVO.setApplyRefundPrice(appointmentService.getRemainingRefundableAmount(order.getSn()));
        } else {
            afterSaleApplyVO.setApplyRefundPrice(CurrencyUtil.div(
                    CurrencyUtil.add(
                            orderItem.getFlowPrice(),
                            orderItem.getPriceDetailDTO().getGiftCardPrice()),
                    orderItem.getNum()));
        }
        // 可退件数 = 购买件数 − 已退件数；不能直接用购买件数覆盖，
        // 否则已部分退货的子单在申请页仍显示原购买件数，用户可超额申请售后。
        int totalNum = orderItem.getNum() == null ? 0 : orderItem.getNum();
        int returnedNum = orderItem.getReturnGoodsNumber() == null ? 0 : orderItem.getReturnGoodsNumber();
        afterSaleApplyVO.setNum(Math.max(0, totalNum - returnedNum));
        afterSaleApplyVO.setGoodsId(orderItem.getGoodsId());
        afterSaleApplyVO.setGoodsName(orderItem.getGoodsName());
        afterSaleApplyVO.setImage(orderItem.getImage());
        afterSaleApplyVO.setGoodsPrice(orderItem.getGoodsPrice());
        afterSaleApplyVO.setSkuId(orderItem.getSkuId());
        afterSaleApplyVO.setMemberId(order.getMemberId());
        return afterSaleApplyVO;
    }
}
