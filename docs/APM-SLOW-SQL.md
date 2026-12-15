# 慢 SQL 上报（Q9 第一步）

决策：**先接 APM/慢 SQL 上报**，而不是先改那 76 处「循环内查库」。
理由很直接：项目目前只有本地环境，没有采集端；先改 76 处既无法验证收益，也可能改错地方。
先把「哪条 SQL 慢、慢多少」变成可查的数字，再按 TopN 优化。

---

## 1. 已实现的东西

| 组件 | 作用 |
|---|---|
| `SlowSqlProperties`（`breeze.slow-sql.*`） | 开关、阈值、是否记录参数个数 |
| `SlowSqlInterceptor` | MyBatis 插件，拦截 `Executor.query` / `Executor.update`，**只在超过阈值时**动指标与日志 |
| `SlowSqlConfig` | 用 `BeanPostProcessor` 把拦截器显式挂到 `SqlSessionFactory` |
| 指标 | `breeze_sql_slow_total{statement="Mapper方法全名"}`（Micrometer，随 actuator 一起可用） |

配置项：

```yaml
breeze:
  slow-sql:
    enabled: true        # 关掉后拦截器直接放行，零额外开销
    threshold-millis: 500
    log-parameter-count: true
```

日志样例：

```
WARN  cn.breeze.mybatis.slow.SlowSqlInterceptor - 慢 SQL：cn.breeze...GoodsMapper.selectPage 耗时 812ms（阈值 500ms，参数 3 个）
```

---

## 2. 三个刻意的设计选择

1. **不记录参数值，只记录参数个数。**
   查询参数里常有手机号、金额、收货地址；把参数打进日志等于把敏感数据搬进日志系统。
2. **只在慢的时候动指标。**
   如果每条语句都打点，指标就退化成 QPS 统计，既贵又没用。
3. **注册用 `BeanPostProcessor` 显式挂载，而不是「声明成 Bean 等 starter 自动收集」。**
   后者依赖自动配置实现：一旦有人自定义 `SqlSessionFactory`，拦截器还躺在容器里但**根本没挂上**，
   这种「静默失效」比报错更难查。

---

## 3. 怎么接真正的 APM

现在的实现已经用 Micrometer，所以接采集端不需要改业务代码：

| 目标 | 做法 |
|---|---|
| Prometheus | `micrometer-registry-prometheus` 已接入 framework；设置 `BREEZE_MANAGEMENT_ENDPOINTS=health,prometheus` 后暴露 `/actuator/prometheus` |
| OpenTelemetry | 加 `opentelemetry-spring-boot-starter`，Micrometer 指标会随 OTLP 导出 |
| 云厂商 APM | 按其 agent 接入方式挂 JVM agent，`breeze_sql_slow_total` 会被自动采集 |

> actuator 和 Prometheus registry 已在 `framework/pom.xml` 里，`MeterRegistry` 由 Spring Boot
> 自动装配。三端默认仍只暴露 `health`，避免把指标端点和业务 API 一起裸奔；接采集端时再设置
> `BREEZE_MANAGEMENT_ENDPOINTS=health,prometheus`，并只让采集器/内网访问 `/actuator/prometheus`。

### HTTP traceId

`TraceIdFilter`（framework）对每个请求读取或生成 `X-Trace-Id`，写入 `MDC.traceId` 并回写响应头；
`logging.pattern.correlation` 已配置为 `[%X{traceId:-}] `，控制台和文件日志都会带上请求标识。
入口只接受 1–64 位安全字符，缺失或非法时生成 32 位 UUID；请求结束（包括异常）会清理 MDC。
三端共用同一实现，排查慢 SQL/接口时可先按响应头里的 traceId 搜日志。

---

## 4. 下一步（真接采集端之后）

1. 用一周真实流量把 `threshold-millis` 调到「P99 以上」；
2. 按 `statement` 标签排序出 TopN 慢语句，再对照 `docs/DEFECT-SCAN.md` §8 里那 76 处循环内查库，
   优先改**真实上榜**的那些（而不是全部）；
3. 对 TopN 里的分页深翻页（`LIMIT 100000, 20`）单独评估是否改成游标分页。

---

## 5. 验证

`SlowSqlInterceptorTest`（4 例）：

| 用例 | 断言 |
|---|---|
| 超过阈值 | 指标 +1，且带语句 ID 标签 |
| 未超过阈值 | 不产生指标 |
| 开关关闭 | 完全不计数 |
| 语句抛异常 | 仍然计数，且异常原样抛出（不被吞） |
