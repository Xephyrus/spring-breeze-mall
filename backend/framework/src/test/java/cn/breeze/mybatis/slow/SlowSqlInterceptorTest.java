package cn.breeze.mybatis.slow;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.breeze.config.properties.SlowSqlProperties;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Invocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 慢 SQL 上报的计数口径。
 *
 * <p>必须成立的四点：
 * <ul>
 *   <li>慢语句 → 指标 +1，且带语句 ID 标签（否则只知道「有慢 SQL」却不知道是哪条）；
 *   <li>快语句 → 不计数（否则指标等于 QPS，没有排障价值）；
 *   <li>开关关掉 → 完全不计数（压测时可关）；
 *   <li>语句抛异常也要计时（失败的长查询同样需要进慢 SQL 统计），且异常不能被吞掉。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class SlowSqlInterceptorTest {

    private static final String STATEMENT_ID = "cn.breeze.modules.demo.DemoMapper.selectBigPage";

    private SimpleMeterRegistry registry;
    private SlowSqlProperties properties;
    private MappedStatement statement;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        properties = new SlowSqlProperties();
        statement = mock(MappedStatement.class);
        when(statement.getId()).thenReturn(STATEMENT_ID);
    }

    /**
     * 构造一次 SQL 调用：用 mock(Executor) 作 target，MyBatis 的 Invocation 只接受
     * Executor / StatementHandler / ParameterHandler / ResultSetHandler 这四类目标。
     *
     * @param sleepMillis 模拟耗时
     * @param fail        是否失败
     * @return MyBatis 的 Invocation
     */
    private Invocation invocation(long sleepMillis, boolean fail) throws Exception {
        Executor executor = mock(Executor.class);
        if (fail) {
            when(executor.update(any(MappedStatement.class), any())).thenAnswer(inv -> {
                Thread.sleep(sleepMillis);
                throw new IllegalStateException("boom");
            });
        } else {
            when(executor.update(any(MappedStatement.class), any())).thenAnswer(inv -> {
                Thread.sleep(sleepMillis);
                return 1;
            });
        }
        Method update = Executor.class.getMethod("update", MappedStatement.class, Object.class);
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("page", 1);
        parameters.put("size", 20);
        return new Invocation(executor, update, new Object[] {statement, parameters});
    }

    /** 慢语句按语句 ID 计数一次。 */
    @Test
    @DisplayName("超过阈值：计数一次，并按语句 ID 打标签")
    void slowQueryIsCountedWithStatementTag() throws Throwable {
        properties.setThresholdMillis(5L);
        SlowSqlInterceptor interceptor = new SlowSqlInterceptor(properties, registry);

        interceptor.intercept(invocation(30L, false));

        assertThat(registry.get(SlowSqlInterceptor.METRIC_NAME)
                        .tag("statement", STATEMENT_ID)
                        .counter()
                        .count())
                .isEqualTo(1.0);
    }

    /** 快语句不产生指标。 */
    @Test
    @DisplayName("未超过阈值：不计数")
    void fastQueryIsNotCounted() throws Throwable {
        properties.setThresholdMillis(500L);
        SlowSqlInterceptor interceptor = new SlowSqlInterceptor(properties, registry);

        interceptor.intercept(invocation(1L, false));

        assertThat(registry.find(SlowSqlInterceptor.METRIC_NAME).counters()).isEmpty();
    }

    /** 关闭开关后完全不计数。 */
    @Test
    @DisplayName("开关关闭：完全不计数")
    void disabledInterceptorCountsNothing() throws Throwable {
        properties.setEnabled(false);
        properties.setThresholdMillis(1L);
        SlowSqlInterceptor interceptor = new SlowSqlInterceptor(properties, registry);

        interceptor.intercept(invocation(20L, false));

        assertThat(registry.find(SlowSqlInterceptor.METRIC_NAME).counters()).isEmpty();
    }

    /** 失败的长查询也要计入，且异常不能被吞。 */
    @Test
    @DisplayName("语句执行异常：仍然计时，且异常原样抛出")
    void failingStatementIsStillCounted() throws Exception {
        properties.setThresholdMillis(5L);
        SlowSqlInterceptor interceptor = new SlowSqlInterceptor(properties, registry);
        Invocation failing = invocation(30L, true);

        assertThatThrownBy(() -> interceptor.intercept(failing))
                .isInstanceOf(InvocationTargetException.class)
                .hasCauseInstanceOf(IllegalStateException.class);

        assertThat(registry.get(SlowSqlInterceptor.METRIC_NAME)
                        .tag("statement", STATEMENT_ID)
                        .counter()
                        .count())
                .isEqualTo(1.0);
    }
}
