# 后端框架升级记录

> 只记「升级到某个大/中版本时**实际踩到**的东西」，不抄官方 changelog。
> 目的是让下一个人知道：哪些结论是验证过的、哪些坑曾经踩过。

## 移除 hutool-all（2027-01-01）

业务代码 Hutool 引用清零后，从 `framework/pom.xml` 删除 `cn.hutool:hutool-all`，
并去掉父 POM 的 `Hutool-version`。

| 原 Hutool 能力 | 现替代 |
|---|---|
| `StrUtil`/`CollUtil`/`Convert`/`DateUtil`/… | 自研 `Strings`/`CollUtils`/`Numbers`/`DateUtil` 等 |
| `SecureUtil` AES/HMAC/MD5/SHA1 | `Cryptos` + `Digests` |
| `poi.excel` | `cn.breeze.common.excel`（Apache POI） |
| `extra.qrcode` / `ImgUtil` | `QrCodeKit`（ZXing）+ Data URI 辅助方法 |
| HTTP | `HttpClientUtils`（Apache HC；其后已去掉 xkcoding `HttpUtils`） |

ArchUnit `noHutoolDependency` 从冻结改为**零容忍硬规则**。验证：
`dependency:tree` 无 hutool；`ArchitectureTest` + `CryptosTest` /
`ExcelRoundTripTest` / `CouponPackageQrCodeTest` 通过。

---

## 清零 commons-lang3 / Guava / simple-http（2027-01-01）

业务侧不再直接依赖这三个工具面；传递 jar 可保留：

| 原能力 | 现替代 |
|---|---|
| commons-lang3 `StringUtils`/`ArrayUtils`/`EnumUtils` | `Strings` / `Arrays.copyOfRange` / 本地枚举校验 |
| Guava `ImmutableList` | `List.of` |
| xkcoding `simple-http` / `HttpUtils` | `HttpClientUtils`（Auth 默认 3000/3000；JSON 长 POST 100s；Connect `doGet` 保留 100/1000） |

从 `framework/pom.xml` 删除直接 `commons-lang3`、`simple-http`；父 POM 去掉
`simple-http-version`。ArchUnit 新增 `noCommonsLang3Dependency` /
`noGuavaDependency` / `noXkcodingHttpDependency`。验证：`pnpm arch:java`；
源码无对应 import；`HttpClientUtilsTest` 绿。

---

## 继续收紧：Gson / xk-time / 死依赖（2027-01-01）

| 项 | 处理 |
|---|---|
| 业务 `com.google.gson` | 全部改 `JsonUtil`；微信转账 DTO `@SerializedName`→`@JsonProperty` |
| `commons-codec DigestUtils` | `Digests.md5Hex`（快递100 签名） |
| `xk-time` | `DateTimeZoneUtil` 改 `java.time` 后删除依赖 |
| `dom4j` | 保留 2.1.3：`alipay-sdk-java` 的服务窗 Schema 类仍直接引用它 |
| `eu.bitwalker:UserAgentUtils` / `GsonUtils` | 业务无引用，删除 |
| ArchUnit | 新增 `noGsonDependency` / `noCommonsCodecDependency` |

gson jar 仍可能由腾讯云 SDK 传递，只禁业务 import。验证：`AuthUserJsonCompatTest` +
`pnpm arch:java`。

---

## 出站 HTTP 收口到 HttpClientUtils（2027-01-01）

`WechatUtil` / `WechatMpCodeUtil` 中手写 Apache HC 改为 `HttpClientUtils`：
新增 `doGetBytes` / `doPostJsonBytes` / `doPostJsonBinary` 承接二维码图片响应。业务源码仅
`HttpClientUtils` 直接依赖 `org.apache.http`；ArchUnit
`onlyHttpClientUtilsMayUseApacheHttp` 守门。顺带删除无用父 POM 属性 `spotify`。

---

## 继续收紧：HttpURLConnection / BC / ZXing 守门（2027-01-01）

| 项 | 处理 |
|---|---|
| `WechatMediaUtil` / 快递鸟 / 华为短信 / 腾讯云 TIM | 出站改为 `HttpClientUtils`（form / multipart / binary） |
| 华为短信 TLS | 去掉 trust-all，走连接池默认校验证书 |
| 微信小程序 AES/CBC | `Cryptos.aesCbcDecrypt`（JDK PKCS5Padding），去掉业务 `BouncyCastleProvider` |
| ArchUnit | `noBouncyCastleDependency` / `noHttpUrlConnection` / `onlyPaymentHttpDelegateMayUseJdkHttpClient` / `onlyQrCodeKitMayUseZxing` |

支付 kit 的 `AbstractHttpDelegate`（JDK HttpClient + 双向 TLS）与 `QrCodeKit`（ZXing）
作为能力入口保留；BC / ZXing jar 仍可由 SDK / 直接依赖留在 classpath。验证：
`ConnectServiceImplTest` / `CryptosTest` / `HttpClientUtilsTest` + `pnpm arch:java`。

---

## 继续清理 org.json / Jodd（2027-01-01）

- `GenerateUserSig` 改用 `JsonUtil` 生成 TLS JSON、JDK `Base64` 编解码，移除 `org.json` 与 `jodd.util.Base64` 业务引用及未使用的硬编码示例密钥。
- ArchUnit 新增 `noOrgJsonDependency` / `noJoddDependency`，防止业务代码重新绕过 `JsonUtil` 或 JDK 工具。
- Jodd 仍可能作为 Redisson 等基础设施依赖的传递 jar 存在；`org.json` 仅保留在测试依赖范围（JSONAssert）；两者均不允许业务 import。
- `spring-boot-starter-test` 在 framework 中改为 `test` scope，并补到三个 API 模块与 architecture-tests；同时排除快递 100 SDK 误带入的 `junit:junit`，避免 JUnit/Mockito/AssertJ 泄漏到生产类路径。

---

## Java 质量预算修复（2027-01-01）

- `HttpClientUtils`、`QrCodeKit`、`Cryptos`、`Digests`、`AbstractHttpDelegate` 等新增边界改用具体异常类型，不再扩大宽泛 `catch (Exception/Throwable)`；宽捕获从 382 降到 353。
- 质量基线按项目约定收窄：PMD 105→78、SpotBugs 165→159、行覆盖率 30.85%→31.6%、宽捕获 371→353。

---

## 出站 HTTP 语义收紧（2027-01-01）

- `HttpClientUtils` 的 `doGet` / `doPost` / `doPostJson` / `doPostWithJson` 对非 2xx、IO、超时显式抛错；异常文本不再拼接完整 URL，避免 `access_token` / app secret 进入日志。
- form 请求辅助方法统一为 `doPostForm` / `doPostFormBody`，失败抛错并记录截断后的错误正文；不再提供静默返回空串的软失败方法。
- 微信小程序码 POST 增加 `doPostJsonBinary`，按图片 Content-Type/魔数校验 HTTP 200 响应，错误 JSON 转 `ServiceException`。
- 媒体 multipart 上传改用分段 `HttpEntity`，去掉整包 `ByteArrayOutputStream` 副本；公众号二维码和 unionId 查询改用长超时。
- `dom4j` 2.1.3 继续保留，供支付宝 SDK 服务窗 Schema 类加载。

---

## 4.2.0 → 4.2.1（2026-12-31）

安全补丁升级（OSV 复查），无业务代码改动：

| 项 | 变更 | 原因 |
|---|---|---|
| Spring Boot | `4.2.0` → **`4.2.1`** | CVE-2026-118028（Tomcat RewriteValve）；BOM 同步 Tomcat **11.0.30** |
| owasp-java-html-sanitizer | `20211018.2` → **`20261230.1`** | CVE-2025-66021 |
| fastjson（支付宝 SDK） | `1.2.83_noneautotype` → **`2.0.67` Fastjson2 兼容层**（`alipay-sdk-bridge` optional + unpack/shade） | CVE-2026-16723；autoType 默认关闭 |
| 隔离 | 新增 `alipay-sdk-bridge`；`framework` 只依赖 bridge（支付宝 SDK 由其传递） | 业务依赖树不再展开 fastjson |
| `check-json-deps.mjs` | 禁止 1.x；业务树不得出现未挂在 bridge 下的 2.x / fastjson2 | 与隔离方案对齐 |

剩余 JJWT `0.13.0`（最新）的 JWE 解压公告：本仓库只用 JWS 验签，不进入解密路径。台账见 [`SECURITY-ADVISORIES.md`](SECURITY-ADVISORIES.md)；官方 SDK 去掉 fastjson 后的清零步骤见 [`docs/BACKLOG.md`](../docs/BACKLOG.md) §6。

### 支付宝 SDK / fastjson 历史结论（2026-12-04）已过期

下文「只剩 `1.2.83_noneautotype` / 守门校验 `_noneautotype` / 强制 1.2.84」是当时记录；
**以本节、安全公告与 `alipay-sdk-bridge` 为准**。

---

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

---

## 移除 fastjson2，统一 Jackson（2026-12-04）

### 范围
业务代码原先 76 个文件、146 处 `com.alibaba.fastjson2` 调用（另有 26 个文件、120 处
`JSONObject`/`JSONArray` 引用），全部改到 `cn.breeze.common.utils.JsonUtil`（Jackson 3）。
依赖侧的 `fastjson2` 已从 `framework/pom.xml` 删除。

### 为什么不是「直接换个库」这么简单
fastjson 有若干默认行为与 Jackson 不同，改了会让**数据悄悄变样**（不报错）。逐条对齐过：

| 行为 | fastjson2（迁移前实测） | Jackson 默认 | 处理 |
|---|---|---|---|
| null 字段 | 省略 | 输出 | `NON_NULL`（值与 Map 内容两级） |
| 字段顺序 | 字母序 | 声明序 | `MapperFeature.SORT_PROPERTIES_ALPHABETICALLY` |
| `Date` | `yyyy-MM-dd HH:mm:ss` | ISO | 自定义序列化器 + 时区 Asia/Shanghai |
| `LocalDateTime`/`LocalDate` | 空格分隔 | ISO | 同上 |
| 未知字段 | 忽略 | 抛异常 | `FAIL_ON_UNKNOWN_PROPERTIES=false` |
| 未知枚举值 | 读成 null | 抛异常 | `EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL` |
| 空串/`null` 字面量 | 返回 null | 抛异常 | `JsonUtil` 入口统一判空 |
| 单引号/尾逗号 | 容忍 | 拒绝 | **不跟随**：业务解析保持严格，只有 Redis 反序列化保留清洗兜底 |

这些行为由 `JsonUtilTest` 用「迁移前用 fastjson2 实测得到的黄金 JSON」逐字符锁死。

### 缓存
`FastJsonRedisSerializer` → `JacksonRedisSerializer`：
- 写 `@class` 类型信息（等价原 `WriteClassName` + autoType），白名单限定 `cn.breeze.`/`java.util.`/`java.time.`
- 三级降级：带类型 → 清洗后带类型 → 清洗后按普通 JSON 读 → 仍失败记日志按未命中返回 null
- 清洗逻辑（`RedisJsonSanitizer`）保留并修掉一个旧缺陷：嵌套 JSON 值的结束引号改用括号配对定位，
  原启发式会在 `{"specs":"{...}"}` 上截断
- **部署影响**：缓存值格式变了，旧值读不出来 → 上线后相当于冷缓存（token/session 失效，用户需重新登录）

### 微信订单同步哈希
`JSON.toJSONString(request, SortMapEntriesByKeys)` → `JsonUtil.toCanonicalJson(request)`。
实测三类输入（典型发货报文、含 null 字段、嵌套 Map+数组乱序）与 fastjson 输出**逐字节一致**，
SHA-256 相同，存量 `request_hash` 不受影响。

### 支付宝 SDK 里的 fastjson（已改为 2.x 兼容层并隔离）
- 该依赖由 `alipay-sdk-java` 引入，完全排除会让支付宝登录/支付失效
- 现由 `alipay-sdk-bridge` 独占：排除 SDK 自带 1.x，改用 `com.alibaba:fastjson:2.0.67`
  （Fastjson2 兼容层），并 shade 进 bridge jar
- `framework` 只依赖 bridge；`SearchVO` / `FileOwnerDTO` 不再误用支付宝 `StringUtils`
- 门禁见 `check-json-deps.mjs` / `check-json-imports.mjs`


### 验证
- 四模块 `clean compile` 通过；全量测试 912 / 96 / 58 / 19，0 失败
- `check-dependency-downgrades` 与新增的 `check-json-deps` 均通过
- 三端启动 + `/actuator/health` 200；`GET /buyer/common/site` 走缓存链路正常
- 新增测试：`JsonUtilTest`（11 例，含黄金 JSON 对齐）、`JacksonRedisSerializerTest`（8 例）

---

## 移除 Hutool JSON（2026-12-04）

### 范围
`cn.hutool.json` 原先散布在 102 个文件、224 处调用（`toBean` 107、`toJsonStr` 78、`parseObj` 24…），
另有 15 个方法签名暴露 `JSONObject`/`JSONArray`。全部迁到 `JsonUtil`（Jackson 3）。
**Hutool 库本身保留**：`StrUtil`/`DigestUtil`/`Convert`/`HttpUtil` 仍在用，只清掉 JSON 那部分。

### 迁移前实测的 Hutool 行为（jshell 对 5.8.41 跑出来的）
| 行为 | Hutool |
|---|---|
| bean 字段顺序 | 声明顺序（JsonUtil 是字母序） |
| null 字段 | 省略（一致） |
| `BigDecimal("12.30")` | `12.3`（JsonUtil 是 `12.30`） |
| `getStr(缺失)` | `null`（Jackson `asString()` 给空串 → 所以统一走 `JsonUtil.getText`） |
| `getStr(嵌套对象)` | 该对象的 JSON 文本 |
| `getInt("7")` | `7`（Jackson `asInt()` 给 0） |
| `toBean` 未知字段/未知枚举 | 忽略 / `null`（已对齐） |
| `toBean("")` | **抛异常**（JsonUtil 返回 null，偏安全） |
| `toJsonStr("abc")` | `abc`（无引号；Jackson 会加引号） |
| `isTypeJSON("{'a':1}")` | `true`（容忍单引号；JsonUtil 严格） |
| `JSONObject.set(k,null)` | 忽略（Map + JsonUtil 同样省略 null） |

### 因此新增/加强的能力（都在 `JsonUtil`，只用这一处）
- `getText/getInt/getBool`：对齐 Hutool 的取值语义（缺失 null、嵌套转 JSON 文本、文本转数字）
- `toSignValue`：拼签名/幂等串的取值（字符串裸文本，其它 JSON）
- `isJsonObject`
- 日期改为 **严格解析**（`uuuu` + STRICT），`2026-02-30` 会被拒绝并抛 `InvalidFormatException`
- `JsonScalarModule`：布尔接受 `"1"/"0"`、数字 1/0（历史配置里确有这种写法）

### 三处必须单独处理的地方
1. **饿了么签名**（`GlobalAuthUtils.generateElemeSignature`）：签名串里拼参数值，
   Hutool 对字符串给裸文本、对数字/布尔却给 `{}`（反直觉的历史行为）。
   已用 `toSignValue` 明确成「字符串裸文本、数值原样、容器 JSON」，并用固定入参的签名测试锁死。
   该方法目前**没有调用方**，属于潜伏 bug 的顺手修正。
2. **`PaidMemberServiceImpl.version()`**：`sha256(JSONUtil.toJsonStr(config))` → `sha256(JsonUtil.toJson(config))`。
   字段顺序变为字母序，哈希值会变；它只在「客户端确认购买」时与内存配置比对，
   影响是部署窗口内一次「配置已更新，请刷新」（自愈）。
3. **`PreventDuplicateSubmissionsInterceptor`** 幂等 key：参数 JSON 顺序变化只影响去重窗口内的 key。

### 顺带修掉的两个问题
- `SensitiveWordsHelper` 重构后一度丢了 `filter(scene,text)` 方法（12 处调用编译失败），已补回；
  同时把 `filterJson` 的递归从「就地 set」改成「重建 Map/List」——Jackson 解析出来的不可变集合不能就地改。
- `WebSocketServer` 的构造参数从 `JsonMapper` 收窄为 `ObjectMapper`，让调用方可以传 `JsonUtil.mapper()`。

### 守门（落实「只有一种做法」）
新增 `backend/scripts/check-json-imports.mjs`（已接入 backend CI）：
- 禁止 `import cn.hutool.json.*`、`import com.alibaba.fastjson*`
- 禁止在 `JsonUtil` / `JacksonRedisSerializer` 之外出现 `new ObjectMapper` / `JsonMapper.builder()`

### 装修页（page_data）专项验证
装修数据是整页组件树（最大一条 260 KB），保存时会走「XSS 清洗 → 反转义 → 严格校验 →
敏感词过滤（重新序列化）→ 落库」，是最容易被 JSON 库替换影响的地方。用库里 7 条真实数据实测：

- 迁移前（Hutool `parse` → `toJsonStr`）与迁移后（`parseUntyped` → `toJson`）**输出逐字节相同**
  （3 条主样本 MD5 完全一致，含 260 KB、69 KB、26 KB）
- 7 条数据全部能通过新的严格 JSON 校验，不会出现「老页面打开就报格式非法」
- `XSS 清洗 → HtmlUtil.unescape` 往返对 7 条数据同样逐字节不变（字号/颜色/#F5F5F5 等都没被动过）
- 读路径实测：`GET /buyer/other/pageData/getIndex?clientType=PC|H5` 返回的 `pageData`
  与库里内容**完全一致**，且可被严格 JSON 解析
- 新增 `PageDataJsonRoundTripTest` 锁住这条：组件数组、嵌套 options、整数/小数、中文、emoji、
  富文本 HTML、字符串内转义引号往返后不变；null 字段被省略（与 Hutool 行为一致）

### 验证
- 四模块 `clean compile` 通过
- 全量测试 922 / 96 / 58 / 19，0 失败（framework 922 = 上一轮 913 + 新增 helper/签名/布尔用例）
- `check-json-imports`、`check-json-deps`、`check-dependency-downgrades`、`ci:precheck` 全过
- 三端启动 + `/actuator/health` 200；`/buyer/common/site`、商品列表与详情（含 specs/params
  与 appointmentSettings 动态结构）均 200
