package cn.lili.modules.distribution.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.cache.Cache;
import cn.lili.cache.CachePrefix;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 招募 pending token 缓存读写。
 *
 * @author Mike
 * @date 2026-09-18
 */
// Mockito/MyBatis-Plus 的泛型在运行时擦除，这里的 unchecked 告警无法在不改变语义前提下消除。
@SuppressWarnings("unchecked")
class DistributionRecruitPendingTokenSupportTest {

    private DistributionRecruitPendingTokenSupport support;
    private Cache<String> cache;

    /**
     * 初始化当前用例的模拟依赖及测试数据。
     */
    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        support = new DistributionRecruitPendingTokenSupport(null);
        cache = mock(Cache.class);
        ReflectionTestUtils.setField(support, "cache", cache);
    }

    /**
     * 保存时去掉 recruit_ 前缀并写入带 TTL 的缓存。
     */
    @Test
    void save_normalizesAndPuts() {
        support.save("M1", "recruit_D1");
        verify(cache)
                .put(
                        CachePrefix.RECRUIT_PENDING_TOKEN.getPrefix() + "M1",
                        "D1",
                        DistributionRecruitPendingTokenSupport.TTL_DAYS,
                        TimeUnit.DAYS);
    }

    /**
     * 按会员读取缓存中的 pending token。
     */
    @Test
    void get_returnsCachedToken() {
        when(cache.get(CachePrefix.RECRUIT_PENDING_TOKEN.getPrefix() + "M1")).thenReturn("D1");
        assertThat(support.get("M1")).isEqualTo("D1");
    }

    /**
     * 清除该会员的 pending token。
     */
    @Test
    void clear_removesKey() {
        support.clear("M1");
        verify(cache).remove(CachePrefix.RECRUIT_PENDING_TOKEN.getPrefix() + "M1");
    }
}
