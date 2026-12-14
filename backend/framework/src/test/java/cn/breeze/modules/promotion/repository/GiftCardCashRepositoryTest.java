package cn.breeze.modules.promotion.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.promotion.entity.dos.GiftCardCashActivity;
import cn.breeze.modules.promotion.entity.dos.GiftCardCashCredential;
import cn.breeze.modules.promotion.mapper.GiftCardCashActivityMapper;
import cn.breeze.modules.promotion.mapper.GiftCardCashCreateBatchMapper;
import cn.breeze.modules.promotion.mapper.GiftCardCashCredentialMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 礼品卡活动的行锁与卡密计数断言。
 *
 * <p>制卡是「读已发数量 → 算可发数量 → 写入」的三步，中间没有行锁就会超发。
 * 所以 `lockActivity` 必须真的带 `FOR UPDATE`——这是超发的唯一防线。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class GiftCardCashRepositoryTest {

    private final GiftCardCashActivityMapper activityMapper = mock(GiftCardCashActivityMapper.class);
    private final GiftCardCashCreateBatchMapper batchMapper = mock(GiftCardCashCreateBatchMapper.class);
    private final GiftCardCashCredentialMapper credentialMapper = mock(GiftCardCashCredentialMapper.class);
    private final GiftCardCashRepository repository =
            new GiftCardCashRepository(activityMapper, batchMapper, credentialMapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, GiftCardCashActivity.class);
        TableInfoHelper.initTableInfo(assistant, GiftCardCashCredential.class);
    }

    /**
     * 活动行锁必须带 `FOR UPDATE`，且只锁未删除的活动。
     *
     * <p>去掉 `FOR UPDATE` 后并发制卡会超发：两个线程同时读到「已发 998，总量 1000」，
     * 各自发 2 张，最终发出 1002 张。
     */
    @SuppressWarnings("unchecked")
    @Test
    void lockActivityUsesForUpdate() {
        when(activityMapper.selectOne(any())).thenReturn(null);

        repository.lockActivity("A-1", false);

        ArgumentCaptor<Wrapper<GiftCardCashActivity>> captor = (ArgumentCaptor<Wrapper<GiftCardCashActivity>>)
                (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(activityMapper).selectOne(captor.capture());
        AbstractWrapper<GiftCardCashActivity, ?, ?> wrapper =
                (AbstractWrapper<GiftCardCashActivity, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("FOR UPDATE").contains("delete_flag");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("A-1", false);
    }

    /** 卡密总数统计必须排除逻辑删除的卡密。 */
    @SuppressWarnings("unchecked")
    @Test
    void countCredentialsExcludesDeleted() {
        when(credentialMapper.selectCount(any())).thenReturn(5L);

        assertThat(repository.countCredentialsByActivity("A-1")).isEqualTo(5L);

        ArgumentCaptor<Wrapper<GiftCardCashCredential>> captor = (ArgumentCaptor<Wrapper<GiftCardCashCredential>>)
                (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(credentialMapper).selectCount(captor.capture());
        AbstractWrapper<GiftCardCashCredential, ?, ?> wrapper =
                (AbstractWrapper<GiftCardCashCredential, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("activity_id").contains("delete_flag");
    }

    /** 未发放统计同时限定活动、状态与未删除。 */
    @SuppressWarnings("unchecked")
    @Test
    void countUnissuedFiltersStatus() {
        when(credentialMapper.selectCount(any())).thenReturn(3L);

        repository.countUnissuedByActivity("A-1", "UNISSUED");

        ArgumentCaptor<Wrapper<GiftCardCashCredential>> captor = (ArgumentCaptor<Wrapper<GiftCardCashCredential>>)
                (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(credentialMapper).selectCount(captor.capture());
        AbstractWrapper<GiftCardCashCredential, ?, ?> wrapper =
                (AbstractWrapper<GiftCardCashCredential, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("status").contains("delete_flag");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("A-1", "UNISSUED", false);
    }

    /** 删除活动带「未删除」守卫，重复删除不会改到已删数据。 */
    @SuppressWarnings("unchecked")
    @Test
    void markActivityDeletedGuardsNotDeleted() {
        when(activityMapper.update(any(), any())).thenReturn(1);

        repository.markActivityDeleted("A-1");

        ArgumentCaptor<Wrapper<GiftCardCashActivity>> captor = (ArgumentCaptor<Wrapper<GiftCardCashActivity>>)
                (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(activityMapper).update(any(), captor.capture());
        AbstractWrapper<GiftCardCashActivity, ?, ?> wrapper =
                (AbstractWrapper<GiftCardCashActivity, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSet()).contains("delete_flag");
        assertThat(wrapper.getSqlSegment()).contains("delete_flag");
    }
}
