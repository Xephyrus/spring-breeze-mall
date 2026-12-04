# 后端框架升级记录

> 只记「升级到某个大/中版本时**实际踩到**的东西」，不抄官方 changelog。
> 目的是让下一个人知道：哪些结论是验证过的、哪些坑曾经踩过。

## 4.0.7 → 4.2.0（2026-12-04）

分两跳：`4.0.7 → 4.1.3 → 4.2.0`，每跳独立编译、测试、启动验证。

### 一、准备工作：先核对「传闻」是否适用于本项目

升级前收集到的四类风险，逐条对着代码核过，**三类不适用**：

| 风险 | 结论 | 依据 |
|---|---|---|
| RabbitMQ / AMQP 1.0 starter 拆分 | 不适用 | 5 个 pom 里没有任何 `amqp` / `rabbit` 依赖，消息用的是 MQTT（`org.eclipse.paho.client.mqttv3`） |
| 反向代理转发头配置 | 不适用 | 所有 yml 的 `server:` 段只有 `port` / `shutdown` / `servlet.context-path` / `tomcat.*`，没有 `forward-headers-strategy`；客户端 IP 由 `IpKit` 手工读 `x-forwarded-for` |
| 移除的 API（`HttpMessageConverters` 等） | 不适用 | 全仓 0 处使用；`RestTemplateBuilder` / `TestRestTemplate` 也是 0 处 |
| Paketo / 镜像构建 | 不适用 | 仓库没有 Dockerfile、buildpack、`buildimages` 配置 |

### 二、实际改动

1. **父 POM 版本**：`4.0.7 → 4.1.3 → 4.2.0`
2. **解除三个过期的版本锁定**（都来自安全加固那一轮，当时是为了盖过 BOM 的旧版本）：

   | 属性 | 原锁定 | 4.2.0 BOM | 不解锁的后果 |
   |---|---|---|---|
   | `spring-framework.version` | 7.0.9 | 7.1.x | `spring-core` / `spring-test` / `spring-messaging` 降级 |
   | `tomcat.version` | 11.0.25 | 11.0.27 | `tomcat-embed-core/-websocket/-el` 降级 |
   | `log4j2.version` | 2.25.5 | 2.26.1 | `log4j-to-slf4j` 降级 |

   三处都在 `backend/pom.xml` 里留了注释，说明「为什么当初锁、为什么现在解锁」，
   避免下次升 BOM 时又被加回去。`netty.version` 保留锁定（BOM 仍未达到该版本）。
3. **没有改任何配置键**。曾担心 Tomcat 的 servlet 专属属性搬家，于是直接查
   `spring-boot-tomcat-4.2.0.jar` 里的 `spring-configuration-metadata.json`：
   - 搬到 `server.tomcat.servlet.*` 的是 `additional-tld-skip-patterns`、
     `redirect-context-root`、`use-relative-redirects`
   - `server.tomcat.uri-encoding` **仍然在原位**，项目用它，所以无需改动

   启动日志也没有任何属性弃用警告。

### 三、MyBatis-Plus 3.5.15 → 3.5.18.1（升级完成后补记）

一开始把这条列为「故意不做」，理由是 3.5.18 移动了 `IService` / `ServiceImpl` 的包，
全仓 322 处 import 要跟着改。后来单独做了这次迁移，实际工作量比预想小：
**是机械替换 + 一处签名变更**，没有语义改动。

两处破坏性变更（都用 jar 内容核对过，不靠猜）：

| 变更 | 处理 |
|---|---|
| `IService` / `ServiceImpl` 从 `com.baomidou.mybatisplus.extension.service` 移到 `com.baomidou.mybatisplus.spring.service` | 脚本精确替换 322 处 import |
| `extension.spring.MybatisSqlSessionFactoryBean` 移到 `spring.MybatisSqlSessionFactoryBean` | 1 处 import |
| `SqlHelper.executeBatch` 的回调从 `BiConsumer<SqlSession, E>` 改为 **`BiFunction<SqlSession, E, Integer>`**（必须返回影响行数） | `MemberAccountSupport#updateHaveShop` 改为 `return session.update(...)` |

**位置不变、不要顺手替换的包**（替换了会编译不过）：
`extension.plugins.*`（`Page`、`MybatisPlusInterceptor`、`PaginationInnerInterceptor`）、
`extension.toolkit.SqlHelper`、`extension.injector.methods.*`。

验证：`clean compile` 四模块通过；全量测试 898 / 96 / 58 / 19 全绿；
依赖降级检查 OK；三端启动 + `/actuator/health` 200；
并真实打了一次 DB 查询接口 `GET /buyer/common/site` → 200（返回 `BASE_SETTING` 行），
确认 MyBatis-Plus 的查询链路不只是「Bean 起来了」。

### 四、故意没做的事

| 事项 | 原因 |
|---|---|
| 迁移到 `RestClient` / `RestTestClient` | 项目里 0 处 `RestTemplate`，没有迁移对象 |
| 引入 AMQP / RabbitMQ | 消息用 MQTT，不新增依赖 |

### 五、验证方式（可复现）

```bash
cd backend
./mvnw -B -DskipTests -pl manager-api,buyer-api,im-api -am compile
./mvnw -B test                                  # 898 + 96 + 58 + 19
node scripts/check-dependency-downgrades.mjs    # framework 与 manager-api 都要跑
cd .. && node scripts/dev-all-apis.mjs          # 三端启动
curl -s -o /dev/null -w "%{http_code}" http://127.0.0.1:8887/actuator/health   # 200
```

实测结果：编译通过、1071 个测试全绿、依赖降级检查 OK、三端 `/actuator/health` 均 200、
Flyway 校验 13 个迁移且 schema 停在 V12（无需迁移）。

### 六、环境备注

冒烟时本地 Redis 没启动，`im-api` 启动失败（`Connection refused: /127.0.0.1:6379`），
拉起 `F:\Redis\redis-server.exe` 后正常——与本升级无关，但下次做启动验证前先确认
MySQL(3306) 与 Redis(6379) 都在。

### 七、给 IDE 的提醒：改依赖版本后必须 reload

升级过程中曾在 `pom.xml` 里把 `mybatis-plus-version` 临时改成 3.5.18.1 编译一次，
随后回退。Maven 侧没有问题（命令行从零编译 + 全量测试都过），但 **IDE 会把那次
导入的 3.5.18.1 模型留在索引里**：3.5.18 把 `IService` / `ServiceImpl` 从
`com.baomidou.mybatisplus.extension.service` 移到了 `com.baomidou.mybatisplus.spring.service`，
于是所有 `extends IService<T>` 的接口（`FileService`、`MemberAddressService`…）
在 IDE 里都变成「`getById` / `save` / `list` 未定义」，一次能刷出两千条错误，
而命令行构建完全正常。清掉本地仓库里残留的 3.5.18.1 jar 并 `Reload All Maven Projects`
之后，12 条残留错误（`Maven Dependencies` 引用了已删除的 jar）也一并消失。

结论：
1. 判断「是不是真错」的唯一标准是命令行：`mvnw -pl <模块> -am clean compile`；
2. 改了 pom 里的依赖版本（哪怕只是试一下再改回来），务必
   `Maven → Reload All Maven Projects`，必要时 `File → Invalidate Caches`；
3. 现在 MP 已经是 3.5.18.1；再往上抬版本前先看本节第三节的「两处破坏性变更」。