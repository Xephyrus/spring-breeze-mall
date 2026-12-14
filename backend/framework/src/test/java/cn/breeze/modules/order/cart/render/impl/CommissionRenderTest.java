package cn.breeze.modules.order.cart.render.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.CategoryService;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.CartTypeEnum;
import cn.breeze.modules.order.cart.entity.enums.RenderStepEnums;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.cart.entity.vo.CartVO;
import cn.breeze.modules.promotion.entity.dos.BargainActivityGoods;
import cn.breeze.modules.promotion.entity.dos.PointsGoods;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 平台佣金与特殊订单结算价的渲染断言。
 *
 * <p>这里算的是**平台抽成**和**商家最终结算额**，两边都是钱，而且有三处容易出错：
 *
 * <ul>
 *   <li>佣金比例要按**三级分类**取（分类路径最后一段），取错会把 A 类的费率套到 B 类商品；
 *   <li>积分订单的结算价来自积分商品自己配置的 `settlementPrice`，**不是**流水价；
 *   <li>砍价订单要在「砍价结算价」之上**累加**已有的结算额（`billPrice`），
 *       覆盖写会把之前算好的部分抹掉。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class CommissionRenderTest {

    private CategoryService categoryService;
    private CommissionRender render;

    @BeforeEach
    void setUp() {
        categoryService = mock(CategoryService.class);
        render = new CommissionRender(categoryService);
    }

    @DisplayName("渲染步骤标识")
    @Test
    void stepIsPlatformCommission() {
        assertThat(render.step()).isEqualTo(RenderStepEnums.PLATFORM_COMMISSION);
    }

    @DisplayName("佣金比例按分类路径最后一级取")
    @Test
    void commissionRateUsesLeafCategory() {
        stubRate("CAT-LEAF", 8.5D);

        CartSkuVO sku = sku("CAT-ROOT,CAT-MID,CAT-LEAF");
        TradeDTO trade = trade(CartTypeEnum.CART, sku);

        render.render(trade);

        assertThat(sku.getPriceDetailDTO().getPlatFormCommissionPoint()).isEqualTo(8.5D);
    }

    @DisplayName("单级分类路径（无逗号）直接取整串")
    @Test
    void singleLevelCategoryPathUsesWholeString() {
        stubRate("CAT-ONLY", 5D);

        CartSkuVO sku = sku("CAT-ONLY");
        TradeDTO trade = trade(CartTypeEnum.CART, sku);

        render.render(trade);

        assertThat(sku.getPriceDetailDTO().getPlatFormCommissionPoint()).isEqualTo(5D);
    }

    @DisplayName("积分订单：结算价取积分商品的 settlementPrice")
    @Test
    void pointsOrderUsesPointsGoodsSettlementPrice() {
        stubRate("CAT-LEAF", 0D);

        PointsGoods pointsGoods = new PointsGoods();
        pointsGoods.setSettlementPrice(12D);

        CartSkuVO sku = sku("CAT-ROOT,CAT-LEAF");
        sku.setPromotionMap(promotionMap(PromotionTypeEnum.POINTS_GOODS, pointsGoods));
        TradeDTO trade = trade(CartTypeEnum.POINTS, sku);

        render.render(trade);

        assertThat(sku.getPriceDetailDTO().getSettlementPrice()).isEqualTo(12D);
    }

    @DisplayName("砍价订单：结算价 = 砍价结算价 + 已有结算额（累加，不是覆盖）")
    @Test
    void bargainOrderAddsToExistingBillPrice() {
        stubRate("CAT-LEAF", 0D);

        BargainActivityGoods bargain = new BargainActivityGoods();
        bargain.setSettlementPrice(30D);

        CartSkuVO sku = sku("CAT-ROOT,CAT-LEAF");
        // 已有结算额来自前面的商品金额（直接 setBillPrice 会被 recount 覆盖成 0）
        sku.getPriceDetailDTO().setGoodsPrice(5D);
        sku.setPromotionMap(promotionMap(PromotionTypeEnum.BARGAIN, bargain));
        TradeDTO trade = trade(CartTypeEnum.BARGAIN, sku);

        render.render(trade);

        assertThat(sku.getPriceDetailDTO().getSettlementPrice()).isEqualTo(35D);
    }

    @DisplayName("多件商品：每件用自己的促销信息，不能把第一件的积分配置套给别人")
    @Test
    void multipleSkusUseOwnPromotionMap() {
        stubRate("CAT-LEAF", 0D);

        PointsGoods pointsGoods = new PointsGoods();
        pointsGoods.setSettlementPrice(12D);

        CartSkuVO first = sku("CAT-ROOT,CAT-LEAF");
        CartSkuVO second = sku("CAT-ROOT,CAT-LEAF");
        second.setPromotionMap(promotionMap(PromotionTypeEnum.POINTS_GOODS, pointsGoods));

        TradeDTO trade = new TradeDTO(CartTypeEnum.POINTS);
        CartVO cart = new CartVO();
        cart.setSkuList(new ArrayList<>(List.of(first, second)));
        trade.setCartList(new ArrayList<>(List.of(cart)));
        trade.setSkuList(new ArrayList<>(List.of(first, second)));

        render.render(trade);

        // 只有第二件挂了积分商品活动
        assertThat(second.getPriceDetailDTO().getSettlementPrice()).isEqualTo(12D);
        assertThat(first.getPriceDetailDTO().getSettlementPrice()).isZero();
    }

    @DisplayName("普通订单：不写入特殊结算价")
    @Test
    void normalOrderKeepsSettlementPriceUntouched() {
        stubRate("CAT-LEAF", 3D);

        CartSkuVO sku = sku("CAT-ROOT,CAT-LEAF");
        TradeDTO trade = trade(CartTypeEnum.CART, sku);

        render.render(trade);

        assertThat(sku.getPriceDetailDTO().getSettlementPrice()).isZero();
        assertThat(sku.getPriceDetailDTO().getPlatFormCommissionPoint()).isEqualTo(3D);
    }

    @DisplayName("积分单但促销信息里没有积分商品：不写入结算价")
    @Test
    void pointsOrderWithoutMatchingPromotionKeepsSettlementPrice() {
        stubRate("CAT-LEAF", 0D);

        CartSkuVO sku = sku("CAT-ROOT,CAT-LEAF");
        sku.setPromotionMap(new HashMap<>(Map.of("SOMETHING_ELSE", new Object())));
        TradeDTO trade = trade(CartTypeEnum.POINTS, sku);

        render.render(trade);

        assertThat(sku.getPriceDetailDTO().getSettlementPrice()).isZero();
    }

    @DisplayName("购物车有勾选商品但 trade.skuList 为空：不得抛下标越界")
    @Test
    void missingTradeSkuListDoesNotThrow() {
        stubRate("CAT-LEAF", 4D);

        CartSkuVO sku = sku("CAT-ROOT,CAT-LEAF");
        TradeDTO trade = new TradeDTO(CartTypeEnum.POINTS);
        CartVO cart = new CartVO();
        cart.setSkuList(new ArrayList<>(List.of(sku)));
        trade.setCartList(new ArrayList<>(List.of(cart)));
        // 故意不设置 skuList：老实现会 getSkuList().get(0) 直接抛 IndexOutOfBounds
        trade.setSkuList(null);

        assertThatCode(() -> render.render(trade)).doesNotThrowAnyException();
        // 佣金比例仍然要算出来
        assertThat(sku.getPriceDetailDTO().getPlatFormCommissionPoint()).isEqualTo(4D);
    }

    private void stubRate(String categoryId, double rate) {
        // getCategoryById 返回带佣金比例的分类
        when(categoryService.getCategoryById(categoryId)).thenReturn(category(rate));
    }

    private cn.breeze.modules.goods.entity.dos.Category category(double rate) {
        cn.breeze.modules.goods.entity.dos.Category category = new cn.breeze.modules.goods.entity.dos.Category();
        category.setCommissionRate(rate);
        return category;
    }

    private CartSkuVO sku(String categoryPath) {
        GoodsSku goodsSku = new GoodsSku();
        goodsSku.setId("SKU-1");
        goodsSku.setCategoryPath(categoryPath);

        CartSkuVO sku = new CartSkuVO();
        sku.setGoodsSku(goodsSku);
        sku.setChecked(true);
        return sku;
    }

    private Map<String, Object> promotionMap(PromotionTypeEnum type, Object value) {
        Map<String, Object> map = new HashMap<>();
        map.put(type.name() + "-1", value);
        return map;
    }

    private TradeDTO trade(CartTypeEnum cartType, CartSkuVO sku) {
        TradeDTO trade = new TradeDTO(cartType);
        CartVO cart = new CartVO();
        cart.setSkuList(new ArrayList<>(List.of(sku)));
        trade.setCartList(new ArrayList<>(List.of(cart)));
        trade.setSkuList(new ArrayList<>(List.of(sku)));
        return trade;
    }
}
