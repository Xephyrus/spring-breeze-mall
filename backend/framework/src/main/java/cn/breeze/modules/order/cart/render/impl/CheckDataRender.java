package cn.breeze.modules.order.cart.render.impl;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.CollUtils;
import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.enums.GoodsAuthEnum;
import cn.breeze.modules.goods.entity.enums.GoodsStatusEnum;
import cn.breeze.modules.goods.entity.enums.GoodsTypeEnum;
import cn.breeze.modules.goods.service.CardKeyService;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.CartTypeEnum;
import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.cart.entity.enums.RenderStepEnums;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.cart.entity.vo.CartVO;
import cn.breeze.modules.order.cart.render.CartRenderStep;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.promotion.entity.dos.Coupon;
import cn.breeze.modules.promotion.entity.dos.GroupBuy;
import cn.breeze.modules.promotion.entity.dos.PointsGoods;
import cn.breeze.modules.promotion.entity.vos.CouponVO;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 商品有效性校验
 *
 * @author Chopper
 * @since 2020-07-02 14:47
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CheckDataRender implements CartRenderStep {

    private final GoodsSkuService goodsSkuService;

    private final CardKeyService cardKeyService;

    private final OrderService orderService;

    private final MemberService memberService;

    /**
     * 商品索引
     */
    private final PromotionGoodsService promotionGoodsService;

    @Override
    public RenderStepEnums step() {
        return RenderStepEnums.CHECK_DATA;
    }

    @Override
    public void render(TradeDTO tradeDTO) {

        // 校验商品有效性
        checkData(tradeDTO);

        // 预校验
        preCalibration(tradeDTO);

        // 店铺分组数据初始化
        groupStore(tradeDTO);
    }

    /**
     * 校验商品属性
     *
     * @param tradeDTO 购物车视图
     */
    private void checkData(TradeDTO tradeDTO) {
        List<CartSkuVO> cartSkuVOS = tradeDTO.getSkuList();

        // 循环购物车中的商品
        for (CartSkuVO cartSkuVO : cartSkuVOS) {

            // 如果失效，确认sku为未选中状态
            if (Boolean.TRUE.equals(cartSkuVO.getInvalid())) {
                // 设置购物车未选中
                cartSkuVO.setChecked(false);
            }

            // 缓存中的商品信息
            GoodsSku dataSku = goodsSkuService.getGoodsSkuByIdFromCache(
                    cartSkuVO.getGoodsSku().getId());

            // 商品上架状态判定  sku为空、sku非上架状态、sku审核不通过
            boolean checkGoodsStatus = dataSku == null
                    || !GoodsAuthEnum.PASS.name().equals(dataSku.getAuthFlag())
                    || !GoodsStatusEnum.UPPER.name().equals(dataSku.getMarketEnable());
            // 商品有效性判定 sku不为空且sku的更新时间不为空且sku的更新时间在购物车sku的更新时间之后
            boolean checkGoodsValid = dataSku != null
                    && dataSku.getUpdateTime() != null
                    && cartSkuVO.getGoodsSku() != null
                    && cartSkuVO.getGoodsSku().getUpdateTime() != null
                    && dataSku.getUpdateTime().after(cartSkuVO.getGoodsSku().getUpdateTime());

            if (checkGoodsStatus || checkGoodsValid) {
                if (checkGoodsValid) {
                    cartSkuVO.rebuildBySku(dataSku);
                }
                if (checkGoodsStatus) {
                    // 设置购物车未选中
                    cartSkuVO.setChecked(false);
                    // 设置购物车此sku商品已失效
                    cartSkuVO.setInvalid(true);
                    // 设置失效消息
                    cartSkuVO.setErrorMessage("商品已下架");
                    continue;
                }
            }

            // 商品库存判定。预约商品 SKU quantity 固定为 0，可售性在结算页按时段校验
            boolean appointmentGoods = GoodsTypeEnum.APPOINTMENT_GOODS.name().equals(dataSku.getGoodsType());
            if (!appointmentGoods && dataSku.getQuantity() < cartSkuVO.getNum()) {
                // 设置购物车未选中
                cartSkuVO.setChecked(false);
                // 设置失效消息
                cartSkuVO.setErrorMessage("商品库存不足,现有库存数量[" + dataSku.getQuantity() + "]");
            } else if (!cartSkuVO.getCartType().equals(CartTypeEnum.POINTS)
                    && (CollUtils.isNotEmpty(cartSkuVO.getNotFilterPromotionMap())
                            || Boolean.TRUE.equals(cartSkuVO.getGoodsSku().getPromotionFlag()))) {
                // 如果存在商品促销活动，则判定商品促销状态
                // 获取当前最新的促销信息
                cartSkuVO.setPromotionMap(this.promotionGoodsService.getCurrentGoodsPromotion(
                        cartSkuVO.getGoodsSku(), tradeDTO.getCartTypeEnum().name()));
                // 设定商品价格
                Double goodsPrice = cartSkuVO.getGoodsSku().getPromotionFlag() != null
                                && cartSkuVO.getGoodsSku().getPromotionFlag()
                        ? cartSkuVO.getGoodsSku().getPromotionPrice()
                        : cartSkuVO.getGoodsSku().getPrice();
                cartSkuVO.setPurchasePrice(goodsPrice);
                cartSkuVO.setUtilPrice(goodsPrice);
                cartSkuVO.setSubTotal(CurrencyUtil.mul(cartSkuVO.getPurchasePrice(), cartSkuVO.getNum()));
            }
        }
    }

    /**
     * 店铺分组
     *
     * @param tradeDTO
     */
    private void groupStore(TradeDTO tradeDTO) {
        // 渲染的购物车
        List<CartVO> cartList = new ArrayList<>();
        if (tradeDTO.getCartList() == null || tradeDTO.getCartList().size() == 0) {
            // 根据店铺分组
            Map<String, List<CartSkuVO>> storeCollect =
                    tradeDTO.getSkuList().stream().collect(Collectors.groupingBy(CartSkuVO::getStoreId));
            for (Map.Entry<String, List<CartSkuVO>> storeCart : storeCollect.entrySet()) {
                if (!storeCart.getValue().isEmpty()) {
                    CartVO cartVO = new CartVO(storeCart.getValue().get(0));
                    if (Strings.isEmpty(cartVO.getDeliveryMethod())) {
                        // 店铺购物车含 E_COUPON 时默认虚拟发货，无需物流地址
                        boolean eCouponStore = storeCart.getValue().stream()
                                .anyMatch(s -> s.getGoodsSku() != null
                                        && GoodsTypeEnum.E_COUPON
                                                .name()
                                                .equals(s.getGoodsSku().getGoodsType()));
                        cartVO.setDeliveryMethod(
                                eCouponStore ? DeliveryMethodEnum.VIRTUAL.name() : DeliveryMethodEnum.LOGISTICS.name());
                    }
                    cartVO.setSkuList(storeCart.getValue());
                    try {
                        // 筛选属于当前店铺的优惠券
                        storeCart
                                .getValue()
                                .forEach(i -> i.getPromotionMap().forEach((key, value) -> {
                                    if (key.contains(PromotionTypeEnum.COUPON.name())) {
                                        Coupon coupon = JsonUtil.parseObject(value.toString(), Coupon.class);
                                        if (key.contains(PromotionTypeEnum.COUPON.name())
                                                && coupon.getStoreId().equals(storeCart.getKey())) {
                                            cartVO.getCanReceiveCoupon().add(new CouponVO(coupon));
                                        }
                                    }
                                }));
                    } catch (Exception e) {
                        log.error("筛选属于当前店铺的优惠券发生异常！", e);
                    }
                    storeCart.getValue().stream()
                            .filter(i -> Boolean.TRUE.equals(i.getChecked()))
                            .findFirst()
                            .ifPresent(cartSkuVO -> cartVO.setChecked(true));
                    cartList.add(cartVO);
                }
            }
            tradeDTO.setCartList(cartList);
        }
    }

    /**
     * 订单预校验
     * 1、自己拼团自己创建都拼团判定、拼团限购
     * 2、积分购买，积分足够与否
     *
     * @param tradeDTO
     */
    private void preCalibration(TradeDTO tradeDTO) {

        // 拼团订单预校验
        if (tradeDTO.getCartTypeEnum().equals(CartTypeEnum.GROUP_BUY)) {
            // 拼团判定，不能参与自己创建的拼团
            if (tradeDTO.getParentOrderSn() != null) {
                // 订单接收
                Order parentOrder = orderService.getBySn(tradeDTO.getParentOrderSn());
                // 参与活动判定
                if (parentOrder
                        .getMemberId()
                        .equals(UserContext.getCurrentUser().getId())) {
                    throw new ServiceException(ResultCode.GROUP_BUY_JOIN_ERROR);
                }
            }
            // 判断拼团商品的限购数量
            if (tradeDTO.getSkuList().get(0).getPromotionMap() != null
                    && !tradeDTO.getSkuList().get(0).getPromotionMap().isEmpty()) {
                Optional<Map.Entry<String, Object>> groupBuyPromotions =
                        tradeDTO.getSkuList().get(0).getPromotionMap().entrySet().stream()
                                .filter(i -> i.getKey().contains(PromotionTypeEnum.GROUP_BUY.name()))
                                .findFirst();
                if (groupBuyPromotions.isPresent()) {
                    GroupBuy groupBuy = JsonUtil.parseObject(
                            JsonUtil.toJson(groupBuyPromotions.get().getValue()), GroupBuy.class);
                    Integer limitNum = groupBuy.getLimitNum();
                    for (CartSkuVO cartSkuVO : tradeDTO.getSkuList()) {
                        if (limitNum != 0 && cartSkuVO.getNum() > limitNum) {
                            throw new ServiceException(ResultCode.GROUP_BUY_LIMIT_NUM_ERROR);
                        }
                    }
                }
            }
            // 积分商品，判断用户积分是否满足
        } else if (tradeDTO.getCartTypeEnum().equals(CartTypeEnum.POINTS)
                && tradeDTO.getSkuList().get(0).getPromotionMap() != null
                && !tradeDTO.getSkuList().get(0).getPromotionMap().isEmpty()) {
            // 获取积分商品VO
            Optional<Map.Entry<String, Object>> pointsPromotions =
                    tradeDTO.getSkuList().get(0).getPromotionMap().entrySet().stream()
                            .filter(i -> i.getKey().contains(PromotionTypeEnum.POINTS_GOODS.name()))
                            .findFirst();
            if (pointsPromotions.isPresent()) {
                PointsGoods pointsGoods = JsonUtil.parseObject(
                        JsonUtil.toJson(pointsPromotions.get().getValue()), PointsGoods.class);
                if (pointsGoods == null) {
                    throw new ServiceException(ResultCode.POINT_GOODS_ERROR);
                }
                Member member = memberService.getUserInfo();
                if (member.getPoint() < pointsGoods.getPoints()) {
                    throw new ServiceException(ResultCode.USER_POINTS_ERROR);
                }
            }
        }
    }
}
