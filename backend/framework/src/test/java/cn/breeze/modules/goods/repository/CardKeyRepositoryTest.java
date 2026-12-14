package cn.breeze.modules.goods.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.goods.entity.dos.CardKey;
import cn.breeze.modules.goods.mapper.CardKeyMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * {@link CardKeyRepository} 的字段完整性测试。
 *
 * <p>卡密是一次性凭证：一旦「状态改了但绑定没清」，就会出现「已作废但仍挂在订单上」的记录，
 * 后续按订单查已分配卡密时会被带出来（用户看到已作废的卡）。
 *
 * <p>所以这里断言的是 **SET 子句的字段集合**，不是「更新被调用了」——
 * 后者在少清两个字段时照样绿。这个缺陷在收口时真实发生过一次（漏了 `allocatedTime`）。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class CardKeyRepositoryTest {

    private final CardKeyMapper mapper = mock(CardKeyMapper.class);
    private final CardKeyRepository repository = new CardKeyRepository(mapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, CardKey.class);
    }

    /**
     * 释放预占：状态回退为 UNUSED，并清空订单、明细、会员、**分配时间**四个绑定字段。
     *
     * <p>少清 `allocatedTime` 的后果：卡回到未使用状态，却仍带着上一次的分配时间，
     * 按时间排序的展示和「分配耗时」类统计都会算错。
     */
    @Test
    void releaseReservationClearsEveryBindingField() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.releaseReservation("C1");

        AbstractWrapper<CardKey, ?, ?> wrapper = capturedUpdate();
        String set = wrapper.getSqlSet();
        assertThat(set)
                .contains("status")
                .contains("order_sn")
                .contains("order_item_sn")
                .contains("member_id")
                .contains("allocated_time");
        // 四个绑定字段的值必须是 null（清空），不是空串
        Map<String, Object> params = wrapper.getParamNameValuePairs();
        assertThat(params.values().stream().filter(v -> v == null).count()).isEqualTo(4);
        assertThat(params.values()).contains("UNUSED");
    }

    /**
     * 作废并解绑：与释放预占同样是「状态 + 四个绑定字段」，只是终态不同。
     *
     * <p>两个方法必须保持字段集合一致：只清状态会留下「已作废但仍挂在订单上」的记录。
     */
    @Test
    void voidAndUnbindClearsEveryBindingField() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.voidAndUnbind("C1");

        AbstractWrapper<CardKey, ?, ?> wrapper = capturedUpdate();
        String set = wrapper.getSqlSet();
        assertThat(set)
                .contains("status")
                .contains("order_sn")
                .contains("order_item_sn")
                .contains("member_id")
                .contains("allocated_time");
        Map<String, Object> params = wrapper.getParamNameValuePairs();
        assertThat(params.values().stream().filter(v -> v == null).count()).isEqualTo(4);
        assertThat(params.values()).contains("VOIDED");
    }

    /**
     * SKU 删除时只软删「未使用 / 已作废」的卡密。
     *
     * <p>已分配、已售出的卡密**不能**跟着删：用户已经拿到卡号密码，
     * 删掉会让他在订单详情里看不到自己的卡。
     */
    @Test
    void softDeleteOnlyTargetsUnusedOrVoidedStatuses() {
        when(mapper.update(any(), any())).thenReturn(2);

        repository.softDeleteUnusedOrVoidedBySku("S1");

        AbstractWrapper<CardKey, ?, ?> wrapper = capturedUpdate();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("sku_id").contains("IN").contains("delete_flag");
        assertThat(wrapper.getSqlSet()).contains("delete_flag");
        // 状态清单来自 inSql 子句，必须只含这两种，且绝不能把 ALLOCATED 带进来
        assertThat(wrapper.getParamNameValuePairs().values()).doesNotContain("ALLOCATED");
        assertThat(sql).doesNotContain("ALLOCATED");
    }

    /** 空集合不应触发任何更新（避免生成 `WHERE id IN ()` 这类无效 SQL）。 */
    @Test
    void updateAllocatedBatchSkipsEmptyInput() {
        assertThat(repository.updateAllocatedBatch(null)).isZero();
        assertThat(repository.updateAllocatedBatch(List.of())).isZero();
        verify(mapper, never()).updateById(org.mockito.ArgumentMatchers.<CardKey>any());
    }

    /** 批量回写是**逐张** updateById，不是一条批量 SQL（保留部分失败的原有语义）。 */
    @Test
    void updateAllocatedBatchUpdatesCardByCard() {
        when(mapper.updateById(org.mockito.ArgumentMatchers.<CardKey>any())).thenReturn(1);
        CardKey first = new CardKey();
        first.setId("C1");
        CardKey second = new CardKey();
        second.setId("C2");

        assertThat(repository.updateAllocatedBatch(List.of(first, second))).isEqualTo(2);

        ArgumentCaptor<CardKey> captor = ArgumentCaptor.forClass(CardKey.class);
        verify(mapper, org.mockito.Mockito.times(2)).updateById(captor.capture());
        assertThat(captor.getAllValues()).extracting(CardKey::getId).containsExactly("C1", "C2");
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<CardKey, ?, ?> capturedUpdate() {
        ArgumentCaptor<Wrapper<CardKey>> captor =
                (ArgumentCaptor<Wrapper<CardKey>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).update(any(), captor.capture());
        return (AbstractWrapper<CardKey, ?, ?>) captor.getValue();
    }
}
