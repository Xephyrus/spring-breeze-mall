package cn.breeze.modules.order.cart.render.impl;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.goods.service.CategoryService;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.CartTypeEnum;
import cn.breeze.modules.order.cart.entity.enums.RenderStepEnums;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.cart.entity.vo.CartVO;
import cn.breeze.modules.order.cart.render.CartRenderStep;
import cn.breeze.modules.order.order.entity.dto.PriceDetailDTO;
import cn.breeze.modules.promotion.entity.dos.BargainActivityGoods;
import cn.breeze.modules.promotion.entity.dos.PointsGoods;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 佣金计算
 *
 * @author Chopper
 * @see CartVO
 */
@Service
@RequiredArgsConstructor
public class CommissionRender implements CartRenderStep {

    /**
     * 商品分类
     */
    private final CategoryService categoryService;

    @Override
    public RenderStepEnums step() {
        return RenderStepEnums.PLATFORM_COMMISSION;
    }

    @Override
    public void render(TradeDTO tradeDTO) {
        buildCartPrice(tradeDTO);
    }

    /**
     * 购物车佣金计算
     *
     * @param tradeDTO 购物车展示信息
     */
    void buildCartPrice(TradeDTO tradeDTO) {
        // 购物车列表
        List<CartVO> cartVOS = tradeDTO.getCartList();

        // 计算购物车价格
        for (CartVO cart : cartVOS) {
            // 累加价格
            for (CartSkuVO cartSkuVO : cart.getCheckedSkuList()) {

                PriceDetailDTO priceDetailDTO = cartSkuVO.getPriceDetailDTO();
                // 平台佣金根据分类计算
                String categoryId = cartSkuVO
                        .getGoodsSku()
                        .getCategoryPath()
                        .substring(cartSkuVO.getGoodsSku().getCategoryPath().lastIndexOf(",") + 1);
                if (Strings.isNotEmpty(categoryId)) {
                    Double commissionRate =
                            categoryService.getCategoryById(categoryId).getCommissionRate();
                    priceDetailDTO.setPlatFormCommissionPoint(commissionRate);
                }

                // 如果积分订单 积分订单，单独操作订单结算金额和商家结算字段
                // 用当前 SKU 的促销信息：原来读的是 skuList.get(0)，
                // skuList 为空时直接 NPE，多件商品时又会把第一件的积分/砍价信息套到别人身上。
                if (tradeDTO.getCartTypeEnum().equals(CartTypeEnum.POINTS)
                        && cartSkuVO.getPromotionMap() != null
                        && !cartSkuVO.getPromotionMap().isEmpty()) {
                    Optional<Map.Entry<String, Object>> pointsPromotions =
                            cartSkuVO.getPromotionMap().entrySet().stream()
                                    .filter(i -> i.getKey().contains(PromotionTypeEnum.POINTS_GOODS.name()))
                                    .findFirst();
                    if (pointsPromotions.isPresent()) {
                        PointsGoods pointsGoods = JsonUtil.parseObject(
                                JsonUtil.toJson(pointsPromotions.get().getValue()), PointsGoods.class);
                        priceDetailDTO.setSettlementPrice(pointsGoods.getSettlementPrice());
                    }
                }
                // 如果砍价订单 计算金额，单独操作订单结算金额和商家结算字段
                else if (tradeDTO.getCartTypeEnum().equals(CartTypeEnum.BARGAIN)
                        && cartSkuVO.getPromotionMap() != null
                        && !cartSkuVO.getPromotionMap().isEmpty()) {
                    Optional<Map.Entry<String, Object>> bargainPromotions =
                            cartSkuVO.getPromotionMap().entrySet().stream()
                                    .filter(i -> i.getKey().contains(PromotionTypeEnum.BARGAIN.name()))
                                    .findFirst();
                    if (bargainPromotions.isPresent()) {
                        BargainActivityGoods bargainActivityGoods = JsonUtil.parseObject(
                                JsonUtil.toJson(bargainPromotions.get().getValue()), BargainActivityGoods.class);

                        priceDetailDTO.setSettlementPrice(CurrencyUtil.add(
                                bargainActivityGoods.getSettlementPrice(), priceDetailDTO.getBillPrice()));
                    }
                }
            }
        }
    }
}
