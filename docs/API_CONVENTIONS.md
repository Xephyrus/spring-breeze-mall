# API 约定

> 更新：2026-12-03  
> 进程拓扑与鉴权概要见 [ARCHITECTURE.md](./ARCHITECTURE.md)；字段命名细则见 [naming-convention.md](./naming-convention.md)。

## 基础路径

| 前缀 | 进程 / 端口 | 用途 |
|------|-------------|------|
| `/manager/**` | `manager-api` `:8887` | 平台运营端 |
| `/store/**` | 同上（同 JVM） | 商家端 |
| `/buyer/**` | `buyer-api` `:8888` | 买家 / 小程序等 C 端 |
| `/im/**` | `im-api` `:8885` | 客服 HTTP |
| `/breeze/webSocket/{accessToken}` | `im-api` | IM WebSocket |
| `/files/**` | 各 API（本地存储时） | 静态上传文件 |

前端配置真源：`apps/*/public/config.js`（manager/seller 带 `PREFIX`；buyer 路径自带 `/buyer`；im 用 `BASE_API_URL`）。联调时以 **Controller 绝对路径** 为准，勿把前端 PREFIX 剥离当成后端契约。

## 统一响应 `ResultMessage`

```json
{
  "success": true,
  "message": "success",
  "code": 200,
  "timestamp": 1733123456789,
  "result": {}
}
```

| 字段 | 说明 |
|------|------|
| `success` | 业务是否成功 |
| `message` | 提示文案 |
| `code` | 业务码；成功默认 `200`（见 `ResultCode`） |
| `timestamp` | 毫秒时间戳 |
| `result` | 载荷（列表页多为 MyBatis-Plus `IPage`） |

实现：`ResultMessage` + `ResultUtil`（`backend/framework/.../vo` / `enums`）。  
共享 TS：`ResultMessage<T>` / `PageResult<T>`（`@spring-breeze/shared`）。

`ServiceException` 由 `GlobalControllerExceptionHandler` 转为 HTTP **400** + `ResultUtil.error(code, message)`；参数绑定失败多为 `PARAMS_ERROR(4002)`。

### 业务码注意

`ResultCode` 按域分段（注释约定：1 商品 / 2 用户 / 3 交易 / 4 促销 / 5 店铺 / 6 页面 / 7 设置 / 8 其它）。**存在重复数字码**（例如 `BRAND_NOT_EXIST` 与 `USER_AUTH_EXPIRED` 同为 `20004`）。前端登出逻辑通常把 body `code` **401** 或 **20004** 视为未授权——新增码时避免再撞这些数字。

## 请求头

| Header | 说明 |
|--------|------|
| `accessToken` | JWT（需登录接口；`SecurityEnum.HEADER_TOKEN`） |
| `uuid` | 前端设备/会话标识（部分端一并发送） |

角色：`MEMBER` / `STORE` / `MANAGER` / `SYSTEM` / `SEAT`。  
`manager-api` 对 `/manager/**` 与 `/store/**` 使用不同 AuthenticationFilter。白名单见各应用 `ignored.urls`（登录/刷新、站点、地区、`/files/**`、支付回调等；生产应收紧）。

CORS：`breeze.cors.allowed-origin-patterns`（默认本机与局域网；`allowCredentials=true`；裸 `*` 启动即拒）。生产用 `BREEZE_CORS_ALLOWED_ORIGINS`。

## 命名

| 层 | 风格 | 说明 |
|----|------|------|
| HTTP JSON / Query 名 / Java VO / TS | **camelCase** | 默认契约 |
| DB 列 | snake_case | MyBatis / Flyway |
| URL 路径段 | kebab-case 资源名 | 如 `/promotion/group-buy` |
| 拼音业务名 | **已清除** | `pintuan`→`groupBuy`、`kanjia`→`bargain`；闸门 `scripts/check-pinyin-naming.mjs` |

例外（允许 snake / 第三方原样）：装修页 JSON、表单 schema、MinIO `m_*`、TinyMCE 选项、支付通道字段等——清单见 [naming-convention.md](./naming-convention.md)。

### IM WebSocket 入站兼容

权威字段为 camelCase。`MessageOperation` 对历史 snake 保留 `@JsonAlias`：

| 权威 | 仍接受 |
|------|--------|
| `operationType` | `operation_type` |
| `talkId` | `talk_id` |
| `messageType` | `message_type` |

`context` 可为字符串或 JSON 对象（`FlexibleJsonStringDeserializer`）。新客户端只发 camelCase。

## 分页

请求（`PageVO`）：

| 参数 | 默认 | 说明 |
|------|------|------|
| `pageNumber` | `1` | `<1` 钳为 `1` |
| `pageSize` | `10` | `<1`→`10`；`>100`→`100`（`PageUtil`） |
| `sort` | — | 默认 camel→snake（`camel2Underline`）；`notConvert=true` 跳过 |
| `order` | — | `asc` / `desc` |

响应（`IPage` / `PageResult`）：

```json
{
  "records": [],
  "total": 0,
  "size": 10,
  "current": 1,
  "pages": 0
}
```

manager 侧列表类型常用 `PageRows<T>`（见 `apps/manager/src/types`）；封装返回类型对齐 `apps/manager/API-TYPING-STATUS.md`。

## 前端 HTTP 封装

| 位置 | 说明 |
|------|------|
| `packages/shared` `createHttpClient` | 注入 `accessToken`；body `code` 401/20004 → 未授权；默认 POST/PUT 为 `application/x-www-form-urlencoded`（`formTransform`）；另有 JSON / multipart / `*WithNoForm` 变体 |
| `apps/manager` / `seller` | 本地 `libs/axios.ts`（同模式）；API 函数集中在 `src/api/` |
| `apps/buyer` / `im` | **尚未**切到 `createHttpClient`（见各端 `MIGRATION-*.md`） |

上传示例：

| 端 | 路径 |
|----|------|
| 运营 | `POST /manager/common/upload/file` |
| 商家 | `POST /store/common/upload` |

需 `accessToken`；成功时 URL 在 `result`。本地文件绝对地址由 `breeze.local-file.public-base-url`（env：`BREEZE_FILE_PUBLIC_BASE_URL`）经 `FileUrlService` 补全——小程序等场景需要绝对 URL。

## 本地服务地址

| 服务 | 地址 |
|------|------|
| manager-api / store | http://127.0.0.1:8887 |
| buyer-api | http://127.0.0.1:8888 |
| im-api | http://127.0.0.1:8885 |
| Vite manager / seller / buyer / im | `:10003` / `:10002` / `:10000` / `:8000` |

## 相关文档

| 文档 | 内容 |
|------|------|
| [ARCHITECTURE.md](./ARCHITECTURE.md) | 进程、角色、中间件 |
| [naming-convention.md](./naming-convention.md) | camelCase 与契约例外 |
| [pinyin-rename-plan.md](./pinyin-rename-plan.md) | 拼音清除历史与切片 |
| [apps/manager/API-TYPING-STATUS.md](../apps/manager/API-TYPING-STATUS.md) | manager API 函数类型化进度 |
| [apps/manager/VO-CONTRACTS.md](../apps/manager/VO-CONTRACTS.md) | VO 字段表 |
| [backend/DB/MIGRATIONS.md](../backend/DB/MIGRATIONS.md) | Flyway |
