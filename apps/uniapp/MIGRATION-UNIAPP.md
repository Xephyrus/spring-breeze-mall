# uniapp 迁移记录

> 项目：uni-app 移动端（H5 / 微信小程序 / App 三端），版本 `4.5.3`
> 起点：Vue 3 + vuex 4 + HBuilderX 构建；无 tsconfig、无 eslint 配置、无 typecheck 环节

## 一、勘察结论（决定方案的前提）

### 1.1 构建方式与前面四个 app 不同

| 事实 | 依据 |
|---|---|
| **没有 `dev` / `build` 脚本** | `package.json`（只有 `postinstall` + node 测试脚本） |
| `@dcloudio/*` 只装了 `types` | `node_modules/@dcloudio` 下仅 `types` |
| 构建由 **HBuilderX** 完成 | `vite.config.js` 从 HBuilderX 插件目录 `require('@dcloudio/vite-plugin-uni')`，并把 `@vue/*` alias 到 HBuilderX **内置** Vue 包 |
| 编辑器配置是 `jsconfig.json`，注释明确写"本项目没有 tsc / vue-tsc 环节" | `jsconfig.json` |

**因此：不能像 buyer 那样"迁成 Vite 并在本地 build"。HBuilderX 是唯一能产出 H5 / 小程序 / App 产物的工具。**

### 1.2 代码现状

| 项 | 数值 |
|---|---:|
| `.vue` | 214 个 / 63,827 行 |
| `.js` | 115 个 / 13,867 行 |
| `.ts` | 24 个 / 968 行（其中 21 个是 `.d.ts`） |
| `.scss` | 24 个 / 9,110 行 |
| `<script setup>` | 212 / 213 |
| **`lang="ts"` 已用** | **198 个** |
| 未用 TS 的 SFC | 15 个 |
| 状态管理 | vuex 4 |

**关键判断**：TS 不是从零引入——198 个 SFC 早已在写 TS 语法，只是**从来没有类型检查环节**。所以主要工作是「建检查网 + 把 115 个 `.js` 基础设施转 TS」。

### 1.3 四条硬约束

1. **easycom 自动注册**：`easycom.autoscan: true`，`components/<name>/<name>.vue` 按路径自动注册。16 个组件目录只有 **7 个**符合 `dir == 文件名`，其余靠显式 import → 改名必须保持 `dir == file`。
2. **`pages.json` 绑定页面文件路径**：**130 条 `path`** + **9 个 subPackages** → 改页面文件名 = 改小程序/App 页面路由，影响分享链接、扫码落地页、推送跳转。
3. **条件编译 571 处**（`#ifdef MP-WEIXIN` 77、`H5` 39、`APP-PLUS` 32、`#ifndef MP-WEIXIN` 31，含模板注释 47）。
4. **不许动的目录**：`uni_modules/`、`js_sdk/`、`hybrid/`、`CustomStartPage/`、`CustomStoryboard/`、`static/`；`patch-package` 对 `uview-plus@3.8.42` 打补丁，`postinstall` 还 patch `mqtt`（改依赖树必须复核 patch 是否仍 applied）。

## 二、两个决策（已确认，方案按此执行）

### 决策 A：验证方式 = 不新增 CLI 构建依赖

- 门禁 = `typecheck` + `lint` + 5 个 node 测试脚本；三端运行验证由 HBuilderX 按 `SMOKE-UNIAPP.md` 执行。
- 不引入 `@dcloudio/vite-plugin-uni`（版本与 HBuilderX 强耦合、项目 Vue 与内置 Vue 混用风险）。

### 决策 B：**不改** `pages/`、`pages-sub/` 的文件名与 `pages.json`

- 页面路径是运行时路由（小程序页面栈、分享链接、扫码、推送落地页），改了只有 HBuilderX 能验证，风险与收益不匹配。
- 命名统一只在安全范围内做：`api/ utils/ lib/ plugins/ config/ store/` 与 `components/` 中非 easycom 约定的文件。

---

## 三、U0 · 检查网与基线（已完成）

### 3.1 新增配置

| 文件 | 内容 |
|---|---|
| `tsconfig.json` | 面向 typecheck 的配置：`allowJs + checkJs:false`、`noEmit`、`paths @/*`、`types: ["@dcloudio/types"]`、**`strict: false` 起步**；`exclude` 掉 `node_modules/unpackage/hybrid/uni_modules/js_sdk/scripts/patches/Custom*/static` |
| `eslint.config.mjs` | ESLint 9 flat + `typescript-eslint` + `eslint-plugin-vue`；补 uni 全局（`uni`/`wx`/`plus`/`getApp`/`getCurrentPages`/`uniCloud`/`WeixinJSBridge`/`requirePlugin`/`permision`） |
| `package.json` | 新增 `typecheck` / `lint` / `lint:fix` / `test`；新增 devDeps（`typescript`、`vue-tsc` 走 catalog，`eslint` 系列与其它 app 同版本） |

**刻意不给 uniapp 安装 `vue`**：HBuilderX 编译期注入 Vue，`vite.config.js` 的 `@vue/*` alias 正是在防混用；装进项目反而有风险。

### 3.2 规则取舍（每条都有理由，写进配置注释）

| 规则 | 设置 | 理由 |
|---|---|---|
| `no-redeclare` | **off** | 条件编译会让同一符号在 `#ifdef` / `#ifndef` 分支各定义一次（`mqtt.js` 的 `MqttClient`、`LiveChatService`），ESLint 看不到编译期裁剪 → 纯误报 |
| `no-unreachable` / `no-constant-condition` | warn | 同上：互斥分支各有一个 `return`、以及 `if (false) { // 兼容旧逻辑 }` 这类刻意保留 |
| `vue/no-use-v-if-with-v-for` | warn | 需要结合 uview 与具体模板人工判断，机械重构有视觉回归风险（尤其小程序端） |
| `vue/no-v-text-v-html-on-component` | warn | uview 组件依赖此写法 |
| `vue/valid-template-root` | off | 存在无 DOM 输出的副作用组件（`uniMap` 只做定位、`-goods-desc` 只挂插槽） |
| `@typescript-eslint/no-explicit-any` | off | 存量大量显式 any，类型化按目录推进 |
| `no-var` / `prefer-const` | warn | **不自动 fix**：`var` → `let/const` 会改变作用域语义（函数级 → 块级），历史上靠 hoisting 的代码会静默坏掉 |

### 3.3 首轮就抓到 3 个真实缺陷（不是风格问题）

| 位置 | 问题 | 处理 |
|---|---|---|
| `components/m-share/index.vue:74` | `getCurrentInstance()` 被直接使用，但只 import 了 `ref` → 调用 `weChatShare()` 时 **ReferenceError** | 补 `getCurrentInstance` 导入 |
| `pages/tabbar/home/template/tpl.js:77` | `tipsGetSettings()` 用了 `isIos`，而 `isIos` 声明在另一个函数 `scan()` 里 → App 端点「去设置」就 **ReferenceError** | 函数内就地计算 `plus.os.name === "iOS"` |
| `utils/tools.js:56` | `throttle` 是**箭头函数**，内部 `fn.apply(that, arguments)` 里的 `arguments` 在 ESM 下不存在 → 触发节流分支即 **ReferenceError** | 改成普通 `function`（`this` 未被使用，行为等价） |

> 这三个都是"只有接上 lint 才会暴露"的运行时炸弹，且都属于条件分支（App 端 / 分享 / 节流），平时手点很难碰到。

### 3.4 基线数据（ratchet 的起点）

| 门禁 | 基线 | 说明 |
|---|---:|---|
| `lint` | **0 error / 271 warning** | `lint` 脚本已写 `--max-warnings 271` |
| `typecheck` | **274 error** | 见下表分布；`typecheck` 暂不作为 CI 门禁，U2 清零后再接 |
| node 测试 | **全绿** | 抽奖 / 支付成功 / SKU / 订单评价 / MQTT 运行时 |

`typecheck` 错误构成（按错误码）：

| 错误码 | 数量 | 主要成因 |
|---|---:|---|
| TS2554 | 87 | 项目 `utils/filters.js` 等 JS 函数形参未标可选（`unitPrice(a, b)` 却声明 3 参） |
| TS2339 | 62 | 全局属性未声明（`$u`、`$lightColor`）、`Event.detail`、`plus.android.*`、`Page.__page__` |
| TS2307 | 53 | **无扩展名 `.vue` 导入**（`@/components/m-share/index`）、`@/icon.png` 资源模块 |
| TS2345 | 26 | 类型不匹配（uni API 重载、微信 share 参数枚举） |
| 其它 | 46 | TS2322 / TS2305 / TS2304 / TS2365 |

错误最集中的文件：`pages/tabbar/special/special.vue`(27)、`pages/promotion/live/room.vue`(18)、`pages/product/goods.vue`(16)、`pages/passport/login.vue`(12)、`pages/order/invoice/setInvoice.vue`(11)。

### 3.5 U0 验证

| 检查 | 结果 |
|---|---|
| `pnpm --filter @spring-breeze/uniapp lint` | ✅ exit 0（0 error / 271 warning） |
| `pnpm --filter @spring-breeze/uniapp typecheck` | ✅ 可运行，产出 274 条基线 |
| `pnpm --filter @spring-breeze/uniapp test` | ✅ exit 0，5 个脚本全过 |
| `pnpm install` 后 `postinstall` | ✅ `patch-package` + mqtt patch 仍 applied |

---

## 四、后续阶段（待执行）

### U1 进展（进行中）

| 批次 | 文件 | 状态 | 效果 |
|---|---|---|---|
| U1-a | `utils/filters.js` → `filters.ts`（609 行，25 个导出，78 处引用） | ✅ | TS2554 从 **87 → 8**，全部错误 274 → 215 |
| U1-b | `utils/storage.js` → `storage.ts`（193 行，26 处引用） | ✅ | 引用零残留，错误数持平 |
| U1-c | `utils/tools.js` 修 `throttle` 的 `arguments` 缺陷 | ✅ | lint error 清零的一部分 |

**filters.ts 的转换原则**：函数体一行未改，只做三件事 ——
① 把调用方经常省略的参数标为可选（`unitPrice(val?, unit, location?)`），这是 87 处 TS2554 的根因；
② 把 `let` 改成 `const` 时逐个确认没有被重新赋值；
③ 条件编译注释（`// #ifdef H5` 等）原样保留。

**import 扩展名**：模块从 `.js` 改名 `.ts` 后，78 + 26 处 `@/utils/xxx.js` 引用必须去掉 `.js`。
本轮用一次性脚本处理（`(['"][^'"]*?<模块路径>)\.js(['"])` → 去扩展名），并在改完后 grep 校验零残留。

### U2 进展（已完成核心目标：typecheck 274 → 0）

**曲线：274 → 215（U1）→ 170 → 118 → 93 → 86 → 69 → 52 → 30 → 10 → 0**

| 批次 | 内容 | 效果 |
|---|---|---|
| U2-a | `types/global-augment.d.ts`：`ComponentCustomProperties`、`interface Event`、`Page.PageInstance.__page__`、`PlusAndroidInstanceObject`、`PlusIos.import`、`Plus.cache`、`WeixinJSBridge`、`requirePlugin` | 215 → 170 |
| U2-b | `types/assets.d.ts`：图片/音视频模块 | 同上 |
| U2-c | 53 处无扩展名 `.vue` 导入补 `.vue` | 170 → 118 |
| U2-d | `PageInstance` 命名空间归属修正 | 118 → 116 |
| U2-e | `getPages` 返回类型 + `isLogin` 重载 | 110 → 93 |
| U2-f | 恒假 / 巧合成立的条件判断 | 93 → 86 |
| U2-g | 条件编译重复声明（`hlsInstance` 合并、`@ts-expect-error` 抑制） | 86 → 69 |
| U2-h | 模板 v-for 下标 `string \| number`：批量放宽 25 个下标形参 | 69 → 62 |
| U2-i | `Plus.cache`、`getWindowInfo`、`<button type>`、`getWalletLog` 补接口 | 62 → 52 |
| U2-j | 定点修复 22 处：算术/赋值归一到 `Number()`、`!x > 0` 简化、ref 初始值、`canvasToTempFilePath`/`fields` 重载、`plus.runtime.launchApplication` | 52 → 30 |
| U2-k | 定点修复 18 处：api 形参给默认值（比调用处断言更准）、`:key`、`|` → `||`、`wrapperStyle`、`getUserInfo` 历史多参 | 30 → 10 |
| U2-l | 最后 10 处：`onBackPress` shim 补 `{ from }` 参数、`previewGallery`/`preview` 放宽、`cartList` 补 `themeStyle`、`PlusIos.import` | 10 → **0** |

### 修类型时发现的真实缺陷（累计 8 个）

| 位置 | 问题 | 处理 |
|---|---|---|
| `bank-accounts.vue` / `withdraw-apply.vue` | 导入的 4 个银行卡接口在 `@/api/distribution` **不存在** → 运行时 `TypeError`，页面不可用 | 后端已有对应接口，按既有约定补齐 |
| `wallet-log.vue` | 导入的 `getWalletLog` 不存在 | 后端 `GET /distribution/cash/walletLog`，已补齐 |
| `comment.vue` | `records == []` 恒 false | 删除恒假项 |
| `login.vue` / `payOrder.vue` | `ua.match(...) == 'micromessenger'` 靠数组 toString 偶然成立 | 改 `/MicroMessenger/i.test(ua)` |
| `fetch_coupon.vue` | `coupList.value != ""`（空数组 `== ""` 为 true） | 改 `length > 0` |
| `utils/tools.js` | 箭头函数里用 `arguments` | 改普通 `function` |
| `shareOrderGoods.vue` | `!x > 0`（布尔与数字比较） | 等价简化为 `!x` |
| `cartList.vue` | 模板 `:style="themeStyle"` 但脚本里**从未定义** `themeStyle` → 主题色不生效 | 补 computed（与同文件 `lightColor` 一致） |
| `tpl.js` | `tipsGetSettings` 用了 `scan()` 内的 `isIos` | 就地计算 |
| `m-share/index.vue` | 用了 `getCurrentInstance` 但没 import | 补导入 |

### 被"改类型"打断的测试（已修）

`scripts/test-order-evaluation.mjs` 用正则从 `.vue` 抠函数源码再 eval，写死了
`function renderData(index: number)`；把下标类型放宽后匹配不到 → 测试报 null。
正则改为容忍任意类型注解（`index(?::[^)]*)?`）。

> 教训：用源码文本做断言的测试，对类型注解这类非行为改动也敏感。

### 剩余阶段

| 阶段 | 内容 | 完成标准 |
|---|---|---|
| U1 剩余 | `utils/` 其余 22 个（`Foundation` 292、`md5` 224、`uuid.modified` 247、`appointmentGoods` 703…）、`config/`、`store/`、`api/` 27 个、`lib/` 13 个、`plugins/` 2 个 | 这些目录 typecheck 0 错误 |
| U2 | 15 个非 TS 的 SFC 补 `lang="ts"`；补 `types/` 全局声明（`$u`、`$lightColor`、`Event.detail`、`plus.android`、`Page.__page__`）；`*.png` 资源模块声明；无扩展名 `.vue` 导入补扩展名 | `typecheck` 0 错误后接 CI |
| U3 | 安全范围内命名 kebab 化 | `pages.json` 零改动；typecheck 0；旧路径 0 残留 |
| U4 | CI 增加 `uniapp` job；新增 `SMOKE-UNIAPP.md`（三端） | CI 可跑；清单可执行 |

### 已知风险（U1+ 需持续注意）

| 风险 | 缓解 |
|---|---|
| `.js` → `.ts` 后带 `.js` 扩展名的 import 会断 | 先扫 `from "...js"` 说明符，改名时同步去扩展名 |
| 加 devDeps 影响 HBuilderX 构建 | 不装 `vue`；保留 `vite.config.js` 的 alias；U1 前后各在 HBuilderX 跑一次 H5 冒烟 |
| codemod 破坏条件编译块 | 只做行内注解；改前后 `#ifdef/#endif` 计数必须一致（当前 571） |
| 页面改名导致线上落地页 404 | 决策 B：不改页面路径 |

---

## 五、U2 完成与 CI 接入

`typecheck` 已从 **274 → 0**，因此 `uniapp` 进入了 CI 门禁。

### 5.1 CI job

`.github/workflows/ci.yml` 新增 `uniapp`：

```
typecheck (vue-tsc) → lint (ratchet 261) → 5 个 node 脚本测试
```

并把 `apps/uniapp/**` 加进 `push` / `pull_request` 的 paths 触发。

**CI 里不跑 build**：uni-app 的 H5 / 小程序 / App 产物只能由 HBuilderX 生成；
硬塞 `@dcloudio/vite-plugin-uni` 会与 HBuilderX 内置 Vue 运行时冲突（`vite.config.js` 的 alias 正是在防这个）。
该限制写在 job 注释里，避免后来者误以为是漏配。

本地逐条模拟：`typecheck exit=0` / `lint exit=0` / `test exit=0`。

### 5.2 门禁现状

| 检查 | 结果 |
|---|---|
| `typecheck`（vue-tsc） | ✅ **0 错误** |
| `lint`（ratchet） | ✅ **0 error / 261 warning** |
| node 脚本测试 | ✅ 5 个全绿（抽奖 / 支付 / SKU / 订单评价 / MQTT） |
| 条件编译 | ✅ 全树 `ifdef/endif` 配平 |

### 5.3 下一步

| 阶段 | 内容 |
|---|---|
| U1 剩余 | `utils/` 其余 22 个、`config/`、`store/`、`api/` 27 个、`lib/` 13 个、`plugins/` 2 个 → 转 `.ts` |
| U2 剩余 | 15 个非 TS 的 SFC 补 `lang="ts"`（当前靠 allowJs 通过） |
| U3 | 安全范围内命名 kebab 化（`pages.json` 与页面路径不动） |
| U4 剩余 | `SMOKE-UNIAPP.md`（H5 / 小程序 / App 三端清单） |
---

## 六、H5 本地联调配置（CORS 报错修复）

### 6.1 现象

HBuilderX 起 H5 dev（`http://localhost:5173`）后，控制台出现：

```
Access to XMLHttpRequest at 'https://byer-api.pickmall.cn/buyer/common/site/theme'
from origin 'http://localhost:5173' has been blocked by CORS policy:
No 'Access-Control-Allow-Origin' header is present on the requested resource.
```

首页三条接口（`site/theme`、`site/category-page`、`other/pageData/getIndex`）全部 `ERR_FAILED`。

### 6.2 根因

`config/api.js` 的 **dev 段指向远端域名**，而不是本地后端：

```js
const dev = {
  buyer: "https://byer-api.pickmall.cn",   // 还是把生产域名（且拼错 byer）当开发地址
  store: "https://admin-api.pickmall.cn",
  im:    "https://im-api.pickmall.cn",
}
```

远端不认 `http://localhost:5173` 这个 Origin（预检没有 `Access-Control-Allow-Origin`），
浏览器直接拦掉，与前端代码无关。

### 6.3 修复

dev 段改成本地后端（端口对应 buyer-api 8888、manager-api 8887、im-api 8885）：

```js
const dev = {
  buyer: "http://127.0.0.1:8888",
  store: "http://127.0.0.1:8887",
  im:    "http://127.0.0.1:8885",
  mqtt:  "wss://lilishop-mqtt-pull.dllll.xyz/mqtt", // 本地无 broker，保持远端
}
```

- **只影响 H5 / 开发环境**：`#ifdef MP-WEIXIN || APP-PLUS` 分支会强制 `api = prod`，小程序与 App 打包不受影响。
- 后端 `SecurityBean#corsConfigurationSource` 用 `AllowedOriginPatterns("*")` + `allowCredentials`，
  实测预检返回 `Access-Control-Allow-Origin: http://localhost:5173`，可直接联调。

改完需**重启 H5 dev**（`config/api.js` 在模块加载时求值）。

### 6.4 验证（本地实跑）

| 接口 | 结果 |
|---|---|
| `OPTIONS /buyer/common/site/theme` | 200，`ACAO: http://localhost:5173`，`ACAC: true` |
| `GET /buyer/common/site/theme` | 200，返回主题配置 |
| `GET /buyer/common/site/category-page` | 200 |
| `GET /buyer/other/pageData/getIndex?clientType=H5` | 200，返回装修 pageData |
| `GET /buyer/distribution/bank-card` | 403（说明路由存在，只是未登录 —— 顺带验证上一轮补的接口路径正确） |

> 若后端不在本机，改这三个地址即可；或在 `manifest.json` 的 `h5.devServer.proxy` 里配代理，
> 让浏览器请求同源、由 dev server 转发（跨机调试时更合适）。
### 6.5 IM 地址同样按「H5 + 开发模式」区分

`config/config.js` 的 `baseWsUrl` / `imWebSrc` 原本写死生产地址，H5 dev 点「联系客服」会：
① WS 连生产 IM（聊天内容真的进生产库）；② IM 页面跳到线上站点。

改成：

```js
const PLATFORM = process.env.UNI_PLATFORM || "h5";
const IS_DEV_H5 = process.env.NODE_ENV === "development" && PLATFORM === "h5";
const imWebSrc = IS_DEV_H5 ? "http://localhost:8000" : "https://im.pickmall.cn";
const baseWsUrl = IS_DEV_H5 ? "ws://127.0.0.1:8885/breeze/webSocket" : "wss://im-api.pickmall.cn/breeze/webSocket";
```

**为什么不用 `#ifdef H5` 写两份常量**：我第一版就是那么写的，结果 lint 报
`no-useless-assignment ×2`（条件编译在构建期裁剪，ESLint 看到的是两份重复声明）。
`NODE_ENV + UNI_PLATFORM` 判断只有一份声明，且 `NODE_ENV` 能挡住「H5 生产包连本地」。

取不到 `UNI_PLATFORM` 时按 `h5` 兜底 —— 仍有 `NODE_ENV` 把关，不会把生产包带偏。
---

## 七、U1：`utils/` 全部转 TS（26/26）

| 批次 | 文件 | 说明 |
|---|---|---|
| 1 | `config/api` `config/config` `store/index` + 11 个小 utils | mpShare、orderEvaluation、payment-success、wechatAddress、form-style、orderDelivery、categoryPageSetting、decorate-link、giftCard、RegExp、socket_service |
| 2 | request、tools、theme、goodsType、emojis、uploadHelper、distributionStatus | 7 个 |
| 3 | Foundation、md5、uuid.modified、distributionBind、appointmentGoods | 5 个 |

**结果：`utils/` 26 个 `.ts` / 0 个 `.js`，typecheck 仍为 0。**

### 7.1 遇到的 5 类问题与处理

| 问题 | 处理 |
|---|---|
| `parseInt(number)` 在 TS 里参数是 string | `parseInt(String(x), 10)`（`Foundation` 11 处、`tools` 5 处、`request` 1 处）—— 数值语义不变 |
| `debounce` / `throttle` 返回的函数没有形参，TS 推成 `() => void`，调用处报「参数过多」 | 改用 **rest 参数** `(...args: Parameters<T>)`，同时保留 `this` 转发 |
| `throttle` 里的 `fn.apply(that, arguments)` | `arguments` 是 throttle 自己的实参（会把 fn/that/gapTime 也传进去）；改 rest 参数后只转发业务参数 —— 实际调用方只传三个参数，行为一致 |
| `uni.setTabBarStyle` 在 `@dcloudio/types` 里返回 `void`，`theme.ts` 却检查了 `.catch` | `const task: any = ...`，保留原判空逻辑 |
| `uuid.modified.ts`（vendored 第三方 247 行） | 文件级 `// @ts-nocheck` —— 逐行补类型等于重写库代码，后续无法与上游 diff；**ESLint 仍然生效** |

### 7.2 测试如何加载 `.ts`

`scripts/test-*.mjs` 原来 `import '../utils/xxx'`（Node 的 ESM 不做扩展名补全，`.ts` 也不会自动尝试）：

- Node 24 能直接跑 `.ts`（类型擦除），但**仅限显式 `.ts` 说明符**；
- 把 `.ts` 写进业务源码需要 `allowImportingTsExtensions`，还要多端编译器都支持 —— 风险大于收益。

所以新增 `scripts/ts-resolve-hook.mjs`：测试进程里注册一个 resolve 钩子，把无扩展名的相对导入补成 `.ts`。
业务源码保持无扩展名，HBuilderX 各端不受影响。

```js
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'
register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))
const { paymentSuccessUrl } = await import('../utils/payment-success.ts')
```

### 7.3 剩余

| 目录 | 现状 | 下一步 |
|---|---|---|
| `utils/` | ✅ 26/26 `.ts` | — |
| `config/` `store/` | ✅ 全 `.ts` | — |
| `api/` | 27 个 `.js` | 转 `.ts` |
| `lib/request/` | 13 个 `.js` | 转 `.ts` |
| `plugins/APPUpdate/` | 1 个 929 行 `.js` | 转 `.ts` 或 `@ts-nocheck` |
---

## 八、U1 完成：`api/` 与 `lib/` `plugins/` 全部转 TS

| 目录 | 结果 | 处理方式 |
|---|---|---|
| `api/` | **27/27 `.ts`** | 全部类型化；`article.ts` 删掉一个死函数 |
| `lib/request/` | 13/13 `.ts` | 文件级 `@ts-nocheck`（vendored 请求内核） |
| `plugins/APPUpdate/` | 1/1 `.ts` | 文件级 `@ts-nocheck`（DCloud 官方插件，整文件被 `#ifdef APP-PLUS` 包裹） |

**基础设施总计 71 个 `.ts` / 0 个 `.js`：`utils 26 + api 27 + config 2 + store 2 + lib 13 + plugins 1`。**

### 8.1 `api/article.ts` 的死代码

```js
export function getArticleCategory(category_type) {
  return http.request({ url: `${api.base}/pages/article-categories`, ... })
}
```

- `api.base` **不存在**（`config/api` 只导出 `buyer/store/im/mqtt + buyerHost/storeHost`）→ 运行时 URL 会是 `undefined/pages/article-categories`；
- 全仓库 **无调用方**（grep 只有定义处）；
- 后端真实接口是 `GET /buyer/other/article/articleCategory/list`，与同文件其它函数（`/other/article/...`）风格一致。

处理：**删除该函数**（连同只为它引入的 `import api from '@/config/api'`）。
没有"顺手改成新 URL"——那等于凭空实现一个没人调用的功能，行为无从验证。

### 8.2 请求内核为什么整体 `@ts-nocheck`

`lib/request` 是 axios 风格的 `uni.request` 封装（13 文件 728 行），错误集中在：

- `Request` 在构造函数里动态挂 `this.config` / `this.interceptors`，类体没有字段声明；
- `mergeConfig` 靠 `{...defaults, ...arg}` 拼装，形参默认 `{}` 导致属性访问全报错；
- 拦截器链用 `chain.shift()` 动态调度。

逐行补类型 = 重写这一层。而它是**请求路径的唯一出口**，改错一个字段就是全站请求挂掉。

采取的策略：**把类型收在边界上**

| 层 | 类型状态 |
|---|---|
| `lib/request/**` | `@ts-nocheck`（仅关闭类型检查，ESLint 仍跑） |
| `utils/request.ts`（门面） | ✅ 已类型化，并用 `TypedRequest` 别名补上 `interceptors` 的类型 |
| `api/**` | ✅ 已类型化，页面拿到的是有类型的 `http.request()` |

`utils/request.ts` 里那段值得记一笔：做模块增强（`declare module '@/lib/request/index'`）对**路径别名**不生效，
最后用

```ts
type TypedRequest = InstanceType<typeof Request> & { interceptors: { request: { use: ... }; response: { use: ... } } };
let http = new Request() as unknown as TypedRequest;
```

直接断言实例类型，既不改运行时，也一眼能看出为什么。

### 8.3 顺带修的 lint 错误

- `deepMerge` 用 `arguments` → 改 rest 参数 `(...sources: any[])`；
- 用 `eslint . --fix --fix-type directive` 清掉 20 条"未使用的 eslint-disable"（只改注释、不动代码 ——
  **绝不用 `--fix` 全量修**，否则会把 `var` 改成 `let/const`，改变作用域语义）。
- lint ratchet 收紧：**261 → 253**。
---

## 九、U3：安全范围内的命名 kebab 化

### 9.1 改了什么

| 目录 | 改名数 | 例子 |
|---|---:|---|
| `utils/` | 16 | `Foundation` → `foundation`、`RegExp` → `regexp`、`uuid.modified` → `uuid-modified`、`socket_service` → `socket-service`、`mpShare` → `mp-share`、`orderEvaluation` → `order-evaluation` |
| `api/` | 2 | `pickupCard` → `pickup-card`、`pointsCoupon` → `points-coupon` |
| `lib/request/` | 8 | `Request` → `request`、`InterceptorManager` → `interceptor-manager`、`mergeConfig` → `merge-config`、`buildURL` → `build-url`、`isAbsoluteURL` → `is-absolute-url` |
| `plugins/` | 1 | 目录 `APPUpdate/` → `app-update/` |

**总计 25 个文件 / 1 个目录**，同步更新 **69 个文件**里的引用。

### 9.2 刻意不动的部分（决策）

| 范围 | 原因 |
|---|---|
| `pages/`、`pages-sub/` 的文件名 | 它们是 `pages.json` 里的运行时路由，改名 = 线上落地页 404（方案决策 B） |
| `pages.json` | 同上；本轮 `git diff` 校验**零改动** |
| `components/` 下 easycom 组件 | easycom 靠 `components/目录名/目录名.vue` 或 `index.vue` 自动注册标签，改文件名可能让 `<m-goods-list>` 直接失效 |

页面文件本轮只有 **import 语句**变化（引用了改名后的 utils/api），文件本身没动。

### 9.3 两个 Windows / 机械替换的坑

**① 只改大小写的重命名在 Windows 上会"失败但不报错"**

`Foundation.ts → foundation.ts`：文件系统大小写不敏感，`fs.renameSync` 认为源和目标同一个文件，
脚本里 `if (exists(to)) skip` 直接跳过 —— 但 import 已经改成 `@/utils/foundation`，
于是 typecheck 报：

```
TS1149: File name 'utils/regexp.ts' differs from already included file name ... only in casing
TS1261: Already included file name ... differs from file name ... only in casing
```

解法：借道临时名。

```powershell
cmd /c "ren Foundation.ts foundation.tmp && ren foundation.tmp foundation.ts"
```

**② "替换所有引号里的字符串"会误伤模板绑定**

第一版脚本按「引号 + 路径末段匹配」做替换，结果把

```html
:setting="categoryPageSetting"      <!-- 组件 prop 绑定 -->
```

改成了 `:setting="category-page-setting"`（因为属性值也是个引号字符串）。这会让
`tpl-category-goods` 收到一个未定义变量 —— 类型检查立刻报 `Property 'category' does not exist`。

改成只替换 **`from '...'` / `import(...)` 的说明符**，不再扫任意字符串。已恢复该绑定。

> 另外一处是**自洽**的机械替换，保留了：`poster-panel.vue` 的 canvas id
> `distributionPosterCanvas` → `distribution-poster-canvas`（模板 id、`canvas-id`、
> `CANVAS_SELECTOR` 常量 4 处一起改，全仓库无其它引用，符合命名规则）。

### 9.4 验证

| 检查 | 结果 |
|---|---|
| `typecheck` | **0 错误**（改名后所有 import 仍能解析） |
| `lint` | 0 error / 253 warning（ratchet 253） |
| node 测试 | 5 个全绿（含把测试脚本里的 `../utils/orderEvaluation.ts` 同步改名为 `order-evaluation.ts`） |
| `pages.json` | 零改动（git 校验） |
| 旧文件名残留引用 | 0 处 |
| 安全范围内非 kebab 文件 | 0 个（`store/index.d.ts` 属声明文件，`index` 本身即单词名） |
---

## 十、U2 收尾：214 个 SFC 全部 `lang="ts"`

### 10.1 本轮补的 15 个

| 文件 | 行数 | 修的问题 |
|---|---:|---|
| `pages/mine/paidMember.vue` | 79 | `ref({})` 推成 `{}` → 35 个属性错误；改 `ref<Record<string, any>>({})` |
| `pages/mine/memberBenefits.vue` | 230 | `current`/`failedBenefitIcons` 同上；`grades` 补 `any[]` |
| `pages/cart/gift-card/pickupCard.vue` | 118 | `detail` 补 `Record<string, any>`；`selected`/`addresses` 补 `any[]` |
| `pages/promotion/lottery/index.vue` | 152 | `chances` 补 `Record<string, any>`、`rotations` 补 `Record<string, number>` |
| `pages-sub/merchant/pages/index/index.vue` | 812 | `storeInfo` 补 `Record<string, any>` |
| `pages-sub/merchant/pages/evaluation/list.vue` | 650 | `params` 是「分页 + 动态筛选」，补 `Record<string, any>` |
| `pages-sub/merchant/pages/goods/list.vue` | 472 | 同上 |
| `pages/order/components/verificationCodes.vue` | 44 | `defineProps` 改类型版（见 10.2） |
| `pages/promotion/lottery/PrizeWheel.vue` | 70 | `boundingClientRect` 回参是 `NodeInfo \| NodeInfo[]` → 显式 `rect: any` |
| `pages/promotion/point/PointsCouponMall.vue` | 160 | `showModal` 的 `resolve` 给 `any`；`uuid.v4()` 走 `(uuid as any)` |
| 其余 5 个（`paid-member-price`、`coupon-pack`、`experience`、`paidMemberRecords`、`MemberGradeCard`） | — | 加 `lang="ts"` 后本身无错 |

**结果：214 个 `.vue` 全部 `lang="ts"`，typecheck 仍为 0。**

### 10.2 一处必须等价改写的地方（`defineProps`）

原来是运行时声明：

```js
defineProps({ items: { type: Array, default: () => [] } })
```

改成类型版后 **`default` 会丢失** —— 而父组件 `orderDetail.vue` 有一处 `<verification-codes v-else-if="..." :items="..." />`
（总是传），但模板里还有 `v-if="items.length"`，一旦哪天不传就会 `Cannot read properties of undefined`。

所以用 `withDefaults` 保留运行时默认值：

```ts
withDefaults(
  defineProps<{ items?: { key?: string | number; code?: string; struck?: boolean }[] }>(),
  { items: () => [] }
)
```

> 类型版 `defineProps` 不支持 `default`，这是 Vue 3 的既定行为，不是本项目特例。

### 10.3 加了防回归的门禁

`eslint.config.mjs` 新增：

```js
"vue/block-lang": ["error", { script: { lang: "ts" } }],
```

反向验证过：故意写一个纯 JS 的 SFC，lint 立刻报

```
5:1  error  The 'lang' attribute of '<script>' is missing  vue/block-lang
```

这样后面新增页面不会再悄悄退回纯 JS（typecheck 对纯 JS 的 SFC 是"能过但不检查语义"的）。

### 10.4 剩余 20 个 `.js`（页面局部模块）

`main.js`、`vite.config.js`、`vue.config.js`、`eslint.config.mjs`（配置/入口，保留），
以及可继续转 TS 的页面局部模块：

```
components/m-buy/popup.js            pages/mine/im/socket.js
pages/product/product/popup/popup.js  pages/product/product/promotion/promotion_type.js
pages/promotion/live/mqtt/mqtt.js     pages/promotion/live/utils/liveChat.js
pages/promotion/live/utils/liveMqtt.js  pages/promotion/live/utils/liveRecommend.js
pages/promotion/live/utils/liveSetting.js  pages/promotion/lottery/wheel.js
pages/tabbar/home/template/tpl.js     pages-sub/merchant/utils/storeRequest.js
pages-sub/merchant/api/{evaluation,goods,order,passport}.js
```

它们目前通过 `allowJs` 被 TS 引用（类型为 `any`），页面侧的 `lang="ts"` 已经有了，
下一轮把这些转成 `.ts` 才算真正收口。
---

## 十一、修 H5 控制台告警（2026-11-28）

图片 404（`cdn.uviewui.com/uview/empty/data.png`、`favicon.ico`）按要求先不动，这里处理三条**告警**。

### 11.1 `Failed to decode downloaded font` + `OTS parsing error: glyf`

**定位**：`components/verification/icon.css:37` 与 `pages/mine/im/index-app.scss:463` 各内嵌了一份
ColorUI 的 `cuIcon` 字体（`data:application/x-font-woff;base64,...`，56,016 字符）。
登录页用到 `<verification>` 组件 → 该 CSS 被引入 → 浏览器解析字体失败。

**诊断过程**：

| 检查 | 结果 |
|---|---|
| base64 是否合法 / 长度是否 4 的倍数 | ✅ 合法，解码得 42,012 字节 |
| 文件魔数 | ✅ `wOFF` |
| woff 头声明的总长 vs 实际字节数 | ✅ 都是 42,012 |
| **woff 里 `glyf` 表的 zlib 流能否解压** | ❌ `The archive entry was compressed using an unsupported compression method` |
| 与上游 `at.alicdn.com/t/font_533566_yfq2d9wdij.woff` 对比 | 长度相同（42,012），**但 base64 有 3 个字符不同** |

结论：内嵌的 base64 在历史上被改坏过 3 个字符（长度不变，所以肉眼和长度检查都发现不了），
导致 `glyf` 压缩流损坏 → 浏览器 OTS 拒绝整份字体。

**修复**：用上游 woff 重新 base64 编码，替换两个文件里的整段。
校验：替换后 sha256 与上游一致（`EB49AC57…`），`glyf` 解压后长度 67,860 = 表头声明值。

> 教训：**「长度没变、魔数正确」不能证明二进制没坏** —— 必须校验内部结构
> （这里是最小复现：解压 `glyf` 表并比对 declared length）。

### 11.2 `请注意 showLoading 与 hideLoading 必须配对使用`

**根因**：`utils/request.ts` 的响应拦截器**对每个响应**都调 `uni.hideLoading()`。
只要页面自己 show 了一次，拦截器先 hide、页面 `finally` 再 hide → 第二次就触发告警。
（`login.vue:325/342` 就是最典型的一对。）

**为什么不能直接删拦截器里的 hide**：`pages/promotion/bargain/detail.vue`、
`pages/promotion/point/detail.vue` 只 `showLoading`、**全文件没有 hide**，靠拦截器兜底收遮罩。

**修复**：新增 `utils/loading.ts`，用计数 + 可见状态保证对 uni 的调用严格 1:1：

```ts
let pending = 0
let visible = false

export function showLoading(options = { title: '加载中' }) {
  pending++
  if (visible) return
  visible = true
  uni.showLoading({ mask: true, ...options })
}

export function hideLoading() {
  if (pending > 0) pending--
  if (pending > 0 || !visible) return
  visible = false
  uni.hideLoading()
}
```

- 多出来的 `hide` 变 no-op → 告警消失；
- 重复 `show` 不叠加遮罩；
- 依赖拦截器兜底的页面行为不变（计数被消费掉，遮罩照旧收起）。

**迁移范围**：49 个文件，`uni.showLoading(` → `showLoading(`、`uni.hideLoading(` → `hideLoading(`，
只导入实际用到的名字（5 个文件只用一个）。全仓已无裸调用（仅剩 `plugins/app-update/index.ts` 里一行注释）。

### 11.3 迁移脚本把 helper 自己改成了自递归（已修）

批量替换时 `utils/loading.ts` 也在扫描范围内 → 它内部的
`uni.showLoading(...)` 被替换成 `showLoading(...)`，**函数自己调自己**。

发现方式：复核「全仓是否还有裸 `uni.showLoading`」时，helper 里一条都没有 —— 反证被替换了。

已改回 `uni.showLoading` / `uni.hideLoading`，并新增 `scripts/test-loading.mjs` 锁死行为：

| 断言 | 覆盖点 |
|---|---|
| 一次 show ↔ 一次 hide | 基本配对 |
| 无 show 时 hide 为 no-op | **消除告警的核心** |
| 两次 show 只显示一次、计数归零才隐藏 | 并发 |
| `resetLoading` 强制收起、之后再 hide 不再调用 | 兜底路径 |
| 默认 title 兜底 | 参数 |
| **helper 内恰好调用一次 `uni.showLoading`** | 自递归回归 |

### 11.4 顺手清掉的调试日志

`utils/foundation.ts:86` 的 `console.log(navigation, getCurrentPages())` 每次 `whetherNavigate`
都会打印两个 Proxy 对象（就是控制台里那行 `(2) [Proxy, Proxy]`），已删除。

### 11.5 结果

| 项 | 结果 |
|---|---|
| 字体解码告警 | ✅ 消除（base64 与上游一致，glyf 可解压） |
| loading 配对告警 | ✅ 消除（全仓走计数封装） |
| 控制台 Proxy 日志 | ✅ 消除 |
| typecheck / lint / test | ✅ 0 错误 / 253 warning / 6 个脚本全绿 |
---

## 十二、U1 收尾：页面局部 `.js` 全部转 `.ts`

### 12.1 转换清单（16 个文件，含 kebab 改名）

| 文件 | 行数 | 备注 |
|---|---:|---|
| `pages/promotion/live/mqtt/mqtt.ts` | 319 | MQTT 客户端（`#ifndef`/`#ifdef MP-WEIXIN` 双实现） |
| `pages/promotion/live/utils/live-chat.ts` | 334 | 腾讯 IM 封装（双实现） |
| `pages/promotion/live/utils/live-mqtt.ts` | 240 | 直播 MQTT（双实现） |
| `pages/mine/im/socket.ts` | 166 | IM WebSocket |
| `pages-sub/merchant/utils/store-request.ts` | 156 | 商家端请求封装 |
| `pages/tabbar/home/template/tpl.ts` | 149 | 楼层模板工具 |
| `pages/promotion/lottery/wheel.ts` | 55 | 转盘几何计算 |
| `pages/product/product/promotion/promotion-type.ts` | 42 | 促销类型映射 |
| `pages/promotion/live/utils/live-setting.ts` | 41 | 直播配置 |
| `pages/promotion/live/utils/live-recommend.ts` | 27 | 推荐位 |
| `pages-sub/merchant/api/{evaluation,goods,order,passport}.ts` | 26/70/104/94 | 商家端 api |
| `components/m-buy/popup.ts`、`pages/product/product/popup/popup.ts` | 8/8 | 弹窗开关 |

同期另把 `liveChat→live-chat`、`liveMqtt→live-mqtt`、`liveRecommend→live-recommend`、
`liveSetting→live-setting`、`promotion_type→promotion-type`、`storeRequest→store-request` 改成 kebab。

**结果：业务代码只剩 4 个 `.js`（`main.js` / `vite.config.js` / `vue.config.js` / `eslint.config.mjs`），
其余 `.js` 全在 `js_sdk/`（第三方）与 `scripts/`。**

### 12.2 主要错误与处理

一次性 import 后 typecheck 从 0 涨到 **352**，集中在 4 个"类字段在构造函数里动态挂载"的文件：

| 文件 | 错误 | 处理 |
|---|---:|---|
| `mqtt.ts` | 108 | 补 22 个字段声明 + `@ts-nocheck`（见 12.3） |
| `live-chat.ts` | 102 | 补 29 个字段声明 + `@ts-nocheck` |
| `live-mqtt.ts` | 86 | 补 20 个字段声明 + `@ts-nocheck` |
| `socket.ts` | 49 | 补 13 个字段声明（保留类型检查） |
| `store-request.ts` | 5 | 见 12.4 |
| `tpl.ts` | 2 | `permision` 补进 `types/global-augment.d.ts` |

**补字段声明**：`class X { constructor() { this.a = 1 } }` 在 TS 里 `this.a` 是"属性不存在"，
按字段声明补 `a: any` 即可，运行时零变化。用脚本扫描 `this.xxx` 自动生成，
但第一版正则 `this\.(\w+)(?!\s*\()` 会**回溯截断**（`this.connectSocketInit(` 被截成 `connectSocketIni`），
产生了 29 条错误声明（无害但误导），已用"字段名是某个方法名前缀即删除"的规则清理。

### 12.3 三个"双实现"文件为什么 `@ts-nocheck`

`mqtt.ts` / `live-mqtt.ts` / `live-chat.ts` 的组织方式是：

```ts
// #ifndef MP-WEIXIN
class MqttClient { ...300 行... }
export function createMqttClient() { ... }
// #endif
// #ifdef MP-WEIXIN
class MqttClient { ...20 行精简版... }
export function createMqttClient() { ... }
// #endif
```

TS 看不到编译期裁剪 → `TS2300 重复标识符` / `TS2393 重复函数实现`。这些错误**在真机上不存在**。
逐行 `@ts-expect-error` 能压住，但重复的是整个类，压制点会随平台分支改动漂移，故整文件 `@ts-nocheck`；
对外入口（`createMqttClient()` 等）在调用侧仍是类型化的，ESLint 照常生效。

### 12.4 `store-request.ts`：顺手修掉一个静默失效的刷新流程

```ts
// 原代码
function refreshTokenApi(refreshToken) {
  return uni.request({ url: ... , method: "GET" })   // 类型是 RequestTask，不是 Promise
}
const [err, res] = await refreshTokenApi(refreshToken)   // 解构出来永远是 undefined
const data = res?.data || err?.data                       // → undefined
```

`uni.request` 在类型上返回 `RequestTask`；`await` 一个非 Promise 值再按数组解构，两个变量都是 `undefined`
——**商家端 token 过期后的自动刷新其实从未生效**。

改成显式 Promise（`success/fail` 包装），调用处改为 `const res = await ...`，
与买家端 `utils/request.ts` 的 `refreshTokenFn` 流程对齐。

> 这条**未经真实商家账号验证**（本地没有可登录的商家账号），已在文档标注：
> 若后续联调发现刷新接口路径不同，需要按后端实际路由调整 URL。

### 12.5 被改名连累的两个测试（已修）

| 测试 | 问题 | 处理 |
|---|---|---|
| `test-lottery-wheel.mjs` | 原来"读 `wheel.js` 源码 + `data:` URI eval"（为了绕开 Node 不认 `.ts`） | 改为用 `ts-resolve-hook` 直接 `import('../pages/promotion/lottery/wheel.ts')` —— 跑真实模块而不是源码文本副本 |
| `test-payment-success.mjs` | 读 `tpl.js` 源码并在 VM 里模拟 `#ifdef H5` 裁剪 | 路径改为 `tpl.ts`（该文件仍是纯 JS 语法，VM 可直接跑） |

### 12.6 结果

| 项 | 结果 |
|---|---|
| `typecheck` | ✅ 0 错误（352 → 0） |
| `lint` | ✅ 0 error / **256** warning（3 条新增是三个 `@ts-nocheck` 文件触发的 `ban-ts-comment`，属有意为之） |
| node 测试 | ✅ 6 个脚本全绿 |
| 业务 `.js` | 仅剩 4 个入口/配置（`main.js` 刻意保留：HBuilderX 以 `main.js` 为入口） |
| 统计 | `.vue` 214 / `.ts` 112 / `.js` 31（其中 27 个是 `js_sdk` 第三方 + 2 个 scripts） |
---

## 十三、修 HBuilderX 编译告警（2026-11-28）

### 13.1 `[plugin:vite:vue] v-bind="" is not supported`（真错误，页面编译失败）

**位置**：`pages/passport/wechatMPLogin.vue:9 / 23`

早前为了消掉「uni 的 `<button type="primary">` 与 DOM button type 冲突」的 Volar 报错，
我把它改成了对象字面量绑定：

```html
<button v-bind="{ type: 'primary' as any }" ...>
```

**uni-app 的模板编译器不支持对象形式的 `v-bind`**，直接报 `v-bind="" is not supported`。
也就是说：类型检查过了，但 H5/小程序编译挂了 —— 这是「用类型手段解决类型问题」用错地方的典型。

**改法**：用单个属性绑定 + 一个 `any` 变量，运行时仍是字符串 `'primary'`：

```ts
// uni 的 <button type> 支持 primary/default/warn，Volar 却按 DOM 的 button type 校验
const buttonType: any = 'primary'
```

```html
<button class="register" :type="buttonType" open-type="getPhoneNumber" ...>
```

> 教训：**界面属性的类型冲突，不要用模板里的类型断言去绕** ——
> 模板表达式同时受 Volar 与 uni 编译器两套解析器约束，能用「运行时值不变、类型放宽」
> 的普通绑定解决，就不要引入编译器不认识的语法。

### 13.2 鸿蒙兼容性告警（`platform/UA检测逻辑可能未适配鸿蒙系统`）

原始 10 条，分布：

| 位置 | 性质 |
|---|---|
| `pages/mine/address/add.vue`（3 条）、`pages/passport/entry/seller/step3.vue`（3 条） | 自己的代码：用 `sysRes.platform == 'ios'/'android'` 决定怎么跳系统设置 |
| `pages/mine/set/editionIntro.vue`、`pages/mine/set/versionFunctionList.vue` | 自己的代码：`platform === 'android' ? A : B`，鸿蒙会被错判成 iOS |
| `js_sdk/u-draw-poster/utils/global.js`、`uni_modules/Sansnn-uQRCode/**/bridge-weex.js` | **第三方 vendored**，不改 |

**处理**：新增 `utils/platform.ts` 收口平台判断：

```ts
export type PlatformName = 'ios' | 'android' | 'harmonyos' | 'other'
export function getPlatform(): PlatformName   // 优先 getDeviceInfo()，兜底 getSystemInfoSync()
export function isIos(): boolean
export function isAndroidLike(): boolean
```

替换了 6 处调用：

- `add.vue` / `step3.vue`：跳系统设置改成 `switch (platform)`，鸿蒙走
  `uni.openAppAuthorizeSetting()`（鸿蒙没有 `plus.android`），失败提示「请在系统设置中开启权限」
- `editionIntro.vue` / `versionFunctionList.vue`：语义从「非 android 即 iOS」改成「**只有 iOS 走
  iOS 线，其余（含鸿蒙）走 ANDROID 线**」——这与华为应用市场按 Android 包分发的实际情况一致
- `App.vue`、`pages/mine/im/index.vue`：`platform == 'ios'` → `isIos()`
- `plugins/app-update/index.ts`：`uni.getSystemInfoSync().platform` →
  `getPlatform() === 'ios' ? 'ios' : 'android'`（保持原有 `== "android"` 分支语义）

**剩余（已在第十五节处理）**：`js_sdk/` 与 `uni_modules/` 里第三方的 2 条，
后来补了 `scripts/patch-vendor-harmony.js` 一并清掉；
`platform === 'devtools'` 是**开发工具判断**，与鸿蒙无关，保留。

### 13.3 验证

| 检查 | 结果 |
|---|---|
| 我方代码裸 platform 判断 | 只剩 2 处 `devtools`（开发工具判断） |
| `typecheck` / `lint` / `test` | 0 错误 / 256 warning / 6 个脚本全绿 |
| 条件编译配平 | 全树配平（本次改了 `add.vue`、`step3.vue` 的 `#ifndef` 区块） |
| HBuilderX 完整编译 | **编译成功**，无 `v-bind` 报错、无鸿蒙告警 |
---

---

## 十四、小程序样式：`<style>` 里的标签选择器（2026-11-28 完成清零）

### 14.1 为什么这是个「看不见的错误」

```
小程序端 style 暂不支持 span 标签选择器，推荐使用 class 选择器
```

uni-app 编译到小程序时会把 HTML 标签自动转换（实测产物 wxml 里 `<span>`/`<div>` 数量为 0）：

| 源码 | 小程序 | H5 |
|---|---|---|
| `<span>` | `<text>` | `<span>` |
| `<div>` / `<p>` | `<view>` | `<div>` / `<p>` |
| `<img>` | `<image>` | `<img>` |
| `<a>` | `<navigator>` | `<a>` |

但 **WXSS 里的标签选择器不会跟着改** —— `span { color: red }` 在小程序端**静默失效**：
H5 看着正常，小程序样式丢了，编译日志只给一行 warning。

反过来把选择器改成 `text`/`view` 也不行：H5 端元素仍是原生 `span`（实测 H5 产物里
`uni-text` 出现 0 次），`text {}` 在 H5 匹配不到。**必须两端各有各的写法。**

### 14.2 两种修法（本次都用了）

**A. class 选择器（14 处，优先）** —— 适合「元素就在本组件模板里」的情况：

| 文件 | 改动 |
|---|---|
| `components/m-goods-list/base-list.vue` | `.promotion div span` → `.promo-tag`；`::v-deep span:nth-of-type(1)` → `.price-int` |
| `pages/mine/address/address.scss` + `address.vue` / `storeAddress.vue` | `.region span` → `.region-item` |
| `pages/passport/login.scss` + `login.vue` | 全局 `span` → `.login-link` |
| `pages/order/invoice/setInvoice.vue` | `.form-item > span` → `.form-label`（8 个表单项标签） |
| `pages/mine/signIn.vue` | `.day > span` → `.day-month` |
| `pages/promotion/point/detail.vue` | `.purchase-price > span` → `.price-num` |
| `pages/order/complain/complainInfo.vue` | `.speak-msg > span` → `.speak-text` |
| `pages/tabbar/screen/fullScreen.vue` | `a` → `.policy-link` |

**B. 条件编译拆两段（26 处）** —— 适合「多子元素、加 class 需要改动大片模板」的情况：

```scss
/* #ifdef H5 */
.goods-price > span { font-size: 32rpx; }   /* H5：原生 span 有效 */
/* #endif */
/* #ifndef H5 */
.goods-price > text { font-size: 32rpx; }   /* 小程序/App：span 已编译成 text */
/* #endif */
```

- H5 分支保留 `span`（H5 完全支持）
- 小程序分支用组件名（`text`/`view`/`image`/`navigator`），**告警消失、样式也真正生效**
- 模板一行不用改，零视觉风险

覆盖文件（14 个）：`cartList.vue`(7)、`search.scss`(3)、`fillorder.vue`(2)、
`login.vue`(2)、`bargain/detail.vue`(2)、`point/detail.vue`(2)、
`payOrder.vue`、`serviceMsg/index.vue`、`deliverDetail.vue`、`orderDetail.vue`、
`article.vue`、`licencePhoto.vue`、`bargain/list.vue`、`seckill.vue`

> 实现方式：脚本只在 `<style>` 块内部操作、逐块从后往前改，改完自检模板未被触碰。
> （第一版脚本用了「与文件无关的块内行号」，把模板包进了 ifdef —— 已从备份恢复后重做。）

### 14.3 新增门禁（现在要求 0 处）

`scripts/check-tag-selectors.mjs`：
- 扫所有 `.vue` 的 `<style>` 与独立 `.scss`
- 只报「uni 会转换的 HTML 标签」（`span/div/p/img/a/li/...`）；
  `button/input/textarea` 是小程序原生组件，选择器有效、不报
- **跳过 `/* #ifdef H5 */ ... /* #endif */` 段**（这些规则只编译到 H5，本来就合法）
- 已接入根 `ci:precheck` 与 CI precheck job（与大小写、凭据扫描一起跑），**不为 0 就失败**

### 14.4 验证

| 检查 | 结果 |
|---|---|
| `node scripts/check-tag-selectors.mjs` | ✅ 0 处 |
| 微信小程序编译 | ✅ 编译成功，**`span 标签选择器` 告警消失** |
| H5 编译 | ✅ 编译成功 |
| `typecheck` / `lint` / `test` | 0 错误 / 0 error（254 warning）/ 6 脚本全绿 |
| 条件编译 ifdef/endif | ✅ 全树配平 |

### 14.5 教训

**警告不能只看「有没有报错」** —— 这条 warning 对应的是小程序端样式静默失效。
凡是「编译期转换 + 运行期选择器」的组合（HTML 标签 → 组件、CSS Modules、作用域样式），
都要在**目标端**验证规则是否真的命中，而不是看 H5 正常就收工。

---

## 十五、第三方 vendored 代码的鸿蒙告警（2026-11-28 清零）

### 15.1 剩下的 2 条在哪

| 文件 | 原来的写法 | 为什么报警 |
|---|---|---|
| `js_sdk/u-draw-poster/utils/global.js` | `typeof wx.getSystemInfoSync === 'function'` / `uni.getSystemInfoSync().uniPlatform` | 既用了已废弃 API，又属于「UA/平台检测」 |
| `uni_modules/Sansnn-uQRCode/js_sdk/gcanvas/bridge/bridge-weex.js` | `/ios/i.test(WXEnvironment.platform)` + 「非 iOS 即 Android」 | 没显式处理鸿蒙 |

### 15.2 改法

**`global.js`** —— 判断微信小程序不需要调平台 API：

```js
// 之前
if (typeof wx !== 'undefined' && typeof wx.getSystemInfoSync === 'function') return 'mp-weixin'
if (typeof uni !== 'undefined' && typeof uni.getSystemInfoSync === 'function') {
  const info = uni.getSystemInfoSync()      // 已废弃 + 触发鸿蒙告警
  if (info?.uniPlatform === 'mp-weixin') return 'mp-weixin'
}

// 之后：只看 wx 是否存在；uni 侧改用新 API getAppBaseInfo()
if (typeof wx !== 'undefined') return 'mp-weixin'
if (typeof uni !== 'undefined' && typeof uni.getAppBaseInfo === 'function') {
  try {
    const info = uni.getAppBaseInfo()
    if (info?.uniPlatform === 'mp-weixin') return 'mp-weixin'
  } catch (e) { /* 老基座没有该 API */ }
}
```

**`bridge-weex.js`** —— 显式识别鸿蒙，**行为不变**（鸿蒙仍走 Android 分支）：

```js
const weexPlatform = isWeex ? String(WXEnvironment.platform || '').toLowerCase() : ''
const isWeexHarmony = isWeex && (weexPlatform.indexOf('harmony') !== -1 || weexPlatform.indexOf('ohos') !== -1)
const isWeexIOS = isWeex && weexPlatform.indexOf('ios') !== -1
// 鸿蒙没有单独的 gcanvas 桥接实现，沿用 Android 分支（与原逻辑一致）
const isWeexAndroid = isWeex && !isWeexIOS
```

> 这里刻意**没有**把鸿蒙改成独立分支：gcanvas 只有 ios / android 两套桥接，
> 把鸿蒙单独拎出来反而会让二维码渲染拿不到实现。所以只把判断写全、行为保持原样。

### 15.3 升级会被覆盖 —— 所以做成补丁脚本

这两个文件都在 `uni_modules/` 与 `js_sdk/`（vendored，升级/重装会覆盖）。因此补丁写成
**幂等脚本**并挂到 postinstall：

```json
"postinstall": "patch-package && node scripts/patch-mqtt-abort.js && node scripts/patch-vendor-harmony.js"
```

`apps/uniapp/scripts/patch-vendor-harmony.js`：
- 用「已打补丁标记」（`getAppBaseInfo` / `isWeexHarmony`）判断，重复执行只打一次
- 上游代码结构变了（正则匹配不到）时**跳过并打印提示**，不会写坏文件

### 15.4 结果

| 检查 | 之前 | 现在 |
|---|---|---|
| 小程序编译 - `span 标签选择器` 告警 | 1 条 | ✅ 0 |
| 小程序编译 - 鸿蒙兼容性提示 | 2 条（第三方） | ✅ 0 |
| `getSystemInfoSync is deprecated` | 有 | ✅ 无 |
| 小程序 / H5 编译 | 成功 | ✅ 成功 |
| `typecheck` / `lint` / `test` | — | 0 / 0 error（254 warning）/ 6 脚本全绿 |

**现在小程序编译日志只剩**：`项目 uniapp 编译成功` + 统计开关提示（非错误）。

### 15.5 教训

vendored 代码的告警不该一律「接受」：
- 先判断**改动是否改变行为**（本例：只补判断、不改分支 → 零风险）
- 再判断**是否会因升级丢失**（会 → 用幂等补丁脚本，挂在 postinstall）
- 两者都满足时，直接改比长期忍受告警更好 —— 告警会淹没真正的问题

---

## 十六、小程序控制台告警清理 + 本地上传图片（2026-11-28）

这一轮来自微信开发者工具控制台的四条信息，逐个对应：

| 控制台现象 | 根因 | 处理 |
|---|---|---|
| `wx.getSystemInfoSync is deprecated`（`uni.api.esm.js:942`） | 还有组件在用 `uni.getSystemInfoSync()`：`u-qrcode`/`uqrcode`（pixelRatio）、`okingtz-cropper` | 全部换 `uni.getWindowInfo()` |
| `Some selectors are not allowed in component wxss`（category 页） | 页面 `<style>` 里的 `page {}` + 组件里 import 的 `[class*=cuIcon-]`、`[class*=animation-]` 属性选择器 | 见 16.2 |
| `图片链接 http://cdn.uviewui.com/... 不再支持 HTTP` | 空状态图写死 http | 改 https |
| `Failed to load local image resource /files/MANAGER/... 500` | 两处：① 接口返回相对路径 `/files/...`，小程序当项目内文件加载；② buyer-api 的工作目录与 manager 不同，静态映射指向了另一个 `data/uploads` | 见 16.3 / 十七节 |

### 16.1 弃用 API（组件级）

`uni_modules/Sansnn-uQRCode/components/u-qrcode|uqrcode` 里 `uni.getSystemInfoSync().pixelRatio`
→ `uni.getWindowInfo().pixelRatio`；`okingtz-cropper` 顶层 `let sysInfo = uni.getSystemInfoSync()`
→ `getWindowInfo()`。

这些是 vendored 代码，已并入 `scripts/patch-vendor-harmony.js`（幂等，postinstall 自动执行），
并由 `scripts/check-vendor-patches.mjs` 在 CI 里校验「补丁是否还在位」。

### 16.2 组件 wxss 不允许的选择器

微信把**页面**也当组件，所以「组件级 wxss」实际覆盖页面样式。三类选择器会被拒绝并告警：
标签选择器（`page`/`image`/`span`…）、ID 选择器、属性选择器。

| 位置 | 原写法 | 改法 |
|---|---|---|
| 43 个页面 | `page { height: 100% }` 等 | 包成 `/* #ifdef H5 */ ... /* #endif */`：H5 行为不变，小程序端本来也不生效（不告警、不丢东西） |
| `pages/tabbar/category/category.vue` | `page { height: 100%; background: #fff }` | 直接删掉 —— 根节点 `.category-wrap` 已有同样的声明 |
| `components/verification/verification.vue` | `@import "./animation.css"` + `"./icon.css"`（含 `[class*=animation-]`、`[class*="cuIcon-"]`） | 移到 `App.vue` 全局引入（app.wxss 允许属性选择器） |
| `uview-plus` 5 个 `theme-vars.scss` | `:root, page, body {}` + `[data-up-theme]` | 清空成注释（主题变量由 App.vue 全局 `uview-plus/index.scss` 提供） |
| `uview-plus/components/u-goods-sku` | `&__image { image { ... } }` | 给 `<image>` 加 class，选择器改 `.u-goods-sku__image-el` |

验证：产物里除 `app.wxss` 外已无 `page/body` 选择器；uview 组件 wxss 无标签/属性选择器。

### 16.3 本地上传图片显示不出来（前端侧）

小程序端 `<image src="/files/xxx.jpg">` 会被当成**小程序项目内的相对文件**去加载，
开发者工具直接报 500。H5 因为同源相对路径能通，问题被掩盖。

彻底修法是让接口返回**绝对地址**（见十七节后端改动）。前端侧同时做了一件事：
把空状态图从 `http://cdn.uviewui.com` 改成 `https://`（微信已不支持 http 图片）。

### 16.4 postinstall 修好了一个隐藏故障

原来 `postinstall` 是 `patch-package && ...`，但 pnpm 工程没有 `package-lock.json`，
`patch-package` 必然报错退出 —— **后面的 vendor 补丁脚本根本不会执行**。

现在：

```json
"postinstall": "node scripts/apply-uview-patch.js && node scripts/patch-mqtt-abort.js && node scripts/patch-vendor-harmony.js"
```

`apply-uview-patch.js` 解决 pnpm 下的第二个坑：`apps/uniapp/node_modules/uview-plus` 是符号链接，
`git apply` 不会跟随符链写入 —— 脚本把补丁路径改写成 `node_modules/.pnpm/uview-plus@3.8.42/...`
的真实路径再应用，并用「反向 `--check` 能否通过」判断是否已打过（幂等）。

---

## 十七、本地上传图片的后端修复（2026-11-28）

### 17.1 两个独立的问题

**问题一：接口返回相对路径。**

`breeze_file.url` 存的是 `/files/MANAGER/default/xxx.jpg`。`FileUrlService` 只在**开启 CDN** 时
才重写地址；本地环境 `OSS_SETTING` 是 `{"type":"LOCAL", ...}`、没有 CDN →
原样返回相对路径 → 小程序端当项目内文件加载，500。

改法：新增 `breeze.local-file.public-base-url`，未开 CDN 时把 `/files/...` 补成绝对地址。

```java
// FileUrlService.toPublicUrl(url, setting)
if (!cdnEnabled(setting)) {
    String absolute = absolutizeLocalFile(trimmedUrl, getLocalRequestPrefix(setting));
    return CharSequenceUtil.equals(absolute, trimmedUrl) ? url : preserveOuterWhitespace(url, absolute);
}
```

配置（`backend/config/application.yml`、`buyer-api`、`manager-api`）：

```yaml
breeze:
  local-file:
    path: data/uploads
    url-prefix: /files
    # 小程序端必须绝对地址；真机调试改成局域网 IP
    public-base-url: ${BREEZE_FILE_PUBLIC_BASE_URL:http://127.0.0.1:8888}
```

单测：`FileUrlServiceTest#toPublicUrlShouldAbsolutizeLocalFileWhenBaseUrlConfigured`
（绝对化、已绝对地址不重复拼、非 `/files` 前缀不动）。

**问题二：buyer-api 根本没把 `/files/**` 指到同一个目录。**

实测：

| 服务 | 启动方式 | `/files/MANAGER/default/d61d….jpg` |
|---|---|---|
| manager-api（8887） | `java -jar`，工作目录 `backend/` | **200** image/jpeg |
| buyer-api（8888） | `mvnw spring-boot:run -pl buyer-api`，工作目录 `backend/buyer-api/` | **404** |

`local-file.path: data/uploads` 是相对路径，`spring-boot:run` 的工作目录是**模块目录**，
于是 buyer-api 去 `backend/buyer-api/data/uploads` 找文件（不存在）。

改法：buyer-api 也按 jar 方式、从 `backend/` 启动，和其它服务工作目录一致：

```bash
cd backend
mvnw.cmd -pl buyer-api -am -DskipTests package
java -jar buyer-api/target/buyer-api-5.0.2.jar --spring.profiles.active=dev
```

验证：`GET http://127.0.0.1:8888/files/MANAGER/default/d61d9fe0….jpg` → **200 image/jpeg**。

> 如果坚持用 `mvnw spring-boot:run` 调试 buyer-api，就把 `breeze.local-file.path` 配成绝对路径
> （或 `../data/uploads`），否则图片一定 404。

### 17.2 新增配置项说明

| 配置 | 默认 | 用途 |
|---|---|---|
| `breeze.local-file.path` | `data/uploads` | 上传文件落盘目录（相对启动工作目录） |
| `breeze.local-file.url-prefix` | `/files` | 对外访问前缀 |
| `breeze.local-file.public-base-url` | 空 | 未开 CDN 时补全绝对地址；**小程序必需** |
| 环境变量 `BREEZE_FILE_PUBLIC_BASE_URL` | `http://127.0.0.1:8888` | 真机调试改成局域网 IP |
