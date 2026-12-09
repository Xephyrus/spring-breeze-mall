package cn.lili.modules.order.order.support;

import static org.assertj.core.api.Assertions.assertThat;

import cn.lili.modules.order.order.entity.dos.Order;
import cn.lili.modules.order.order.entity.dos.OrderItem;
import cn.lili.modules.order.order.entity.dto.PriceDetailDTO;
import cn.lili.modules.order.order.entity.enums.FlowTypeEnum;
import cn.lili.modules.order.order.entity.enums.OrderPromotionTypeEnum;
import java.util.Date;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 店铺流水组装的价格口径断言。
 *
 * <p>这个类是「订单金额 → 商家结算」的唯一落点，四组数字都对不上账：
 * 结算基数、平台券佣金、礼品卡补贴、会员补贴。
 *
 * <p>其中平台券比例是**反向**的：`siteCouponPoint` 存的是「店铺承担比例」，
 * 而流水里要的是「站点承担比例 = 100 - 店铺承担」。
 * 两者混用会让平台券佣金多算或少算。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class StoreFlowAssemblerTest {

    private Order order(String promotionType) {
        Order order = new Order();
        order.setStoreId("S1");
        order.setStoreName("店铺一");
        order.setMemberId("M1");
        order.setMemberName("会员一");
        order.setReceivableNo("TXN-1");
        order.setPaymentMethod("WECHAT");
        order.setOrderPromotionType(promotionType);
        return order;
    }

    private OrderItem item(PriceDetailDTO detail) {
        OrderItem item = new OrderItem();
        item.setOrderSn("O-1");
        item.setSn("OI-1");
        item.setGoodsName("商品一");
        item.setPriceDetailDTO(detail);
        return item;
    }

    /**
     * 构造一份「商品 100 元、无其他费用」的金额明细。
     *
     * <p>注意：`setFlowPrice` 会触发 `recount()`，而 `recount()` 按 goodsPrice/freight/discount
     * 重算 flowPrice——直接设 flowPrice 会被覆盖成 0。所以这里设 goodsPrice，让 flowPrice 自然算出。
     */
    private PriceDetailDTO detail() {
        PriceDetailDTO d = new PriceDetailDTO();
        d.setGoodsPrice(100D);
        d.setGiftCardPrice(0D);
        d.setPaidMemberSubsidy(0D);
        d.setSiteCouponPrice(0D);
        d.setSiteCouponPoint(0D);
        d.setPlatFormCommission(0D);
        d.setDistributionCommission(0D);
        d.setBillPrice(100D);
        d.setSettlementPrice(0D);
        return d;
    }

    /** 平台券比例是反向的：店铺承担 20 → 站点承担 80。 */
    @Test
    @DisplayName("平台券比例取反：店铺承担20，则站点承担80")
    void siteCouponPointIsInverted() {
        PriceDetailDTO d = detail();
        d.setSiteCouponPoint(20D);
        d.setSiteCouponPrice(10D);

        var flow = StoreFlowAssembler.create(order(null), item(d), FlowTypeEnum.PAY);

        assertThat(flow.getSiteCouponPoint()).isEqualTo(80D);
    }

    /** 平台券佣金 = 券金额 × 站点承担比例 / 100。 */
    @Test
    @DisplayName("平台券佣金按站点承担比例计算")
    void siteCouponCommissionUsesSiteShare() {
        PriceDetailDTO d = detail();
        d.setSiteCouponPoint(20D); // 站点承担 80%
        d.setSiteCouponPrice(10D);

        var flow = StoreFlowAssembler.create(order(null), item(d), FlowTypeEnum.PAY);

        // 10 * 80 / 100 = 8
        assertThat(flow.getSiteCouponCommission()).isEqualTo(8D);
    }

    /**
     * 结算基数 = 实付 + 礼品卡补贴 + 会员补贴。
     *
     * <p>关键是**礼品卡补贴先减后加**：`recount()` 把礼品卡从实付里扣掉（100 → 85），
     * 组装流水时再加回结算基数。净效果是商家仍按 100 结算，多出来的 15 由平台承担。
     * 如果只减不加，商家会少结算一笔礼品卡的钱。
     */
    @Test
    @DisplayName("结算基数包含礼品卡补贴与会员补贴")
    void settlementBaseIncludesSubsidies() {
        PriceDetailDTO d = detail();
        d.setGiftCardPrice(15D);
        d.setPaidMemberSubsidy(5D);

        var flow = StoreFlowAssembler.create(order(null), item(d), FlowTypeEnum.PAY);

        // 实付 = 100 - 15（礼品卡抵扣）
        assertThat(flow.getFinalPrice()).isEqualTo(85D);
        assertThat(flow.getGiftCardSubsidyPrice()).isEqualTo(15D);
        assertThat(flow.getPaidMemberSubsidyPrice()).isEqualTo(5D);
        // 结算基数 = 85 + 15 + 5
        assertThat(flow.getSettlementBasePrice()).isEqualTo(105D);
    }

    /** 支付流水才设结算时间（+180 天）与「未全额退款」；其它流水两个字段都不碰。 */
    @Test
    @DisplayName("只有支付流水设置180天结算时间")
    void onlyPayFlowSetsBillTime() {
        var payFlow = StoreFlowAssembler.create(order(null), item(detail()), FlowTypeEnum.PAY);
        assertThat(payFlow.getBillTime()).isNotNull();
        assertThat(payFlow.getFullRefund()).isFalse();

        var refundFlow = StoreFlowAssembler.create(order(null), item(detail()), FlowTypeEnum.REFUND);
        assertThat(refundFlow.getBillTime()).isNull();
        assertThat(refundFlow.getFullRefund()).isNull();
    }

    /** 180 天后是结算时间；用「不少于 179 天」这种宽松断言，避免时钟边界误伤。 */
    @Test
    @DisplayName("结算时间约为180天后")
    void billTimeIsAbout180DaysLater() {
        long before = System.currentTimeMillis();

        var flow = StoreFlowAssembler.create(order(null), item(detail()), FlowTypeEnum.PAY);

        long days = (flow.getBillTime().getTime() - before) / (24L * 3600 * 1000);
        assertThat(days).isBetween(179L, 181L);
    }

    /** 砍价订单只填砍价结算价，积分结算价必须为空。 */
    @Test
    @DisplayName("砍价订单只写砍价结算价")
    void bargainOrderOnlySetsBargainPrice() {
        PriceDetailDTO d = detail();
        d.setSettlementPrice(66D);

        var flow = StoreFlowAssembler.create(order(OrderPromotionTypeEnum.BARGAIN.name()), item(d), FlowTypeEnum.PAY);

        assertThat(flow.getBargainSettlementPrice()).isEqualTo(66D);
        assertThat(flow.getPointSettlementPrice()).isNull();
    }

    /** 积分订单只填积分结算价，砍价结算价必须为空。 */
    @Test
    @DisplayName("积分订单只写积分结算价")
    void pointsOrderOnlySetsPointPrice() {
        PriceDetailDTO d = detail();
        d.setSettlementPrice(88D);

        var flow = StoreFlowAssembler.create(order(OrderPromotionTypeEnum.POINTS.name()), item(d), FlowTypeEnum.PAY);

        assertThat(flow.getPointSettlementPrice()).isEqualTo(88D);
        assertThat(flow.getBargainSettlementPrice()).isNull();
    }

    /** 普通订单两个活动结算价都不写。 */
    @Test
    @DisplayName("普通订单不写活动结算价")
    void normalOrderSetsNeitherPromotionPrice() {
        var flow = StoreFlowAssembler.create(order(null), item(detail()), FlowTypeEnum.PAY);

        assertThat(flow.getBargainSettlementPrice()).isNull();
        assertThat(flow.getPointSettlementPrice()).isNull();
    }

    /** 流水主键与流水单号必须生成，且创建时间被清空（由数据库默认值决定）。 */
    @Test
    @DisplayName("主键与流水单号生成，创建时间置空")
    void generatesIdentityButClearsCreateTime() {
        OrderItem item = item(detail());
        Date stale = new Date(1000L);

        var flow = StoreFlowAssembler.create(order(null), item, FlowTypeEnum.PAY);

        assertThat(flow.getId()).isNotBlank();
        assertThat(flow.getSn()).startsWith("SF");
        assertThat(flow.getCreateTime()).isNull();
        assertThat(flow.getOrderSn()).isEqualTo("O-1");
        assertThat(flow.getOrderItemSn()).isEqualTo("OI-1");
        assertThat(flow.getStoreId()).isEqualTo("S1");
        assertThat(flow.getTransactionId()).isEqualTo("TXN-1");
    }
}
