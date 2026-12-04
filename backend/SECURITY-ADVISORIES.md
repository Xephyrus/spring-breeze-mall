# 安全公告（CVE）处置台账

> 更新时间：2026-11-30
> 背景：用扫描器（Copilot / OSV）对后端依赖做了一轮 CVE 梳理，本文记录**改了什么、还剩什么、为什么留**。

## 一、本轮已修

| 依赖 | 原版本 | 现版本 | 说明 |
|---|---|---|---|
| Spring Boot | 4.0.5 | **4.2.0** | 父 POM 升级（先 4.1.3 再 4.2.0，两跳） |
| spring-framework | 7.0.8 | **BOM 管理（4.2.0 为 7.1.x）** | 原先锁 7.0.9 盖过 BOM；4.1+ BOM 已更高，锁定反成降级，已解锁 |
| tomcat-embed | 11.0.22 | **BOM 管理（4.2.0 为 11.0.27）** | 同上：锁 11.0.25 会降级，已解锁 |
| netty | 4.2.15.Final | **4.2.17.Final** | 仍为显式锁定（BOM 未达该版本时用于安全升级） |
| log4j2 | 2.25.4 | **BOM 管理（4.2.0 为 2.26.1）** | 原先锁 2.25.5，4.2 BOM 已更高，锁定会让 log4j-to-slf4j 降级，已解锁 |
| POI / poi-ooxml | 5.2.3 | **5.4.0** | Excel 导入导出 |
| commons-io | — | **2.18.0** | POI 5.4.0 要求；CVE-2024-47554 在 2.14.0 已修 |
| commons-compress | — | **1.27.1** | poi-ooxml 5.4.0 要求；CVE-2024-25710 / 26308 在 1.26.0 已修 |
| httpclient / httpmime | 4.5.6~4.5.13 | **4.5.14** | 两者统一版本，顺便消除依赖降级 |
| jasypt / jasypt-spring-boot | 3.0.4（核心 1.9.3） | **已整体移除** | 见「二、3」：配置里没有 `ENC(...)`、`JasyptUtil` 无引用 |
| ini4j | 0.5.4 | **已排除** | 见「二、1」 |
| fastjson（1.x） | 1.2.83 | **保留** | 见「二、2」 |

同时补齐了依赖降级的自动检查（`backend/scripts/check-dependency-downgrades.mjs`，已接入 backend CI）：
版本管理 / 冲突仲裁一旦选中比上游要求**更低**的版本就报错。本轮就是靠它发现
`httpmime 4.5.6 < 4.5.13`、`jetbrains:annotations 13.0 < 17.0.0` 两处，并已修掉。

## 二、剩下的公告（上游暂无修复版本）

### 1. ini4j 0.5.4 —— 已通过排除移除

- **来源**：阿里云短信 SDK（`dysmsapi20170525` → `tea-openapi` → `credentials-java`）
  与腾讯云 SDK（`tencentcloud-sdk-java`）都依赖它，用来读 `~/.aliyun` / `~/.tencentcloud` 凭据文件。
- **判断**：项目里两处都**显式传 AK/SK**——
  `AliSmsPlugin` 里 `config.accessKeyId/accessKeySecret`，`TencentLiveUtil` 里 `new Credential(secretId, secretKey)`，
  从不走凭据文件链路。
- **处置**：从这两个 SDK 上 `<exclusion>` 掉 `org.ini4j:ini4j`（已从依赖树消失）。
- **风险**：如果将来改用「凭据文件 / 环境变量链」方式初始化 SDK，需要把这行排除去掉。

### 2. fastjson 1.2.83 —— 保留，做隔离

- **来源**：`com.alipay.sdk:alipay-sdk-java`（支付宝登录/支付）内部使用，**不能排除**。
- **状态**：1.2.83 已是 1.x 最后一版，上游没有修复版本。
- **风险面**：漏洞主要来自 `autoType` 反序列化白名单绕过；触发前提是**反序列化不可信 JSON**。
  我们只在支付宝 SDK 内部用到它——解析的是支付宝开放平台返回的响应（HTTPS + 签名校验），
  不把用户输入直接喂给 fastjson 1.x。
- **处置**：保持现状 + 本文记录；业务代码统一用 `com.alibaba.fastjson2`（111 处引用）。
  已核实：`alipay-sdk-java 4.40.272.ALL` 与本次升级到的 `4.40.1103.ALL` 的 POM
  **都仍然依赖 fastjson 1.x**，所以「升 SDK」并不能消掉这条公告；
  要彻底移除，只能等支付宝官方切换到 fastjson2 或自家 JSON 实现。
- **升级带来的附带收益**：SDK 从 `4.22.32.ALL` 升到 `4.40.1103.ALL` 后，
  它带进来的 fastjson 从 `1.2.78` 变成 `1.2.83`（`dependency:tree` 已确认）。
  1.2.78 受影响于 CVE-2022-25845（`autoType` 绕过，1.2.83 修复），
  所以这次升级把这条公告的风险面**又收窄了一层**，只是无法归零。
- **可选加固**：启动时 `ParserConfig.getGlobalInstance().setSafeMode(true)`。
  但这会影响 SDK 内部对 `autoType` 的依赖，属于「未验证的运行时风险」，暂不默认开启。

### 3. jasypt 1.9.3 —— **已整体移除**（公告消失）

- **来源**：`jasypt-spring-boot-starter`，用于解密配置里的 `ENC(...)`；
  `cn.lili.common.utils.JasyptUtil` 也直接用它的 PBE 实现。
- **核查结论**：全仓 **没有任何 `ENC(...)` 密文**（配置里的密钥一直是明文/环境变量），
  且 `JasyptUtil` **没有任何引用**（只有一个带 `log.debug` 的 `main()`）——
  这个依赖纯属历史遗留，属于「装了一个没用过的安全组件」。
- **处置**：
  1. 删除 `JasyptUtil.java`；
  2. 移除 `jasypt-spring-boot-starter` 依赖与 `jasypt-version` 属性；
  3. 清掉 4 份 yml 里的 `jasypt.encryptor.password` 配置块（含两个测试资源）。
- **结果**：`org.jasypt:jasypt 1.9.3` 不再出现在依赖树，公告消除。
- **后续**：如果以后要加密配置，建议直接用 K8s Secret / 配置中心下发明文，
  或改用 Spring Boot 自带的 `spring.config.import` + 外部密钥管理，不要再引入 jasypt。

### 4. Jackson 2.x（2.21.4）与 Jackson 3.x（tools.jackson 3.1.4）—— 业务代码已清零，依赖留着

**现状（2026-12-02 核对，靠拆 jar + 依赖树实测，不靠猜）**

| 项 | 状态 |
|---|---|
| 业务代码（framework / 三个 api） | **100 % Jackson 3**（`tools.jackson.*`）；Jackson 2 的 databind/core 引用数 **0** |
| `com.fasterxml.jackson.annotation`（135 处） | **必须保留**——Jackson 3 的注解仍在 `com.fasterxml.jackson.annotation` 包下，`jackson-annotations` 这个 jar 两个大版本共用 |
| Jackson 2 还在依赖树里，因为谁 | `io.minio:minio 8.6.0`（硬依赖）+ `io.jsonwebtoken:jjwt-jackson`（runtime）+ `org.redisson:redisson 3.52.0`（可选） |

**已完成的迁移**

- 自定义序列化/反序列化全部是 Jackson 3 写法：`SensitiveJsonSerializer`、`FlexibleJsonStringDeserializer`、
  `File` 的 `ToStringSerializer`、`BrandPageDTO` 的 `PropertyNamingStrategies`、`MessageOperation` 的 `@JsonDeserialize`。
- 最后 2 个还用 Jackson 2 的测试改成 Jackson 3：`GiftCardCashActivityDetailTest`、`PickupCardOrderServiceImplTest`
  （`new ObjectMapper().valueToTree(x)` → `JsonMapper.builder().build()`）。
- 项目里**没有** Jackson 2 的 `ObjectMapper` Bean / `MappingJackson2HttpMessageConverter` / `Jackson2ObjectMapperBuilder`，
  MVC 走的就是 Boot 4 默认的 Jackson 3，不存在两套并存。

**为什么「换 Redisson 编解码器」这条路是错的（原判断已更正）**

本文上一版写「Redisson 的 `JsonJacksonCodec` 绑定 Jackson 2，换 codec 就能去掉」——**这个判断不成立**。拆 jar 实测：

| 类 | 实际引用的东西 |
|---|---|
| `org/redisson/config/Config.class` | `Kryo5Codec`（**默认编解码器早就是 Kryo5，不是 Jackson**） |
| `org/redisson/codec/Kryo5Codec.class` | `com.esotericsoftware.kryo`，与 Jackson 无关 |
| `org/redisson/config/ConfigSupport.class` | `com/fasterxml/jackson` ← Jackson 2 只在这里（解析 YAML/JSON 配置） |
| `org/redisson/connection/ConnectionManager.class` | 引用了 `ConfigSupport`（启动路径上会碰到） |

也就是说：业务数据本来就没走 Jackson，换 codec 对「去掉 Jackson 2」毫无帮助；
而且 `ConnectionManager` 在启动路径上引用 `ConfigSupport`，排除 Redisson 的 jackson 传递依赖有
`NoClassDefFoundError` 风险，收益为零（Jackson 2 仍会被 MinIO 带回来）。

**真正卡住的是 MinIO（实测）**

对 `minio-8.6.0.jar` 逐类扫常量池：

```
抽查 6 个核心类，其中引用 Jackson 2 的 2 个：
   io/minio/S3Base.class            ← MinioClient 的父类，每次文件操作都会加载
   io/minio/MinioAsyncClient.class
```

`S3Base` 是 `MinioClient` 的基类，**任何一次上传/下载都会加载它**，所以 MinIO 这一份 Jackson 2 排除不掉。
`jjwt-jackson` 换成 `jjwt-gson` 也解决不了问题（Jackson 2 仍由 MinIO 提供），
反而给登录/鉴权引入一次不必要的序列化实现变更，所以没有改。

**结论与后续路径**

| 选项 | 代价 |
|---|---|
| 保持现状（推荐） | Jackson 2 与 Jackson 3 共存，业务代码全在 3 上；Jackson 2 只被 MinIO / jjwt / Redisson 内部使用 |
| 把 MinIO 换成 S3 兼容的其他 SDK | 需要评估新 SDK 是否也用 Jackson 2，并重做上传/下载/预签名 |
| 等 MinIO 升级到 Jackson 3 | 上游节奏不可控；且现在 8.6.0 已是较新版本 |
| 把 MinIO 相关功能拆成独立进程 | 架构改动大，为了消一个「传递依赖」不划算 |

**处置**：保持现状。`framework/pom.xml` 的 redisson 依赖处有注释说明为什么不能排除它的 jackson；
新增 `JwtSerializerRoundTripTest` 守住 JWT 的序列化链路（它用的就是当前 runtime 提供的 JSON 实现）。


## 三、应用层加固（2026-11-30，与依赖 CVE 并列）

依赖扫清之后，又对认证白名单 / 收银台 / 上传 / 短信 / 生产配置做了一轮静态审计，要点如下：

| 项 | 处置 |
|---|---|
| 收银台 SN IDOR | `ignored.urls` 只放行 `notify` / `callback` / `transfer/notify`；`OrderCashier` / `TradeCashier` / `RechargeCashier` 经 `CashierMemberGuard` 校验当前买家 |
| 白名单仍解析 JWT | `BuyerAuthenticationFilter`：ignored 路径无 Token 放行，**有 Token 仍注入** `UserContext`（半公开接口 optional auth） |
| `/buyer/members/**` | 过宽通配已删除；签到等接口走正常登录 |
| XSS 入站 | `XssHttpServletRequestWrapper` 不再允许 `iframe` |
| 上传路径 | `UploadPathSanitizer` 拒绝 `..` / `.` / 盘符段；buyer/store/manager 上传共用 |
| 短信 | IP 限流 1 次/分钟 + 手机号 `SMS_SEND_RATE` 60s；日志不打印验证码 |
| 生产密钥 | `buyer-api` / `manager-api` / `im-api` 的 `application-prod.yml` 强制 `LILI_JWT_SECRET`、`LILI_REDIS_PASSWORD`、`LILI_DB_PASSWORD`；默认 `useSSL=true` |
| 暴露面 | 鉴权白名单去掉 Swagger / Druid；生产 `springdoc` 关闭 |

单测护航：`CashierMemberGuardTest`、`OrderCashierIdorTest`、`UploadPathSanitizerTest`。

## 四、维护方式

1. 每次动依赖版本后跑：
   ```bash
   node backend/scripts/check-dependency-downgrades.mjs
   ```
   （CI 的 `backend · compile + test` 里已自动执行）
2. 新增/移除排除项时同步更新本文的「已修」与「剩余」两张表；
3. 扫描器报「no upstream fixed release」的条目，不要硬压版本——记录 + 评估可达性 + 加固，
   比把版本号改成一个不存在的版本更安全；
4. 改鉴权白名单或收银台查询路径时，补/跑收银台 IDOR 相关单测，并核对本节表格。
