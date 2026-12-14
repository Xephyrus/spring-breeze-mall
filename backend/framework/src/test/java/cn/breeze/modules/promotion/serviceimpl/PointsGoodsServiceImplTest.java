package cn.breeze.modules.promotion.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.promotion.entity.dos.PointsGoods;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.entity.vos.PointsGoodsVO;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

/**
 * 积分商品的库存与删除语义断言。
 *
 * <p>积分商品是「用积分换实物/券」的入口，两处错了都很难事后发现（积分没有退款流水）：
 *
 * <ul>
 *   <li>**活动库存不得超过 SKU 实际库存**：超了就等于承诺卖不出的量，兑换时才发现缺货；
 *   <li>**同一 SKU 不能同时挂两个进行中的积分活动**：否则同一件商品有两个积分价，
 *       兑换哪个看运气；
 *   <li>**删除要能容忍"已不存在的 id"**：控制器传的是 {@code Arrays.asList(...)}（定长列表），
 *       边遍历边 remove 会直接抛 {@code UnsupportedOperationException}。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class PointsGoodsServiceImplTest {

    private static final String SKU_ID = "SKU-1";
    private static final String POINTS_GOODS_ID = "PG-1";

    private GoodsSkuService goodsSkuService;
    private PromotionGoodsService promotionGoodsService;
    private PointsGoodsServiceImpl pointsGoodsService;

    @BeforeEach
    void setUp() {
        goodsSkuService = mock(GoodsSkuService.class);
        promotionGoodsService = mock(PromotionGoodsService.class);
        pointsGoodsService = spy(new PointsGoodsServiceImpl(
                goodsSkuService,
                mock(BreezeMessageTemplate.class),
                promotionGoodsService,
                new RocketmqCustomProperties(),
                mock(ApplicationEventPublisher.class),
                mock(cn.breeze.modules.promotion.repository.PointsGoodsRepository.class)));
    }

    @DisplayName("活动库存超过 SKU 库存：拒绝（等于承诺卖不出的量）")
    @Test
    void checkPromotionsRejectsStockAboveSkuQuantity() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(5));
        PointsGoods pointsGoods = pointsGoods();
        pointsGoods.setActiveStock(6);

        assertThatThrownBy(() -> pointsGoodsService.checkPromotions(pointsGoods))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.POINT_GOODS_ACTIVE_STOCK_ERROR.message());
    }

    @DisplayName("活动库存等于 SKU 库存：允许（边界值）")
    @Test
    void checkPromotionsAcceptsStockEqualToSkuQuantity() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(5));
        PointsGoods pointsGoods = pointsGoods();
        pointsGoods.setActiveStock(5);

        assertThatCode(() -> pointsGoodsService.checkPromotions(pointsGoods)).doesNotThrowAnyException();
    }

    @DisplayName("SKU 不存在或不可售卖：拒绝")
    @Test
    void checkPromotionsRejectsMissingSku() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(null);

        assertThatThrownBy(() -> pointsGoodsService.checkPromotions(pointsGoods()))
                .isInstanceOf(ServiceException.class);
    }

    @DisplayName("批量新增：同一 SKU 已有进行中的活动时拒绝，并指出是哪个 SKU")
    @Test
    void savePointsGoodsBatchRejectsDuplicateSku() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(10));
        doReturn(pointsGoods()).when(pointsGoodsService).getOne(any(), eq(false));

        List<PointsGoods> list = List.of(pointsGoods());

        assertThatThrownBy(() -> pointsGoodsService.savePointsGoodsBatch(list))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(SKU_ID);
    }

    @DisplayName("批量新增：回填店铺信息，写入积分商品与促销商品，并逐条刷新索引")
    @Test
    void savePointsGoodsBatchWritesBothTablesAndRefreshesIndex() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(10));
        doReturn(null).when(pointsGoodsService).getOne(any(), eq(false));
        doReturn(true).when(pointsGoodsService).saveBatch(anyList());
        when(promotionGoodsService.saveOrUpdateBatch(anyList())).thenReturn(true);

        List<PointsGoods> list = new ArrayList<>(List.of(pointsGoods()));

        assertThat(pointsGoodsService.savePointsGoodsBatch(list)).isTrue();

        // 店铺信息来自 SKU，不由前端传入
        assertThat(list.get(0).getStoreId()).isEqualTo("STORE-1");
        assertThat(list.get(0).getPromotionName()).isEqualTo("积分商品活动");
        // 促销商品表的类型与 scope 必须是积分商品，scopeId 记录 skuId
        ArgumentCaptor<List<PromotionGoods>> captor = listCaptor();
        verify(promotionGoodsService).saveOrUpdateBatch(captor.capture());
        assertThat(captor.getValue()).hasSize(1);
        assertThat(captor.getValue().get(0).getPromotionType()).isEqualTo(PromotionTypeEnum.POINTS_GOODS.name());
        assertThat(captor.getValue().get(0).getScopeId()).isEqualTo(SKU_ID);
        verify(pointsGoodsService).updateGoodsIndex(list.get(0));
    }

    @DisplayName("批量新增：积分商品落库失败时不得写促销商品表")
    @Test
    void savePointsGoodsBatchSkipsPromotionGoodsWhenSaveFails() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(10));
        doReturn(null).when(pointsGoodsService).getOne(any(), eq(false));
        doReturn(false).when(pointsGoodsService).saveBatch(anyList());

        assertThat(pointsGoodsService.savePointsGoodsBatch(new ArrayList<>(List.of(pointsGoods()))))
                .isFalse();

        verify(promotionGoodsService, never()).saveOrUpdateBatch(anyList());
    }

    @DisplayName("更新：SKU 无冲突时更新活动、重建促销商品并刷新索引")
    @Test
    void updatePromotionsWritesActivityAndGoods() {
        PointsGoods pointsGoods = pointsGoods();
        doReturn(pointsGoods).when(pointsGoodsService).getById(POINTS_GOODS_ID);
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(10));
        doReturn(null).when(pointsGoodsService).getOne(any(), eq(false));
        doReturn(true).when(pointsGoodsService).updateById(pointsGoods);
        when(promotionGoodsService.save(any())).thenReturn(true);

        assertThat(pointsGoodsService.updatePromotions(pointsGoods)).isTrue();

        verify(pointsGoodsService).updateById(pointsGoods);
        verify(promotionGoodsService).deletePromotionGoods(List.of(POINTS_GOODS_ID));
        verify(pointsGoodsService).updateGoodsIndex(pointsGoods);
    }

    @DisplayName("更新：SKU 已挂在另一个进行中活动上时不写库")
    @Test
    void updatePromotionsSkipsWhenSkuDuplicate() {
        PointsGoods pointsGoods = pointsGoods();
        doReturn(pointsGoods).when(pointsGoodsService).getById(POINTS_GOODS_ID);
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(10));
        doReturn(pointsGoods()).when(pointsGoodsService).getOne(any(), eq(false));

        assertThat(pointsGoodsService.updatePromotions(pointsGoods)).isFalse();

        verify(pointsGoodsService, never()).updateById(any(PointsGoods.class));
    }

    @DisplayName("删除：容忍传入定长列表 + 已不存在的 id（曾抛 UnsupportedOperationException）")
    @Test
    void removePromotionsToleratesImmutableListAndMissingIds() {
        doReturn(pointsGoods()).when(pointsGoodsService).getById(POINTS_GOODS_ID);
        doReturn(null).when(pointsGoodsService).getById("PG-MISSING");
        doReturn(true).when(pointsGoodsService).removeByIds(anyList());

        // 控制器就是这么传的：Arrays.asList(...) 定长，且可能含已被删掉的 id
        assertThatCode(() -> pointsGoodsService.removePromotions(Arrays.asList(POINTS_GOODS_ID, "PG-MISSING")))
                .doesNotThrowAnyException();

        // 只删存在的那个
        verify(promotionGoodsService).deletePromotionGoods(List.of(POINTS_GOODS_ID));
        verify(pointsGoodsService).removeByIds(List.of(POINTS_GOODS_ID));
    }

    @DisplayName("删除：全部不存在时不下发删除语句（避免生成 IN ()）")
    @Test
    void removePromotionsSkipsWhenAllMissing() {
        doReturn(null).when(pointsGoodsService).getById(any());

        assertThat(pointsGoodsService.removePromotions(Arrays.asList("PG-1", "PG-2")))
                .isFalse();

        verify(promotionGoodsService, never()).deletePromotionGoods(anyList());
        verify(pointsGoodsService, never()).removeByIds(anyList());
    }

    @DisplayName("查详情：不存在时报错；存在时带出 SKU 简要信息")
    @Test
    void getPointsGoodsDetailLoadsSkuBrief() {
        doReturn(null).when(pointsGoodsService).getById("NONE");
        assertThatThrownBy(() -> pointsGoodsService.getPointsGoodsDetail("NONE"))
                .isInstanceOf(ServiceException.class);

        doReturn(pointsGoods()).when(pointsGoodsService).getById(POINTS_GOODS_ID);
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(10));

        PointsGoodsVO vo = pointsGoodsService.getPointsGoodsDetail(POINTS_GOODS_ID);

        assertThat(vo.getId()).isEqualTo(POINTS_GOODS_ID);
        assertThat(vo.getGoodsSku()).isNotNull();
    }

    @DisplayName("按 SKU 查进行中活动：查不到时报错，查到才返回")
    @Test
    void getPointsGoodsDetailBySkuIdRejectsMissingActivity() {
        doReturn(null).when(pointsGoodsService).getOne(any(), anyBoolean());
        assertThatThrownBy(() -> pointsGoodsService.getPointsGoodsDetailBySkuId(SKU_ID))
                .isInstanceOf(ServiceException.class);

        doReturn(pointsGoods()).when(pointsGoodsService).getOne(any(), anyBoolean());
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(10));
        assertThat(pointsGoodsService.getPointsGoodsDetailBySkuId(SKU_ID).getId())
                .isEqualTo(POINTS_GOODS_ID);
    }

    private PointsGoods pointsGoods() {
        PointsGoods pointsGoods = new PointsGoods();
        pointsGoods.setId(POINTS_GOODS_ID);
        pointsGoods.setSkuId(SKU_ID);
        pointsGoods.setGoodsName("积分商品");
        pointsGoods.setActiveStock(1);
        pointsGoods.setStartTime(new Date(System.currentTimeMillis() + 3_600_000L));
        pointsGoods.setEndTime(new Date(System.currentTimeMillis() + 7_200_000L));
        return pointsGoods;
    }

    private GoodsSku sku(int quantity) {
        GoodsSku sku = new GoodsSku();
        sku.setId(SKU_ID);
        sku.setQuantity(quantity);
        sku.setStoreId("STORE-1");
        sku.setStoreName("测试店铺");
        return sku;
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<List<PromotionGoods>> listCaptor() {
        return (ArgumentCaptor<List<PromotionGoods>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(List.class);
    }
}
