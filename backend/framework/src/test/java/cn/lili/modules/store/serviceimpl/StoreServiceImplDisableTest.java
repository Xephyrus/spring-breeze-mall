package cn.lili.modules.store.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.cache.Cache;
import cn.lili.modules.goods.support.GoodsStoreMarketSupport;
import cn.lili.modules.member.service.ClerkService;
import cn.lili.modules.store.entity.dos.Store;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 关店仅下架商品，不软删卡池。
 *
 * @author Mike
 * @date 2026-08-02
 */
// Mockito/MyBatis-Plus 的泛型在运行时擦除，这里的 unchecked 告警无法在不改变语义前提下消除。
@SuppressWarnings("unchecked")
class StoreServiceImplDisableTest {

    private StoreServiceImpl storeService;
    private GoodsStoreMarketSupport storeMarkets;
    private Cache<Object> cache;
    private ClerkService clerkService;
    private cn.lili.modules.store.mapper.StoreMapper storeMapper;
    private cn.lili.modules.member.mapper.ClerkMapper clerkMapper;
    private cn.lili.modules.store.repository.StoreRepository storeRepository;
    private cn.lili.modules.member.repository.ClerkRepository clerkRepository;

    /**
     * 初始化店铺实体的MyBatis-Plus元数据。
     */
    @BeforeAll
    static void initStoreEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Store.class);
    }

    /**
     * 初始化当前用例的模拟依赖及测试数据。
     */
    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        storeService =
                spy(new StoreServiceImpl(null, null, null, null, null, null, null, null, null, null, null, null, null));
        storeMarkets = mock(GoodsStoreMarketSupport.class);
        cache = mock(Cache.class);
        clerkService = mock(ClerkService.class);
        storeMapper = mock(cn.lili.modules.store.mapper.StoreMapper.class);
        clerkMapper = mock(cn.lili.modules.member.mapper.ClerkMapper.class);
        storeRepository = new cn.lili.modules.store.repository.StoreRepository(storeMapper);
        clerkRepository = new cn.lili.modules.member.repository.ClerkRepository(clerkMapper);
        ReflectionTestUtils.setField(storeService, "storeMarkets", storeMarkets);
        ReflectionTestUtils.setField(storeService, "cache", cache);
        ReflectionTestUtils.setField(storeService, "clerkService", clerkService);
        ReflectionTestUtils.setField(storeService, "storeRepository", storeRepository);
        ReflectionTestUtils.setField(storeService, "clerkRepository", clerkRepository);
    }

    /**
     * 验证禁用店铺时只触发本店商品下架。
     */
    @Test
    void disableUnderStoreGoodsOnly() {
        Store store = new Store();
        store.setId("store-1");
        // 数据访问已收口到 StoreRepository：改为 stub mapper（Repository 内部读它）
        when(storeMapper.selectById("store-1")).thenReturn(store);
        when(storeMapper.update(any(), any())).thenReturn(1);
        when(clerkMapper.selectList(any())).thenReturn(List.of());

        boolean result = storeService.disable("store-1");

        assertThat(result).isTrue();
        verify(storeMarkets).underStoreGoods("store-1");
    }
}
