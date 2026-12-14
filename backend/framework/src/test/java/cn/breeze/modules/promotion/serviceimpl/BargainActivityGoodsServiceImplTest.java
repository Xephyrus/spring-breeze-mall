package cn.breeze.modules.promotion.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.enums.GoodsStatusEnum;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.promotion.entity.dos.BargainActivityGoods;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.entity.dto.BargainActivityGoodsDTO;
import cn.breeze.modules.promotion.entity.dto.BargainActivityGoodsOperationDTO;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityGoodsVO;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

/**
 * 砍价商品的七道参数门禁与可编辑性断言。
 *
 * <p>砍价是**唯一由用户反复触发价格变化**的流程，参数错一个就直接变成刷单价漏洞：
 *
 * <ul>
 *   <li>库存超过 SKU 实际库存 → 卖出不存在的货；
 *   <li>购买价/结算价/最高砍价高于商品价 → 砍完比原价还贵，或商家倒贴；
 *   <li>最高砍价小于等于 0 → 一次砍成 0 元；
 *   <li>最低砍价高于最高砍价 → 区间反了，随机数生成器行为不可预期；
 *   <li>活动一旦开始就不该再改参数（已有人按旧规则参与），所以只有 NEW 可编辑。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class BargainActivityGoodsServiceImplTest {

    private static final String SKU_ID = "SKU-1";
    private static final String BARGAIN_ID = "BG-1";
    private static final double GOODS_PRICE = 100D;

    private GoodsSkuService goodsSkuService;
    private PromotionGoodsService promotionGoodsService;
    private BargainActivityGoodsServiceImpl bargainService;

    @BeforeEach
    void setUp() {
        goodsSkuService = mock(GoodsSkuService.class);
        promotionGoodsService = mock(PromotionGoodsService.class);
        bargainService = spy(new BargainActivityGoodsServiceImpl(
                goodsSkuService,
                promotionGoodsService,
                new RocketmqCustomProperties(),
                mock(ApplicationEventPublisher.class),
                mock(cn.breeze.modules.promotion.repository.BargainActivityGoodsRepository.class)));
    }

    @DisplayName("SKU 不存在：拒绝")
    @Test
    void addRejectsMissingSku() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(null);

        assertThatThrownBy(() -> bargainService.add(operation(goods()))).isInstanceOf(ServiceException.class);

        verify(bargainService, never()).saveBatch(anyList());
    }

    @DisplayName("商品已下架：拒绝（不能把不可售商品挂进砍价）")
    @Test
    void addRejectsDownGoods() {
        GoodsSku sku = sku(GOODS_PRICE, 10);
        sku.setMarketEnable(GoodsStatusEnum.DOWN.name());
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku);

        assertThatThrownBy(() -> bargainService.add(operation(goods())))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.GOODS_NOT_EXIST.message());
    }

    @DisplayName("活动库存超过 SKU 库存：拒绝")
    @Test
    void addRejectsStockAboveSkuQuantity() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(GOODS_PRICE, 5));
        BargainActivityGoodsDTO goods = goods();
        goods.setStock(6);

        assertThatThrownBy(() -> bargainService.add(operation(goods)))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.BARGAIN_GOODS_ACTIVE_STOCK_ERROR.message());
    }

    @DisplayName("最低购买价高于商品价：拒绝（砍完比原价还贵）")
    @Test
    void addRejectsPurchasePriceAboveGoodsPrice() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(GOODS_PRICE, 10));
        BargainActivityGoodsDTO goods = goods();
        goods.setPurchasePrice(101D);

        assertThatThrownBy(() -> bargainService.add(operation(goods)))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.BARGAIN_GOODS_ACTIVE_PRICE_ERROR.message());
    }

    @DisplayName("结算价高于商品价：拒绝（商家倒贴）")
    @Test
    void addRejectsSettlementPriceAboveGoodsPrice() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(GOODS_PRICE, 10));
        BargainActivityGoodsDTO goods = goods();
        goods.setSettlementPrice(101D);

        assertThatThrownBy(() -> bargainService.add(operation(goods)))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.BARGAIN_GOODS_ACTIVE_SETTLEMENT_PRICE_ERROR.message());
    }

    @DisplayName("最高砍价金额为 0：拒绝（一次砍成 0 元）")
    @Test
    void addRejectsNonPositiveHighestPrice() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(GOODS_PRICE, 10));
        BargainActivityGoodsDTO goods = goods();
        goods.setHighestPrice(0D);

        assertThatThrownBy(() -> bargainService.add(operation(goods)))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.BARGAIN_GOODS_ACTIVE_HIGHEST_PRICE_ERROR.message());
    }

    @DisplayName("最低砍价高于最高砍价：拒绝（区间反了）")
    @Test
    void addRejectsLowestAboveHighest() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(GOODS_PRICE, 10));
        BargainActivityGoodsDTO goods = goods();
        goods.setLowestPrice(30D);
        goods.setHighestPrice(20D);

        assertThatThrownBy(() -> bargainService.add(operation(goods)))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.BARGAIN_GOODS_ACTIVE_LOWEST_PRICE_ERROR.message());
    }

    @SuppressWarnings("unchecked")
    @DisplayName("参数合法：写入砍价商品与促销商品，并刷新索引")
    @Test
    void addWritesBargainAndPromotionGoods() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(GOODS_PRICE, 10));
        doReturn(null).when(bargainService).getOne(any());
        doReturn(true).when(bargainService).saveBatch(anyList());
        when(promotionGoodsService.saveBatch(anyList())).thenReturn(true);

        assertThat(bargainService.add(operation(goods()))).isTrue();

        ArgumentCaptor<List<PromotionGoods>> captor =
                (ArgumentCaptor<List<PromotionGoods>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(List.class);
        verify(promotionGoodsService).saveBatch(captor.capture());
        PromotionGoods saved = captor.getValue().get(0);
        // 促销商品表要能独立回答"这是哪个活动的哪个 SKU"
        assertThat(saved.getPromotionType()).isEqualTo(PromotionTypeEnum.BARGAIN.name());
        assertThat(saved.getScopeId()).isEqualTo(SKU_ID);
        assertThat(saved.getQuantity()).isEqualTo(goods().getStock());
        verify(bargainService).updateGoodsIndex(any(BargainActivityGoods.class));
    }

    @DisplayName("同一 SKU 已有进行中的砍价活动：拒绝，并指出是哪个 SKU")
    @Test
    void addRejectsDuplicateActiveBargain() {
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(GOODS_PRICE, 10));
        doReturn(new BargainActivityGoods()).when(bargainService).getOne(any());

        assertThatThrownBy(() -> bargainService.add(operation(goods())))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(SKU_ID);

        verify(bargainService, never()).saveBatch(anyList());
    }

    @DisplayName("已开始的活动不允许编辑参数")
    @Test
    void updateRejectsStartedActivity() {
        BargainActivityGoods started = savedBargain();
        started.setStartTime(new Date(System.currentTimeMillis() - 3_600_000L));
        started.setEndTime(new Date(System.currentTimeMillis() + 3_600_000L));
        doReturn(started).when(bargainService).getById(BARGAIN_ID);

        assertThatThrownBy(() -> bargainService.updateBargainActivityGoods(goods()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.PROMOTION_UPDATE_ERROR.message());

        verify(promotionGoodsService, never()).save(any());
    }

    @DisplayName("未开始的活动：改参数时重建促销商品并刷新索引")
    @Test
    void updateRewritesPromotionGoodsForNewActivity() {
        BargainActivityGoods notStarted = savedBargain();
        notStarted.setStartTime(new Date(System.currentTimeMillis() + 3_600_000L));
        notStarted.setEndTime(new Date(System.currentTimeMillis() + 7_200_000L));
        doReturn(notStarted).when(bargainService).getById(BARGAIN_ID);
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(GOODS_PRICE, 10));
        doReturn(null).when(bargainService).getOne(any());
        doReturn(true).when(bargainService).updateById(any(BargainActivityGoods.class));

        BargainActivityGoodsDTO dto = goods();
        dto.setStartTime(new Date(System.currentTimeMillis() + 3_600_000L));
        dto.setEndTime(new Date(System.currentTimeMillis() + 7_200_000L));

        assertThat(bargainService.updateBargainActivityGoods(dto)).isTrue();

        verify(promotionGoodsService).deletePromotionGoods(List.of(BARGAIN_ID));
        verify(promotionGoodsService).save(any(PromotionGoods.class));
        verify(bargainService).updateGoodsIndex(any(BargainActivityGoods.class));
    }

    @DisplayName("按 SKU 查进行中活动：状态不是 START 时返回 null")
    @Test
    void getBargainGoodsBySkuIdRequiresStartedStatus() {
        // 时间在窗口内 → START
        BargainActivityGoods started = savedBargain();
        started.setStartTime(new Date(System.currentTimeMillis() - 3_600_000L));
        started.setEndTime(new Date(System.currentTimeMillis() + 3_600_000L));
        doReturn(started).when(bargainService).getOne(any());
        assertThat(bargainService.getBargainGoodsBySkuId(SKU_ID)).isSameAs(started);

        // 时间在未来 → NEW，不应返回
        BargainActivityGoods notStarted = savedBargain();
        notStarted.setStartTime(new Date(System.currentTimeMillis() + 3_600_000L));
        notStarted.setEndTime(new Date(System.currentTimeMillis() + 7_200_000L));
        doReturn(notStarted).when(bargainService).getOne(any());
        assertThat(bargainService.getBargainGoodsBySkuId(SKU_ID)).isNull();
    }

    @DisplayName("砍价商品详情：活动或 SKU 不存在都报 BARGAIN_ACTIVITY_NOT_FOUND_ERROR")
    @Test
    void getBargainGoodsVoRejectsMissingActivityOrSku() {
        doReturn(null).when(bargainService).getById(BARGAIN_ID);
        assertThatThrownBy(() -> bargainService.getBargainGoodsVO(BARGAIN_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.BARGAIN_ACTIVITY_NOT_FOUND_ERROR.message());

        doReturn(savedBargain()).when(bargainService).getById(BARGAIN_ID);
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(null);
        assertThatThrownBy(() -> bargainService.getBargainGoodsVO(BARGAIN_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.BARGAIN_ACTIVITY_NOT_FOUND_ERROR.message());
    }

    @DisplayName("砍价商品详情：返回剩余库存与最低购买价")
    @Test
    void getBargainGoodsVoReturnsStockAndPrice() {
        doReturn(savedBargain()).when(bargainService).getById(BARGAIN_ID);
        when(goodsSkuService.getCanPromotionGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku(GOODS_PRICE, 10));

        BargainActivityGoodsVO vo = bargainService.getBargainGoodsVO(BARGAIN_ID);

        assertThat(vo.getStock()).isEqualTo(5);
        assertThat(vo.getPurchasePrice()).isEqualTo(60D);
        assertThat(vo.getGoodsSku()).isNotNull();
    }

    /**
     * 参数合法的砍价商品（购买价/结算价/砍价区间都在商品价以内）。
     *
     * @return 砍价商品参数
     */
    private BargainActivityGoodsDTO goods() {
        BargainActivityGoodsDTO goods = new BargainActivityGoodsDTO();
        goods.setId(BARGAIN_ID);
        goods.setSkuId(SKU_ID);
        goods.setStock(5);
        goods.setPurchasePrice(60D);
        goods.setSettlementPrice(80D);
        goods.setHighestPrice(20D);
        goods.setLowestPrice(5D);
        return goods;
    }

    private BargainActivityGoodsOperationDTO operation(BargainActivityGoodsDTO goods) {
        BargainActivityGoodsOperationDTO operation = new BargainActivityGoodsOperationDTO();
        operation.setStartTime(new Date(System.currentTimeMillis() + 3_600_000L));
        operation.setEndTime(new Date(System.currentTimeMillis() + 7_200_000L));
        operation.setPromotionGoodsList(List.of(goods));
        return operation;
    }

    private GoodsSku sku(double price, int quantity) {
        GoodsSku sku = new GoodsSku();
        sku.setId(SKU_ID);
        sku.setGoodsId("GOODS-1");
        sku.setPrice(price);
        sku.setQuantity(quantity);
        sku.setMarketEnable(GoodsStatusEnum.UPPER.name());
        sku.setGoodsName("砍价商品");
        sku.setThumbnail("thumb.png");
        return sku;
    }

    private BargainActivityGoods savedBargain() {
        BargainActivityGoods bargain = new BargainActivityGoods();
        bargain.setId(BARGAIN_ID);
        bargain.setSkuId(SKU_ID);
        bargain.setGoodsId("GOODS-1");
        bargain.setStock(5);
        bargain.setPurchasePrice(60D);
        bargain.setSettlementPrice(80D);
        bargain.setHighestPrice(20D);
        bargain.setLowestPrice(5D);
        return bargain;
    }
}
