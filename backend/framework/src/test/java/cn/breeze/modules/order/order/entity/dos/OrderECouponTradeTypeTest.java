package cn.breeze.modules.order.order.entity.dos;

import static org.assertj.core.api.Assertions.assertThat;

import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.enums.GoodsTypeEnum;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.CartTypeEnum;
import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.cart.entity.vo.CartVO;
import cn.breeze.modules.order.order.entity.enums.OrderPromotionTypeEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.support.OrderAssembler;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * E_COUPON 下单落库：orderType 与虚拟发货归一化。
 *
 * @author Mike
 * @date 2026-08-02
 */
class OrderECouponTradeTypeTest {

    /**
     * 验证立即购买卡密商品设置卡密订单类型及虚拟配送方式。
     */
    @Test
    void buyNowECouponSetsOrderTypeAndVirtualDelivery() {
        TradeDTO tradeDTO = new TradeDTO(CartTypeEnum.BUY_NOW);
        tradeDTO.setSn("T001");
        CartVO cartVO = cartWithECoupon(tradeDTO, 1);

        Order order = OrderAssembler.create(cartVO, tradeDTO);

        assertThat(order.getOrderType()).isEqualTo(OrderTypeEnum.E_COUPON.name());
        assertThat(order.getOrderPromotionType()).isEqualTo(OrderPromotionTypeEnum.NORMAL.name());
        assertThat(order.getDeliveryMethod()).isEqualTo(DeliveryMethodEnum.VIRTUAL.name());
        assertThat(order.getFreightPrice()).isZero();
        assertThat(order.getConsigneeName()).isNull();
        assertThat(order.getPayStatus()).isEqualTo(PayStatusEnum.UNPAID.name());
    }

    /**
     * 验证卡密拼团订单保留卡密订单类型而不归入普通虚拟订单。
     */
    @Test
    void groupBuyECouponSetsOrderTypeECouponNotVirtual() {
        TradeDTO tradeDTO = new TradeDTO(CartTypeEnum.GROUP_BUY);
        tradeDTO.setSn("T-PT");
        CartSkuVO cartSkuVO = eCouponLine(1);
        Map<String, Object> promotionMap = new HashMap<>();
        promotionMap.put("GROUP_BUY-activity-1", "promo");
        cartSkuVO.setPromotionMap(promotionMap);
        CartVO cartVO = new CartVO(cartSkuVO);
        cartVO.setSkuList(List.of(cartSkuVO));
        cartVO.getPriceDetailDTO().setFreightPrice(5D);
        tradeDTO.setSkuList(List.of(cartSkuVO));
        tradeDTO.setCartList(List.of(cartVO));

        Order order = OrderAssembler.create(cartVO, tradeDTO);

        assertThat(order.getOrderType()).isEqualTo(OrderTypeEnum.E_COUPON.name());
        assertThat(order.getOrderPromotionType()).isEqualTo(OrderPromotionTypeEnum.GROUP_BUY.name());
        assertThat(order.getDeliveryMethod()).isEqualTo(DeliveryMethodEnum.VIRTUAL.name());
        assertThat(order.getFreightPrice()).isZero();
    }

    /**
     * 构造包含卡密SKU的购物车并关联交易数据。
     *
     * @param tradeDTO 交易测试数据
     * @param num      增量或数量
     * @return 已关联交易数据的卡密购物车
     */
    private CartVO cartWithECoupon(TradeDTO tradeDTO, int num) {
        CartSkuVO cartSkuVO = eCouponLine(num);
        CartVO cartVO = new CartVO(cartSkuVO);
        cartVO.setSkuList(List.of(cartSkuVO));
        cartVO.setDeliveryMethod(DeliveryMethodEnum.LOGISTICS.name());
        cartVO.getPriceDetailDTO().setFreightPrice(8D);
        tradeDTO.setSkuList(List.of(cartSkuVO));
        tradeDTO.setCartList(List.of(cartVO));
        return cartVO;
    }

    /**
     * 构造指定购买数量的卡密购物车行。
     *
     * @param num 增量或数量
     * @return 指定购买数量的卡密购物车行
     */
    private CartSkuVO eCouponLine(int num) {
        GoodsSku goodsSku = new GoodsSku();
        goodsSku.setId("sku-ecoupon");
        goodsSku.setGoodsType(GoodsTypeEnum.E_COUPON.name());
        goodsSku.setPrice(99D);
        goodsSku.setGoodsName("测试卡密");
        goodsSku.setCategoryPath("1,2,3");
        CartSkuVO cartSkuVO = new CartSkuVO(goodsSku);
        cartSkuVO.setNum(num);
        cartSkuVO.setChecked(true);
        cartSkuVO.setPurchasePrice(99D);
        cartSkuVO.setSubTotal(99D * num);
        return cartSkuVO;
    }
}
