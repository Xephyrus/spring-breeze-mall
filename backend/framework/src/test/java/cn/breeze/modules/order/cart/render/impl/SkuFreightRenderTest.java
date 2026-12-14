package cn.breeze.modules.order.cart.render.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.CardKeyService;
import cn.breeze.modules.member.entity.dos.MemberAddress;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.CartTypeEnum;
import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.cart.entity.vo.CartVO;
import cn.breeze.modules.store.entity.dos.FreightTemplateChild;
import cn.breeze.modules.store.entity.enums.FreightTemplateEnum;
import cn.breeze.modules.store.entity.vos.FreightTemplateVO;
import cn.breeze.modules.store.service.FreightTemplateService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 运费计算的计费基数与分摊断言。
 *
 * <p>运费是**用户能直接看到的钱**，这里有三处算错都不报错、只收错钱：
 *
 * <ul>
 *   <li>**首重/首件内只收首费**：把首费漏掉或少收，运费直接少一半；
 *   <li>**续重按 ceil 向上取整**：用四舍五入会少收（7 件按 2 件续 → 必须算 1 次续费，
 *       但 9 件按 2 件续必须算 2 次）；
 *   <li>**分摊给最后一个 SKU 吸收余数**：按比例分摊后四舍五入，各 SKU 之和会与总运费差几分钱，
 *       这个差额必须落到最后一个商品上，否则订单实付与运费总额对不上。
 * </ul>
 *
 * <p>另外两条"不算"的规则也要守住：免运费模板与 `isFreeFreight` 商品不得参与计费；
 * 匹配不到配送地区时要把商品收进 `notSupportFreight`，而不是静默按 0 运费放行。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class SkuFreightRenderTest {

    private static final String TEMPLATE_ID = "T-1";
    /** 三级地址路径：省,市,区 —— 代码取下标 1（市）做模版匹配。 */
    private static final String ADDRESS_ID_PATH = "1,110100,110101";

    private FreightTemplateService freightTemplateService;
    private CardKeyService cardKeyService;
    private SkuFreightRender render;

    @BeforeEach
    void setUp() {
        freightTemplateService = mock(FreightTemplateService.class);
        cardKeyService = mock(CardKeyService.class);
        render = new SkuFreightRender(freightTemplateService, cardKeyService);
    }

    @DisplayName("卡券类交易：免运费，不查运费模版")
    @Test
    void eCouponTradeSkipsFreight() {
        TradeDTO trade = trade(cartSku("SKU-1", 1, 1D), cartSku("SKU-2", 1, 1D));
        when(cardKeyService.isECouponOnlyTrade(trade)).thenReturn(true);

        render.render(trade);

        assertThat(freightOf(trade, 0)).isZero();
        verify(freightTemplateService, never()).getFreightTemplate(anyString());
    }

    @DisplayName("购物车为空：不计算")
    @Test
    void emptyCartSkipsFreight() {
        TradeDTO trade = new TradeDTO(CartTypeEnum.CART);
        trade.setCartList(List.of());
        trade.setMemberAddress(address());

        render.render(trade);

        verify(freightTemplateService, never()).getFreightTemplate(anyString());
    }

    @DisplayName("没有收货地址也没有门店地址：不计算（避免空指针地算成 0）")
    @Test
    void missingAddressSkipsFreight() {
        TradeDTO trade = trade(cartSku("SKU-1", 1, 1D));
        trade.setMemberAddress(null);
        trade.setStoreAddress(null);

        render.render(trade);

        verify(freightTemplateService, never()).getFreightTemplate(anyString());
        assertThat(freightOf(trade, 0)).isZero();
    }

    @DisplayName("件数计费：首件内只收首费")
    @Test
    void numPricingChargesFirstPriceWithinFirstCompany() {
        TradeDTO trade = trade(cartSku("SKU-1", 5, 1D));
        mockTemplate(FreightTemplateEnum.NUM, child("110100", 5, 10D, 2, 3D));

        render.render(trade);

        // count = 5，firstCompany = 5 → 只收首费 10
        assertThat(freightOf(trade, 0)).isEqualTo(10D);
    }

    @DisplayName("件数计费：超首件按续件数向上取整")
    @Test
    void numPricingCeilsContinuedUnits() {
        TradeDTO trade = trade(cartSku("SKU-1", 7, 1D));
        mockTemplate(FreightTemplateEnum.NUM, child("110100", 5, 10D, 2, 3D));

        render.render(trade);

        // count = 7：超出 2 件，续件 2 件/次 → ceil(2/2)=1 次续费 → 10 + 3
        assertThat(freightOf(trade, 0)).isEqualTo(13D);
    }

    @DisplayName("件数计费：超出首件但不足一次续件时，仍按一次续费收（向上取整）")
    @Test
    void numPricingRoundsUpPartialContinuedUnit() {
        TradeDTO trade = trade(cartSku("SKU-1", 6, 1D));
        mockTemplate(FreightTemplateEnum.NUM, child("110100", 5, 10D, 2, 3D));

        render.render(trade);

        // count=6：超出 1 件，续件 2 件/次 → 1/2 次也要按 1 次收，10 + 3 = 13
        // 用四舍五入会算成 0 次 → 只收 10，少收 3 元
        assertThat(freightOf(trade, 0)).isEqualTo(13D);
    }

    @DisplayName("件数计费：续件数为 0 时只收首费（不能除零）")
    @Test
    void numPricingWithoutContinuedCompanyChargesFirstPriceOnly() {
        TradeDTO trade = trade(cartSku("SKU-1", 100, 1D));
        mockTemplate(FreightTemplateEnum.NUM, child("110100", 5, 10D, 0, 3D));

        render.render(trade);

        assertThat(freightOf(trade, 0)).isEqualTo(10D);
    }

    @DisplayName("重量计费：计费基数是 件数 × 重量")
    @Test
    void weightPricingUsesWeightTimesNum() {
        TradeDTO trade = trade(cartSku("SKU-1", 2, 1.5D));
        mockTemplate(FreightTemplateEnum.WEIGHT, child("110100", 5, 10D, 2, 3D));

        render.render(trade);

        // count = 2 × 1.5 = 3，未超首重 5 → 只收 10
        assertThat(freightOf(trade, 0)).isEqualTo(10D);
    }

    @DisplayName("多个 SKU 分摊：各 SKU 运费之和必须精确等于总运费（末位吸收余数）")
    @Test
    void freightIsSplitExactlyWithoutRoundingLoss() {
        // 3 件商品按 1:1:1 分 10 元。比例用 CurrencyUtil.div 默认只保留 2 位 → 0.33，
        // 所以前两件各 3.30，末位补 3.40（差 0.10 全部落到最后一件）
        TradeDTO trade = trade(cartSku("SKU-1", 1, 1D), cartSku("SKU-2", 1, 1D), cartSku("SKU-3", 1, 1D));
        mockTemplate(FreightTemplateEnum.NUM, child("110100", 3, 10D, 2, 3D));

        render.render(trade);

        double total = freightOf(trade, 0) + freightOf(trade, 1) + freightOf(trade, 2);
        // 关键不变量：分摊之和必须精确等于总运费，一分不差
        assertThat(total).isEqualTo(10D);
        assertThat(freightOf(trade, 0)).isEqualTo(3.30D);
        assertThat(freightOf(trade, 1)).isEqualTo(3.30D);
        assertThat(freightOf(trade, 2)).isEqualTo(3.40D);
    }

    @DisplayName("免运费模板：整组跳过，运费为 0")
    @Test
    void freeTemplateChargesNothing() {
        TradeDTO trade = trade(cartSku("SKU-1", 1, 1D));
        FreightTemplateVO template = template(FreightTemplateEnum.FREE, child("110100", 5, 10D, 2, 3D));
        when(freightTemplateService.getFreightTemplate(TEMPLATE_ID)).thenReturn(template);

        render.render(trade);

        assertThat(freightOf(trade, 0)).isZero();
    }

    @DisplayName("商品标了免运费：不进入计费分组")
    @Test
    void freeFreightSkuIsExcluded() {
        CartSkuVO sku = cartSku("SKU-1", 1, 1D);
        sku.setIsFreeFreight(true);
        TradeDTO trade = trade(sku);

        render.render(trade);

        assertThat(freightOf(trade, 0)).isZero();
        verify(freightTemplateService, never()).getFreightTemplate(anyString());
    }

    @DisplayName("匹配不到配送地区：收进 notSupportFreight，而不是按 0 运费放行")
    @Test
    void unmatchedAreaMarksSkuAsNotSupported() {
        TradeDTO trade = trade(cartSku("SKU-1", 1, 1D));
        mockTemplate(FreightTemplateEnum.NUM, child("999999", 5, 10D, 2, 3D));

        render.render(trade);

        assertThat(trade.getNotSupportFreight()).hasSize(1);
        assertThat(freightOf(trade, 0)).isZero();
    }

    @DisplayName("自提：清空不配送商品列表")
    @Test
    void selfPickupClearsNotSupportFreight() {
        TradeDTO trade = trade(cartSku("SKU-1", 1, 1D));
        trade.getCartList().get(0).setDeliveryMethod(DeliveryMethodEnum.SELF_PICK_UP.name());
        trade.setNotSupportFreight(new ArrayList<>(List.of(cartSku("OLD", 1, 1D))));

        render.render(trade);

        assertThat(trade.getNotSupportFreight()).isNull();
        verify(freightTemplateService, never()).getFreightTemplate(anyString());
    }

    /**
     * 构造购物车交易，默认物流配送 + 收货地址。
     *
     * @param skus 购物车商品
     * @return 交易
     */
    private TradeDTO trade(CartSkuVO... skus) {
        TradeDTO trade = new TradeDTO(CartTypeEnum.CART);
        List<CartSkuVO> skuList = new ArrayList<>(List.of(skus));
        for (CartSkuVO sku : skuList) {
            sku.setChecked(true);
        }
        // cartList 是店铺维度的 CartVO（配送方式挂在它上面），skuList 才是商品
        CartVO cart = new CartVO();
        cart.setDeliveryMethod(DeliveryMethodEnum.LOGISTICS.name());
        trade.setCartList(new ArrayList<>(List.of(cart)));
        trade.setSkuList(skuList);
        trade.setMemberAddress(address());
        return trade;
    }

    private CartSkuVO cartSku(String skuId, int num, double weight) {
        GoodsSku goodsSku = new GoodsSku();
        goodsSku.setId(skuId);
        goodsSku.setWeight(weight);
        goodsSku.setFreightTemplateId(TEMPLATE_ID);

        CartSkuVO sku = new CartSkuVO();
        sku.setGoodsSku(goodsSku);
        sku.setNum(num);
        sku.setIsFreeFreight(false);
        return sku;
    }

    private MemberAddress address() {
        MemberAddress address = new MemberAddress();
        address.setConsigneeAddressIdPath(ADDRESS_ID_PATH);
        return address;
    }

    private FreightTemplateChild child(
            String areaId, double firstCompany, double firstPrice, double continuedCompany, double continuedPrice) {
        FreightTemplateChild child = new FreightTemplateChild();
        child.setAreaId(areaId);
        child.setFirstCompany(firstCompany);
        child.setFirstPrice(firstPrice);
        child.setContinuedCompany(continuedCompany);
        child.setContinuedPrice(continuedPrice);
        return child;
    }

    private FreightTemplateVO template(FreightTemplateEnum pricingMethod, FreightTemplateChild child) {
        FreightTemplateVO template = new FreightTemplateVO();
        template.setId(TEMPLATE_ID);
        template.setPricingMethod(pricingMethod.name());
        template.setFreightTemplateChildList(List.of(child));
        return template;
    }

    private void mockTemplate(FreightTemplateEnum pricingMethod, FreightTemplateChild child) {
        when(freightTemplateService.getFreightTemplate(TEMPLATE_ID)).thenReturn(template(pricingMethod, child));
    }

    private double freightOf(TradeDTO trade, int index) {
        return trade.getCheckedSkuList().get(index).getPriceDetailDTO().getFreightPrice();
    }
}
