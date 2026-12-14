package cn.breeze.modules.order.order.support;

import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dos.StoreFlow;
import cn.breeze.modules.order.order.entity.dto.PriceDetailDTO;
import cn.breeze.modules.order.order.entity.enums.FlowTypeEnum;
import cn.breeze.modules.order.order.entity.enums.OrderPromotionTypeEnum;
import java.util.Date;

/**
 * 店铺流水装配：由订单 + 订单明细生成待落库的 {@link StoreFlow}。
 *
 * <p>原来这些逻辑写在 {@code StoreFlow(Order, OrderItem, FlowTypeEnum)} 构造器里：
 * 反射拷贝明细 + 价格明细解析 + 结算金额推导。现在搬到服务层，实体保持纯数据。
 *
 * @author Bulishi
 */
public final class StoreFlowAssembler {

    private StoreFlowAssembler() {}

    /**
     * 生成店铺流水。
     *
     * @param order        订单
     * @param item         订单明细
     * @param flowTypeEnum 流水类型
     * @return 店铺流水
     */
    public static StoreFlow create(Order order, OrderItem item, FlowTypeEnum flowTypeEnum) {
        // 获取订单促销类型,如果为促销订单则获取促销商品并获取结算价
        String promotionType = order.getOrderPromotionType();
        StoreFlow storeFlow = new StoreFlow();
        OrderConvertMapper.INSTANCE.applyOrderItem(item, storeFlow);

        // 去掉orderitem的时间。
        storeFlow.setCreateTime(null);
        // 入账
        storeFlow.setId(SnowFlake.getIdStr());
        storeFlow.setFlowType(flowTypeEnum.name());
        storeFlow.setSn(SnowFlake.createStr("SF"));
        storeFlow.setOrderSn(item.getOrderSn());
        storeFlow.setOrderItemSn(item.getSn());
        storeFlow.setStoreId(order.getStoreId());
        storeFlow.setStoreName(order.getStoreName());
        storeFlow.setMemberId(order.getMemberId());
        storeFlow.setMemberName(order.getMemberName());
        storeFlow.setGoodsName(item.getGoodsName());
        storeFlow.setOrderPromotionType(item.getPromotionType());
        // 格式化订单价格详情
        PriceDetailDTO priceDetailDTO = JsonUtil.parseObject(item.getPriceDetail(), PriceDetailDTO.class);
        // 站点优惠券比例=最大比例(100)-店铺承担比例
        storeFlow.setSiteCouponPoint(CurrencyUtil.sub(100, priceDetailDTO.getSiteCouponPoint()));
        // 平台优惠券 使用金额
        storeFlow.setSiteCouponPrice(priceDetailDTO.getSiteCouponPrice());
        // 站点优惠券佣金（站点优惠券承担金额=优惠券金额 * (站点承担比例/100)）
        storeFlow.setSiteCouponCommission(CurrencyUtil.mul(
                storeFlow.getSiteCouponPrice(), CurrencyUtil.div(storeFlow.getSiteCouponPoint(), 100)));

        double giftCardSubsidy = priceDetailDTO.getGiftCardPrice();
        storeFlow.setGiftCardSubsidyPrice(giftCardSubsidy);
        storeFlow.setPaidMemberSubsidyPrice(priceDetailDTO.getPaidMemberSubsidy());
        storeFlow.setFinalPrice(item.getPriceDetailDTO().getFlowPrice());
        storeFlow.setSettlementBasePrice(
                CurrencyUtil.add(storeFlow.getFinalPrice(), giftCardSubsidy, storeFlow.getPaidMemberSubsidyPrice()));
        storeFlow.setCommissionPrice(item.getPriceDetailDTO().getPlatFormCommission());
        storeFlow.setDistributionRebate(item.getPriceDetailDTO().getDistributionCommission());
        storeFlow.setBillPrice(item.getPriceDetailDTO().getBillPrice());
        // 兼容为空，以及普通订单操作
        if (Strings.isNotEmpty(promotionType)) {
            // 如果为砍价活动，填写砍价结算价
            if (promotionType.equals(OrderPromotionTypeEnum.BARGAIN.name())) {
                storeFlow.setBargainSettlementPrice(item.getPriceDetailDTO().getSettlementPrice());
            }
            // 如果为积分活动，填写积分结算价
            else if (promotionType.equals(OrderPromotionTypeEnum.POINTS.name())) {
                storeFlow.setPointSettlementPrice(item.getPriceDetailDTO().getSettlementPrice());
            }
        }
        // 添加支付方式
        storeFlow.setPaymentName(order.getPaymentMethod());
        // 添加第三方支付流水号
        storeFlow.setTransactionId(order.getReceivableNo());
        // 默认结算时间180天
        if (flowTypeEnum.equals(FlowTypeEnum.PAY)) {
            storeFlow.setBillTime(DateUtil.offsetDay(new Date(), 180));
            storeFlow.setFullRefund(false);
        }
        return storeFlow;
    }
}
