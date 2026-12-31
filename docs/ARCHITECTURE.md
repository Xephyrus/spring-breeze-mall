# 架构说明

> 更新：2026-12-31  
> 基于 [Lilishop](https://github.com/lilishop/lilishop) 的二次开发 monorepo：Java 后端 + 五端前端。

## 总体架构

```mermaid
flowchart TB
  subgraph clients [前端 apps]
    Manager["manager :10003"]
    Seller["seller :10002"]
    Buyer["buyer :10000"]
    IM["im :8000"]
    Uniapp["uniapp HBuilderX"]
  end

  subgraph backend [backend]
    ManagerAPI["manager-api :8887\n/manager + /store"]
    BuyerAPI["buyer-api :8888\n/buyer"]
    ImAPI["im-api :8885\n/im + WS"]
    Framework["framework\n业务核心 / 无独立进程"]
  end

  DB[(MySQL breeze)]
  RD[(Redis)]
  Uploads[(本地/OSS 文件)]

  Manager --> ManagerAPI
  Seller --> ManagerAPI
  Buyer --> BuyerAPI
  IM --> ImAPI
  Uniapp --> BuyerAPI
  Uniapp --> ManagerAPI
  Uniapp --> ImAPI

  ManagerAPI --> Framework
  BuyerAPI --> Framework
  ImAPI --> Framework

  Framework --> DB
  Framework --> RD
  ManagerAPI --> Uploads
  BuyerAPI --> Uploads
```

- **运营端 + 商家端共用一个 JVM 进程**（`manager-api`）：路径前缀 `/manager/**` 与 `/store/**`，鉴权过滤器分开。
- **Flyway 只由 `manager-api` 执行**；`buyer-api` / `im-api` 显式 `spring.flyway.enabled=false`，避免抢迁移锁。
- 本地默认 `spring.profiles.active=dev`，中间件指向 `127.0.0.1`（MySQL `3306` / Redis `6379`）；密码见 gitignore 的 `backend/local-secrets.yml`。
- Elasticsearch 已退役：商品检索走 MySQL SQL；历史 ES 相关 MQ 标签仅兼容忽略。

## Monorepo 包职责

| 路径 | 职责 |
|------|------|
| `apps/manager` | 平台运营端（Vue 3 + TS + Vite 8 + Element Plus） |
| `apps/seller` | 商家端（同栈；`strict` 全开） |
| `apps/buyer` | PC 买家端 |
| `apps/im` | 客服端（HTTP + WebSocket） |
| `apps/uniapp` | 移动端 H5 / 小程序 / App（**构建走 HBuilderX**，不引 `@dcloudio/vite-plugin-uni`） |
| `backend/framework` | 领域与基础设施（无独立 HTTP）：商品/订单/会员/店铺/促销/IM 等 + 安全/缓存/MyBatis |
| `backend/manager-api` | 运营 + 商家 API（`:8887`）；调度、MQ 消费；**唯一 Flyway 执行者** |
| `backend/buyer-api` | 买家 API（`:8888`） |
| `backend/im-api` | IM API + WebSocket（`:8885`） |
| `backend/config` | 外部配置目录（`manager-api` CWD=`backend/` 时加载）；dev 导入 `local-secrets.yml` |
| `backend/DB` | 手工 SQL / 种子 / [`MIGRATIONS.md`](../backend/DB/MIGRATIONS.md) |
| `packages/shared` | 跨端共享：类型、HTTP 客户端、金额/隐私/正则、sanitize、列表样式、组件、单测 |
| `docker/` | 可选 MySQL / Redis（ES 服务已注释） |
| `scripts/` | `ci:precheck`、`backend-mvnw.mjs`、各类闸门脚本 |

### `packages/shared`（`@spring-breeze/shared`）

| 导出 | 用途 |
|------|------|
| `.` | barrel：`createHttpClient`、validators、sanitize、storage 等 |
| `./types` / `./regexp` / `./money` / `./privacy` | 子路径导入 |
| `./components/*.vue` | `TablePager`、`PriceColorScheme`、`SetPassword` 等 |
| `./styles/list-search.scss` 等 | 列表筛选 / 分页行 / 缩略图等共享样式（manager/seller `common.scss` 引入） |

约定：各端 `dependencies` 显式声明 `workspace:*`；只下沉「行为必须一致」的逻辑；端差异（uni storage、buyer cookie 域）留在各自应用。详见根 [README.md](../README.md)「共享包」。

## 前端职责

| | manager | seller | buyer | im | uniapp |
|--|---------|--------|-------|----|--------|
| 端口 | 10003 | 10002 | 10000 | 8000 | HBuilderX |
| API | `:8887` + `/manager` | `:8887` + `/store` | `:8888` + `/buyer` | `:8885` + WS（并可连 buyer/store） | buyer / store / manager / im |
| UI | Element Plus | Element Plus | 自研 + 部分 EP | Element Plus | uview-plus |
| 配置真源 | `public/config.js` | 同左 | 同左 | `.env.development` | `config/api.ts` 的 `DEV_HOST` |

业务能力（概览）：

| 域 | 主要端 |
|----|--------|
| 商品 / 库存 / 卡密 | manager、seller、buyer、uniapp |
| 订单 / 售后 / 支付流水 | 全端按角色 |
| 会员 / 积分 / 储值 / 权益 | manager、buyer、uniapp |
| 营销（拼团/砍价/秒杀/优惠券/满减等） | manager、seller、buyer、uniapp |
| 分销 | manager、seller、buyer、uniapp |
| 店铺装修（PC / WAP） | manager、seller |
| 直播 / 客服 | manager、im、uniapp |
| 统计 / 财务结算 | manager、seller |

列表页样式优先用共享 `list-search` 工具类，少写模板 `style=`；约定见 [project-layout.md](./project-layout.md)。

## 后端布局

```mermaid
flowchart LR
  subgraph manager_api [manager-api]
    MgrCtrl["controller.manager /manager"]
    StoreCtrl["controller.seller /store"]
    Flyway["Flyway migrate"]
  end

  subgraph other_api [buyer-api / im-api]
    BuyerCtrl["/buyer"]
    ImCtrl["/im + WS"]
  end

  subgraph fw [framework]
    Modules["modules.* 领域服务"]
    Security["JWT + TokenUtil + Redis"]
    MyBatis["MyBatis-Plus"]
    Migration["db/migration V1–Vn"]
  end

  MgrCtrl --> Modules
  StoreCtrl --> Modules
  BuyerCtrl --> Modules
  ImCtrl --> Modules
  Flyway --> Migration
  Modules --> MyBatis
  Modules --> Security
```

| 路径 | 职责 |
|------|------|
| `framework/.../modules/*` | 商品、订单、会员、店铺、促销、分销、直播、IM、设置等 |
| `framework/.../common/security` | JWT（jjwt）、`AuthUser` / `UserContext`、各角色 `*TokenGenerate` |
| `framework/.../db/migration` | Flyway SQL（V1 结构 + V2 种子 + 增量）；说明见 [MIGRATIONS.md](../backend/DB/MIGRATIONS.md) |
| `manager-api/.../security` | `ManagerAuthenticationFilter` + `StoreAuthenticationFilter` 双栈 |
| `buyer-api` / `im-api` | 各自 `*AuthenticationFilter`；不跑迁移 |

### 鉴权（概要）

| 项 | 约定 |
|----|------|
| 机制 | Spring Security + JWT；token 可落 Redis |
| 请求头 | `accessToken` |
| 角色 | `MEMBER` / `STORE` / `MANAGER` / `SYSTEM` / `SEAT` |
| 白名单 | 各 API `ignored.urls`（生产收紧；Swagger/Druid 不进白名单） |
| 生产密钥 | `BREEZE_JWT_SECRET`、`BREEZE_REDIS_PASSWORD`、`BREEZE_DB_PASSWORD` 必填 |

### 中间件

| 项 | 本地默认 | 说明 |
|----|----------|------|
| MySQL | `127.0.0.1:3306/breeze` | 9.7.x；Druid；密码 `local-secrets.yml` |
| Redis | `127.0.0.1:6379`（无密码） | 缓存、JWT、权限、Redisson 锁；Docker Redis 若带 `requirepass` 需改 dev yml |
| 文件 | 本地目录或 OSS | `breeze.local-file.public-base-url` 等（见 [API_CONVENTIONS.md](./API_CONVENTIONS.md)） |

`manager-api` 的 `spring-boot:run` 工作目录为 `backend/`（见模块 POM），会加载 `backend/config/`；dev 覆盖见 `backend/config/README.md`。

## 本地开发进程

| 命令 | 作用 |
|------|------|
| `pnpm dev:manager` / `dev:seller` / `dev:buyer` / `dev:im` | 各端 Vite |
| `pnpm dev:api` | **推荐**：先统一 `install`，再并行起三个 API（`scripts/dev-all-apis.mjs`） |
| `pnpm dev:api --stop` | 按端口清理 8887/8888/8885 残留 Java |
| `pnpm dev:manager-api` / `dev:buyer-api` / `dev:im-api` | 单模块（经 `scripts/backend-mvnw.mjs`，带 `-am`） |
| `pnpm backend:install` | 改过 framework 后 install 到本地仓库，供 IDE 解析 |
| `pnpm ci:precheck` | 大小写 / 密钥 / sanitize / 命名 / 拼音 / 函数长度 / 菜单视图等闸门 |

父 POM 使用 CI-friendly `${revision}`，并接了 **`flatten-maven-plugin`（`resolveCiFriendliesOnly`）**：install 进本地仓库的 pom 已是真实版本，因此 `dev:api` 第二段可以对各模块 **不带 `-am`** 并行 `spring-boot:run`，避免三个进程同时编译抢写 `framework/target`。

**不要**在 IDE Maven 视图里单独点子模块 `spring-boot:run`（会脱离 reactor，未 flatten 时 `${revision}` / framework 解析失败）。

空库起 `manager-api` 即可由 Flyway 建全库（约数秒）；存量库 baseline 后只跑增量。详见 [MIGRATIONS.md](../backend/DB/MIGRATIONS.md)。

## 工具链

| 项 | 约定 |
|----|------|
| JDK | **25**（Temurin 已验证） |
| 后端 | Spring Boot **4.2.1** · MyBatis-Plus **3.5.18.1** · Maven Wrapper · flatten-maven-plugin |
| Node | **≥ 24** |
| 包管理 | **pnpm 12.23.0**（`packageManager` + workspace catalog） |
| 前端 | Vue **3.5** · Vite **8** · TypeScript **5.9** · Element Plus **2.14**（manager/seller/im） |
| 样式 | 统一 SCSS；列表共享 [`list-search.scss`](../packages/shared/src/styles/list-search.scss) |
| 富文本 | TinyMCE **6.4.2（MIT）**；静态资源真源在 `packages/shared/static/tinymce` |
| CI | `.github/workflows/ci.yml`：`ci:precheck` + 各端 typecheck/lint/test + 后端测试 |

## 相关文档

| 文档 | 内容 |
|------|------|
| [README.md](../README.md) | 快速开始、质量门、安全提醒 |
| [API_CONVENTIONS.md](./API_CONVENTIONS.md) | 路径前缀、`ResultMessage`、分页、鉴权头、命名与 IM Alias |
| [project-layout.md](./project-layout.md) | 前端目录 / 样式归置 / Windows 改名约定 |
| [type-governance.md](./type-governance.md) | 前端类型治理口径 |
| [naming-convention.md](./naming-convention.md) | camelCase 与契约例外 |
| [code-style.md](./code-style.md) | 可读性与函数长度 |
| [backend/DB/MIGRATIONS.md](../backend/DB/MIGRATIONS.md) | Flyway 版本与踩坑 |
| [backend/config/README.md](../backend/config/README.md) | 外部配置加载优先级 |
