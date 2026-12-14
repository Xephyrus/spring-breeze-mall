package cn.breeze.modules.goods.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.modules.goods.entity.dos.CardKey;
import cn.breeze.modules.goods.entity.dos.Goods;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.dto.CardKeyImportDTO;
import cn.breeze.modules.goods.entity.enums.GoodsAuthEnum;
import cn.breeze.modules.goods.entity.enums.GoodsTypeEnum;
import cn.breeze.modules.goods.entity.vo.CardKeyImportResultVO;
import cn.breeze.modules.goods.service.GoodsService;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import cn.breeze.modules.store.service.StoreService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 卡密批量导入：成功计数与重复卡号拒绝。
 *
 * @author Mike
 * @date 2026-08-02
 */
class CardKeyServiceImplImportBatchTest {

    private static final String SKU_ID = "sku-1";
    private static final String STORE_ID = "store-1";

    private CardKeyServiceImpl cardKeyService;
    private GoodsSkuService goodsSkuService;

    private cn.breeze.modules.goods.mapper.CardKeyMapper cardKeyMapper;
    private cn.breeze.modules.goods.repository.CardKeyRepository cardKeyRepository;
    private GoodsService goodsService;
    private StoreService storeService;

    /**
     * 初始化当前测试使用的MyBatis-Plus实体元数据。
     */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, CardKey.class);
        SnowFlake.initialize(1, 1);
    }

    /**
     * 初始化当前用例的模拟依赖及测试数据。
     */
    @BeforeEach
    void setUp() {
        cardKeyService = spy(new CardKeyServiceImpl(null, null, null, null, null, null, null, null, null, null, null));
        goodsSkuService = mock(GoodsSkuService.class);
        goodsService = mock(GoodsService.class);
        storeService = mock(StoreService.class);
        cardKeyMapper = mock(cn.breeze.modules.goods.mapper.CardKeyMapper.class);
        cardKeyRepository = new cn.breeze.modules.goods.repository.CardKeyRepository(cardKeyMapper);
        ReflectionTestUtils.setField(cardKeyService, "cardKeyRepository", cardKeyRepository);
        ReflectionTestUtils.setField(cardKeyService, "goodsSkuService", goodsSkuService);
        ReflectionTestUtils.setField(cardKeyService, "goodsService", goodsService);
        ReflectionTestUtils.setField(cardKeyService, "storeService", storeService);
        ReflectionTestUtils.setField(
                cardKeyService, "cardKeySecretUtil", new cn.breeze.modules.goods.util.CardKeySecretUtil());

        whenMocks();
        doReturn(1).when(cardKeyMapper).insert(any(cn.breeze.modules.goods.entity.dos.CardKey.class));
        doNothing().when(cardKeyService).syncSkuStock(SKU_ID);
    }

    /**
     * 验证批量导入卡密累计成功数量。
     */
    @Test
    void importBatchIncrementsSuccessCount() {
        try (MockedStatic<UserContext> userContext = mockStatic(UserContext.class)) {
            userContext.when(UserContext::getCurrentUser).thenReturn(storeUser());
            doReturn(0L).when(cardKeyMapper).selectCount(any());

            CardKeyImportResultVO result = cardKeyService.importBatch(
                    SKU_ID,
                    List.of(new CardKeyImportDTO(2, "A001", "sec-1"), new CardKeyImportDTO(3, "A002", "sec-2")));

            assertThat(result.getSuccessCount()).isEqualTo(2);
            assertThat(result.getFailCount()).isZero();
            verify(cardKeyService).syncSkuStock(SKU_ID);
        }
    }

    /**
     * 验证批量导入拒绝卡池中已存在的卡号。
     */
    @Test
    void importBatchRejectsDuplicateCardNoInPool() {
        try (MockedStatic<UserContext> userContext = mockStatic(UserContext.class)) {
            userContext.when(UserContext::getCurrentUser).thenReturn(storeUser());
            doReturn(1L).when(cardKeyMapper).selectCount(any());

            CardKeyImportResultVO result =
                    cardKeyService.importBatch(SKU_ID, List.of(new CardKeyImportDTO(2, "A001", "sec-1")));

            assertThat(result.getSuccessCount()).isZero();
            assertThat(result.getFailCount()).isEqualTo(1);
            assertThat(result.getFailRows().get(0).getReason())
                    .isEqualTo(ResultCode.CARD_KEY_DUPLICATE_CARD_NO.message());
        }
    }

    /**
     * 配置卡密导入所需的商品、店铺及库存模拟依赖。
     */
    private void whenMocks() {
        org.mockito.Mockito.when(goodsSkuService.getById(SKU_ID)).thenReturn(buildSku());
        org.mockito.Mockito.when(goodsService.getById("goods-1")).thenReturn(buildGoods());
        org.mockito.Mockito.when(storeService.getById(STORE_ID)).thenReturn(buildStore());
    }

    /**
     * 构造测试店铺的商家登录用户。
     *
     * @return 测试店铺的商家登录用户
     */
    private AuthUser storeUser() {
        return AuthUser.builder()
                .id("clerk-1")
                .storeId(STORE_ID)
                .role(UserEnums.STORE)
                .username("merchant")
                .build();
    }

    /**
     * 构造SKU基础测试数据。
     *
     * @return SKU基础测试数据
     */
    private GoodsSku buildSku() {
        GoodsSku sku = new GoodsSku();
        sku.setId(SKU_ID);
        sku.setGoodsId("goods-1");
        sku.setStoreId(STORE_ID);
        sku.setGoodsType(GoodsTypeEnum.E_COUPON.name());
        sku.setDeleteFlag(false);
        return sku;
    }

    /**
     * 构造商品基础测试数据。
     *
     * @return 商品基础测试数据
     */
    private Goods buildGoods() {
        Goods goods = new Goods();
        goods.setId("goods-1");
        goods.setAuthFlag(GoodsAuthEnum.PASS.name());
        goods.setDeleteFlag(false);
        return goods;
    }

    /**
     * 构造店铺基础测试数据。
     *
     * @return 店铺基础测试数据
     */
    private Store buildStore() {
        Store store = new Store();
        store.setId(STORE_ID);
        store.setStoreDisable(StoreStatusEnum.OPEN.name());
        return store;
    }
}
