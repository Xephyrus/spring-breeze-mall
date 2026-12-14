package cn.breeze.mybatis.slow;

import cn.breeze.config.properties.SlowSqlProperties;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.lang.reflect.Method;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

/**
 * 慢 SQL 拦截器：记录超过阈值的语句。
 *
 * <p>为什么先做这个而不是直接接 APM：项目还只有本地环境（没有正式库与采集端），
 * 接全套 APM 需要先有部署形态。先用 Micrometer 计数 + 日志把「哪些语句慢、慢多少」
 * 变成可查的数字，等有采集端时把 registry 换掉即可，不用改这里。
 *
 * <p>只在**超过阈值**时才动指标与日志，正常语句只有一次 `System.nanoTime` 的开销。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
@Slf4j
@RequiredArgsConstructor
@Intercepts({
    @Signature(
            type = Executor.class,
            method = "query",
            args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
    @Signature(
            type = Executor.class,
            method = "update",
            args = {MappedStatement.class, Object.class})
})
public class SlowSqlInterceptor implements Interceptor {

    /**
     * 慢 SQL 计数指标名
     */
    public static final String METRIC_NAME = "breeze_sql_slow_total";

    private final SlowSqlProperties properties;
    private final MeterRegistry meterRegistry;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        if (!properties.isEnabled()) {
            return invocation.proceed();
        }
        long start = System.nanoTime();
        try {
            return invocation.proceed();
        } finally {
            long elapsedMillis = (System.nanoTime() - start) / 1_000_000L;
            if (elapsedMillis >= properties.getThresholdMillis()) {
                record(invocation, elapsedMillis);
            }
        }
    }

    /**
     * 记录一条慢 SQL。
     *
     * @param invocation    被拦截的调用
     * @param elapsedMillis 耗时（毫秒）
     */
    private void record(Invocation invocation, long elapsedMillis) {
        String statementId = statementId(invocation);
        Counter counter = Counter.builder(METRIC_NAME)
                .description("Number of SQL statements slower than the configured threshold")
                .tag("statement", statementId)
                .register(meterRegistry);
        counter.increment();
        if (properties.isLogParameterCount()) {
            log.warn(
                    "慢 SQL：{} 耗时 {}ms（阈值 {}ms，参数 {} 个）",
                    statementId,
                    elapsedMillis,
                    properties.getThresholdMillis(),
                    parameterCount(invocation));
        } else {
            log.warn("慢 SQL：{} 耗时 {}ms（阈值 {}ms）", statementId, elapsedMillis, properties.getThresholdMillis());
        }
    }

    /**
     * 取语句 ID（Mapper 方法全名）。
     *
     * @param invocation 被拦截的调用
     * @return 语句 ID，取不到时返回 unknown
     */
    private String statementId(Invocation invocation) {
        Object[] args = invocation.getArgs();
        if (args != null && args.length > 0 && args[0] instanceof MappedStatement statement) {
            return statement.getId();
        }
        Method method = invocation.getMethod();
        return method == null ? "unknown" : method.getDeclaringClass().getSimpleName() + "." + method.getName();
    }

    /**
     * 参数个数（不记录参数值，避免把手机号、金额等敏感数据打进日志）。
     *
     * @param invocation 被拦截的调用
     * @return 参数个数
     */
    private int parameterCount(Invocation invocation) {
        Object[] args = invocation.getArgs();
        if (args == null || args.length < 2) {
            return 0;
        }
        Object parameter = args[1];
        if (parameter == null) {
            return 0;
        }
        if (parameter instanceof Map<?, ?> map) {
            return map.size();
        }
        return 1;
    }
}
