package cn.breeze.modules.order.order.support;

import cn.breeze.modules.order.cart.entity.dto.MemberCouponDTO;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.cart.entity.vo.CartVO;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.enums.DeliverStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;

/**
 * 订单装配：把购物车与交易参数合并成待落库的 {@link Order}。
 *
 * <p>原来这些逻辑写在 {@code Order(CartVO, TradeDTO)} 构造器里：三段反射拷贝 + 订单类型判定 +
 * 状态初始化 + 收件/自提/优惠券快照 + 落库归一化。现在：
 * <ul>
 *   <li>{@link Order} 不再依赖转换层（实体保持纯数据 + 领域归一化方法）；</li>
 *   <li>反射拷贝换成 MapStruct 字段级赋值，字段改名/类型不匹配在编译期暴露；</li>
 *   <li>顺序与原始实现完全一致，避免"看起来等价、实际覆盖顺序变了"的隐患。</li>
 * </ul>
 *
 * @author Bulishi
 */
public final class OrderAssembler {

    private OrderAssembler() {}

    /**
     * 由购物车与交易参数装配订单。
     *
     * @param cartVO   购物车
     * @param tradeDTO 交易参数
     * @return 订单
     */
    public static Order create(CartVO cartVO, TradeDTO tradeDTO) {
        Order order = new Order();
        String oldId = order.getId();
        OrderConvertMapper.INSTANCE.applyTradeDTO(tradeDTO, order);
        OrderConvertMapper.INSTANCE.applyCartPriceDetail(cartVO.getPriceDetailDTO(), order);
        OrderConvertMapper.INSTANCE.applyCartVO(cartVO, order);
        // 填写订单类型
        order.setTradeType(cartVO, tradeDTO);
        order.setId(oldId);

        // 设置默认支付状态
        order.setOrderStatus(OrderStatusEnum.UNPAID.name());
        order.setPayStatus(PayStatusEnum.UNPAID.name());
        order.setDeliverStatus(DeliverStatusEnum.UNDELIVERED.name());
        order.setTradeSn(tradeDTO.getSn());
        order.setRemark(cartVO.getRemark());
        order.setFreightPrice(cartVO.getPriceDetailDTO().getFreightPrice());
        order.applyECouponPersistNormalization();
        order.applyAppointmentPersistNormalization();
        // 客户收件信息
        if (!OrderTypeEnum.E_COUPON.name().equals(order.getOrderType())
                && !OrderTypeEnum.APPOINTMENT.name().equals(order.getOrderType())
                && tradeDTO.getMemberAddress() != null
                && DeliveryMethodEnum.LOGISTICS.name().equals(cartVO.getDeliveryMethod())) {
            order.setConsigneeAddressIdPath(tradeDTO.getMemberAddress().getConsigneeAddressIdPath());
            order.setConsigneeAddressPath(tradeDTO.getMemberAddress().getConsigneeAddressPath());
            order.setConsigneeDetail(tradeDTO.getMemberAddress().getDetail());
            order.setConsigneeMobile(tradeDTO.getMemberAddress().getMobile());
            order.setConsigneeName(tradeDTO.getMemberAddress().getName());
        }
        // 自提点信息
        if (tradeDTO.getStoreAddress() != null
                && DeliveryMethodEnum.SELF_PICK_UP.name().equals(cartVO.getDeliveryMethod())) {
            order.setStoreAddressPath(tradeDTO.getStoreAddress().getAddress());
            order.setStoreAddressMobile(tradeDTO.getStoreAddress().getMobile());
            order.setStoreAddressCenter(tradeDTO.getStoreAddress().getCenter());
        }
        // 平台优惠券判定
        if (tradeDTO.getPlatformCoupon() != null) {
            order.setUsePlatformMemberCouponId(
                    tradeDTO.getPlatformCoupon().getMemberCoupon().getId());
        }
        // 店铺优惠券判定
        if (tradeDTO.getStoreCoupons() != null && !tradeDTO.getStoreCoupons().isEmpty()) {
            StringBuilder storeCouponIds = new StringBuilder();
            for (MemberCouponDTO value : tradeDTO.getStoreCoupons().values()) {
                storeCouponIds.append(value.getMemberCoupon().getId()).append(",");
            }
            order.setUseStoreMemberCouponIds(storeCouponIds.toString());
        }
        return order;
    }
}
