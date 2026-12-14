package cn.breeze.modules.finance.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.order.order.entity.dos.StoreFlow;
import cn.breeze.modules.order.order.mapper.StoreFlowMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.Date;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 店铺流水导出的条件断言。
 *
 * <p>导出与列表最大的不同：**行数上限**。条件放宽会导出一整年的账，
 * 条件收紧会让商家对不上账——两个方向都是事故，所以时间条件的取舍要钉死。
 *
 * <p>这里的规则与钱包流水导出**故意不同**：
 * <ul>
 *   <li>店铺流水：只有起止都有才加 `between`，单边不生效（防单边条件全表扫描）；</li>
 *   <li>钱包流水：单边用 `ge`/`le`（历史行为，改了两边行数会对不上）。</li>
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class StoreFlowRepositoryTest {

    private final StoreFlowMapper mapper = mock(StoreFlowMapper.class);
    private final StoreFlowRepository repository = new StoreFlowRepository(mapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, StoreFlow.class);
    }

    /** 起止都有日期字符串 → between。 */
    @Test
    void betweenWhenBothDatesPresent() {
        when(mapper.selectPage(any(), any())).thenReturn(null);

        repository.pageExport(new Page<>(1, 10), "S1", "PAY", null, null, "2026-01-01", "2026-01-31");

        AbstractWrapper<StoreFlow, ?, ?> wrapper = capturedPage();
        assertThat(wrapper.getSqlSegment()).contains("BETWEEN");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("2026-01-01", "2026-01-31");
    }

    /**
     * 只有起始日期 → **不加时间条件**（这是与原实现一致的取舍）。
     *
     * <p>改成 `ge` 会让导出把「起始日到今天」全导出来，可能直接撞上行数上限；
     * 也更慢。
     */
    @Test
    void singleSidedDateIsIgnored() {
        when(mapper.selectPage(any(), any())).thenReturn(null);

        repository.pageExport(new Page<>(1, 10), null, null, null, null, "2026-01-01", null);

        // ORDER BY create_time 一定存在，这里断言的是「没有时间范围条件」
        assertThat(capturedPage().getSqlSegment()).doesNotContain("BETWEEN").doesNotContain(">= ");
    }

    /** Date 参数优先于字符串日期（两套都传时用 Date）。 */
    @Test
    void dateRangeTakesPrecedenceOverStringDates() {
        when(mapper.selectPage(any(), any())).thenReturn(null);
        Date start = new Date(1000L);
        Date end = new Date(2000L);

        repository.pageExport(new Page<>(1, 10), null, null, start, end, "2026-01-01", "2026-01-31");

        AbstractWrapper<StoreFlow, ?, ?> wrapper = capturedPage();
        // WHERE 参数在渲染 SQL 片段时才填充，必须先取一次 getSqlSegment()
        assertThat(wrapper.getSqlSegment()).contains("BETWEEN");
        assertThat(wrapper.getParamNameValuePairs().values()).contains(start, end);
        assertThat(wrapper.getParamNameValuePairs().values()).doesNotContain("2026-01-01");
    }

    /** 导出按创建时间倒序（最新在前，商家核对时先看最近的）。 */
    @SuppressWarnings("unchecked")
    @Test
    void exportOrdersByCreateTimeDesc() {
        when(mapper.selectCount(any())).thenReturn(0L);

        repository.countExport("S1", null, null, null, null, null);

        ArgumentCaptor<Wrapper<StoreFlow>> captor =
                (ArgumentCaptor<Wrapper<StoreFlow>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectCount(captor.capture());
        assertThat(((AbstractWrapper<StoreFlow, ?, ?>) captor.getValue()).getCustomSqlSegment())
                .contains("ORDER BY")
                .contains("DESC");
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<StoreFlow, ?, ?> capturedPage() {
        ArgumentCaptor<Wrapper<StoreFlow>> captor =
                (ArgumentCaptor<Wrapper<StoreFlow>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectPage(any(), captor.capture());
        return (AbstractWrapper<StoreFlow, ?, ?>) captor.getValue();
    }
}
