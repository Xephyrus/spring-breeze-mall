package cn.breeze.modules.promotion.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.order.cart.entity.enums.CartTypeEnum;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dto.DiscountPriceItem;
import cn.breeze.modules.promotion.entity.dos.BasePromotions;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import cn.breeze.modules.promotion.tools.PromotionTools;
import cn.breeze.modules.search.entity.dos.GoodsIndex;
import cn.breeze.modules.search.service.GoodsIndexService;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 已下线活动不得通过旧促销数据或缓存继续展示、计价。
 * @author Bulbasaur
 * @since 2026-11-03
 */
class RetiredDiscountPromotionTest {
    /** 删除活动枚举后，历史优惠金额仍可读取及序列化。 */
    @ParameterizedTest
    @ValueSource(strings = {"FLASH_DISCOUNT", "NTH_ITEM_DISCOUNT"})
    void historicalDiscountRemainsReadableAfterRemovingPromotionType(String type) {
        String json = "{\"promotionTypeEnum\":\"" + type + "\",\"discountPrice\":12.5}";
        OrderItem orderItem = new OrderItem();
        orderItem.setPriceDetail("{\"discountPriceDetail\":[" + json + "]}");
        for (DiscountPriceItem item : List.of(
                JsonUtil.parseObject(json, DiscountPriceItem.class),
                orderItem.getPriceDetailDTO().getDiscountPriceDetail().get(0))) {
            assertThat(item.getPromotionTypeEnum()).isNull();
            assertThat(item.getDiscountPrice()).isEqualTo(12.5D);
            assertThat(item.getPromotionName()).isEqualTo("历史优惠");
            assertThat(JsonUtil.parseTree(JsonUtil.toJson(item))
                            .path("discountPrice")
                            .asDouble())
                    .isEqualTo(12.5D);
        }
    }

    /**
     * 验证构建促销映射时忽略已退役活动类型。
     *
     * @param type 类型
     */
    @ParameterizedTest
    @ValueSource(strings = {"FLASH_DISCOUNT", "NTH_ITEM_DISCOUNT"})
    void ignoresRetiredActivitiesWhenBuildingPromotionMap(String type) {
        PromotionGoods goods = new PromotionGoods();
        goods.setPromotionType(type);
        goods.setPromotionId("retired-activity");
        PromotionServiceImpl service = new PromotionServiceImpl(null, null, null, null);
        ReflectionTestUtils.setField(
                service,
                "skuPromotionQueries",
                new cn.breeze.modules.promotion.support.SkuPromotionQuerySupport(
                        null, null, null, null, null, null, null, null));

        assertThat(service.wrapperPromotionMapList(List.of(goods))).isEmpty();
        assertThat(PromotionTypeEnum.haveStock(type)).isFalse();
    }

    /**
     * 验证当前促销结果不再展示已退役活动类型。
     */
    @Test
    void currentPromotionsDoNotAdvertiseRetiredActivities() {
        PromotionGoods retired = new PromotionGoods();
        retired.setPromotionType("FLASH_DISCOUNT");
        PromotionGoods active = new PromotionGoods();
        active.setPromotionType("SECKILL");
        PromotionGoodsService goodsService = mock(PromotionGoodsService.class);
        when(goodsService.listFindAll(any())).thenReturn(List.of(retired, active));
        PromotionServiceImpl service = new PromotionServiceImpl(null, null, null, null);
        ReflectionTestUtils.setField(service, "promotionGoodsService", goodsService);

        Map<String, List<PromotionGoods>> current = service.getCurrentPromotion();
        // 已退役类型（FLASH_DISCOUNT / NTH_ITEM_DISCOUNT）不得出现；
        // FULL_MINUS / FULL_RATE / FULL_GIFT 是生产代码里 putIfAbsent 出来的空占位（旧前端依赖这三个 key），
        // 它们属于「满减/满折/满赠」的细分类型，不是退役活动。
        assertThat(current).doesNotContainKeys("FLASH_DISCOUNT", "NTH_ITEM_DISCOUNT");
        assertThat(current).containsKey("SECKILL");
        assertThat(current.get("FULL_MINUS")).isEmpty();
        assertThat(current.get("FULL_RATE")).isEmpty();
        assertThat(current.get("FULL_GIFT")).isEmpty();
    }

    /**
     * 验证清理已退役缓存活动时保留秒杀活动。
     *
     * @param type 类型
     */
    @ParameterizedTest
    @ValueSource(strings = {"FLASH_DISCOUNT", "NTH_ITEM_DISCOUNT"})
    void dropsRetiredCachedActivityAndPreservesSeckill(String type) {
        BasePromotions activity = currentActivity();
        Map<String, Object> source = Map.of(type + "-old", activity, "SECKILL-active", activity);

        assertThat(PromotionTools.filterInvalidPromotionsMap(source)).containsOnlyKeys("SECKILL-active");
        assertThat(source).hasSize(2);
    }

    /**
     * 验证失效活动不能覆盖SKU促销价格。
     *
     * @param type 类型
     */
    @ParameterizedTest
    @ValueSource(strings = {"FLASH_DISCOUNT", "NTH_ITEM_DISCOUNT"})
    void staleActivityCannotSetSkuPromotionPrice(String type) {
        GoodsIndex index = new GoodsIndex();
        index.setPromotionMapJson(JsonUtil.toJson(Map.of(type + "-old", currentActivity())));
        GoodsIndexService indexService = mock(GoodsIndexService.class);
        when(indexService.findById("sku")).thenReturn(index);
        PromotionGoodsServiceImpl service = new PromotionGoodsServiceImpl(null, null, null, null, null);
        ReflectionTestUtils.setField(service, "goodsIndexService", indexService);
        GoodsSku sku = new GoodsSku();
        sku.setId("sku");
        sku.setPrice(100D);
        sku.setPromotionFlag(true);
        sku.setPromotionPrice(1D);

        assertThat(service.getCurrentGoodsPromotion(sku, CartTypeEnum.CART.name()))
                .isNullOrEmpty();
        assertThat(sku.getPromotionFlag()).isFalse();
        assertThat(sku.getPromotionPrice()).isNull();
        assertThat(sku.getPrice()).isEqualTo(100D);
    }

    /**
     * 构造处于有效时间范围内的促销活动。
     *
     * @return 处于有效时间范围内的促销活动
     */
    private BasePromotions currentActivity() {
        BasePromotions activity = new BasePromotions();
        activity.setId("activity");
        activity.setStartTime(new Date(System.currentTimeMillis() - 60_000));
        activity.setEndTime(new Date(System.currentTimeMillis() + 60_000));
        return activity;
    }
}
