package cn.breeze.modules.order.cart.render.impl;

import cn.breeze.cache.Cache;
import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.goods.service.CardKeyService;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.RenderStepEnums;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.cart.entity.vo.CartVO;
import cn.breeze.modules.order.cart.render.CartRenderStep;
import cn.breeze.modules.order.order.entity.dto.DiscountPriceItem;
import cn.breeze.modules.order.order.entity.dto.PriceDetailDTO;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivitySearchParams;
import cn.breeze.modules.promotion.entity.enums.BargainStatusEnum;
import cn.breeze.modules.promotion.entity.vos.PromotionSkuVO;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityVO;
import cn.breeze.modules.promotion.service.BargainActivityGoodsService;
import cn.breeze.modules.promotion.service.BargainActivityService;
import cn.breeze.modules.promotion.service.PointsGoodsService;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

/**
 * 购物促销信息渲染实现
 *
 * @author Chopper
 * @since 2020-07-02 14:47
 */
@Service
@RequiredArgsConstructor
public class SkuPromotionRender implements CartRenderStep {

    private final BargainActivityService bargainActivityService;

    private final BargainActivityGoodsService bargainActivityGoodsService;

    private final PointsGoodsService pointsGoodsService;

    /**
     * 促销商品
     */
    private final PromotionGoodsService promotionGoodsService;

    private final MemberService memberService;

    private final Cache<Object> cache;

    private final CardKeyService cardKeyService;

    @Override
    public RenderStepEnums step() {
        return RenderStepEnums.SKU_PROMOTION;
    }

    @Override
    public void render(TradeDTO tradeDTO) {

        // 基础价格渲染
        renderBasePrice(tradeDTO);
        // 渲染单品促销
        renderSkuPromotion(tradeDTO);
        // 检查促销库存
        checkPromotionQuantity(tradeDTO);
    }

    /**
     * 基础价格渲染：商品金额保留会员优惠前基数，会员补贴计入优惠总额，不重复从商品基数中扣除。
     *
     * @param tradeDTO 交易数据
     */
    private void renderBasePrice(TradeDTO tradeDTO) {
        tradeDTO.getCartList()
                .forEach(cartVO -> cartVO.getCheckedSkuList().forEach(cartSkuVO -> {
                    PriceDetailDTO priceDetailDTO = cartSkuVO.getPriceDetailDTO();
                    priceDetailDTO.setGoodsPrice(
                            CurrencyUtil.add(cartSkuVO.getSubTotal(), priceDetailDTO.getPaidMemberSubsidy()));
                    priceDetailDTO.setDiscountPrice(
                            CurrencyUtil.sub(priceDetailDTO.getOriginalPrice(), cartSkuVO.getSubTotal()));
                }));
    }

    /**
     * 渲染单品优惠 积分/拼团/秒杀/砍价
     *
     * @param tradeDTO 购物车视图
     */
    private void renderSkuPromotion(TradeDTO tradeDTO) {

        switch (tradeDTO.getCartTypeEnum()) {

            // 这里是双重循环，但是实际积分购买或者是砍价购买时，购物车只有一个商品，所以没有循环操作数据库或者其他的问题
            case POINTS:
                Member userInfo = memberService.getUserInfo();
                long totalPayPoints = 0;
                // 处理积分商品购买
                for (CartVO cartVO : tradeDTO.getCartList()) {
                    for (CartSkuVO cartSkuVO : cartVO.getCheckedSkuList()) {
                        cartSkuVO.getPriceDetailDTO().setPayPoint(cartSkuVO.getPoint());
                        PromotionSkuVO promotionSkuVO =
                                new PromotionSkuVO(PromotionTypeEnum.POINTS_GOODS.name(), cartSkuVO.getPointsId());
                        cartSkuVO.getPriceDetailDTO().getJoinPromotion().add(promotionSkuVO);
                        totalPayPoints += cartSkuVO.getPoint();

                        // 记录优惠由来
                        cartSkuVO
                                .getPriceDetailDTO()
                                .setDiscountPriceItem(DiscountPriceItem.builder()
                                        .discountPrice(CurrencyUtil.sub(
                                                cartSkuVO.getGoodsSku().getPrice(), cartSkuVO.getPurchasePrice()))
                                        .promotionId(promotionSkuVO.getActivityId())
                                        .promotionTypeEnum(PromotionTypeEnum.POINTS_GOODS)
                                        .skuId(cartSkuVO.getGoodsSku().getId())
                                        .goodsId(cartSkuVO.getGoodsSku().getGoodsId())
                                        .build());
                    }
                }
                if (userInfo.getPoint() < totalPayPoints) {
                    throw new ServiceException(ResultCode.POINT_NOT_ENOUGH);
                }
                return;
            case BARGAIN:
                for (CartVO cartVO : tradeDTO.getCartList()) {
                    for (CartSkuVO cartSkuVO : cartVO.getCheckedSkuList()) {
                        BargainActivitySearchParams bargainActivitySearchParams = new BargainActivitySearchParams();
                        bargainActivitySearchParams.setGoodsSkuId(
                                cartSkuVO.getGoodsSku().getId());
                        bargainActivitySearchParams.setMemberId(Objects.requireNonNull(UserContext.getCurrentUser())
                                .getId());
                        bargainActivitySearchParams.setBargainActivityId(cartSkuVO.getBargainId());
                        bargainActivitySearchParams.setStatus(BargainStatusEnum.SUCCESS.name());
                        BargainActivityVO bargainActivityVO =
                                bargainActivityService.getBargainActivityVO(bargainActivitySearchParams);
                        // 可以砍价金额购买，则处理信息
                        if (Boolean.TRUE.equals(bargainActivityVO.getPass())) {
                            cartSkuVO.setBargainId(bargainActivityVO.getId());
                            cartSkuVO.setPurchasePrice(bargainActivityVO.getPurchasePrice());
                            cartSkuVO.setSubTotal(bargainActivityVO.getPurchasePrice());
                            cartSkuVO.getPriceDetailDTO().setGoodsPrice(bargainActivityVO.getPurchasePrice());
                        }
                        PromotionSkuVO promotionSkuVO =
                                new PromotionSkuVO(PromotionTypeEnum.BARGAIN.name(), cartSkuVO.getBargainId());
                        cartSkuVO.getPriceDetailDTO().getJoinPromotion().add(promotionSkuVO);

                        // 记录优惠由来
                        cartSkuVO
                                .getPriceDetailDTO()
                                .setDiscountPriceItem(DiscountPriceItem.builder()
                                        .discountPrice(CurrencyUtil.sub(
                                                cartSkuVO.getGoodsSku().getPrice(), cartSkuVO.getPurchasePrice()))
                                        .promotionId(promotionSkuVO.getActivityId())
                                        .promotionTypeEnum(PromotionTypeEnum.BARGAIN)
                                        .skuId(cartSkuVO.getGoodsSku().getId())
                                        .goodsId(cartSkuVO.getGoodsSku().getGoodsId())
                                        .build());
                    }
                }
                return;
            case GROUP_BUY:
                for (CartVO cartVO : tradeDTO.getCartList()) {
                    for (CartSkuVO cartSkuVO : cartVO.getCheckedSkuList()) {
                        PromotionSkuVO promotionSkuVO =
                                new PromotionSkuVO(PromotionTypeEnum.GROUP_BUY.name(), cartSkuVO.getGroupBuyId());
                        cartSkuVO.getPriceDetailDTO().getJoinPromotion().add(promotionSkuVO);

                        // 记录优惠由来
                        cartSkuVO
                                .getPriceDetailDTO()
                                .setDiscountPriceItem(DiscountPriceItem.builder()
                                        .discountPrice(CurrencyUtil.sub(
                                                cartSkuVO.getGoodsSku().getPrice(), cartSkuVO.getPurchasePrice()))
                                        .promotionId(promotionSkuVO.getActivityId())
                                        .promotionTypeEnum(PromotionTypeEnum.GROUP_BUY)
                                        .skuId(cartSkuVO.getGoodsSku().getId())
                                        .goodsId(cartSkuVO.getGoodsSku().getGoodsId())
                                        .build());
                    }
                }
                return;
            case CART:
            case BUY_NOW:
            case VIRTUAL:
                // 循环购物车
                for (CartVO cartVO : tradeDTO.getCartList()) {
                    // 循环sku
                    for (CartSkuVO cartSkuVO : cartVO.getCheckedSkuList()) {
                        // 赋予商品促销信息
                        for (Map.Entry<String, Object> entry :
                                cartSkuVO.getPromotionMap().entrySet()) {
                            if (ignorePromotion(entry.getKey())) {
                                continue;
                            }

                            Object v = entry.getValue();
                            JsonNode promotionsObj;
                            if (v instanceof String text) {
                                promotionsObj = JsonUtil.parseTree(text);
                            } else if (v instanceof JsonNode node) {
                                promotionsObj = node;
                            } else {
                                promotionsObj = JsonUtil.parseTree(JsonUtil.toJson(v));
                            }
                            PromotionSkuVO promotionSkuVO = new PromotionSkuVO(
                                    entry.getKey().split("-")[0],
                                    promotionsObj.path("id").asString());
                            cartSkuVO.setSubTotal(CurrencyUtil.mul(cartSkuVO.getPurchasePrice(), cartSkuVO.getNum()));
                            // subTotal 已是会员实付小计，补回平台补贴保留结算基数，避免再次扣减会员优惠。
                            cartSkuVO
                                    .getPriceDetailDTO()
                                    .setGoodsPrice(CurrencyUtil.add(
                                            cartSkuVO.getSubTotal(),
                                            cartSkuVO.getPriceDetailDTO().getPaidMemberSubsidy()));

                            cartSkuVO.getPriceDetailDTO().getJoinPromotion().add(promotionSkuVO);

                            if (isSkuPricePromotion(promotionSkuVO.getPromotionType())) {
                                PromotionTypeEnum type = PromotionTypeEnum.valueOf(promotionSkuVO.getPromotionType());
                                if (cartSkuVO.getPriceDetailDTO().getDiscountPriceDetail() == null) {
                                    cartSkuVO.getPriceDetailDTO().setDiscountPriceDetail(new ArrayList<>());
                                }
                                DiscountPriceItem item = DiscountPriceItem.builder()
                                        .discountPrice(CurrencyUtil.sub(
                                                cartSkuVO.getGoodsSku().getPrice(), cartSkuVO.getPurchasePrice()))
                                        .promotionId(promotionSkuVO.getActivityId())
                                        .promotionTypeEnum(type)
                                        .skuId(cartSkuVO.getGoodsSku().getId())
                                        .goodsId(cartSkuVO.getGoodsSku().getGoodsId())
                                        .build();
                                cartSkuVO
                                        .getPriceDetailDTO()
                                        .getDiscountPriceDetail()
                                        .add(item);
                                cartSkuVO.getPriceDetailDTO().setDiscountPriceItem(item);
                            }
                        }
                    }
                }
                return;
            default:
        }
    }

    /**
     * 检查促销库存
     *
     * @param tradeDTO 购物车视图
     */
    private void checkPromotionQuantity(TradeDTO tradeDTO) {
        for (CartSkuVO cartSkuVO : tradeDTO.getCheckedSkuList()) {
            List<PromotionSkuVO> joinPromotion = cartSkuVO.getPriceDetailDTO().getJoinPromotion();
            if (!joinPromotion.isEmpty()) {
                for (PromotionSkuVO promotionSkuVO : joinPromotion) {
                    this.checkPromotionGoodsQuantity(cartSkuVO, promotionSkuVO);
                }
            }
        }
    }

    private void checkPromotionGoodsQuantity(CartSkuVO cartSkuVO, PromotionSkuVO promotionSkuVO) {
        String promotionGoodsStockCacheKey = PromotionGoodsService.getPromotionGoodsStockCacheKey(
                PromotionTypeEnum.valueOf(promotionSkuVO.getPromotionType()),
                promotionSkuVO.getActivityId(),
                cartSkuVO.getGoodsSku().getId());
        Object quantity = cache.get(promotionGoodsStockCacheKey);

        if (quantity == null) {
            // 如果促销有库存信息
            PromotionTypeEnum promotionTypeEnum = PromotionTypeEnum.valueOf(promotionSkuVO.getPromotionType());
            switch (promotionTypeEnum) {
                case BARGAIN:
                    quantity = bargainActivityGoodsService
                            .getBargainGoodsBySkuId(cartSkuVO.getGoodsSku().getId())
                            .getStock();
                    break;
                case POINTS_GOODS:
                    quantity = pointsGoodsService
                            .getPointsGoodsDetailBySkuId(cartSkuVO.getGoodsSku().getId())
                            .getActiveStock();
                    break;
                case SECKILL:
                case GROUP_BUY:
                    quantity = promotionGoodsService.getPromotionGoodsStock(
                            PromotionTypeEnum.valueOf(promotionSkuVO.getPromotionType()),
                            promotionSkuVO.getActivityId(),
                            cartSkuVO.getGoodsSku().getId());
                    break;
                default:
                    return;
            }
        }

        // 设置购物车未选中
        if (quantity != null && cartSkuVO.getNum() > (Integer) quantity) {
            cartSkuVO.setChecked(false);
            // 设置失效消息
            cartSkuVO.setErrorMessage("促销商品库存不足,现有库存数量[" + quantity + "]");
        }
    }

    private boolean isSkuPricePromotion(String promotionType) {
        return PromotionTypeEnum.SECKILL.name().equals(promotionType);
    }

    /**
     * 购物车促销类型
     */
    private boolean ignorePromotion(String promotionKey) {

        // 忽略积分活动活动 忽略砍价活动 忽略优惠券活动 忽略拼团活动
        return PromotionTypeEnum.isRetired(promotionKey.split("-", 2)[0])
                || promotionKey.contains(PromotionTypeEnum.POINTS_GOODS.name())
                || promotionKey.contains(PromotionTypeEnum.BARGAIN.name())
                || promotionKey.contains(PromotionTypeEnum.COUPON.name())
                || promotionKey.contains(PromotionTypeEnum.GROUP_BUY.name());
    }
}
