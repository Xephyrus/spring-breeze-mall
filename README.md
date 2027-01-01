# Spring Breeze Mall

<p align="center"><img src="brand/breeze-logo.png" width="320" alt="Breeze" /></p>

![CI](https://github.com/Xephyrus/spring-breeze-mall/actions/workflows/ci.yml/badge.svg)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-25-007396?logo=openjdk&logoColor=white)](#技术栈)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?logo=springboot&logoColor=white)](#技术栈)
[![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.18.1-2F6F9F)](#技术栈)
[![Vue](https://img.shields.io/badge/Vue-3.5-4FC08D?logo=vuedotjs&logoColor=white)](#技术栈)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.9-3178C6?logo=typescript&logoColor=white)](#技术栈)
[![Vite](https://img.shields.io/badge/Vite-8-646CFF?logo=vite&logoColor=white)](#技术栈)
[![uni-app](https://img.shields.io/badge/uni--app-4.5-2B9939)](#技术栈)
[![MySQL](https://img.shields.io/badge/MySQL-9.7-4479A1?logo=mysql&logoColor=white)](#技术栈)
[![Redis](https://img.shields.io/badge/Redis-8-DC382D?logo=redis&logoColor=white)](#技术栈)
[![pnpm](https://img.shields.io/badge/pnpm-12.23.0-F69220?logo=pnpm&logoColor=white)](#技术栈)

基于 [Lilishop](https://github.com/lilishop/lilishop) 深度二次开发的开源商城系统 monorepo：**Java 后端 + Vue 管理/商家/买家/IM 前端 + uni-app 移动端**。

本仓库在原始项目基础上完成了 **Vue 3 全量迁移、TypeScript 类型化、性能优化与命名规范统一**，
并修复了大量设置读取的空指针、菜单/路由一致性等问题，可直接用于二次开发。

---

## 目录

- [功能概览](#功能概览)
- [技术栈](#技术栈)
- [目录结构](#目录结构)（架构细节见 [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)）
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [Docker（可选）](#docker可选)
- [数据库初始化](#数据库初始化)
- [开发命令](#开发命令)
- [开发规范](#开发规范)
- [文档索引](#文档索引)
- [安全提醒](#安全提醒)
- [许可](#许可)

---

## 功能概览

| 端                     | 说明                                                     | 状态                                                                                                                                              |
| ---------------------- | -------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| **manager** 平台运营端 | 商品、订单、会员、营销、分销、直播、装修、统计、系统设置 | ✅ Vue 3.5 + TS + Vite 8（路由/菜单 kebab 已对齐）                                                                                                |
| **seller** 商家端      | 商家入驻、商品、订单、结算                               | ✅ Vue 3 + TS + Vite 8（SFC 全量 `lang="ts"`；`strict` 完整生效 = `strictTemplates` + `noImplicitAny` + `strictNullChecks`，`LooseValue` 已清零） |
| **buyer** PC 买家端    | 商城前台                                                 | ✅ Vue 3 + TS + Vite 8（SFC 全量 `lang="ts"`；`strict` / `strictTemplates` 生效；`LooseValue` 已清零）                                            |
| **im** 客服端          | 在线客服、实时会话                                       | ✅ Vue 3 + TS + Vite 8 + SCSS（路由 kebab 已对齐；`strict` 生效；`LooseValue` 已清零 —— 214 → 0，`types/loose.ts` 已删除）                        |
| **uniapp** 移动端      | H5 / 小程序 / App                                        | ✅ TS 全量（214 个 SFC + 112 个 `.ts`），构建仍走 HBuilderX                                                                                       |

### 质量门（CI 全绿）

| 端      | `typecheck`                             | `lint`                               | 测试                                                                                                                    |
| ------- | --------------------------------------- | ------------------------------------ | ----------------------------------------------------------------------------------------------------------------------- |
| manager | 0 错误                                  | 0 error / 0 warning（ratchet）       | vitest **184**（filters / axios / 装修 / 直播聊天 / 打印 / 组件 / 售后等）                                              |
| seller  | 0 错误（**strict 全开**）               | 0 error / 0 warning                  | vitest **90**（发货 / 售后 / axios / 规格 / 表单 schema / 组件）                                                        |
| im      | 0 错误                                  | 0 error / 0 warning                  | vitest **34**（date / request / loading）                                                                               |
| buyer   | 0 错误                                  | 0 error / 0 warning                  | vitest **38**（filters / requestError / 主题 / 履约 / 组件）                                                            |
| uniapp  | **0 错误**（原 274）                    | 0 error / 0 warning（原 24，已清零） | **15** 个 node 脚本                                                                                                     |
| shared  | `packages/shared` 由各端 typecheck 覆盖 | —                                    | vitest **103**（sanitize / validators / http / regexp / money / privacy / 装修行规范化 / 组件）                         |
| backend | —                                       | —                                    | **1805**（framework 1599 + manager-api 106 + buyer-api 75 + im-api 25；27 例默认跳过/条件启用；另有 `architecture-tests` 24 例，见 `backend/TEST-DEBT.md`） |

前端 Vitest 合计约 **449** 例（四端 + shared），明细见 [`apps/TESTING.md`](apps/TESTING.md)。

函数长度闸门（`scripts/check-fn-length.mjs`，已接入 `ci:precheck`）四端 **100+ 行函数预算均为 0**；
拆法与算法回归案例见 [`docs/code-style.md`](docs/code-style.md) §七–§九。

### 类型严格度（前端）

| 端      | `strict`           | `strictTemplates` | 类型兜底（`LooseValue` / `LooseRecord` / `[key: string]: any` / `: any` / `as any`）                                                                         | 严格模式探针错误 |
| ------- | ------------------ | ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ | ---------------- |
| seller  | 完整（无降级开关） | ✅                | **0**（`[key: string]: any` / `: any` / `as any` 全为 0）                                                                                                    | **0**            |
| buyer   | 完整（无降级开关） | ✅                | **0**                                                                                                                                                        | **0**            |
| manager | 完整               | ✅                | `LooseValue` 23 + `LooseRecord` 35（均为后端 DTO / 装修 JSON 边界）；`VoRow` 59 属 api 边界；`: any` / `as any` / `[key: string]: any` / `asDict` 全为 **0** | —                |
| im      | 完整               | ✅                | **0**（`LooseValue` 214→0，`types/loose.ts` 已删除；`vue-augment` 已清零）                                                                                   | —                |

**seller 与 im 两端已无任何万能类型**（`LooseValue` / `LooseRecord` / `VoRow` / `asDict` /
`[key: string]: any` / `: any` / `as any` 全部为 0）；`vue-augment` 的组件事件全局声明已删除
（只留原生 DOM 事件，带真实 `Event` 子类型）、`strict` / `strictNullChecks` /
`strictTemplates` 全部生效。buyer 把 49 个领域 VO 与 `VoRow` 的 `[key: string]: any` 换成 `unknown`，
并把 15 处 `as unknown as Query` 通过修正 API 签名清零。

口径是**业务类型必须有形状；后端下发的整套 DTO / 页面 JSON 允许宽；「宽」只允许 `unknown`，不允许 `any`**。
`scripts/check-loose-value-budget.mjs` 已接入 `ci:precheck`，按**7 种写法 × 4 个端 = 28 条基线**
逐条检查，且**只降不升**（实际值低于基线也会失败，强制收紧）。

完整口径、三类边界的判定标准、**已主动回退的尝试及原因**见
[`docs/type-governance.md`](docs/type-governance.md)；分端改造记录见
[`apps/seller/docs/type-debt.md`](apps/seller/docs/type-debt.md)、
[`apps/buyer/docs/type-debt.md`](apps/buyer/docs/type-debt.md)。

### 命名规范（前端 + WS 协议）

代码层**一律 camelCase**，不允许 `index_name` / `talk_type` 这类下划线标识符。
五个前端应用的命名基线（`scripts/check-naming.mjs`，已接入 `ci:precheck`，只降不升）**全部为 0**：

| 端      | 治理前 |  现在 |
| ------- | -----: | ----: |
| im      |    269 | **0** |
| manager |     28 | **0** |
| seller  |     13 | **0** |
| buyer   |      1 | **0** |
| uniapp  |     22 | **0** |

保留原键名的只有四类「改了要动别人东西」的契约：会落库的装修页 JSON / 表单设计器 schema、
MinIO 设置键、TinyMCE 配置项、第三方支付协议字段 —— 逐键登记在白名单里。
WebSocket 入站协议同步改为驼峰规范形态，后端 `MessageOperation` 用 `@JsonAlias`
保留旧的下划线写法，老客户端不受影响。

规则、例外清单、操作约定见 [`docs/naming-convention.md`](docs/naming-convention.md)。

### 目录与文件规范（前端）

**文件名与目录名一律 kebab-case；全局样式只在 `src/styles/`。**

| 端      | 非 kebab 文件 | 非 kebab 目录 | 样式归置违规 |
| ------- | ------------: | ------------: | -----------: |
| manager |             0 |             0 |            0 |
| seller  |    35 → **0** |             0 |    3 → **0** |
| buyer   |    11 → **0** |             0 |            0 |
| im      |             0 |             0 |    7 → **0** |
| uniapp  |   111（冻结） |     7（冻结） |   23（冻结） |

- 四端的全局样式统一在 `src/styles/`（buyer 从 `assets/styles/`、im 从 `assets/css/` 迁入）
- 页面/组件私有样式与组件同名同目录；目录级共享 partial 统一叫 `shared.scss`
- seller 的 32 个 `tpl_*.vue` → `tpl-*.vue`；**装修 JSON 里的 `type: "tpl_banner"` 不动**（落库契约）
- uniapp 因页面路径写在 `pages.json`（130 条）本轮冻结，闸门守住不新增

`scripts/check-file-naming.mjs` 已接入 `ci:precheck`，三条规则各一条只降不升的基线。
规则、例外清单、**治理时踩过的坑**（Windows 目录 rename、vite scss 注入路径、相对路径替换顺序）
见 [`docs/project-layout.md`](docs/project-layout.md)。
---

## 技术栈

| 层             | 选型                                                                                                       |
| -------------- | ---------------------------------------------------------------------------------------------------------- |
| 后端           | JDK 25 · Spring Boot 4.2.1 · MyBatis-Plus 3.5.18.1 · Maven（`backend/mvnw`）                              |
| 前端（五个端） | Vue 3.5 · TypeScript 5.9 · Vite 8 · **统一 SCSS**（无 Less）；manager / seller / im 使用 Element Plus 2.14 |
| 移动端         | uni-app 4.5 · uview-plus（**构建走 HBuilderX**，仓库不引 `@dcloudio/vite-plugin-uni`）                     |
| 包管理         | pnpm **12.23.0**（`packageManager` 固定；workspace + catalog）                                             |
| 中间件         | MySQL 9.7 · Redis 8（Elasticsearch 已退役，商品检索走 MySQL）                                              |
| 富文本         | TinyMCE 6.4.2（**MIT**）                                                                                   |

> 五个前端的 `vue-tsc` 均为 **0 错误**，`eslint` 全部 **0 error / 0 warning**（各端都是 `--max-warnings 0`，不再是 ratchet）。

### 后端工具链与依赖治理（2027-01 现状）

- **JSON**：业务统一使用 `JsonUtil`（Jackson 3），禁止业务模块直接依赖 Gson、fastjson、fastjson2；支付宝 SDK 所需的 Fastjson2 兼容层只存在于 `alipay-sdk-bridge`（optional + shade），`framework` / `*-api` 的依赖树不再展开。Gson 仅由腾讯云 SDK 传递，不允许业务 import。
- **HTTP**：出站统一使用 `HttpClientUtils`（Apache HttpClient），覆盖 JSON、form、multipart、原始字节与 Content-Type 响应；非 2xx、IO、超时均显式失败，异常信息不携带完整 URL 查询串。业务禁止 `HttpURLConnection` / 直接依赖 Apache HttpClient；支付 `AbstractHttpDelegate` 的 JDK HttpClient 是唯一保留例外。
- **工具与加密**：Hutool、commons-lang3、Guava、commons-codec、xk-time、UserAgentUtils、org.json、Jodd 的业务 import 已清零；字符串/集合/日期/摘要/加密/Excel/二维码分别使用 `Strings`、`CollUtils`、`DateUtil`、`Digests`、`Cryptos`、`cn.breeze.common.excel`、`QrCodeKit`。BouncyCastle 仅作为 SDK 运行时依赖保留，业务代码不 import；`dom4j` 2.1.3 为支付宝 SDK 服务窗 Schema 兼容保留。
- **守门**：`architecture-tests` 通过 ArchUnit 硬规则约束上述边界；`backend/scripts/check-json-deps.mjs` 校验 fastjson 只存在于 bridge；细节见 [后端代码规范](backend/CODE-STYLE.md) 与 [升级记录](backend/UPGRADE-NOTES.md)。

---

## 目录结构

```text
spring-breeze-mall/
├── apps/
│   ├── manager/          # 平台运营端（Vue 3 + TS + Vite 8 + Element Plus）
│   ├── seller/           # 商家端（Vite 8 + TS）
│   ├── buyer/            # PC 买家端（Vue 3 + TS + Vite 8）
│   ├── im/               # IM 客服端（Vite 8 + TS + SCSS）
│   └── uniapp/           # 移动端（uni-app）
├── backend/
│   ├── framework/        # 公共框架（业务核心；商家能力也在此）
│   ├── alipay-sdk-bridge/ # 支付宝 SDK Fastjson2 兼容层隔离
│   ├── architecture-tests/ # ArchUnit 架构与依赖守门
│   ├── manager-api/      # 运营端 + 商家端 API（:8887）
│   ├── buyer-api/        # 买家端 API
│   ├── im-api/           # IM API
│   ├── config/           # 外部配置目录（本地默认 127.0.0.1；dev 导入 local-secrets.yml）
│   ├── scripts/          # 依赖/安全/迁移门禁脚本
│   └── DB/               # 增量 SQL / 种子数据 / 文档（Flyway 说明见 MIGRATIONS.md）
├── docker/               # 可选中间件（mysql / redis；ES 服务已注释）与初始化 SQL
├── docs/                 # 架构 / API 约定 / 命名与类型治理等（见文档索引）
├── packages/shared/      # 跨端共享：类型 / money / privacy / regexp / 组件 / list-search、text-clamp 样式 / 单测
├── scripts/              # 仓库根脚本（ci:precheck、backend-mvnw.mjs、dev-all-apis.mjs 等）
└── pnpm-workspace.yaml
```

---

## 环境要求

| 组件    | 版本                                                            |
| ------- | --------------------------------------------------------------- |
| JDK     | **25**（已验证 Temurin 25）                                     |
| Node.js | **>= 24**                                                       |
| pnpm    | **12.23.0**（`packageManager` / CI `pnpm/action-setup` 已固定） |
| MySQL   | **9.7.x**（不要使用已移除的 `mysql_native_password`）           |
| Redis   | **8.x**                                                         |
| Maven   | 通过 `backend/mvnw`，无需全局安装                               |

---

## 快速开始

```bash
# 0. 本机中间件（开发默认全部连 127.0.0.1，不再依赖旧集群地址）
#    MySQL :3306 / Redis :6379（本机 Redis 默认无密码）
#    数据库密码写在 gitignore 的 backend/local-secrets.yml（勿提交）

# 1. 安装前端依赖
corepack enable
corepack prepare pnpm@12.23.0 --activate
pnpm install

# 2. 启动前端（默认端口见下表）
pnpm dev:manager   # http://localhost:10003
pnpm dev:seller    # http://localhost:10002
pnpm dev:buyer     # http://localhost:10000
pnpm dev:im        # http://localhost:8000
# 或一次启动全部：pnpm dev:all-ui

# 3. 启动后端（务必从仓库根用 pnpm 脚本；默认 profile=dev）
pnpm backend:install     # 首次 / 改过 framework 后：install 到本地仓库，供 IDE 解析
pnpm dev:api             # 推荐：一次并行起 manager/buyer/im（先统一 install，再分别 spring-boot:run）
# 或单独起：
# pnpm dev:manager-api   # :8887（会执行 Flyway）
# pnpm dev:buyer-api     # :8888
# pnpm dev:im-api        # :8885
# pnpm dev:api --stop    # 按端口清理残留 Java（关窗口强杀后用）
```

后端就绪判断：`GET http://localhost:8887/manager/live/room/page` 返回 401/403 即为已启动。
三个 API 均默认连本机 MySQL/Redis；生产走 `prod` profile + 环境变量。

> **`pnpm dev:api` 依赖父 POM 的 `flatten-maven-plugin`**：install 进本地仓库的 pom
> 会把 `${revision}` 写成真实版本，于是三个模块可以**不带 `-am`** 并行 `spring-boot:run`，
> 避免各自编译抢写 `framework/target`。细节见 [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)。

> **不要**在 VS Code / IDEA Maven 视图里单独点 `manager-api → spring-boot → run`：
> 会用 `-f manager-api/pom.xml` 脱离 reactor，`${revision}` / `framework` 解析失败。
> 应用进程的 JDK 25 参数（`--enable-native-access=ALL-UNNAMED`、
> `--sun-misc-unsafe-memory-access=allow`）已写在父 POM `spring-boot.run.jvmArguments`；
> 业务模块不直接依赖 fastjson / fastjson2：支付宝所需的 Fastjson2 兼容层只在
> `alipay-sdk-bridge` 内以 optional + shade 存在，业务依赖树不会展开。这两项参数
> 主要服务其它库在 JDK 25 上的兼容。
> `.mvn/jvm.config` 只作用于 Maven 自身。

## Docker（可选）

本地开发**不需要** Docker，直接用本机 MySQL / Redis 即可。若要用容器起中间件：

```bash
cd docker
docker compose up -d
```

> `docker-compose.yml` 里的 Redis 带 `requirepass=breeze`，与本机无密码 Redis 不同；
> 启用 Docker Redis 时请同步改各 `*-api` / `backend/config` 下的 `application-dev.yml` Redis 密码。

### docker-compose 二进制（仓库未包含）

`docker/init/docker-compose/` 预期存放 **docker-compose v2 单文件二进制**（约 52 MB），
为避免仓库膨胀，该文件**未纳入版本控制**（已在 `.gitignore` 中）。

如果所在环境没有 `docker compose` 插件（老版本 Docker / 离线环境），按需下载：

```bash
# Linux x86_64
mkdir -p docker/init/docker-compose
curl -fsSL -o docker/init/docker-compose/docker-compose-linux-x86_64 \
  https://github.com/docker/compose/releases/latest/download/docker-compose-linux-x86_64
chmod +x docker/init/docker-compose/docker-compose-linux-x86_64

# 使用
./docker/init/docker-compose/docker-compose-linux-x86_64 version
```

Windows / macOS 建议直接安装 Docker Desktop（自带 compose 插件），无需该二进制。

### MySQL 初始化脚本挂载

`./docker/init/mysql` 会挂载到容器的 `/docker-entrypoint-initdb.d`，
容器首次启动只导入 `breeze.sql`；`patches/` 是历史手工补丁参考，
2026-12-15 起不再由 `999_apply_patches.sh` 自动执行。

---

## 数据库初始化

> **开发期品牌切换说明：** 本版本数据库名由 `lilishop` 改为 `breeze`，表前缀由 `li_`
> 改为 `breeze_`，开发/测试默认密码同步改为 `breeze`。旧本地库不兼容，必须重新初始化：
> 请删除旧的 `lilishop` 数据库，或执行 `docker compose down -v` 后重建数据卷；不要直接复用旧库。
> 生产环境尚未部署，因此可直接按新的 `breeze.sql` / Flyway 空库启动流程初始化。

### 方式一：什么都不导，直接起后端（推荐）

```bash
cd backend && ./mvnw -pl manager-api -am spring-boot:run -Dspring-boot.run.profiles=dev
```

`manager-api` 启动时 Flyway 会**把库从零建起来**：V1 建 189 张表 → V2 灌种子数据 →
V3 建索引 → V4 补默认值 → V5–V9 拼团/砍价去拼音（枚举值、表名、列名、菜单路径与残留），
空库实测约 **8 秒**。只要目标库是空库（或者不存在，先
`CREATE DATABASE breeze DEFAULT CHARACTER SET utf8mb4;`），不需要手工导任何 SQL。

用本版本 `breeze.sql` 手工导过的库也一样：Flyway 会把当前状态记成 baseline v2，
跳过建表和灌数据，只补跑后面的增量迁移（含 V5–V9）。

> V5 / V8 曾因列名写错导致 `success=0` 卡死启动；V9 补齐菜单 `name`/`permission`/尾段拼音
> 与 `breeze_store_menu`。详见 [`backend/DB/MIGRATIONS.md`](backend/DB/MIGRATIONS.md)。

### 方式二：手工导入（不走 Flyway 的兜底路径）

```bash
# 1. 建库
CREATE DATABASE breeze DEFAULT CHARACTER SET utf8mb4;

# 2. 导入初始化 SQL（容器首次启动也会自动执行这一份）
mysql -u root -p breeze < docker/init/mysql/breeze.sql   # 约 8 MB

# 3. 启动后端，让 Flyway 以 V2 baseline 补跑 V3–V22（历史补丁不再自动执行，见下）
```

> `docker/init/mysql/breeze.sql` 与 Flyway 的 `V1__baseline_schema.sql` +
> `V2__seed_data.sql` 是同一份内容的两种形态（后者由前者拆出）。两条路径二选一即可，
> 都用也不会重复建表或重复插数据（Flyway 对已有库会 baseline 跳过）。

### 增量补丁与旧补丁对账（2026-12-15）

> **2026-12-02 起，建库 + 结构变更全部由 Flyway 接管。**
> V1–V22 都在 `backend/framework/src/main/resources/db/migration/`。

- **全新空库**：启动即由 Flyway 跑 V1–V22（V1 建表、V2 种子、其余增量/数据修复）。
- **手工导入 `breeze.sql`**：这是当前基线 dump（已包含历史补丁的最终效果）；应用启动时
  Flyway 会以 V2 为 baseline，补跑 V3–V22。
- **旧 `patches/` 不再自动执行**：对账确认 24 个历史补丁的效果已包含在当前 `breeze.sql`
  与 Flyway 迁移中；但 `2026-07-23-distribution-v2.sql` 等并不满足「基表不存在也安全」，
  在空 compose 初始化（脚本排在 `breeze.sql` 之前）会报 `ERROR 1146`。因此
  `999_apply_patches.sh` 已改为只打印说明，不再循环执行 SQL。补丁文件保留供存量库手工参考。
- **对账实测**：两条路径各 193 张业务表，`mysqldump --no-data` 哈希完全一致；`CHECKSUM TABLE`
  193 张中 189 张一致，其余 4 张只差迁移执行时刻写入的审计时间戳（行数均一致）。
  详细方法和结果见 [`backend/DB/PATCH-RECONCILIATION.md`](backend/DB/PATCH-RECONCILIATION.md)。
- 旧的菜单 kebab 手工补丁已由 V22 覆盖，热表索引已由 V3 覆盖；新环境不需要再按旧表逐项执行。

测试数据（可选）：

```bash
mysql -u root -p breeze < backend/DB/test-data-order.sql
```

详见 `backend/DB/TEST-DATA.md`。

---

## 开发命令

各端质量门（与 CI 一致）：

```bash
# manager（vue-tsc + eslint + 构建）
corepack pnpm --filter @spring-breeze/manager typecheck
corepack pnpm --filter @spring-breeze/manager lint
corepack pnpm --filter @spring-breeze/manager build

# seller / im / buyer：把 manager 换成对应名字即可（同样三条）
corepack pnpm --filter @spring-breeze/seller typecheck
corepack pnpm --filter @spring-breeze/im lint
corepack pnpm --filter @spring-breeze/buyer build

# uniapp：类型检查 + lint + 16 个 node 脚本测试（构建需 HBuilderX）
corepack pnpm --filter @spring-breeze/uniapp typecheck
corepack pnpm --filter @spring-breeze/uniapp lint
corepack pnpm --filter @spring-breeze/uniapp test

# 四个 web 端 + shared 的 Vitest（与 CI Test 步骤一致）
corepack pnpm --filter @spring-breeze/manager test
corepack pnpm --filter @spring-breeze/seller test
corepack pnpm --filter @spring-breeze/im test
corepack pnpm --filter @spring-breeze/buyer test
corepack pnpm test:shared
```

> uniapp 的 H5 / 小程序 / App 产物**只能由 HBuilderX 生成**：仓库刻意不装
> `@dcloudio/vite-plugin-uni`（会与 HBuilderX 内置 Vue 运行时冲突），
> 所以 CI 里只跑上面三条静态门禁。三端人工冒烟见
> [`apps/uniapp/SMOKE-UNIAPP.md`](apps/uniapp/SMOKE-UNIAPP.md)。

> 构建大项目时如果遇到 `Zone Allocation failed`（内存不足），用
> `node --max-old-space-size=3072 node_modules/vite/bin/vite.js build`。

后端（在仓库根目录，需本机 Redis `127.0.0.1:6379`）：

```bash
pnpm backend:install      # 首次 / 改过 framework 后：装到本地仓库，供 IDE 解析
pnpm dev:api              # 并行启动三个 API（manager :8887 / buyer :8888 / im :8885）
pnpm dev:api --only buyer-api   # 只起指定模块（逗号分隔）
pnpm dev:api --stop       # 清理占用 8887/8888/8885 的残留进程
pnpm dev:manager-api      # 单进程：运营端 API（仍带 -am，适合只改一处时）
pnpm dev:buyer-api
pnpm dev:im-api
pnpm backend:package      # 打包（跳过测试）
pnpm regression           # 一键回归：起三套 + 冒烟断言 + 观察定时任务 + 收工
pnpm format:java          # 格式化「相对 origin/main 改过」的 Java 文件（spotless + palantir）
pnpm format:java:check    # 只检查不写回（CI 用）
pnpm arch:java            # 架构规则（ArchUnit，冻结存量、只拦新增）
pnpm quality:java         # PMD/SpotBugs/JaCoCo 报告 + 基线预算校验（只拦增量）
pnpm quality:java:baseline # 修完存量后重新冻结质量基线
```

`pnpm regression` 是「单测全绿但服务起不来」这类问题的兜底（2026-12-05 就靠它发现
Redis 里遗留的 fastjson 缓存让整点统计任务报 ClassCastException）。它做四件事：

1. 预检 MySQL `3306` / Redis `6379`，不通直接失败（不静默跳过）；
2. 构建一次后并行起三套 API，轮询 `/actuator/health` 等就绪；
3. 冒烟断言：匿名接口 200、受保护接口 403、已移出白名单的接口 403、匿名店铺详情商户字段为空；
4. 观察窗口（默认 120 秒，覆盖每分钟/每十分钟/整点任务）后扫日志 `ERROR`，有则失败。

常用参数：`--only buyer-api`、`--watch=0`（不观察）、`--no-start`（只对已在跑的服务冒烟）、
`--keep`（跑完保留服务）。日志在 `.regression/<module>.log`，已 gitignore。

也可直接进 `backend/` 用 `./mvnw`（Windows：`mvnw.cmd`）。不要在 IDE Maven 视图里单独点子模块的 `spring-boot:run`，会解不开 `${revision}`（未 flatten 时）。

---

## 开发规范

| 项                 | 规范                                                                         |
| ------------------ | ---------------------------------------------------------------------------- |
| 文件命名           | **kebab-case**（`use-table.ts`、`live-chat-panel.vue`），禁止驼峰/下划线混用 |
| 路由 path/name     | **kebab-case**（`/pc-floor`、`order-list`）                                  |
| 菜单 `front_route` | 视图文件路径，kebab-case（`member/list/index`）                              |
| 类型               | 严格模式；api 返回类型见 `apps/manager/VO-CONTRACTS.md`                      |
| 函数长度           | 单函数 >100 行拦；存量已清零（`check-fn-length.mjs`，棘轮只降不升）          |
| Lint               | 告警数只减不增（`package.json` 里的 `--max-warnings`）                       |
| 依赖版本           | **多端共用的包一律写 `catalog:`**，版本只在 `pnpm-workspace.yaml` 维护一处   |

### 依赖版本：只用 catalog，别在各应用里写死

pnpm workspace 的 `catalog` 是**唯一版本源**（`pnpm-workspace.yaml` 的 `catalog:` 段）。
四个 web 应用（manager / seller / im / buyer）共用同一批基础库，写死版本会立刻产生
「同一个包装两份」——踩过一次：`buyer` 把 `element-plus` 写成 `^2.14.1`，其余写 `catalog:`
（2.14.8），结果 `node_modules` 里装了两份 **83.7 MB**。

**新增共享依赖的正确做法：**

1. 在 `pnpm-workspace.yaml` 的 `catalog:` 里加一行（版本）；
2. 各应用 `package.json` 写 `"包名": "catalog:"`；
3. `pnpm install`（lockfile 会同步）。

**只有单端用**的包（如 manager 的 `vue-i18n`、im 的 `vue-prism-editor`）直接写版本即可。

**版本一致性自查：**

```bash
pnpm why <包名>          # 期望 "Found 1 version"
ls node_modules/.pnpm | grep '^<包名>@'   # 期望只有一行
```

**清理未使用依赖前先确认真没用到**（这三种写法都要查）：

```bash
# 静态导入
grep -rn "from ['\"]包名" apps/*/src
# 动态导入
grep -rn "import(['\"]包名" apps/*/src
# 仅类型/声明引用
grep -rn "declare module ['\"]包名" apps/*/src
```

> 试过被 grep 骗的坑：`xss` 在 manager 里 14 处命中全是 `xss_sanitization` 字段名、
> `swiper` 在 seller 里 9 处命中全是 `.swiper` 这个 CSS 类名 —— 都不是真的依赖引用。

**注意 pnpm 的「幽灵依赖」**：`shamefullyHoist: true` 让未声明的包也能被解析。
删掉某个依赖后，曾经靠它被提升上来的包会消失，暴露别人的未声明依赖。真实例子：
清掉 `patch-package` 后 `im` 构建报 `Cannot find module 'fast-glob'` ——
`vite-plugin-svg-icons@2.0.1` 用了 `fast-glob` 却没声明，最后把 `fast-glob` 显式加进 `im`
的 `devDependencies` 才修复。**删依赖后一定要跑一遍四个应用的 `build`。**

**一次性统一过的「跨大版本漂移」**（2026-11-29，均已验证 typecheck + build）：

| 包                        | 统一前                            | 统一到                                                                        | 依据                                                                                              |
| ------------------------- | --------------------------------- | ----------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- |
| `js-cookie`               | manager 3.x、seller/buyer 2.x     | `^3.0.8`                                                                      | 三端只用 `set/get/remove`，无 v2 专有用法                                                         |
| `uuid`                    | manager 11.x、seller/buyer 8.x    | `^11.1.0`                                                                     | 三端都只 `import { v4 }`；v9+ 是 ESM-only，四个应用都是 Vite，无影响                              |
| `@amap/amap-jsapi-loader` | manager 1.0.1、seller/buyer 0.0.7 | `^1.0.1`                                                                      | 三端 `AMapLoader.load({key,version,plugins})` 完全同构                                            |
| eslint 工具链             | 各端写法不一                      | `eslint ^9.39.4` / `eslint-plugin-vue ^10.12.1` / `vue-eslint-parser ^10.4.2` | 取「已安装且已通过 lint」的版本，解析结果不变                                                     |
| `@eslint/js`              | manager 9.x、seller/uniapp 10.x   | `^10.0.1`                                                                     | 10.x 的 `recommended` 新增 `no-useless-assignment`，先升到 10 再逐个修掉这 10 处（见下）          |
| `@antv/g2`                | manager 4.2.x、seller 4.1.x       | `^4.2.10`                                                                     | 两端都是 `await import("@antv/g2")` 后用 `Chart`，4.x 内 API 稳定                                 |
| `@tencentcloud/chat`      | manager 3.6.x、uniapp 3.5.x       | `^3.6.6`                                                                      | 两端都 `import TencentCloudChat from "@tencentcloud/chat"` 后 `createSDKInstance`，3.x minor 兼容 |
| `hls.js`                  | manager 1.7.x、uniapp 1.6.x       | `^1.7.4`                                                                      | uniapp 侧只在 H5 分支用（条件编译），1.x 兼容                                                     |

### `@eslint/js` 升到 10：顺带修掉 10 处死赋值

`@eslint/js@10` 的 `js.configs.recommended` 新增了 `no-useless-assignment`
（「赋了初值但后续语句永远用不到」），一升就在 manager / im 各爆 5 条 error。
没有加 `eslint-disable`，而是逐条改掉：

| 位置                                                    | 原写法                                                     | 改成                                 |
| ------------------------------------------------------- | ---------------------------------------------------------- | ------------------------------------ |
| `manager/src/utils/index.ts`                            | `let str = null` 后只在 JSON 分支赋值                      | 把 `str` 收进分支内 `const`          |
| `manager/src/views/live/list.vue`                       | `try{ok=…}catch{ok=false}`                                 | `catch` 里不赋值（沿用初始 `false`） |
| `manager/src/views/live/components/live-chat-panel.vue` | `catch{userInfo={}}` 与初值重复                            | `catch` 里不赋值                     |
| `manager/src/views/live/composables/use-chat.ts`        | `let messageText=""` / `let username=""`，所有分支都会赋值 | 去掉初值，声明为 `let x: string`     |
| `im/src/utils/functions.ts`                             | `let tmp = 0` 后 do-while 首轮必赋值                       | `let tmp: number`                    |
| `im/src/utils/date.ts`                                  | `let ret = ""`，所有分支都会赋值                           | `let ret: string`                    |
| `im/src/utils/editor.ts`                                | `let pasteText = ""`，两分支都会赋值                       | `let pasteText: string`              |
| `im/src/plugins/recorder/recorder.ts`                   | 11 个 case 的 switch，每个都赋值                           | 改成「错误码 → 文案」查表            |

> `im/src/components/chat/message/audio-message.vue` 那条不只是死赋值：原代码用
> `10 > theTime > 0` 判断补零，JS 里等价于 `(10 > theTime) > 0`，**恒为 true** ——
> 15 秒会显示成 `0:015`，60 秒会显示成 `0:060`。改规则时顺带按总秒数重算，
> 现在 15s → `00:15`、60s → `01:00`、1h → `1:00:00`。

**教训**：升级 lint 规则集时，新规则报的 error 往往就是真实的小 bug
（这次 10 条里有 1 条是显示错误）。**先读代码判断，再决定是改代码还是调整规则**，
不要一上来就 `eslint-disable`。

> 统一 eslint 工具链时踩到的坑：`im` 的 `eslint.config.js` 里 `import js from "@eslint/js"`，
> 但 `package.json` 没声明它 —— 又一个靠 `shamefullyHoist` 存活的幽灵依赖。
> 已显式补进 `im` 的 `devDependencies`（和 `fast-glob` 同一类问题）。

**overrides 只用来解冲突**（`pnpm-workspace.yaml` 的 `overrides:`），不要用它强行统一业务库；
当前只 override 了 `minimatch`、`webpack` 等工具链包。

### Windows 文件系统大小写不敏感 —— 三个必知的坑

本项目在 Windows 上开发、在 Linux 上跑 CI。这个差异踩过两次，每次都表现为「本地全绿、CI 全红」：

#### 坑 1：只改大小写的重命名，git 可能压根不知道

```powershell
# 看似成功：工作区变成 app.vue
Rename-Item App.vue app.vue
```

但 `git status` 是干净的 —— **索引里仍然是 `App.vue`**。提交后 Linux 上 checkout 出来是 `App.vue`，
而代码里的 `import App from './app.vue'` 就解析失败了。

正确做法（二选一）：

```powershell
# A. 用 git mv（git 会感知改名）
git mv -f App.vue app.vue

# B. 两步改名，让 git 先看到删除再看到新增
cmd /c "ren App.vue app.tmp.vue"
cmd /c "ren app.tmp.vue app.vue"
git add -A
```

> 注意：`Rename-Item App.vue app.vue`（直接改大小写）在 PowerShell 里会报
> “无法重命名，因为它代表的是路径或设备名称”，而 `Rename-Item` 的中间名也可能被
> 大小写不敏感地解析到原文件。**用 `cmd /c ren` 两步改名最稳**。

如果已经改坏了（工作区是新名、索引还是旧名）：

```powershell
git update-index --force-remove App.vue   # 旧名
git add app.vue                           # 新名
```

验证方式**不要用 `Test-Path`**（Windows 上大小写不敏感，永远返回 true），要看索引：

```powershell
git ls-files apps/seller/src | Select-String -Pattern '^apps/seller/src/(app|App)\.vue$'
# 期望输出 app.vue
```

#### 坑 2：本地 typecheck / build 通过 ≠ CI 通过

Windows 上 `./app.vue` 能解析到 `App.vue`，`vue-tsc` 和 Vite 都不报错；
Linux 上同一个 import 直接 `Could not resolve`。

所以**改完文件名不要只跑本地门禁就收工**，至少跑一次：

```powershell
corepack pnpm ci:precheck      # 或 node scripts/check-case-sensitivity.mjs
```

#### 坑 3：诊断 CI 时日志可能拿不到

公开仓库的 Actions 日志接口也要鉴权（匿名取 403）。本仓库的做法是把失败明细写成
`::error::` 注解 —— 在 Summary 页的 **Annotations** 区域**无需登录即可看到**，
`ci.yml` 的 `precheck` job 就是这么做的。

#### 现有的自动防线

`ci.yml` 的 `precheck` job（每个 push / PR 都跑）会检查以下几类问题：

| 检查                    | 抓的是什么                                                                                                                                    |
| ----------------------- | --------------------------------------------------------------------------------------------------------------------------------------------- |
| import 大小写一致性     | 代码里 `./app.vue` vs 磁盘 `App.vue`；实现上**逐段 readdir + 精确名比对**（不能用 `fs.existsSync`，它在 Windows 上大小写不敏感）              |
| git 索引漂移            | 索引里 `App.vue`、工作区里 `app.vue` 这种「改名没进 git」的情况                                                                               |
| 凭据扫描                | 微信 AppID/AppSecret、云 AccessKey、私钥块（`scripts/check-secrets.mjs`）                                                                     |
| 标签选择器              | `<style>` 里的 `span/div/page` 等标签选择器（小程序端会失效，见 `MIGRATION-UNIAPP.md` 第十四节）                                              |
| vendor 补丁在位         | `js_sdk/`、`uni_modules/`、`uview-plus` 的补丁是否还在（重装依赖会被覆盖）                                                                    |
| 依赖版本一致            | catalog 里的包是否都写成 `catalog:`、多端版本是否漂移（`scripts/check-dep-versions.mjs`）                                                     |
| globalProperties 白名单 | seller 的全局属性已从 19 项收敛到 4 项（请求 / store / md5 / 主题色改为显式 import）；`scripts/check-global-properties.mjs` 拦住新增          |
| v-html 清洗             | 四个 web 应用的模板里，`v-html` 是否都写成 `$sanitizeHtml(...)`（`scripts/check-v-html-sanitize.mjs`），防止新写的裸 `v-html` 重新打开 XSS 面 |

任一条命中就 `exit 1`，并在 Annotations 里列出「哪个文件第几行、期望什么、实际是什么」。

> 这类问题在改文件名（尤其 kebab 化）后最容易出现，历史上两次「本地全绿、CI 全红」都是它。
> 命名改造的完整记录与例外（`*.d.ts`、语言包、第三方压缩库）见
> [`apps/manager/NAMING-CONVENTIONS.md`](apps/manager/NAMING-CONVENTIONS.md)。

---

## 后端运维约定（2026-11 增补）

| 项           | 约定                                                                                                                                                                            |
| ------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 优雅停机     | 三个服务 `server.shutdown: graceful`：收到 SIGTERM 后停止接收新请求，等在途请求跑完再退出（Spring 默认单阶段超时 30s）。容器/K8s 部署时配 `terminationGracePeriodSeconds >= 30` |
| 上传类型校验 | 上传接口除了看 `Content-Type`，还会读文件头做魔数校验（`FileMagicValidator`）；分组路径经 `UploadPathSanitizer` 拒绝 `..` 穿越                                                  |
| 收银台归属   | `tradeDetail` / `pay` / `result` **必须登录**；仅渠道 `notify`/`callback` 匿名。业务侧 `CashierMemberGuard` 校验单据 `memberId`，防按 SN 匿名/越权读金额与明细                  |
| 短信限流     | IP：`@LimitPoint` 每分钟 1 次；手机号：Redis `SMS_SEND_RATE` 60 秒 1 条；正式环境日志不打印验证码                                                                               |
| CORS         | 白名单见 `breeze.cors.allowed-origin-patterns`；生产用 `BREEZE_CORS_ALLOWED_ORIGINS` 覆盖，配 `*` 会启动失败                                                                        |
| 生产密钥     | `*-api` 的 `application-prod.yml` **无仓库内默认口令**：必填 `BREEZE_JWT_SECRET` / `BREEZE_REDIS_PASSWORD` / `BREEZE_DB_PASSWORD`，缺一启动失败；MySQL 默认 `useSSL=true`             |
| 后端测试     | `mvnw -pl framework test` 随 `backend/**` 变更在 CI 跑（约 60-90 秒）；清单与约定见 `backend/TEST-DEBT.md`                                                                      |
| 依赖降级检查 | `node backend/scripts/check-dependency-downgrades.mjs`：版本锁定/冲突仲裁若选中比上游要求更低的版本即失败；CI 里随后端 job 自动跑                                               |
| CVE 处置台账 | 依赖 CVE + 应用层加固摘要，见 `backend/SECURITY-ADVISORIES.md`（Boot **4.2.1**、fastjson **2.0.67（Fastjson2 兼容层）**、owasp-java-html-sanitizer **20261230.1**）                        |
| 前端依赖审计 | `pnpm audit:frontend`（必须指官方源 `registry.npmjs.org`，npmmirror 没有 audit 端点）；当前 **0 条公告**，处置记录见 `apps/FRONTEND-ADVISORIES.md`                              |
| fastjson 残留 | 业务代码 0 引用；支付宝 SDK 的 fastjson 已替换为 Fastjson2 兼容层 **2.0.67**，仅存在于 `alipay-sdk-bridge`（optional + shade），业务依赖树不展开；守门见 `backend/scripts/check-json-deps.mjs`，移除计划见 [`docs/BACKLOG.md`](docs/BACKLOG.md) §6 |

---

## 共享包使用约定（`packages/shared`）

`@spring-breeze/shared` 放**跨端行为一致**的东西：`ResultMessage` / `PageResult` 等类型、
`setStore/getStore/removeStore`、`regexp` 正则、`money` / `privacy`、`validatePassword/validateMobile/...`、
`createHttpClient`、PC 装修画布 `normalizeDecorationRows` / `compWidthRatio`，以及管理端共用组件
（`TablePager` / `PriceColorScheme` / `SetPassword`）与装修、文本截断样式片段。

| 规则                                                                  | 说明                                                                                                                                                                                                                                                                                                  |
| --------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 各端 `dependencies` 显式声明 `"@spring-breeze/shared": "workspace:*"` | 不依赖 pnpm 的 `shamefullyHoist` 偶然可用                                                                                                                                                                                                                                                             |
| 已下沉，不要再造副本                                                  | storage / RegExp / money / privacy / 列表分页与改密组件等统一走共享包                                                                                                                                                                                                                                 |
| 只放「行为必须一致」的逻辑                                            | 带端差异（uni 的 `uni.getStorageSync`、buyer 的 cookie 域）的封装留在各自应用里                                                                                                                                                                                                                       |
| 子路径导入                                                            | 正则 `@spring-breeze/shared/regexp`，金额 `@spring-breeze/shared/money`，类型 `@spring-breeze/shared/types`，组件 `@spring-breeze/shared/components/*.vue`，样式 `@spring-breeze/shared/styles/*.scss`                                                                                                |
| 单测                                                                  | `packages/shared/test/*.spec.ts`（**kebab-case** + Vitest；`pnpm test:shared`）                                                                                                                                                                                                                       |
| 第三方静态资源                                                        | TinyMCE 只保留 `packages/shared/static/tinymce` 一份（154 个文件 / 7 MB，取 manager+seller 的并集），manager / seller 的 `public/tinymce` 是**生成物**（已 gitignore），由 `predev` / `prebuild` 调用 `scripts/sync-tinymce.mjs` 同步；手动同步用 `pnpm --filter @spring-breeze/manager sync:tinymce` |

### 多行文本截断（2027-01 统一）

- `@spring-breeze/shared/styles/text-clamp.scss` 提供全局工具类 `.wes-1`～`.wes-4`、`.wes-N--pointer`，并保留旧名 `.div-zoom`（4 行）。buyer / manager / seller / im / uniapp 的全局样式入口各引入一次，组件不再复制 clamp 声明。
- `@spring-breeze/shared/styles/text-clamp.mixins.scss` 提供 `@include wes-n(2)`，供 scoped 或页面私有规则使用。默认不改变 `word-break`；仅迁移前本来就有 `break-all` 的规则显式传 `$break-all: true`，仅确需 !important 的规则传 `$important: true`。
- Vue 的每个 `<style>` 块独立编译。使用 mixin 时必须在**同一个 style 块**内 `@import "@spring-breeze/shared/styles/text-clamp.mixins.scss";`，不能依赖前一个 style 块的 import。

完整约定、工具类与迁移注意事项见 [`docs/project-layout.md`](docs/project-layout.md) 的「多行省略与跨端共享样式」。

---

## 文档索引

| 文档                                                                               | 内容                                                                                                                             |
| ---------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------- |
| [`docs/BACKEND-OPTIMIZATION.md`](docs/BACKEND-OPTIMIZATION.md)                     | **后端优化清单**：按 P0–P3 分级，含实测数字、成本与风险、不建议做的项                                                            |
| [`docs/SERVICEIMPL-MIGRATION.md`](docs/SERVICEIMPL-MIGRATION.md) | **ServiceImpl 收口手册**：五步迁移模式、5 个真实踩坑、批次顺序、只降不升闸门 |
| [`docs/UPSTREAM-AUDIT.md`](docs/UPSTREAM-AUDIT.md)                                 | **上游缺陷审计**：16 个修复类提交逐条比对，3 个缺陷确认存在、1 个排除                                                            |
| [`docs/UPSTREAM-SYNC.md`](docs/UPSTREAM-SYNC.md)                                   | **上游同步记录**：255 个提交的拉取、积分兑券上游已实现、3 块新能力差距、缺陷审计清单                                             |
| [`docs/PRODUCT-DECISIONS.md`](docs/PRODUCT-DECISIONS.md)                           | **待产品决策清单**：9 个问题，每项可选 A/B、附现状与建议                                                                         |
| [`docs/PHASE-SUMMARY.md`](docs/PHASE-SUMMARY.md)                                   | **本阶段总结**：契约清理、测试补强、缺陷扫描的数字、7 个生产缺陷、方法与教训、下一步                                             |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)                                     | **总体架构**：进程拓扑、Monorepo 职责、鉴权与中间件、本地开发入口                                                                |
| [`docs/API_CONVENTIONS.md`](docs/API_CONVENTIONS.md)                               | **API 约定**：路径前缀、`ResultMessage`、请求头、分页、命名与 IM Alias、上传与前端封装                                           |
| [`apps/manager/NAMING-CONVENTIONS.md`](apps/manager/NAMING-CONVENTIONS.md)         | 命名规范 + 四个阶段改造记录                                                                                                      |
| [`apps/manager/API-TYPING-STATUS.md`](apps/manager/API-TYPING-STATUS.md)           | api 类型化终报（601 个函数 / 已标注 398）                                                                                        |
| [`apps/manager/VO-CONTRACTS.md`](apps/manager/VO-CONTRACTS.md)                     | VO 契约（40+ 类型字段表，脚本生成）                                                                                              |
| [`apps/manager/PERF-AUDIT.md`](apps/manager/PERF-AUDIT.md)                         | 性能体检（首屏 1.9 MB → 约 1 MB）                                                                                                |
| [`apps/manager/COMPONENT-REUSE-STATUS.md`](apps/manager/COMPONENT-REUSE-STATUS.md) | 组件复用终报（TablePager + useTable）                                                                                            |
| [`apps/manager/EDITOR-UPGRADE.md`](apps/manager/EDITOR-UPGRADE.md)                 | TinyMCE 升级与**回退到 6.4.2（MIT）**记录                                                                                        |
| [`apps/manager/TEST-CASES.md`](apps/manager/TEST-CASES.md)                         | 分章测试用例（P0/P1/P2）                                                                                                         |
| [`apps/manager/SMOKE-REUSE.md`](apps/manager/SMOKE-REUSE.md)                       | 合并冒烟清单（78 条可勾选）                                                                                                      |
| [`apps/manager/LINT-DEBT.md`](apps/manager/LINT-DEBT.md)                           | 逐轮改造台账                                                                                                                     |
| [`apps/seller/MIGRATION-SELLER.md`](apps/seller/MIGRATION-SELLER.md)               | seller 迁移记录（M0–M5，含菜单 SQL 与豁免说明）                                                                                  |
| [`docs/type-governance.md`](docs/type-governance.md)                               | **前端类型治理口径**：四端数字、三类边界判定、已回退的尝试、新代码要求                                                           |
| [`docs/naming-convention.md`](docs/naming-convention.md)                           | **前端命名规范**：camelCase 规则、四类保留下划线的例外（落库 JSON / TinyMCE 配置 / 第三方协议）、`check-naming.mjs` 闸门与路线图 |
| [`docs/project-layout.md`](docs/project-layout.md)                                 | **前端目录与文件规范**：kebab-case 例外清单、样式只放 `styles/` 或与组件同名、目录职责表、`check-file-naming.mjs` 闸门           |
| [`docs/code-style.md`](docs/code-style.md)                                         | **代码风格：可读性优先**：未使用代码零容忍、一行一属性、声明分组、字面量 \n 禁令，以及为什么排版规则暂不自动化                   |
| [`docs/pinyin-rename-plan.md`](docs/pinyin-rename-plan.md)                         | **拼音清除计划**（后端 + DB + 前端联合改造）：范围实测、6 个可独立交付的切片、兼容与回滚策略                                     |
| [`apps/seller/docs/type-debt.md`](apps/seller/docs/type-debt.md)                   | 前端类型债（seller 已收口；buyer 完整 strict 待推进）                                                                            |
| [`apps/seller/MIGRATION-BASELINE.md`](apps/seller/MIGRATION-BASELINE.md)           | seller 迁移前基线（规模/重复面/风险）                                                                                            |
| [`apps/seller/SMOKE-SELLER.md`](apps/seller/SMOKE-SELLER.md)                       | seller 冒烟清单（72 条可勾选）                                                                                                   |
| [`apps/im/MIGRATION-BASELINE.md`](apps/im/MIGRATION-BASELINE.md)                   | im 迁移基线（历史快照）与当前状态（已迁 SCSS、typecheck 清零）                                                                   |
| [`apps/im/MIGRATION-IM.md`](apps/im/MIGRATION-IM.md)                               | im 迁移记录（Vite/TS/SCSS/WebSocket 验证边界）                                                                                   |
| [`apps/im/SMOKE-IM.md`](apps/im/SMOKE-IM.md)                                       | im 冒烟清单                                                                                                                      |
| [`apps/buyer/MIGRATION-BUYER.md`](apps/buyer/MIGRATION-BUYER.md)                   | buyer 迁移记录（Vite 8 + TS + kebab）                                                                                            |
| [`apps/buyer/SMOKE-BUYER.md`](apps/buyer/SMOKE-BUYER.md)                           | buyer 冒烟清单                                                                                                                   |
| [`apps/uniapp/MIGRATION-UNIAPP.md`](apps/uniapp/MIGRATION-UNIAPP.md)               | uniapp 迁移全过程（typecheck 274→0、命名、告警修复）                                                                             |
| [`backend/TEST-DEBT.md`](backend/TEST-DEBT.md)                                     | 后端测试现状（四模块 1805 例 + architecture-tests 24 例；历史 18 类已解锁）                                                      |
| [`backend/DB/MIGRATIONS.md`](backend/DB/MIGRATIONS.md)                             | 数据库变更管理现状 + 迁移到 Flyway 的方案                                                                                        |
| [`backend/SECURITY-ADVISORIES.md`](backend/SECURITY-ADVISORIES.md)                 | CVE 处置台账（含 Boot 4.2.1 / fastjson 2.0.67 兼容层隔离）                                                                        |
| [`docs/BACKLOG.md`](docs/BACKLOG.md)                                               | 已知待办（含彻底移除 fastjson §6、积分兑券恢复路径等）                                                                           |
| [`backend/UPGRADE-NOTES.md`](backend/UPGRADE-NOTES.md)                             | 后端大/中版本升级踩坑实录（Boot 4.2.x、MyBatis-Plus、JSON 栈）                                                                   |
| [`backend/CODE-STYLE.md`](backend/CODE-STYLE.md)                                   | 后端代码规范与工具链守门（JSON / HTTP / 加密 / ArchUnit 边界）                                                                    |
| [`apps/FRONTEND-ADVISORIES.md`](apps/FRONTEND-ADVISORIES.md)                       | 前端依赖 CVE 扫描与处置（47 条 → 0 条）                                                                                          |
| [`apps/TESTING.md`](apps/TESTING.md)                                               | 前端单元测试（Vitest）：结构、跑法、首批覆盖、编写约定                                                                           |
| [`apps/uniapp/SMOKE-UNIAPP.md`](apps/uniapp/SMOKE-UNIAPP.md)                       | uniapp 三端冒烟清单（44 条可勾选 + 快速回归脚本）                                                                                |
| [`backend/SETTING-NPE-AUDIT.md`](backend/SETTING-NPE-AUDIT.md)                     | 设置读取空指针审计与修复                                                                                                         |
| [`backend/DB/TEST-DATA.md`](backend/DB/TEST-DATA.md)                               | 测试数据说明与清理                                                                                                               |
| [`.github/REPO-SETUP.md`](.github/REPO-SETUP.md)                                   | 仓库设置清单（About / 分支保护 / Actions / 合并策略 / 必选检查名）                                                               |

---

## 安全提醒

- **不要提交** `.env`、`backend/**/local-secrets.yml`（已在 `.gitignore` 中）
- 数据库密码等敏感信息请放在 `backend/local-secrets.yml`，格式见 `backend/config/README.md`
- 本地基线 yml 的数据库密码默认为空，由 `backend/local-secrets.yml` 覆盖；**生产 profile 已改为必填环境变量，无默认口令**
- `docker/init/mysql/breeze.sql` 里的第三方密钥字段均为空/占位符，可安全提交
- **生产环境变量（缺一不可）**：
  - `BREEZE_JWT_SECRET` — JWT 签名密钥（开发 yml 仍有上游默认值，**切勿用于生产**）
  - `BREEZE_REDIS_PASSWORD` / `BREEZE_DB_PASSWORD` — Redis 与 MySQL
  - 可选：`BREEZE_REDIS_HOST`、`BREEZE_DB_HOST`、`BREEZE_DB_USERNAME`、`BREEZE_DB_USE_SSL`（默认 `true`）
  - `BREEZE_CORS_ALLOWED_ORIGINS` — 前端域名白名单（逗号分隔，支持 `http://host:[*]`）
- **CORS**：默认只放行本机与内网开发地址；配成单独的 `*` 会启动失败
  （避免 `allowCredentials + *`）。
- **鉴权白名单**：收银台仅放行渠道回调；Swagger / Druid **不进** `ignored.urls`（生产已关 springdoc）。
- **富文本一律清洗**：模板里禁止裸 `v-html`，统一写成 `v-html="$sanitizeHtml(内容)"`
  （`packages/shared/src/sanitize.ts`，DOMPurify 白名单：剥 script/iframe/on*/javascript:，
  保留排版与图片视频）。后端入站 XSS 过滤器同样禁止 `iframe`。
  `pnpm ci:precheck` 里的 `check-v-html-sanitize.mjs` 会拦住漏写。
- **微信 AppID / AppSecret 一律不提交**：`apps/uniapp/manifest.json`（4 处 `appid` + `appsecret`
  - 推送 `appkey`）与 `apps/uniapp/config/config.ts`（`appid`）里现在是占位值
    `wx0000000000000000` / 空串。跑小程序前改成自己的（微信后台 → 设置 → 开发设置），
    **改完不要提交这一行**。两个 SQL 种子（`backend/DB/init-setting-defaults.sql`、
    `docker/init/mysql/breeze.sql`）同理。仓库根的 `scripts/check-secrets.mjs`
    已接入 CI 的 precheck，提交真实值会直接失败。
- **MQTT 演示凭据**：`apps/uniapp/pages/promotion/live/mqtt/mqtt.ts` 里的 `admin/hivemq`
  是连接演示 broker 用的，私有 broker 请在部署时替换
- **直播 MQTT 可配置**：`BREEZE_MQTT_ENABLED=false` 可关闭后端启动时的外部 broker 连接；
  `BREEZE_MQTT_BROKER_URL` 指向自有 broker（不设置时沿用原外部开发 broker）
- **可观测性**：默认只暴露 `/actuator/health`；设置
  `BREEZE_MANAGEMENT_ENDPOINTS=health,prometheus` 后开放 `/actuator/prometheus`，
  该端点需由反向代理/内网限制访问。每个 HTTP 请求生成或沿用 `X-Trace-Id`，
  同时回写响应头并写入日志的 `[traceId]`（MDC）字段。
- **地图 Key 已从源码外置**：高德 / 腾讯位置服务的 Key 改由各端 `public/config.js` 的
  `BASE.MAP` 运行时注入（`manager` / `seller` / `buyer`），源码里不再出现。
  部署时按需填写，留空只会影响地图相关功能。
  历史上这些 Key 曾硬编码在 `src/config` 中，**请自行到高德/腾讯控制台吊销并重新申请**
  （仓库历史里仍能看到旧值，修改源码不能撤回已公开的记录）。
- **uniapp 的后端地址**：只在 `apps/uniapp/config/api.ts` 的 `DEV_HOST` 一处改（默认 `127.0.0.1`，
  对应 buyer-api `8888` / manager-api `8887` / im-api `8885`）。
  开发构建（HBuilderX 的「运行」）一律连 `DEV_HOST`；**App 真机调试**要把它改成电脑的局域网 IP。
  `prod` 段当前是**占位**（上游示例域名）—— 项目还没部署生产环境，上线时整段替换即可。

---

## 许可

- 本项目整体沿用上游 **[Apache-2.0](https://github.com/lilishop/lilishop)**，全文见 [LICENSE](LICENSE)
- 富文本编辑器使用 **TinyMCE 6.4.2（MIT 授权）**，与 Apache-2.0 无冲突
  - 历史说明：曾升级到 8.x，但其自 7.0 起改为 **GPL-2.0-or-later / 商业授权**二选一，
    存在兼容性争议，因此回退到 6.4.2（详见 `apps/manager/EDITOR-UPGRADE.md` 第十节）

---

## 致谢

- [Lilishop](https://github.com/lilishop/lilishop) —— 原始商城框架
- [Element Plus](https://element-plus.org/) · [Vue](https://vuejs.org/) · [Vite](https://vitejs.dev/)
- [TinyMCE](https://www.tiny.cloud/)
