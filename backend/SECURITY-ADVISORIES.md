# 安全公告（CVE）处置台账

> 更新时间：2026-11-30
> 背景：用扫描器（Copilot / OSV）对后端依赖做了一轮 CVE 梳理，本文记录**改了什么、还剩什么、为什么留**。

## 一、本轮已修

| 依赖 | 原版本 | 现版本 | 说明 |
|---|---|---|---|
| Spring Boot | 4.0.5 | **4.0.7** | 父 POM 升级 |
| spring-framework | 7.0.8 | **7.0.9** | 覆盖 Boot 管理版本（升级方向） |
| tomcat-embed | 11.0.22 | **11.0.25** | 同上 |
| netty | 4.2.15.Final | **4.2.17.Final** | 同上 |
| log4j2 | 2.25.4 | **2.25.5** | 同上 |
| POI / poi-ooxml | 5.2.3 | **5.4.0** | Excel 导入导出 |
| commons-io | — | **2.18.0** | POI 5.4.0 要求；CVE-2024-47554 在 2.14.0 已修 |
| commons-compress | — | **1.27.1** | poi-ooxml 5.4.0 要求；CVE-2024-25710 / 26308 在 1.26.0 已修 |
| httpclient / httpmime | 4.5.6~4.5.13 | **4.5.14** | 两者统一版本，顺便消除依赖降级 |
| jasypt-spring-boot-starter | 3.0.4 | **3.0.5** | Central 上最新（核心 org.jasypt:jasypt 仍是 1.9.3，见下） |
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
  若支付宝 SDK 升版改用 fastjson2，即可彻底移除。
- **可选加固**：启动时 `ParserConfig.getGlobalInstance().setSafeMode(true)`。
  但这会影响 SDK 内部对 `autoType` 的依赖，属于「未验证的运行时风险」，暂不默认开启。

### 3. jasypt 1.9.3（经 jasypt-spring-boot 3.0.5 引入）—— 保留

- **来源**：`jasypt-spring-boot-starter`，用于解密配置里的 `ENC(...)`；`JasyptUtil` 也直接用它的 PBE 实现。
- **状态**：`org.jasypt:jasypt` 最新就是 1.9.3，上游无修复版本（starter 已升到 3.0.5）。
- **已做的加固**：`JasyptUtil` 显式配置了
  `RandomSaltGenerator` + `RandomIvGenerator`（避免固定盐/固定 IV 这类典型弱点），
  加密口令来自环境变量（`jasypt.encryptor.password`），仓库里不放明文与密钥。
- **处置**：保留；发布时用环境变量注入口令。若要彻底消除依赖，需把 `ENC(...)` 换成
  K8s Secret / 配置中心下发的明文（属于部署方式改造，不在本轮范围）。

### 4. Jackson 2.x（2.21.4）与 Jackson 3.x（tools.jackson 3.1.4）—— 保留

- **来源**：Jackson 3 由 Boot 4 的 `spring-boot-starter-jackson` 管理；
  Jackson 2 由其他依赖（jjwt、部分 SDK）带入，版本由 Boot BOM / 本项目统一。
- **状态**：扫描器给出的「修复版本」在 Maven Central 上尚不存在（2.21.5 / 3.1.5 之类未发布），
  当前 2.21.4 / 3.1.4 已是可获取的最新版本。
- **处置**：保持现状；升级路径是等上游发布后抬版本。因为有降级检查兜底，
  以后只要有人把版本压回更低，CI 会直接失败。

## 三、维护方式

1. 每次动依赖版本后跑：
   ```bash
   node backend/scripts/check-dependency-downgrades.mjs
   ```
   （CI 的 `backend · compile + test` 里已自动执行）
2. 新增/移除排除项时同步更新本文的「已修」与「剩余」两张表；
3. 扫描器报「no upstream fixed release」的条目，不要硬压版本——记录 + 评估可达性 + 加固，
   比把版本号改成一个不存在的版本更安全。
