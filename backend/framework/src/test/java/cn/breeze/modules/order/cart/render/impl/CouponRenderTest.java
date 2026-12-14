package cn.breeze.modules.order.cart.render.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.order.cart.entity.dto.MemberCouponDTO;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.CartTypeEnum;
import cn.breeze.modules.order.cart.entity.enums.RenderStepEnums;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.cart.render.util.PromotionPriceUtil;
import cn.breeze.modules.promotion.entity.dos.MemberCoupon;
import cn.breeze.modules.promotion.entity.enums.CouponTypeEnum;
import cn.breeze.modules.promotion.entity.enums.PromotionsScopeTypeEnum;
import cn.breeze.modules.promotion.service.MemberCouponService;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/**
 * 优惠券可用性判定与抵扣金额断言。
 *
 * <p>券是这个系统里用户最敏感的钱：判定错会让人"看得见用不了"，金额错会直接少收/多收。
 * 这里守五组规则：
 *
 * <ul>
 *   <li>**时间窗**：未开始/已过期的券不得进入候选（否则展示一个必然失败的券）；
 *   <li>**归属**：购物车里残留的券（已被用过/被删）必须清掉，且**不能边遍历边删**
 *       —— `storeCoupons` 是 HashMap，直接 remove 会抛 {@code ConcurrentModificationException}；
 *   <li>**范围**：平台券看全部 SKU，店铺券只看本店；商品券按 SKU、分类券按**三级分类**、
 *       店铺分类券只要路径中**任一段**命中；
 *   <li>**门槛**：商品金额不足时不可用，并提示差额；
 *   <li>**金额**：现金券抵扣额不得超过可用商品总额；折扣券按 `(1 - 折扣/10)` 计算。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class CouponRenderTest {

    private static final String MEMBER_ID = "M-1";
    private static final String STORE_ID = "S-1";
    private static final String COUPON_ID = "CP-1";
    private static final String MEMBER_COUPON_ID = "MC-1";

    private MemberCouponService memberCouponService;
    private CouponRender render;

    @BeforeEach
    void setUp() {
        memberCouponService = mock(MemberCouponService.class);
        render = new CouponRender(memberCouponService);
    }

    @DisplayName("渲染步骤标识")
    @Test
    void stepIsCoupon() {
        assertThat(render.step()).isEqualTo(RenderStepEnums.COUPON);
    }

    @DisplayName("时间窗外（未开始/已过期）的券不进入候选")
    @Test
    void couponsOutsideTimeWindowAreIgnored() {
        MemberCoupon valid = coupon();
        MemberCoupon expired = coupon();
        expired.setId("MC-OLD");
        expired.setStartTime(daysAgo(3));
        expired.setEndTime(daysAgo(1));
        MemberCoupon notStarted = coupon();
        notStarted.setId("MC-FUTURE");
        notStarted.setStartTime(daysFromNow(1));
        notStarted.setEndTime(daysFromNow(2));
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(valid, expired, notStarted));

        TradeDTO trade = trade(sku("SKU-1", STORE_ID, 3, 100D));
        render.render(trade);

        assertThat(trade.getCanUseCoupons()).hasSize(1);
        assertThat(trade.getCanUseCoupons().get(0).getId()).isEqualTo(MEMBER_COUPON_ID);
    }

    @DisplayName("用户没有可用券：清空已选平台券与店铺券")
    @Test
    void emptyCouponListClearsSelections() {
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(new ArrayList<>());
        TradeDTO trade = trade(sku("SKU-1", STORE_ID, 3, 100D));
        trade.setPlatformCoupon(dto(coupon()));

        render.render(trade);

        assertThat(trade.getPlatformCoupon()).isNull();
        assertThat(trade.getStoreCoupons()).isEmpty();
    }

    @DisplayName("残留的店铺券必须被清掉，且不能抛 ConcurrentModificationException")
    @Test
    void staleStoreCouponIsRemovedWithoutConcurrentModification() {
        // 用户券列表里没有这张券（已被使用/删除），但购物车里还选着
        MemberCoupon stillValid = coupon();
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(stillValid));

        TradeDTO trade = trade(sku("SKU-1", STORE_ID, 3, 100D));
        // 两个残留券：单个元素删完循环就结束了，不会触发并发修改异常
        MemberCoupon stale1 = coupon();
        stale1.setId("MC-STALE-1");
        stale1.setCouponId("CP-STALE-1");
        MemberCoupon stale2 = coupon();
        stale2.setId("MC-STALE-2");
        stale2.setCouponId("CP-STALE-2");
        trade.getStoreCoupons().put("S-1", dto(stale1));
        trade.getStoreCoupons().put("S-2", dto(stale2));

        assertThatCode(() -> render.render(trade)).doesNotThrowAnyException();
        assertThat(trade.getStoreCoupons()).isEmpty();
    }

    @DisplayName("两张店铺券里有一张不可用：只删不可用的那张，且不抛并发修改异常")
    @Test
    void unusableStoreCouponIsRemovedWithoutConcurrentModification() {
        MemberCoupon usable = coupon();
        usable.setConsumeThreshold(50D);
        MemberCoupon tooExpensive = coupon();
        tooExpensive.setId("MC-EXPENSIVE");
        tooExpensive.setCouponId("CP-EXPENSIVE");
        tooExpensive.setConsumeThreshold(10_000D);
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(usable, tooExpensive));

        MemberCoupon tooExpensive2 = coupon();
        tooExpensive2.setId("MC-EXPENSIVE-2");
        tooExpensive2.setCouponId("CP-EXPENSIVE-2");
        tooExpensive2.setConsumeThreshold(20_000D);
        // 三张都在用户券列表里：它们要活过「残留清理」，才能进入第二处（渲染时清理）
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(usable, tooExpensive, tooExpensive2));

        TradeDTO trade = trade(sku("SKU-1", STORE_ID, 1, 100D));
        trade.getStoreCoupons().put("S-1", dto(usable));
        trade.getStoreCoupons().put("S-2", dto(tooExpensive));
        trade.getStoreCoupons().put("S-3", dto(tooExpensive2));

        // 两张不可用：无论 HashMap 迭代顺序如何，至少有一张不在末位，
        // 删它之后必然再调一次 next() —— 边遍历边删就会抛 ConcurrentModificationException。
        assertThatCode(() -> render.render(trade)).doesNotThrowAnyException();
        // 可用的留下、不可用的删掉
        assertThat(trade.getStoreCoupons()).hasSize(1);
        assertThat(trade.getStoreCoupons()).containsKey("S-1");
    }

    @DisplayName("残留的平台券必须被清掉")
    @Test
    void stalePlatformCouponIsRemoved() {
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(coupon()));
        TradeDTO trade = trade(sku("SKU-1", STORE_ID, 3, 100D));
        MemberCoupon stale = coupon();
        stale.setId("MC-STALE");
        stale.setCouponId("CP-STALE");
        trade.setPlatformCoupon(dto(stale));

        render.render(trade);

        assertThat(trade.getPlatformCoupon()).isNull();
    }

    @DisplayName("范围 PORTION_GOODS：只统计命中 SKU 的金额")
    @Test
    void portionGoodsScopeOnlyCountsMatchedSku() {
        MemberCoupon coupon = coupon();
        coupon.setScopeType(PromotionsScopeTypeEnum.PORTION_GOODS.name());
        coupon.setScopeId("SKU-1");
        coupon.setConsumeThreshold(50D);
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(coupon));

        // SKU-1 只值 30 → 不足 50 门槛；若不按范围过滤，两件合计 130 就会误判为可用
        TradeDTO trade = trade(sku("SKU-1", STORE_ID, 3, 30D), sku("SKU-2", STORE_ID, 1, 100D));
        render.render(trade);

        assertThat(trade.getCanUseCoupons()).isEmpty();
        assertThat(trade.getCantUseCoupons()).hasSize(1);
        assertThat(trade.getCantUseCoupons().get(0).getReason()).contains("门槛不足");
    }

    @DisplayName("范围 PORTION_GOODS_CATEGORY：按分类路径最后一级匹配")
    @Test
    void goodsCategoryScopeUsesLeafCategory() {
        MemberCoupon coupon = coupon();
        coupon.setScopeType(PromotionsScopeTypeEnum.PORTION_GOODS_CATEGORY.name());
        coupon.setScopeId("CAT-LEAF");
        coupon.setConsumeThreshold(50D);
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(coupon));

        CartSkuVO matched = sku("SKU-1", STORE_ID, 1, 100D);
        matched.getGoodsSku().setCategoryPath("CAT-ROOT,CAT-MID,CAT-LEAF");
        CartSkuVO other = sku("SKU-2", STORE_ID, 1, 100D);
        other.getGoodsSku().setCategoryPath("CAT-OTHER,CAT-X");
        TradeDTO trade = trade(matched, other);

        render.render(trade);

        assertThat(trade.getCanUseCoupons()).hasSize(1);
    }

    @DisplayName("范围 PORTION_SHOP_CATEGORY：店铺分类路径中任一段命中即可")
    @Test
    void shopCategoryScopeMatchesAnyPathSegment() {
        MemberCoupon coupon = coupon();
        coupon.setScopeType(PromotionsScopeTypeEnum.PORTION_SHOP_CATEGORY.name());
        coupon.setScopeId("SHOP-CAT-B");
        coupon.setConsumeThreshold(50D);
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(coupon));

        CartSkuVO matched = sku("SKU-1", STORE_ID, 1, 100D);
        matched.getGoodsSku().setStoreCategoryPath("SHOP-CAT-A,SHOP-CAT-B");
        TradeDTO trade = trade(matched);

        render.render(trade);

        assertThat(trade.getCanUseCoupons()).hasSize(1);
    }

    @DisplayName("店铺券不覆盖其他店铺的商品")
    @Test
    void storeCouponOnlyCoversOwnStore() {
        MemberCoupon coupon = coupon();
        coupon.setPlatformFlag(false);
        coupon.setConsumeThreshold(50D);
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(coupon));

        // 只有别家店的商品
        TradeDTO trade = trade(sku("SKU-2", "OTHER-STORE", 1, 100D));
        render.render(trade);

        assertThat(trade.getCanUseCoupons()).isEmpty();
        assertThat(trade.getCantUseCoupons()).hasSize(1);
    }

    @DisplayName("现金券抵扣额不得超过可用商品总额")
    @Test
    void priceCouponDiscountIsCappedBySubtotal() {
        // 券面额 50，可用商品只有 30 → 只能抵 30
        MemberCoupon coupon = coupon();
        coupon.setCouponType(CouponTypeEnum.PRICE.name());
        coupon.setPrice(50D);
        // 门槛 20 先让券可用，才能测「抵扣额被封顶到可用金额 30」
        coupon.setConsumeThreshold(20D);
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(coupon));

        CartSkuVO only = sku("SKU-1", STORE_ID, 1, 30D);
        TradeDTO trade = trade(only);
        trade.setPlatformCoupon(dto(coupon, Map.of("SKU-1", 30D)));

        MockedStatic<PromotionPriceUtil> util = mockStatic(PromotionPriceUtil.class);
        try (util) {
            render.render(trade);

            util.verify(() -> PromotionPriceUtil.recountPrice(
                    eq(trade), any(), eq(30D), eq(PromotionTypeEnum.PLATFORM_COUPON), eq(COUPON_ID)));
        }
    }

    @DisplayName("折扣券：按 (1 - 折扣/10) 写入每个 SKU 的券抵扣额")
    @Test
    void discountCouponComputesPerSkuAmount() {
        MemberCoupon coupon = coupon();
        coupon.setCouponType(CouponTypeEnum.DISCOUNT.name());
        coupon.setDiscount(9D);
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(coupon));

        CartSkuVO sku = sku("SKU-1", STORE_ID, 1, 100D);
        sku.getPriceDetailDTO().setGoodsPrice(100D);
        TradeDTO trade = trade(sku);
        trade.setPlatformCoupon(dto(coupon, Map.of("SKU-1", 100D)));

        render.render(trade);

        // 9 折 → 抵扣 100 * (1 - 0.9) = 10
        assertThat(sku.getPriceDetailDTO().getCouponPrice()).isEqualTo(10D);
    }

    @DisplayName("平台券按商家承担比例写入 siteCouponPoint")
    @Test
    void platformCouponWritesStoreCommissionPoint() {
        MemberCoupon coupon = coupon();
        coupon.setCouponType(CouponTypeEnum.PRICE.name());
        coupon.setPrice(10D);
        coupon.setPlatformFlag(true);
        coupon.setStoreCommission(20D);
        when(memberCouponService.getMemberCoupons(MEMBER_ID)).thenReturn(List.of(coupon));

        CartSkuVO sku = sku("SKU-1", STORE_ID, 1, 100D);
        sku.getPriceDetailDTO().setGoodsPrice(100D);
        TradeDTO trade = trade(sku);
        trade.setPlatformCoupon(dto(coupon, Map.of("SKU-1", 100D)));

        MockedStatic<PromotionPriceUtil> util = mockStatic(PromotionPriceUtil.class);
        try (util) {
            render.render(trade);
        }

        assertThat(sku.getPriceDetailDTO().getSiteCouponPoint()).isEqualTo(20D);
    }

    /**
     * 默认券：平台券、全场、门槛 50、满减 10、本店。
     */
    private MemberCoupon coupon() {
        MemberCoupon coupon = new MemberCoupon();
        coupon.setId(MEMBER_COUPON_ID);
        coupon.setCouponId(COUPON_ID);
        coupon.setMemberId(MEMBER_ID);
        coupon.setStoreId(STORE_ID);
        coupon.setPlatformFlag(true);
        coupon.setScopeType(PromotionsScopeTypeEnum.ALL.name());
        coupon.setScopeId("");
        coupon.setStartTime(daysAgo(1));
        coupon.setEndTime(daysFromNow(1));
        coupon.setConsumeThreshold(50D);
        coupon.setCouponType(CouponTypeEnum.PRICE.name());
        coupon.setPrice(10D);
        coupon.setStoreCommission(0D);
        return coupon;
    }

    private MemberCouponDTO dto(MemberCoupon coupon) {
        return dto(coupon, Map.of("SKU-1", 100D));
    }

    private MemberCouponDTO dto(MemberCoupon coupon, Map<String, Double> skuDetail) {
        MemberCouponDTO dto = new MemberCouponDTO();
        dto.setMemberCoupon(coupon);
        dto.setSkuDetail(new HashMap<>(skuDetail));
        return dto;
    }

    private CartSkuVO sku(String skuId, String storeId, int num, double goodsPrice) {
        GoodsSku goodsSku = new GoodsSku();
        goodsSku.setId(skuId);
        goodsSku.setStoreId(storeId);
        goodsSku.setCategoryPath("CAT-ROOT,CAT-MID,CAT-LEAF");
        goodsSku.setStoreCategoryPath("SHOP-CAT-A");

        CartSkuVO sku = new CartSkuVO();
        sku.setGoodsSku(goodsSku);
        sku.setNum(num);
        sku.setStoreId(storeId);
        sku.setChecked(true);
        sku.getPriceDetailDTO().setGoodsPrice(goodsPrice);
        return sku;
    }

    private TradeDTO trade(CartSkuVO... skus) {
        TradeDTO trade = new TradeDTO(CartTypeEnum.CART);
        List<CartSkuVO> skuList = new ArrayList<>(List.of(skus));
        trade.setSkuList(skuList);
        trade.setMemberId(MEMBER_ID);
        return trade;
    }

    private Date daysAgo(int days) {
        return new Date(System.currentTimeMillis() - days * 86_400_000L);
    }

    private Date daysFromNow(int days) {
        return new Date(System.currentTimeMillis() + days * 86_400_000L);
    }
}
