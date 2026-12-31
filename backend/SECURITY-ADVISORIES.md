# 安全公告（CVE）处置台账

> 更新时间：2026-12-31
> 背景：用扫描器（Copilot / OSV）对后端依赖做了一轮 CVE 梳理，本文记录**改了什么、还剩什么、为什么留**。

## 零、2026-12-31 OSV 后端依赖复查

对 Maven 解析出的 278 个唯一依赖坐标（runtime + test + architecture-tests）查询 OSV，发现 4 个公告；
本轮修掉其中 3 个，剩 1 个无上游修复版本的 JJWT 公告。

| 依赖 | 原版本 | 现版本 | 说明 |
|---|---|---|---|
| fastjson | 1.2.83_noneautotype | **1.2.84** | CVE-2026-16723 / GHSA-crf3-v9rr-v7hj：1.2.68–1.2.83 默认配置可 RCE，`_noneautotype` 不再视为保护；`backend/pom.xml` 的 dependencyManagement 强制到修复版，`check-json-deps.mjs` 改为拒绝 <1.2.84 |
| owasp-java-html-sanitizer | 20211018.2 | **20261230.1** | CVE-2025-66021 / GHSA-g9gq-3pfx-2gw2；当前清洗策略未放行 `noscript`/`style` 标签，但版本本身受影响，已升级 |
| Spring Boot / Tomcat | 4.2.0 / 11.0.27 | **4.2.1 / 11.0.30** | CVE-2026-118028 / GHSA-hjgg-fgrg-v37h（RewriteValve）；全仓未见 RewriteValve 配置，仍随 Boot 补丁升级 |

剩余：

| 依赖 | 版本 | 公告 | 评估 |
|---|---|---|---|
| io.jsonwebtoken:jjwt-impl | 0.13.0（最新） | CVE-2026-142242 / GHSA-j78m-9g88-c867 | 漏洞在 JWE 压缩解压（可导致内存耗尽）；当前代码只用 `verifyWith(...) + parseSignedClaims(...)`，未调用 `decryptWith/parseEncryptedClaims`，不进入 JWE 解密/解压路径。暂无上游修复版，保持 JWS-only 用法并关注升级。 |

修复后 OSV 对 273 个 runtime/test 坐标只剩 JJWT 这 1 个公告。
彻底移除 fastjson 的后续计划见 [docs/BACKLOG.md §6](../docs/BACKLOG.md)。

---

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
| fastjson（1.x） | 1.2.83 | **1.2.84** | 2026-12-31 见「零」 |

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

### 2. fastjson —— 业务代码已清零（历史记录；2026-12-31 已升级 1.2.84）

> **2026-12-31 更新**：CVE-2026-16723 证明 1.2.83 的 `_noneautotype` 也可在默认配置下 RCE；
> 已强制升级到 1.2.84（见「零」）。下面“加固版就安全”等表述是当时记录，仅供历史参考；
> 彻底移除计划见 [docs/BACKLOG.md §6](../docs/BACKLOG.md)。


- **现状（2026-12-04 本轮处置后）**：
  - 业务代码 **零 fastjson**：原先 76 个文件、146 处调用已全部迁到 Jackson（`cn.breeze.common.utils.JsonUtil`），
    `com.alibaba.fastjson2` 依赖已从 `framework/pom.xml` 移除，`check-json-deps.mjs` 会守住这条线。
  - 唯一残留是 `alipay-sdk-java` 带入的 `com.alibaba:fastjson`，版本为 **`1.2.83_noneautotype`**
    （支付宝官方编译期关闭 autoType 的特制构建），由 `backend/scripts/check-json-deps.mjs` 确保不会被换回普通版。
- **本轮发现并修掉的一处自伤**：我们的 `dependencyManagement` 曾把 `fastjson.version` 钉成 `1.2.83`，
  覆盖掉 SDK 自带的 `_noneautotype`，等于把加固版换回启用 autoType 的普通版。
  该锁定已删除，同时 `alipay-sdk-java` 升到 `4.40.1107.ALL`（POM 中同样声明 `_noneautotype`）。
- **风险面**：fastjson 1.x 的历史漏洞主要来自 `autoType` 反序列化白名单绕过；
  现在容器里只有 `_noneautotype` 构建，且我们从不把用户输入喂给它（只解析支付宝开放平台的 HTTPS 响应）。
- **为什么不能彻底删掉**：`alipay-sdk-java` 的 POM 直接依赖 `com.alibaba:fastjson`，
  排除它会让支付宝登录/支付的签名与报文解析失效；只能等官方切换 JSON 实现。
- **验证方式**：`node backend/scripts/check-json-deps.mjs`（已接入 backend CI）——
  出现 `fastjson2`，或 `com.alibaba:fastjson` 不是 `_noneautotype` 变体时直接失败。

### 3. jasypt 1.9.3 —— **已整体移除**（公告消失）

- **来源**：`jasypt-spring-boot-starter`，用于解密配置里的 `ENC(...)`；
  `cn.breeze.common.utils.JasyptUtil` 也直接用它的 PBE 实现。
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
| 生产密钥 | `buyer-api` / `manager-api` / `im-api` 的 `application-prod.yml` 强制 `BREEZE_JWT_SECRET`、`BREEZE_REDIS_PASSWORD`、`BREEZE_DB_PASSWORD`；默认 `useSSL=true` |
| 暴露面 | 鉴权白名单去掉 Swagger / Druid；生产 `springdoc` 关闭 |

单测护航：`CashierMemberGuardTest`、`OrderCashierIdorTest`、`UploadPathSanitizerTest`。

### 3.1 存储型 XSS：实体编码「二次解码」漏洞（2026-12-05 已修）

**问题**：入站 XSS 过滤器（`XssHttpServletRequestWrapper`）会把正文里的 `<` 转义成 `&lt;` 落库，
但 `Goods#getIntro()` / `Goods#getMobileIntro()` / `Article#getContent()` / `PageData#getPageData()`
四个 getter 在**出库时又调用 `HtmlUtil.unescape` 还原**。于是：

```
攻击者提交：&#60;img src=x onerror=alert(1)&#62;
过滤器落库：&amp;#60;img ...（当成文本转义）
出库 unescape：&#60;img ... → 有人再解一次就是活标签
```

实测（`jshell` + 真实 wrapper）确认：提交 `&#60;img src=x onerror=alert(1)&#62;`
经过过滤器后再 `unescape`，拿到的是 `<img src=x onerror=alert(1)>`——即服务端把一个
可执行标签交给了前端。所有富文本都用 `v-html` 渲染，构成存储型 XSS。

**修复**：
1. 四个 getter **不再反转义**（只清洗一次，出库原样返回）；
2. 清洗策略抽成 `cn.breeze.common.security.XssSanitizer`（全仓唯一），新增 `decodeThenSanitize`
   表示「先解码、立刻清洗」这个唯一安全顺序；
3. 装修数据是「JSON 里套 HTML」，新增 `PageDataJsonSanitizer`：
   按 JSON 结构逐字段处理——先解码，**只有解码后含 `<` 的值**才进 HTML 清洗，
   普通文本/链接里的 `=`、`&` 保持原样（否则 `/pages/x?id=1` 会被改成 `id&#61;1`）；
4. 过滤器、实体、装修三条路径共用同一份策略，避免再次出现「两处策略不一致」。

**回归测试**：`XssSanitizerTest`（7）、`PageDataJsonSanitizerTest`（9）、
`RichTextGetterSecurityTest`（3）；另外用库里 7 条真实装修数据（最大 260 KB）验证
`PageDataJsonSanitizer.sanitize` 输出**逐字节不变**，即老页面重新保存不会漂移。

**遗留说明**：历史数据若曾被写入过实体编码的恶意内容，修复后它们只会以文本形式返回
（不再被还原），无需批量清洗；但建议对 2026-12 之前的富文本做一次人工抽查。

### 3.2 上传 SVG 的同源脚本执行风险（2026-12-05 已加固）

**问题**：上传接口允许 `image/svg+xml`（`FileMagicValidator` 对无法识别魔数的格式放行），
而 `LocalFileController` 按扩展名把 `.svg` 内联返回 `image/svg+xml`。
任何登录用户都能上传一个带 `<script>` 的 SVG，诱导他人打开同源链接后，
脚本在站点域下执行（可读取 localStorage 里的 accessToken）。

**修复**（`LocalFileController`）：
- 所有文件响应加 `X-Content-Type-Options: nosniff`；
- `.svg` 强制 `Content-Disposition: attachment`（直接访问变下载；`<img src>` 引用不受影响，
  图片上下文里 SVG 脚本本来就不会执行）；
- Range（分段）响应同样处理。

**回归**：`LocalFileControllerSecurityTest`（4 例：SVG 附件、PNG 内联、Range 头、未知扩展名按 octet-stream）。

**对象存储（OSS / COS / OBS / MinIO）也一并处理**：
这些场景文件由存储服务或 CDN 直接返回，后端加不了响应头，所以改成**上传时写进对象元数据**：

- 新增 `UploadMediaPolicy`：`.svg` 扩展名优先于客户端声明的 Content-Type，
  强制规范成 `image/svg+xml` 并标记「需要附件下载」（把 `a.svg` 声明成 `image/png` 绕不过去）；
- `FilePlugin` 增加带 `attachment` 参数的重载（**必实现**，不是带默认实现的便利方法，
  避免某个插件悄悄忽略策略）；四个云插件分别写入
  `setContentDisposition("attachment")`（阿里/腾讯/华为）或 `headers(Content-Disposition)`（MinIO）；
- 本地存储仍由 `LocalFileController` 按扩展名加头，插件侧无副作用。

**回归**：`UploadMediaPolicyTest`（7 例）、`LocalFilePluginTest`（新增重载用例）。

**存量与 CDN 注意**：
- 本次只影响**新上传**；已经躺在桶里的 SVG 没有该元数据，需要重新上传，
  或在桶策略/批量改写元数据时补上 `Content-Disposition: attachment`；
- 若前面挂了 CDN，需确认 CDN 回源/缓存时**保留**对象的 `Content-Disposition`
  （部分 CDN 默认只透传 Content-Type，需要在控制台显式开启）。

### 3.3 受影响数据与部署注意事项（2026-12-05）

**需要部署的顺序**：后端先行（过滤器 + 实体 getter），前端（uniapp）随后。
新后端对旧客户端仍然安全（服务端已转义/清洗），反之不成立，所以不要反过来发。

| 项 | 影响 | 处置 |
|---|---|---|
| 富文本历史数据（`goods.intro`、`article.content`、`page_data.page_data`） | 若曾被写入实体编码的恶意内容，修复后只会以文本返回，不会被还原 | 无需迁移；建议抽查 2026-12 之前的富文本 |
| IM 历史消息（`breeze_im_message.text`） | 旧消息未经转义，可能含原始 HTML | 客户端已加固；建议用 SQL 排查：`SELECT id FROM breeze_im_message WHERE text LIKE '%<%'` |
| 被旧过滤器转义过的 URL/纯文本 | 历史数据里可能存在 `&#61;` / `&amp;`（链接失效、文本显示异常） | 排查：`SELECT id FROM breeze_setting WHERE setting_value LIKE '%&#61;%'`；如有，按所在字段做一次性 `HtmlUtil.unescape` 修数脚本（需人工确认后再执行） |
| SVG 上传（对象存储） | 新上传已在对象元数据里写入 `Content-Disposition: attachment`；**存量对象**没有该元数据 | 存量 SVG 重新上传或批量补元数据；CDN 需保留该响应头 |
| 过滤器不再转义纯文本 | 新写入的 `a=1&b=2` 会原样入库（带 `&`） | 前端用 `{{ }}` 渲染的字段显示正常；用 `v-html` 渲染的字段浏览器会正确解码 |

### 3.4 uniapp 的客户端兜底（2026-12-05）

**背景**：uniapp 在微信小程序 / App 端没有 `window`，`$sanitizeHtml`（DOMPurify）用不了；
但它有 5 处 `v-html`（商品列表高亮、IM 聊天气泡、预约表单富文本、商品视频），
App 端 `v-html` 跑在 webview 里，会执行 HTML。之前这些位置只能靠服务端清洗。

**做法**：
- `packages/shared/src/sanitize.ts` 新增 **不依赖 DOM** 的 `sanitizeHtmlStrict`：
  单遍扫描 + 白名单标签/属性，危险标签（script/iframe/svg/form…）连内容整段丢弃，
  URL 只放行 http(s)/mailto/tel/相对路径，`data:` 仅允许 `data:image/`；
  文本里的 `<` 转义成 `&lt;`，输出可直接交给 `v-html`；
- uniapp 统一入口 `apps/uniapp/utils/sanitize-html.ts`（`export { sanitizeHtmlStrict as sanitizeHtml }`），
  5 处 `v-html` 全部套上；
- 顺带修掉商品视频的注入点：原先把后台视频地址**拼进未加引号的 `src=`**，
  `x onerror=alert(1)` 可直接注入属性；现在显式加引号 + 转义 + 清洗；
- `scripts/check-v-html-sanitize.mjs` 原先**跳过 uniapp**（注释里写"走 rich-text 组件"，
  与实际代码不符），现在把 uniapp 纳入检查并要求 `sanitizeHtml(`，防止回潮。

**回归**：`packages/shared/test/sanitize-strict.spec.ts`（14 例：脚本剥离、事件属性、
`javascript:`/`data:text`、未知标签保留文本、注释、幂等、媒体属性保留）。

**定位说明**：这是**客户端兜底**，不是唯一防线——服务端清洗仍然生效；
纯 TS 扫描器不追求完整 HTML 解析器语义，遇到畸形标签按"丢标签保内容"处理。

### 3.5 纯文本字段不再被 HTML 转义（2026-12-05）

**问题**：XSS 过滤器原来对「包含 `<` 的值」一律做 HTML 清洗，清洗会把 `<` `=` `&` 转成实体。
纯文本字段（评价内容、备注、标题里的比较符号）用 `{{ }}` 渲染时，用户输入 `a < b`
会显示成 `a &lt; b`。

**修复**：把触发条件从「包含 `<`」收窄为「**看起来像标签**」——`<` 后紧跟字母、`/` 或 `!`
（`TAG_LIKE = /<[a-zA-Z\/!]/`）。于是：

| 输入 | 结果 |
|---|---|
| `a < b`、`i<10`、`<3`、`5 < 3 && a=1` | 原样保留（前端显示正确） |
| `?a=1&b=2`（URL） | 原样保留（链接不被改成 `&#61;`） |
| `&lt;img onerror=...&gt;`、`&#60;img ...&#62;` | 原样保留（文本上下文只会显示成文字） |
| `<p>hi</p>`、`<img onerror>`、`</div>`、`<!--` | 走白名单清洗（保留合法标签、剥掉事件属性） |
| `<<script>` | 清洗（第二个 `<s` 命中 TAG_LIKE） |

表单参数与 JSON body 的字符串叶子都走同一规则，行为一致。

**边界（已知且有意）**：`x <b 对比` 这类「`<` 后面紧跟字母」的纯文本会被当成标签处理
（浏览器本来也会这么解析），清洗后 `<` 会以实体形式保存。真正含有标签形态的文本
仍会被规范化，这是安全优先的取舍。

**回归**：`XssFilterEncodingTest` 新增 2 例（比较符号原样、像标签仍清洗），
全量 976 / 96 / 58 / 19，0 失败。

### 5.6 支付回调：验签之外还要核对「是不是这笔单」

逐个看了支付链路的回调入口（`CashierController.notify` / `transfer/notify`、`CashierRefundController.notify`）：

| 渠道 | 验签 | 金额/单据核对 | 结论 |
|---|---|---|---|
| 支付宝支付 | `rsaCertCheckV1` + `app_id` | `total_amount` 传下去后由 `OrderPaymentSupport.payOrder` 与订单应付比对 | 已有 |
| 微信支付 | SDK `NotificationParser` + `mchid` + `appid` | 同上；`trade_state` 非 SUCCESS 直接返回 | 已有 |
| 余额支付 | 内部调用（无回调） | 扣款失败即回滚 | 已有 |
| 充值 | — | `RechargeServiceImpl.paySuccess` 比对充值金额 + 已支付幂等 | 已有 |
| 整笔交易 | — | `TradeServiceImpl.payTrade` 比对 `flowPrice` | 已有 |
| 付费会员 | — | `PaidMemberServiceImpl.paid` 比对 `amount`（`FOR UPDATE` + 已支付幂等） | 已有 |
| 提现转账 | SDK 验签 | `outBillNo` 定位申请单，状态机 + CAS 幂等 | 已有 |

**本轮补的一处**：微信**退款**回调（`WechatRefundSupport.refundNotify`）原来只按 `transactionId`
找退款单、看到 `SUCCESS` 就置「已退款」，没有核对退款单号与金额——一次**部分退款**会被记成全额已退。
现在要求 `out_refund_no` 等于退款单的 `outOrderNo`、且 `amount.refund` 等于退款单金额（分）才更新，
不匹配只记错误日志（`matchesRefundLog`，5 个用例）。

### 5.7 菜单权限边界

1. **权限匹配的路径与真正执行的路径可能不一致**：两个过滤器都用
   `request.getRequestURI()`（原始、未解码）去匹配菜单权限，而 Spring 分发用容器规整后的路径。
   变形路径（`%2e%2e`、`%2f`、`%5c`、`..`、`//`）可能命中一个宽松前缀（如 `/manager/goods*`）
   却实际执行另一个接口。新增 `PermissionPathChecker`：出现这些形态一律按无权限拒绝（403），
   两个过滤器都已接入（`PermissionPathCheckerTest` 5 例）。
2. **`isSuper` 为 null 时 fail-open**：原来写的是 `Boolean.FALSE.equals(authUser.getIsSuper())`，
   `isSuper` 为 `null` 时条件不成立 → **跳过全部菜单权限校验**。改成 `!Boolean.TRUE.equals(...)`
   （manager / store 两条链都改了）。另外买家地址接口的 `getIsSuper() ||` 拆箱会有 NPE 风险，一并改成 `Boolean.TRUE.equals(...)`。
3. **权限缓存的失效**：确认所有「角色 / 菜单 / 部门角色 / 店员」的变更都会
   `vagueDel(PERMISSION_LIST)`，不会出现「撤权后仍能用到缓存过期」；也确认了权限缓存的 key
   在 manager 与 store 两个命名空间下互不干扰。

### 5.8 文件与导出

- 文件管理四个控制器（manager/store × 文件/分组）都按 `ownerId` 隔离，重命名/删除前校验归属；
- 商家端导出逐个核对：财务流水、结算单、财务报表、售后、库存、卡密、销售报表都强制
  `params.setStoreId(currentStoreId())` 或走 `OperationalJudgment`；
- 订单导出用的是 `OrderSearchParams.queryWrapper()`，内部按 `UserContext` 角色注入
  `store_id` / `member_id` 条件，商家不会导出到别家订单；
- 商品/库存模板下载是静态模板，不含业务数据。

**结论**：文件与导出没有发现新的越权点，已有实现是「强制用当前主体覆盖筛选条件」的写法。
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

---

## 五、接口鉴权面审计（2026-12-05）

### 5.1 先确认「哪些路径受保护」

| 应用 | 过滤器链 | 覆盖路径 | 其余路径 |
|---|---|---|---|
| manager-api | `ManagerStoreSecurityConfig` | `/manager/**`（菜单权限）、`/store/**`（店员菜单权限） | `permitAll` |
| buyer-api | `BuyerSecurityConfig` | `/buyer/**`（除 ignored 白名单） | `permitAll` |
| im-api | `ImSecurityConfig` | `/im/**`、`/seat/**`、`/store/seat/**`、`/manager/seat/**` | `permitAll` |

已核对：三个应用里所有 Controller 的类级映射都落在受保护前缀内
（manager-api 只有 `/manager` 与 `/store`；buyer-api 只有 `/buyer`；im-api 的 6 个控制器均在上述前缀下），
所以「某个接口挂到链外变成公开」这条不成立。

Token 校验也确认过：
- manager 过滤器要求 Redis 里存在 `ACCESS_TOKEN(MANAGER, id)+jwt`，store 型 token 不满足；
- store 过滤器要求 `ACCESS_TOKEN(STORE, id)+jwt`，并且非超管按店员菜单做 GET/写操作分级鉴权；
- 买家 token 与商家/管理端 token 的缓存命名空间分开，不能互相冒用。

### 5.2 用脚本把候选缩到个位数

新增 `backend/scripts/audit-authz.mjs`：扫 `/store/**` 与 `/buyer/**` 控制器里
「接收 id/sn 参数、方法体看不到归属校验」的方法（`OperationalJudgment` / `UserContext` /
`memberId()` 等都视为已校验）。它是巡检工具，不接入 CI（会误报，需人工确认）。

```bash
node backend/scripts/audit-authz.mjs          # 全部
node backend/scripts/audit-authz.mjs store    # 只看商家端
```

### 5.3 本轮修复

| 问题 | 位置 | 影响 | 修复 |
|---|---|---|---|
| 店铺部门详情只按 id 查 | `StoreDepartmentController.get` | 任意店铺可读别家部门结构（storeId/名称/层级） | 改走 `OperationalJudgment.judgment` |
| 部门更新可篡改 storeId | `StoreDepartmentController.update` | 请求体里的 storeId 会被写回，可把部门「挪」到别家店铺 | storeId 强制取自当前登录店铺 |
| 匿名店铺详情返回商户标识 | `StoreBuyerController.getStoreUserDetail` | `/buyer/store/**` 在白名单里，实体里的 `memberId`/`yzfSign`/`merchantEuid` 泄露给匿名调用方 | 返回前清空这四个字段，展示字段保留 |
| IM 坐席接口缺少角色校验 | `SeatSettingStoreController`、`SeatStoreController`、`SeatStoreManagerController` | im-api 过滤器只解析 token 不校验角色，安全链对 `/store/seat/**`、`/manager/seat/**` 只要求已登录 → **买家 token 也能读写店铺坐席设置、按任意 storeId 看别家坐席** | 安全链加 `hasAnyRole("STORE","MANAGER")` / `hasRole("MANAGER")`，Controller 内再显式校验一次 |

回归：`StoreDepartmentSecurityTest`（3 例）、`StoreBuyerControllerSecurityTest`（1 例）。

### 5.4 复核后判定安全的候选

| 候选 | 结论 |
|---|---|
| `ArticleStoreController.get(id)` | 平台文章，本来就是公开内容（买家端同接口也在白名单） |
| `ClerkStoreController.get(id)` | 服务层 `clerkService.get` 内已校验 `storeId` |
| `PickupCardBuyerController.detail(id)` | 会员 id 来自 `memberId()`（当前登录），服务层再按会员过滤 |
| `MemberBuyerController.getImUserDetail(memberId)` | 只返回 `id/nickName/face` 的 VO，无手机号等 PII；需登录 |
| `MiniProgramBuyerController.getScene(id)` | 短链页面参数，公开数据 |
| 短信发送 `/buyer/common/sms/**`、`/store/common/sms/**` | 白名单，但有 `@LimitPoint`（同 IP 1 次/分钟）+ 同手机号 60 秒限流 |
| 刷新 Token `/buyer/passport/member/refresh/**` | 校验 JWT 签名且要求 Redis 中存在 `REFRESH_TOKEN` 命名空间，access token 不能当 refresh 用 |

### 5.5 仍存在的低风险项（记录，不阻塞）

1. ~~refresh token 不轮换~~ —— **更正：已经轮换**。`TokenUtil.refreshToken` 在签发新 refresh token 后
   会 `cache.remove` 掉旧的那个（L172），旧 token 无法二次使用。
2. ~~`/buyer/passport/member/app_confirm` 在白名单里~~ —— **已移出**。`app_scanner` 与 `app_confirm`
   都要求登录（内部读 `UserContext`），留在白名单只会让匿名调用得到 500。两个路径已从
   `buyer-api`、`buyer-api` 测试配置与 `backend/config/application.yml` 三处白名单删除，
   现在未登录直接 403。
3. ~~匿名店铺详情仍返回整实体~~ —— **已收敛**。除商户标识外，再清空 `memberName`、
   `storeAddressIdPath`、`storeEndTime`；展示字段（名称/logo/简介/地址/评分/自营标/店铺状态）保留。
4. **店员权限依赖菜单缓存**：`StoreAuthenticationFilter` 非超管走「店员菜单权限」，缓存失效时会回源重建；
   但如果没有店员记录且 `isSuper=false`，权限为空 → 一律拒绝（安全但会让账号不可用），运维需注意。
5. **改密码 / 注销会吊销 token**：已确认 `modifyPass` / `initPass` / `resetByMobile` 都调
   `revokeMemberTokens`，管理员改密码会 `logout`；`MemberPasswordRevokeTest` 覆盖。多端登录时
   改密码会让所有端掉线，这是预期行为。

---

## 六、业务逻辑层并发与状态机审计（2026-12-05）

### 6.1 订单状态机

逐个看了状态流转入口（下单、支付、取消、发货、收货、完成）：

| 入口 | 并发保护 |
|---|---|
| 支付 `OrderPaymentSupport.payOrder` | 条件更新（`eq orderStatus UNPAID`）+ 金额比对 + 重复支付识别 |
| 系统关单 `systemCancel` | 条件更新（按允许状态集合 CAS），0 行即放弃 |
| 电子卡券生命周期 `ECouponOrderLifecycleSupport` | 条件更新（`eq PAID`），重复调用返回已取消 |
| **用户/商家取消 `OrderStatusSupport.cancel`** | ~~无 CAS~~ → **本轮修复**：改成 `eq(orderSn).eq(当前状态)` 条件更新，抢不到就抛 `ORDER_CAN_NOT_CANCEL` |

修复前 `cancel` 是「读 → 校验 → updateById」：并发两次取消（或取消撞上支付回调）会双双通过检查，
导致**重复退款 + 重复还库存**（`OrderCancelledEvent` 发两次）。

### 6.2 库存扣减与超卖

- 扣减以 Redis + Lua（`quantity.lua`）为原子入口：多 SKU 一起扣、任一不足则整批回滚；
- 支付成功扣减前会 `checkStocks` 校验缓存完整性，缺失就从 DB 回填（防止「缓存击穿→误判库存不足」）；
- **本轮修复两处**：
  1. **取消回退前没预热缓存**：Lua 把「key 不存在」当 0，直接 +n 会让库存从 0 变成 n（虚增），
     现在 `restoreCancelledStock` 先 `initSkuCache` 再执行脚本；
  2. **取消回退没有幂等**：MQ 至少投递一次，重复的 CANCELLED 消息会还两次库存。
     加了 Redis 标记 `order:cancel:stock:<sn>`（7 天，失败时删除以允许重试）。

### 6.3 优惠券与积分

- 券发行量：`CouponMapper.increaseReceivedNum` 是带 `received_num + n <= publish_num` 条件的原子 SQL；
- **券核销（本轮修复）**：`MemberCouponServiceImpl.used` 原来是「先查状态、再 `updateBatchById`」，
  并发下同一张券能被两个订单同时核销；而且**完全不校验券属于谁**，拿别人的券 id 也能核销。
  现在：校验 `memberId` 归属 + 逐张 `eq(status=NEW)` 条件更新，更新不到即整笔回滚；
- **积分扣减（本轮修复）**：`updateMemberPoint` 在余额不足时原来会「扣到 0 并返回成功」，
  两个并发订单各自清零后都能拿到积分抵扣。现在余额不足直接返回 false，由下单事务抛
  `PAY_POINT_ENOUGH` 回滚；
- 积分变动的行锁（`lockPointMember`）本来就有，保证同一会员的加减不互相覆盖。

### 6.4 售后状态机（本轮修复）

售后单的流转（审核 → 买家退货 → 商家收货 → 平台退款 → 取消）原来只有 `refund` 用了
`FOR UPDATE` 行锁，其他几个入口都是「读 → 校验 → 无条件 update」：

- **审核 `review` 会真的发起退款**（原路退回时直接调 `refundSupport.refund`）。
  两个并发审核（重复点击、网关重试）会双双读到 `APPLY`，各自退一次款。现在审核先对售后单加行锁；
- `storeConfirm`（商家收货）、`buyerDelivery`（买家填退货单号）、`cancel`（买家取消）同样加锁，
  避免「买家取消」与「商家审核通过」并发时状态互相覆盖（可能退了款但状态是取消）。
- `buyerDelivery` 原本没有 `@Transactional`，行锁在自动提交下会立刻释放，一并补上。

### 6.5 拼团与秒杀并发（本轮修复）

- **拼团成团判定会并发进入**：多个参团人同时支付时，各自的支付回调都会执行
  `checkGroupBuyOrder`，人数达标后都会调 `groupBuyOrderSuccess` → `normalOrderConfirm`。
  而 `normalOrderConfirm` 原来是无条件 `update`：重复执行会把订单状态从「已发货/已取消」
  改回「未发货」，并重复发状态消息。现在改成 `eq(orderStatus=PAID)` 条件更新，抢不到就跳过
  （`virtualOrderConfirm` 本来就有同样的条件更新，这次补齐普通订单）。
- **订单完成 `complete` 也是无条件 `update`**：买家重复点「确认收货」或完成消息重投，
  会把已取消订单复活，并**重复发送销量消息（销量翻倍）**。现在要求状态不是
  `CANCELLED/COMPLETED` 才更新，更新不到直接返回，销量消息只发一次。
- 秒杀/拼团的库存扣减本身走 Redis Lua（`quantity.lua`），与普通商品同一条原子路径；
  活动商品库存回写 DB 是「按 Redis 快照覆盖」，属于展示/对账用的最终一致（见 6.6）。
### 6.6 余额支付与退款回滚（本轮修复）

- **余额支付只回滚 `ServiceException`**（`WalletPlugin.callBack`）：`paymentService.success`
  如果抛数据库异常之类的 `RuntimeException`，扣款的余额不会退回，用户直接丢钱。
  现在捕获所有 `RuntimeException` 回滚余额；回滚本身失败会打错误日志留痕，并且不吞掉原始异常。
- **售后退款没有跨入口幂等**（`RefundSupport.refund`）：每次都新建一条退款流水、
  渠道退款单号用随机雪花号，重复调用会真的退两次。现在：
  1. 退款前先查「该售后单是否已有成功退款流水」，有就跳过；
  2. 渠道退款单号改成 `AF + 售后单号` 的确定值，渠道侧也能拦住重复请求。

### 6.7 虚拟成团（本轮修复）

活动结束的延时消息可能重复投递，`checkFictitiousOrder` 原来没有任何执行标记：

- 重复执行会**再补一批「匿名占位订单」**（这些订单带删除标记，查询时看不到，所以每次都能再补）；
- 对已支付订单是**无条件 `updateById`** 推进状态，重复执行会重复发状态消息、甚至把状态改回去。

现在：活动级 Redis 一次性标记（`groupbuy:fictitious:<id>`，7 天，处理失败时删除以允许重试）；
状态推进改成按当前状态做条件更新，推进失败就跳过。
### 6.8 分销结算与钱包（本轮修复）

- **分销钱包是「读 → 改 → updateById 整行写」**（`DistributionWalletAccountServiceImpl.mutateWallet`）：
  同一分销员的冻结、结算、冲回并发执行时会互相覆盖（丢失更新，余额对不上）。
  现在先对 `breeze_distribution` 行加锁再读改。
- **幂等键检查在锁外**：重复的支付/完成消息会双双通过 `existsIdempotent` 检查。
  拿到行锁后再检查、再写入，重复请求直接返回（表上本来就有 `uk_dwl_idempotent` 唯一索引兜底）。
- **分销佣金结算没有抢占**（`settleRewardsByOrderItem`）：「读状态 → 结算 → updateById」，
  订单完成消息重复投递时会再结算一遍并**重复累计等级指标**（佣金增量算两次，等级虚高）。
  现在先 `claimSettlement`（`NO_COMPLETED → COMPLETE` 条件更新），抢不到就跳过。

复核后确认已安全的：`StoreFlowServiceImpl.refundOrder` 有支付流水行锁 + 冲回流水去重；
礼品卡绑定/扣减/退款都是按状态/余额条件更新（CAS）。
### 6.9 预约核销与结算单（本轮修复）

- **核销码可以被重复扫码**：`doVerifyCode` 先读码判断 `UNUSED`，再 `updateById` 置 `USED`（无条件）。
  同一个码扫两次都会返回「核销成功」，只有最后触发订单完成的那次会因为订单状态不是 `TAKE` 而报错。
  现在改成 `eq(status=UNUSED)` 条件更新，第二次明确返回「已核销」。
  订单行锁、核销计数、工单流转原本就是串行的，只有这一步漏了条件。
- **结算单可能重复生成**：`createBill` 没有幂等，`breeze_bill` 也没有 (store_id, start_time) 唯一约束。
  定时任务与运营手工触发落在同一天、或进程在「建单」与「推进结算日」之间崩溃后重跑，
  都会给同一周期生成两张结算单 —— 等于给商家结算两次。现在：
  1. `createBill` 先按「店铺 + 周期起点」查重，已有就跳过；
  2. 调度器改成「先条件推进结算日（CAS），抢到的实例才建单」，建单失败再把结算日回滚，
     保证多实例并发时只有一个赢家、失败时下一轮还能补；
  3. `check` / `complete` 也改成按当前状态条件更新。
- **结算单金额计算 NPE**：周期内没有入款或没有退款时，`getOrderBill`/`getRefundBill` 可能返回 null，
  但代码在最后 `CurrencyUtil.sub(orderBill.getBillPrice(), refundBill.getBillPrice())` 直接解引用。
  这正是「没有退款的店铺每月结算失败」的根因，已按 0 处理。

复核后确认已安全的：提货卡兑换（卡行锁 + `BOUND→REDEEMED` 条件更新 + 重复请求返回同一交易）、
提货取消（原兑换流水行锁 + 零金额取消记录幂等）。
### 6.10 礼包领取、自动好评与定时任务（本轮修复）

- **券礼包可以被并发重复领取**：`receiveCouponPackage` 是「查领取标记 → 发券 → 写标记」，
  而 `breeze_member_coupon_sign` 只有主键、没有 (活动 + 会员) 唯一约束。并发两次领取会双双通过检查、
  各发一次礼包，还多消耗一份券库存。现在按「活动 + 会员」加 Redisson 锁。
  （底层发券本身是原子的：`increaseReceivedNum` 带发行量条件。）
- **自动好评会写重复评价**：`addMemberEvaluation` 是「查 comment_status → 写评价 → 改状态」，
  `breeze_member_evaluation` 也没有 `order_item_sn` 唯一约束。用户手点评价与系统自动好评并发时，
  两边都会写一条评价。现在写评价后用 `markCommentFinished`（`eq(comment_status=UNFINISHED)`）
  抢占，抢不到的一方抛 `EVALUATION_DOUBLE_ERROR` 并回滚刚写入的评价。
- **定时任务没有跨实例锁**：`DynamicTaskManager.executeTask` 只有 JVM 内的 `AtomicBoolean`
  (`runningMap`)，集群里每个节点各自持有一份，同一任务会在所有节点同时跑
  （自动收货、自动好评、结算单、统计等都受影响）。现在增加 Redisson 锁 `task:exec:<taskId>`，
  抢不到就跳过（手工触发则提示「正在其他实例执行中」）。
### 6.11 记录在案的低风险项

1. **领券「每人限领」检查是「先 count 再 insert」**：✅ 2026-12-15 已修复——
   `MemberCouponServiceImpl.receiverCoupon` 在事务内先对券模板行 `SELECT ... FOR UPDATE`
   （复用 `CouponMapper.lockCoupon`），把同一券的限领检查、发行量递增加会员券写入串行化；
   见 `MemberCouponReceiveLockTest`。发行量本身仍有原子 SQL 兜底。
2. **活动库存回写 DB 是快照覆盖**：`PromotionGoodsServiceImpl.updatePromotionGoodsStock` 与
   秒杀销量回写都是「按当前 Redis 值覆盖 DB」。并发两笔订单时，后写的可能是较早的快照，
   DB 会短暂偏大；由于扣减以 Redis 为准，不会造成实际超卖，但报表可能不准，下一轮同步会纠正。
3. **拼团「限购数量」只限单笔订单**：`CheckDataRender` 比较的是购物车条目数量，不是该会员在活动内
   的累计购买量——同一个人拆成多笔订单可以超过 limitNum。产品若把它当「每人限购」，
   需要增加按会员统计已购数量的校验（并在下单事务里加锁）。
4. **库存以 Redis 为准**：Redis 丢数据后靠 DB 回填兜底，但「回填窗口内」的并发扣减仍可能读到旧值；
   这是当前架构的既定取舍，不是本轮改动引入的。

---

## 七、数据库约束治理（2026-12-05）

第六节修掉的 16 个并发问题里，**13 个是同一个模式**：`读 → 判断 → 无条件写`。
代码层已经补了条件更新 / 行锁 / 分布式锁，但那只是「让正确的路径不被并发打扰」；
真正的根因是这些业务键在数据库层**没有唯一约束**——任何漏网路径都能静默写出重复行。

### 7.1 新增的唯一约束（`V13__unique_business_keys.sql`）

| 索引 | 表 | 含义 | 重复的后果 |
|---|---|---|---|
| `uk_order_sn` | `breeze_order` | 订单号 | `getBySn` 抛 TooManyResults；支付回调重复记账 |
| `uk_order_item_sn` | `breeze_order_item` | 子订单号 | 库存回退、评价、售后定位错乱 |
| `uk_trade_sn` | `breeze_trade` | 交易号 | 整笔交易被支付两次 |
| `uk_after_sale_sn` | `breeze_after_sale` | 售后单号 | 退款被发起两次 |
| `uk_recharge_sn` | `breeze_recharge` | 充值单号 | 余额被加两次 |
| `uk_bill_store_start` | `breeze_bill` | 店铺 + 结算周期起点 | 同一周期两张结算单 = **结算两次** |

另补 5 个「先查后写」高频查询的非唯一索引（`breeze_member_coupon_sign`、`breeze_member_evaluation`、
`breeze_after_sale`、`breeze_recharge`）。

### 7.2 上线前检查（必须做）

迁移**遇到重复数据会失败**（`SIGNAL 45000`，报错带表名和重复组数）。发布前先在目标库跑只读审计：

```bash
mysql -u<user> -p --default-character-set=utf8mb4 --table <DB> \
  < backend/DB/2026-12-05-unique-business-keys-audit.sql
```

第一条汇总查询的 `dup_groups` **必须全为 0**。不为 0 时按脚本里的「定位重复行」查询确认，
按业务含义合并/作废（订单、结算单、售后都有关联流水，不要直接删），清理后重跑审计。

迁移失败后 `flyway_schema_history` 会留 `success=0` 记录，清理完数据删掉它再重启：

```sql
DELETE FROM flyway_schema_history WHERE version = '13' AND success = 0;
```

细节见 [backend/DB/MIGRATIONS.md](DB/MIGRATIONS.md) 三点六节。

### 7.3 评价表的子订单维度（V14 已补）

`breeze_member_evaluation` 原来只有 `order_no`（订单号），而评价的唯一单位是「子订单」，
数据库无法约束「一个子订单只能评一次」。V14 补上 `order_item_sn` 列：

1. **加列**：`order_item_sn varchar(255) NULL`（历史行允许为空）；
2. **回填**：按 `order_no + goods_id + sku_id` 反查 `breeze_order_item`，
   只在能唯一定位到一个子订单时回填——同订单同商品同规格对应多个子订单时留空，不猜；
3. **唯一索引**：`uk_member_evaluation_order_item_sn`（唯一索引允许多个 NULL，
   历史空值不会互相冲突）。

代码侧：`MemberEvaluation` 增加 `orderItemSn`，构造时显式从 DTO 赋值；
`addMemberEvaluation` 捕获 `DuplicateKeyException` 转成「已评价」。
`comment_status` 条件更新（§6.10）仍是第一道闸，唯一索引是最后一道。

历史重复评价会让 V14 失败：先跑审计脚本的 **2.7** 查询定位并人工清理。
另外记一笔：`SIGNAL ... MESSAGE_TEXT` 上限 **128 字符**，超长会变成
`Data too long for condition item 'MESSAGE_TEXT'`——V13/V14 初版消息都超了，已改短并在
[MIGRATIONS.md](DB/MIGRATIONS.md) 里记下这个坑与 checksum 修复办法。

---

## 八、内容层与守门脚本（2026-12-05 收尾）

### 8.1 自动发券的领取标记防重

`MemberCouponSignServiceImpl.receiveCoupon` 负责「新人赠券 / 自动赠券 / 精准发券」：
先查该会员的领取标记、没有标记的活动才发券、最后批量写标记。这段是「先查后写」，
注册事件与登录事件、MQ 重投同时打进来，同一个会员会把同一批自动券领两次
（`breeze_member_coupon_sign` 按设计不能加唯一索引——周期券要允许过期后重领）。

现在按会员加 Redisson 锁（`coupon:auto:<memberId>`），锁内重新查标记；
锁粒度是会员，不同用户之间不互相排队。

### 8.2 直播开播/结束的状态条件更新

`startLiveRoom` / `endLiveRoom` 原来是「读状态 → 判断 → `updateById`」：
并发点两次会重复建 IM 群、重复推送开播/结束消息、重复切断推流。
现在改成按当前状态条件更新（`ne LIVING` / `eq LIVING`），抢不到就抛既有的业务异常；
结束时的观看人数、评论数一并写进同一条条件更新。

### 8.3 迁移守门脚本（CI）

`backend/scripts/check-db-migrations.mjs` 接入 `ci:precheck`，把「迁移文件怎么改」的约定
从文档变成会失败的检查：文件名/版本唯一、禁止破坏性语句、`SIGNAL MESSAGE_TEXT` ≤128 字符、
新增迁移的 `ADD INDEX`/`ADD COLUMN` 必须查 `information_schema`、新建表必须带 `UNIQUE KEY`。

这条脚本的直接收益：本轮实际踩过一次 `MESSAGE_TEXT` 超长导致错误信息变成
`Data too long for condition item 'MESSAGE_TEXT'`，以后这类问题在提交时就会被拦住。

### 8.4 资金一致性审计脚本

`backend/DB/2026-12-06-money-consistency-audit.sql`（只读）覆盖 9 条硬不变量
（已支付无流水、无明细、单条/累计超退、钱包负余额、分销钱包超发、礼品卡余额越界、
退款超订单实付）+ 3 条对账参考。和业务唯一键审计一起，构成发布前必跑的两份检查。

一个刻意的取舍：**没有做「钱包余额 = 流水汇总」的核对**——`breeze_wallet_log.money` 有符号，
但提现冻结/解冻与余额变动共用 `service_type=WALLET_WITHDRAWAL`，仅凭日志分不出
可用余额与冻结余额，硬凑一个等式只会给出误导性结果。这条写进脚本头部注释了。

### 8.5 运行时回归脚本（`pnpm regression`）

单测能覆盖逻辑，覆盖不了「服务真的能起来」：2026-12-05 的回归里 1030 个测试全绿，
但真正启动服务后整点统计任务报 `ClassCastException`（Redis 里遗留的 fastjson 缓存）。

`scripts/regression.mjs` 把那次手工流程固化下来：预检 MySQL/Redis → 构建一次 →
并行起三套 API → 轮询 `/actuator/health` → 冒烟断言（匿名 200、受保护 403、
白名单移除项 403、匿名店铺详情商户字段为空）→ 观察 120 秒日志扫 `ERROR` → 停服务。
任何断言失败退出码非 0，可直接接 CI 或发布前手工跑。

### 8.6 缓存升级兼容（`@type` → `@class`）

`JacksonRedisSerializer` 补了两条升级期行为：

1. **旧类型标记归一**：把 fastjson 的 `@type` 改写成 `@class` 再走带类型读取，
   白名单校验仍在（不会因为兼容旧格式而放开反序列化面）。
2. **读不出类型按未命中**：没有类型信息的结构化 JSON 不再退化成 Map/List 返回。
   返回形状错误的数据会把问题推到业务侧强转（`ClassCastException`），比缓存未命中更难排查；
   标量（字符串/数字/布尔）仍按普通 JSON 读。

配套：生产升级清单（[MIGRATIONS.md](DB/MIGRATIONS.md) 六节）里加了 Redis 旧 key 的检查与清理步骤。
