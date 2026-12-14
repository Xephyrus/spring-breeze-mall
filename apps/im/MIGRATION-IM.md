# im 迁移记录

> 计划与基线见 [`MIGRATION-BASELINE.md`](./MIGRATION-BASELINE.md)。

---

## M1 · 构建迁移 Vue CLI → Vite（✅ 2026-11-28）

### 新增

| 文件 | 说明 |
|---|---|
| `vite.config.ts` | 端口 8000、`envPrefix: "VUE_APP_"`、样式预处理器全局变量注入（M1 时为 Less，现已统一为 SCSS）、svg 雪碧图、生产 gzip、element-plus/vue 分包 |
| `index.html` | 静态模板（去掉 `<%= %>` 与 cdn 循环），保留首屏 loading 与两个外链 CSS（iconfont / animate.css） |
| `eslint.config.mjs` | 新建 flat config（此前只有 package.json 里的 `eslintConfig`，等同无规则） |

### 修改

| 文件 | 改动 |
|---|---|
| `package.json` | scripts 改 `vite`；依赖统一 `catalog:`；移除 `@vue/cli-*` / `babel` / `webpack` / `core-js` / `svg-sprite-loader` / `style-resources-loader`；新增 `vite`、`@vitejs/plugin-vue`、`vite-plugin-compression`、`vite-plugin-svg-icons`、`eslint`(9) |
| `src/config/config.js`、`src/stores/app.js` | `process.env.VUE_APP_*` → `import.meta.env.VUE_APP_*`（8 处） |
| `src/main.js` | 去掉 `import "core-js/stable"`（Vite 不再需要 babel 垫片）；新增 `import "virtual:svg-icons-register"` |
| `src/icons/index.js` | `require.context("./svg", ...)` → 交给 `vite-plugin-svg-icons`（symbolId 仍为 `icon-[name]`） |
| **12 处 `~@/` 前缀** | webpack 的 `~` 前缀 Vite 不认：样式 `@import`、`<img src>`、`url()` 全部改为 `@/`（6 个文件） |

### 删除

`vue.config.js`、`babel.config.js`、`jsconfig.json`

### 顺带修掉的 5 个真实缺陷（lint 首次运行暴露）

| 位置 | 问题 | 修法 |
|---|---|---|
| `goodsLink.vue:113` | `content: content` —— **变量不存在**，发送商品卡片且当前不在底部时会抛 `ReferenceError`，未读数更新直接失败 | 改为 `content: context`（同函数里 `text: context` 用的就是它） |
| `TalkSearchRecord.vue`、`InviteMessage.vue`、`VoteMessage.vue`×2、`MeEditorVote.vue` | `v-for` 缺 `:key`（Vue 3 下会告警且复用节点可能错乱） | 用稳定字段（`tab.type`、`user.id`、`option.value`）作 key；`VoteMessage` 顺带删掉未使用的 `index` |

### 验证结果

| 项 | 结果 |
|---|---|
| `pnpm --filter @spring-breeze/im build` | ✅ 4.10s，25 文件 / 2.66 MB |
| svg 雪碧图 | ✅ `icon-not-data` / `icon-mention-down` 已内联进产物 |
| dev server | ✅ `http://127.0.0.1:8000/` HTTP 200 |
| `eslint src` | ✅ 0 error / **249 warning**（ratchet 基线，之前是 257，修完上面 8 个 error 后下降） |
| 入口 HTML | ✅ 无 `<%` 模板残留 |

### WebSocket 验证的边界（重要）

| 已验证 | 结果 |
|---|---|
| 后端端点定义 | `@ServerEndpoint("/breeze/webSocket/{accessToken}")`（`WebSocketServer.java:35`） |
| `im-api` 能启动并监听 8885 | ✅ 启动日志 `Started ImApiApplication in 35.3s` |
| 用**假 token** 握手 | ❌ 超时（端点对无效 token 直接拒绝，**属预期行为**，不是迁移回归） |

**未能完成的端到端验证**：连接 → 收发消息需要**真实 accessToken**。
本环境下 `buyer-api`（8888）的 `/buyer/passport/login` 返回 **403**（后端安全过滤拦截，与本次迁移无关），
因此拿不到 token。

→ 这一项改为**手工验收**，已写进 `SMOKE-IM.md` 待办：
用真实账号登录后，在浏览器 Network → WS 面板确认
① 握手 101 ② 发送一条文本消息 ③ 对方能收到 ④ 断网重连后仍可发。

> 已停掉为验证而启动的 `im-api` 进程，未在环境里遗留后台服务。

---

## M1.5 · WebSocket 实测与「疯狂重连」修复（✅ 2026-11-28）

### 一、前端：重连风暴的原因与修复

上游 `plugins/ws-socket.js` 的重连实现有四个叠加问题：

| # | 问题 | 后果 |
|---|---|---|
| 1 | 重连**固定 1s 间隔**，无退避 | 后端一拒就连，连了又拒 |
| 2 | 每次重连都 `ElNotification({ duration: 0 })` **新建常驻通知**，从不关闭 | 屏幕上堆出一片红框，就是「疯狂短线重连」的观感 |
| 3 | `retryCount` 上限 **1000 次** | 可持续空转近 17 分钟 |
| 4 | `onClose` 里 `this.events.onClose(evt)` **被注释掉** | 上层 `updateSocketStatus(false)` 永不触发，UI 一直显示「已连接」，与真实状态不符 |

修复后（`apps/im/src/plugins/ws-socket.js` 重写）：

- **指数退避**：1s → 2s → 4s … 上限 30s
- **通知单例**：全局只保留一个掉线提示，重连成功立即关闭，并显示「第 N/12 次重试」
- **重试上限 12 次**：超限弹一次可操作提示（「刷新页面」/「继续等待」），不再空转 1000 次
- **正确区分主动关闭**：`close()` 置 `manualClosed`，主动断开不再触发重连
- **`onClose` 回调恢复调用**，连接状态与 UI 一致
- 重建连接前先摘掉 `onclose` 监听，避免「主动关闭 → 触发重连」的自激循环

### 二、后端：握手返回 HTTP 400（**迁移之前就存在**）

用真实 token（商家端 `13011111111` 登录所得）做握手实测：

| 请求 | 结果 |
|---|---|
| `GET /breeze/webSocket/<token>` + 标准 WS 头 | **HTTP 400**（Spring 的 JSON 错误体） |
| `GET /breeze/webSocket/abc`（假 token） | HTTP 400（同上，与 token 无关） |
| `GET /breeze/webSocket/abc/`（多尾斜杠） | HTTP 400 |
| `GET /breeze/webSocketX/abc`（不存在的前缀） | HTTP 404 |
| `GET /actuator/health` + WS 头 | HTTP 200（actuator 正常） |

**已排除的因素**

| 排查项 | 结论 |
|---|---|
| 端点是否注册 | ✅ 已注册（`--logging.level.org.springframework.web.socket=DEBUG` 打出 `Registering @ServerEndpoint class:`） |
| 依赖是否缺失 | ✅ `tomcat-embed-websocket-11.0.20` / `spring-boot-websocket-4.0.5` 均在 jar 内 |
| token 是否有效 | ✅ Redis 里有 `{ACCESS_TOKEN_STORE}_<memberId>_<token>` 会话 |
| 安全拦截 | ✅ `ImSecurityConfig` 已 `permitAll("/breeze/webSocket/**")`，且 403 不符（返回的是 400） |
| im-api 自身健康 | ✅ 启动无异常；修好工作目录后 MySQL/Redis 均正常（之前的 `Access denied` 是因为我最初从仓库根目录启动，`./local-secrets.yml` 没被加载） |

**推论**：请求被「能匹配 `/breeze/webSocket/*` 的组件」以 400 拒绝，且未进到 `@ServerEndpoint`（否则应先返回 101 再断开）。属于**升级握手层**问题（Tomcat `WsFilter` / Spring Boot 4 的 WebSocket 升级链路），与本轮前端迁移无关。

**建议的下一步排查**（需要后端一次专门的会话）：

1. 以 `--logging.level.org.apache.tomcat.websocket=TRACE --logging.level.org.springframework.web.socket.server=TRACE` 启动，观察是否有 `WsFilter` / `UpgradeUtil` 日志；
2. 若确认 `WsFilter` 未生效，考虑显式注册 `WsFilter` 或改用 Spring 的 `WebSocketHandler` + `WebSocketHandlerRegistry`（不依赖 `ServerEndpointExporter`）；
3. 用最小 Spring Boot 4 + `@ServerEndpoint` 样例验证该组合是否可用，再回填到 im-api。

---

### 三、TRACE 级别的第二轮定位（关键证据）

按上面的第 1 步做了实测（`--logging.level.org.apache.tomcat.websocket=TRACE`，
`org.springframework.security=DEBUG`），一次握手的完整日志是：

```
FilterChainProxy : Securing GET /breeze/webSocket/abc
AnonymousAuthenticationFilter : Set SecurityContextHolder to anonymous SecurityContext
FilterChainProxy : Secured GET /breeze/webSocket/abc
FilterChainProxy : Securing GET /error          ← 随后转 /error，说明下游抛了错误
```

**没有任何 `org.apache.tomcat.websocket` / `WsFilter` / `UpgradeUtil` 日志**，说明
Tomcat 的 WebSocket 升级过滤器**不在过滤器链里**（只有启动时 `ServerEndpointExporter` 的
`Registering @ServerEndpoint class:` 一行）。

对照实验（同一时刻、仅改路径或头）：

| 请求 | 结果 | 说明 |
|---|---|---|
| `/im/xxx` + WS 头 | **403** | 安全链生效（该路径需登录） |
| `/breeze/other` + WS 头 | 404 | 不在 `securityMatcher` 内，走普通链 → MVC 无映射 |
| `/breeze/webSocket/abc` **不带** WS 头 | 404 | MVC 无映射 |
| `/breeze/webSocket/abc` **带** WS 头 | **400** | 只有带升级头才 400 |

结论收敛为：**请求 `permitAll` 通过了安全链，但没有走到 Tomcat 的 WS 升级处理，
而是在「安全链之后、MVC 之前」被以 400 拒绝**；而 Tomcat 的 `WsFilter` 全程无日志，
说明它根本没被注册进链。

**因此这不是前端问题，也不是 token 问题**，而是后端 `im-api` 的 **JSR-356 升级通道未生效**。

**修复方向（供后续后端专项）**，按性价比排序：

1. **改用 Spring 原生方式**：把 `@ServerEndpoint` 换成 `WebSocketHandler` +
   `WebSocketHandlerRegistry.addHandler(...).setAllowedOrigins("*")`，
   不依赖 `ServerEndpointExporter` / Tomcat `WsFilter`（改动集中在 `WebSocketServer` 与一个 `@Configuration`）；
2. 保留 JSR-356，但**显式注册 `WsFilter`**（`FilterRegistrationBean<WsFilter>` 映射 `/*`），验证 101 是否恢复；
3. 检查 `WsSci`（`ServletContainerInitializer`）是否被排除（`tomcat-embed-websocket` 在 jar 内，
   `WsFilter.class` 存在，但未进链，属可疑点）。

> 本轮已完成：前端「疯狂重连」修复 + 后端 400 的精确定位（安全链之后、Tomcat WS 升级之前）。
> 后端修复需要改 `im-api` 的 WebSocket 注册方式，属独立任务，未在本轮改动。

---

### 四、与原项目（`lilishop`（上游原项目））对比 + 最终修复

按用户提示对比了同目录下的**原始项目**，结论如下。

#### 4.1 版本与配置完全一致，所以原项目也有同样的问题

| 项 | 原项目 | 本仓库 |
|---|---|---|
| Spring Boot | 4.0.5 | 4.0.5 |
| Tomcat | 11.x（`tomcat-embed-core`） | 11.0.20 |
| framework 依赖 | 含 `spring-boot-starter-websocket` | 同 |
| `ImApiApplication` | 声明 `ServerEndpointExporter` | **文件哈希完全相同** |
| `ImSecurityConfig` | `securityMatcher` 含 `/breeze/webSocket/**` 且 `permitAll` | 同（差异仅为注释/格式） |
| `SecretKeyUtil` / `JWTTokenProperties` | 默认密钥同一常量 | 同 |

**关键差异**：**两个项目都没有显式注册 `WsFilter`**，而 Spring Boot 4 + Tomcat 11 下
`WsSci` 没有把升级过滤器挂进链（实测 TRACE 无任何 `org.apache.tomcat.websocket` 输出）。
也就是说：**这不是本仓库迁移引入的问题，原项目同样无法握手**。

#### 4.2 最终修复（`backend/im-api`）

新增 `cn.breeze.config.WebSocketFilterConfig`，显式注册 `WsFilter`（`/*`，`HIGHEST_PRECEDENCE`）。
实测同一请求：`HTTP 400` → **`101 Switching Protocols`**。

同时修掉一个易踩的坑：`WebSocketServer.onOpen/onClose` 在 `authUser == null` 时直接 NPE，
现改为记录明确原因并 `close(1008, "unauthorized")`，`UserContext.getAuthUser` 的 catch 也加了日志。

#### 4.3 顺带修复：manager-api 的 fat jar 被我之前的构建覆盖了

排查过程中发现 `backend/manager-api/target/manager-api-5.0.2.jar` 变成了 **0.57 MB 的瘦 jar**
（只有 `cn/breeze/**` 类、没有 `BOOT-INF`）——是之前为了编译 framework 跑 `install/package` 时，
在**进程占用该 jar** 的情况下覆盖造成的。后果：**一旦重启就起不来**。

已修复：停掉进程 → `mvnw -o -pl manager-api -am package -DskipTests` → 重新生成
**201 MB 的 fat jar**（含 `BOOT-INF`）→ 重新启动，`Started ManagerApiApplication` 正常。

> 教训写进这里：Windows 上**运行中的 jar 被占位时，Maven 会静默写出不完整的瘦 jar**。
> 以后重打包前先停服务，或先确认 jar 含 `BOOT-INF`。

#### 4.4 当前状态

| 项 | 状态 |
|---|---|
| WebSocket 升级（101） | ✅ 已修复并验证 |
| token 无效时的行为 | ✅ 明确 `1008 unauthorized` + 日志，不再 NPE |
| 两个服务的 JWT 密钥 | ✅ 都使用默认密钥（manager-api 已用新构建重启） |
| 端到端「用户建立连接」 | ⏳ 需要一次**真实登录**（`13011111111` / `admin` 的密码在本地库里与 README 不一致，登录返回「密码不正确」） |

> 下一步：用你自己的密码在 http://localhost:10002 登录，然后在 http://localhost:8000 刷新，
> Network → WS 应看到 `101`，服务端日志出现 `用户建立连接，sessionId: ...`。

> 结论：**前端不再「疯狂重连」**（退避 + 单条提示 + 上限 12 次）；**WS 仍连不上是后端握手返回 400**，需后端单独修。

---

## 待办

| 里程碑 | 内容 |
|---|---|
| M2 | TS 渐进引入：`api` → `stores` → `utils` → `router` → `components` 按目录批 |
| M3 | 文件名与静态路由 kebab（**无数据库参与**） |
| M4 | 消费 `packages/shared`；element-plus 改按需引入 |
| M5 | 告警 249 → 0，ratchet 收紧；CI 增加 im job |
| M6 | `SMOKE-IM.md`（含上面的 WebSocket 手工验收步骤）+ README 更新 |

---

### 五、M4 工程化治理

#### 5.1 element-plus 按需引入（M4.2）

原实现是全量引入：

```ts
import ElementPlus from "element-plus";
import "element-plus/dist/index.css";
app.use(ElementPlus, { locale: zhCn });
```

改为按需（`unplugin-vue-components` + `ElementPlusResolver`）：

```ts
// vite.config.ts
Components({ dts: "src/components.d.ts", dirs: [], resolvers: [ElementPlusResolver()] })
```

- `dirs: []`：**只处理 el-\***，不扫描 `src/components`。本地组件仍由各自的 import /
  `app.component` 注册，避免两套注册机制并存。
- 语言包改由 `App.vue` 的 `<el-config-provider :locale="zhCn">` 提供。
- 编程式 API（`ElMessage` / `ElNotification` / `ElMessageBox` / `ElLoading`）不走模板解析，
  样式在 `plugins/element.ts` 里显式引入（base / message / message-box / notification / loading / overlay）。

**构建产物对比**（`apps/im/dist` 下 js + css 合计）：

| 项 | 改造前 | 改造后 | 变化 |
|---|---:|---:|---:|
| element-plus JS | 1,008.09 kB（gzip 323.97） | **365.50 kB（gzip 125.76）** | −63% |
| element-plus CSS | 362.16 kB（gzip 48.25） | **110.68 kB（gzip 15.78）** | −69% |
| **合计** | **1,809 kB** | **935 kB** | **−874 kB（−48%）** |

> 验证方式：除了 build 成功，还拉取 dev server 编译后的 `talk-panel.vue` 产物，
> 确认 `el-*` 已被改写成 `import { ElContainer } from "element-plus/es"` +
> 组件级 `style/css.js` 引入，而不是留成运行时 `resolveComponent("el-container")`。
#### 5.2 告警清零与 lint 闸门（M5）

`lint` 脚本的 ratchet 从 `--max-warnings 172` 收紧到 **`--max-warnings 0`**。

| 层 | 规则 | 状态 |
|---|---|---|
| `.ts`（已类型化） | `eqeqeq`（always，仅放行 `== null`）、`@typescript-eslint/no-unused-vars` | **0 告警** |
| `.vue`（组件脚本未类型化） | `eqeqeq` / `no-unused-vars` 关闭 | 待后续里程碑 |

**为什么 `.vue` 层是「关闭规则」而不是「机械把 `==` 改成 `===`」**：

组件里大量比较的是后端 JSON 字段（`talk_type` / `is_top` / `user_id` / `record_id` / `messageType`），
同一字段在不同接口里既可能是 `number` 也可能是 `string`。统一改成 `===` 会在类型未对齐前**静默改变行为**，
例如 `item.is_top == 0` 在 `is_top` 为 `"0"` 时从 `true` 变 `false`，直接导致「置顶 / 取消置顶」菜单文案错误。

正确路径：先给组件层补类型 → 让 TS 报出真实的类型不一致 → 再逐个用 `===` 或
`String(a) === String(b)` 显式归一。

**`.ts` 层实际处理**：
- 43 处 `==` / `!=` 改为严格比较（数值、字符串、`typeof`、日期字段等）
- 12 处**保留** `==`，逐行加 `// eslint-disable-next-line eqeqeq -- 前后端 id 类型不一致（string vs number），需宽松比较`

**引入 `typescript-eslint`**：此前 `.ts` 文件根本没有被 ESLint 解析（无 TS 解析器），
所以「`.ts` 0 告警」是假象。接上解析器后立刻暴露出 60 处 `eqeqeq` 与 8 处未使用导入，
已全部处理。

**踩坑记录（重要）**：第一版批量删未使用变量的脚本按「整行 import」删除，
但一行里可能同时导入多个名称 —— `import { formatSize as renderSize, download, imgZoom }`
里只有前两个未使用，整行删除把**在用的 `imgZoom` 一起删掉**了，`ElNotification` 同理。
后来改为：整行 import 仅在**单绑定**时才自动删除，多绑定一律人工处理。
#### 5.3 与 `packages/shared` 的复用评估（M4.1）

结论：**im 不需要接入 `packages/shared` 的 storage / validators / http**，理由是核对后没有可安全复用的重叠面。
核对过程与依据如下。

| shared 提供 | im 现状 | 结论 |
|---|---|---|
| `storage.setStore/getStore/removeStore`（JSON 序列化 + 空串兜底） | `utils/auth.ts` 用 `localStorage` 直读直写，且 `getUserInfo()` 需要 **base64 解码**、`getToken()` 语义是 `string \| null`（调用方用真值判断） | 语义不同，替换会改变返回类型与解码逻辑，**不复用** |
| `validators`（Element 表单校验回调 `RuleValidator`） | im 原来的 `utils/validate.ts` 是 `isEmail/isMobile/isURL/isNumber/isBoolean/isWeiXin` 这类**布尔断言**，且**全仓库 0 处引用** | 纯死代码，**直接删除** |
| `http.createHttpClient`（axios 工厂 + hooks） | im 的 `utils/request.ts` 深度耦合 `element-plus` 的 403 弹窗 / 400 toast、`qs` 表单编码、`upload` 的 `apiBase` 覆盖 | 接入需要把三类差异全部做成 hooks，改的是 **WebSocket 鉴权链路的上游**，风险 >> 收益，**暂不接入** |

**当前处置**：
- 删除 `apps/im/src/utils/validate.ts`（死代码，0 引用）；
- `request.ts` / `auth.ts` 保持现状，等 im 也走「多端共享 axios 约定」时再统一迁移。

> 判断标准：复用应当降低维护成本，而不是把「两个端恰好同名」的函数强行合并。此处三者都属于后者。
---

## Less → SCSS 统一 + typecheck 清零（✅ 2026-12-01）

对齐 manager README「样式使用 SCSS」：

- 资产：ariable/global/page/talk 全部 .less → .scss；SFC <style lang="scss">
- Vite：css.preprocessorOptions.scss.additionalData 注入 @/assets/css/variable.scss（跳过自身与 
ode_modules）
- 内联 Less 变量（@bg-* / @border）改为 SCSS $ 语法
- buyer 	heme.less → 	heme.scss；workspace catalog 无 less；全仓前端统一 SCSS
- ue-tsc（strict + strictTemplates）清零；验收：	ypecheck / lint / 	est / uild 通过

详见 [MIGRATION-BASELINE.md](./MIGRATION-BASELINE.md) 顶部「状态」节。

## Vite ESM + SVG sprite 注入位（✅ 2026-12-03）

| 项 | 说明 |
|---|---|
| `package.json` `"type": "module"` | 与 Vite 8 / Node ESM 对齐 |
| `vite.config.ts` 导入 | `import svgSprite from "./vite-plugins/svg-sprite.ts"`（显式 `.ts` 后缀） |
| `injectTo` | 必须用 Vite 合法值 `body-prepend`；误写 `body-start` 会落到 `<head>`，控制台刷屏 `[div] can not be used inside the <head>` |
