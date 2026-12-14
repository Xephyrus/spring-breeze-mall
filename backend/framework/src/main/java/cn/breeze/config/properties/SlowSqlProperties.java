package cn.breeze.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 慢 SQL 上报配置。
 *
 * <p>先做「本地可观测」：把超过阈值的语句按条数计入 Micrometer 指标并打一条 warn 日志。
 * 后续接 APM/Prometheus 时，指标名与阈值都不用改，只是把 registry 换成远端导出。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
@Data
@ConfigurationProperties(prefix = "breeze.slow-sql")
public class SlowSqlProperties {

    /**
     * 是否启用慢 SQL 上报（默认开启，阈值以下的语句没有额外开销之外的副作用）
     */
    private boolean enabled = true;

    /**
     * 慢 SQL 阈值（毫秒），超过即记录
     */
    private long thresholdMillis = 500L;

    /**
     * 是否把参数个数写进日志（默认不写参数值，避免把敏感数据打进日志）
     */
    private boolean logParameterCount = true;
}
