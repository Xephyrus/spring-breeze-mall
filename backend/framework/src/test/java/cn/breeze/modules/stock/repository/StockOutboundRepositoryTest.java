package cn.breeze.modules.stock.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.stock.entity.dos.StockOutbound;
import cn.breeze.modules.stock.mapper.StockOutboundItemMapper;
import cn.breeze.modules.stock.mapper.StockOutboundMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 出库单状态机的 CAS 守卫断言。
 *
 * <p>出库单推进的每一步都是「条件更新」：只有当前状态在允许集合里才改成功。
 * 守卫失效的后果按步骤不同——重复审核会**重复扣库存**，重复取消会**重复回滚**，
 * 都是账实不符级别的问题。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class StockOutboundRepositoryTest {

    private final StockOutboundMapper mapper = mock(StockOutboundMapper.class);
    private final StockOutboundItemMapper itemMapper = mock(StockOutboundItemMapper.class);
    private final StockOutboundRepository repository = new StockOutboundRepository(mapper, itemMapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, StockOutbound.class);
    }

    /** 提交审核必须带「草稿/已驳回」守卫，并把上一次审核痕迹清空。 */
    @Test
    void markAuditingGuardsStatusAndClearsAuditTrail() {
        when(mapper.update(any(), any())).thenReturn(1);

        assertThat(repository.markAuditing("O1", "AUDITING", List.of("DRAFT", "REJECTED")))
                .isTrue();

        AbstractWrapper<StockOutbound, ?, ?> wrapper = captured();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("id").contains("status").contains("IN");
        String set = wrapper.getSqlSet();
        assertThat(set)
                .contains("status")
                .contains("audit_by")
                .contains("audit_time")
                .contains("audit_remark");
        // 三个审核字段被置空
        assertThat(wrapper.getParamNameValuePairs().values().stream()
                        .filter(v -> v == null)
                        .count())
                .isEqualTo(3);
        assertThat(wrapper.getParamNameValuePairs().values()).contains("O1", "AUDITING", "DRAFT", "REJECTED");
    }

    /**
     * 审核通过只允许从「待审核」推进，并同时写审核人/时间/备注/完成时间。
     *
     * <p>守卫从 `AUDITING` 放松成「任意状态」的话，已完成的单据可以再"完成"一次，
     * 库存会被扣第二遍。
     */
    @Test
    void markCompletedRequiresAuditing() {
        when(mapper.update(any(), any())).thenReturn(1);
        Date now = new Date();

        assertThat(repository.markCompleted("O1", "COMPLETED", "AUDITING", "张三", now, "同意"))
                .isTrue();

        AbstractWrapper<StockOutbound, ?, ?> wrapper = captured();
        assertThat(wrapper.getSqlSegment()).contains("status").contains("id");
        assertThat(wrapper.getSqlSet())
                .contains("status")
                .contains("audit_by")
                .contains("audit_time")
                .contains("audit_remark")
                .contains("complete_time");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("O1", "AUDITING", "COMPLETED", "张三", now, "同意");
    }

    /** 驳回同样只允许从「待审核」推进，且不写完成时间。 */
    @Test
    void markRejectedRequiresAuditingAndSkipsCompleteTime() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.markRejected("O1", "REJECTED", "AUDITING", "张三", new Date(), "数量不符");

        AbstractWrapper<StockOutbound, ?, ?> wrapper = captured();
        assertThat(wrapper.getSqlSet())
                .contains("status")
                .contains("audit_remark")
                .doesNotContain("complete_time");
    }

    /** 修改草稿只允许「草稿/已驳回」，并且只写内容字段、不碰状态。 */
    @Test
    void updateDraftGuardsStatusAndKeepsStatus() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.updateDraft("O1", "R1", "报损", "备注", 10, List.of("DRAFT", "REJECTED"));

        AbstractWrapper<StockOutbound, ?, ?> wrapper = captured();
        assertThat(wrapper.getSqlSegment()).contains("status").contains("IN");
        assertThat(wrapper.getSqlSet())
                .contains("reason_id")
                .contains("reason_name")
                .contains("remark")
                .contains("total_quantity")
                .doesNotContain("status");
    }

    /** 取消允许「草稿/待审核/已驳回」三种状态，但**不含已完成**。 */
    @Test
    void markCancelledAllowsThreeStatusesButNotCompleted() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.markCancelled("O1", "CANCELLED", List.of("DRAFT", "AUDITING", "REJECTED"));

        AbstractWrapper<StockOutbound, ?, ?> wrapper = captured();
        // 先渲染 WHERE 段：MyBatis-Plus 的 WHERE 参数在生成 SQL 片段时才填充
        assertThat(wrapper.getSqlSegment()).contains("status");
        assertThat(wrapper.getParamNameValuePairs().values())
                .contains("O1", "CANCELLED", "DRAFT", "AUDITING", "REJECTED")
                .doesNotContain("COMPLETED");
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<StockOutbound, ?, ?> captured() {
        ArgumentCaptor<Wrapper<StockOutbound>> captor =
                (ArgumentCaptor<Wrapper<StockOutbound>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).update(any(), captor.capture());
        return (AbstractWrapper<StockOutbound, ?, ?>) captor.getValue();
    }
}
