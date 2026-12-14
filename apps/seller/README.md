# @spring-breeze/seller

商家端（Vite + Vue 3 + TypeScript + SCSS + Element Plus）。

## 代码规范

约定与 manager 对齐（见 [`../manager/README.md`](../manager/README.md)）：

- `<script setup lang="ts">`，`defineProps` / `defineEmits` 使用类型声明；
- 禁止新增 `any`；未知数据用 `unknown` + 类型守卫；
- API 放在 `src/api/`，返回类型显式声明（`ResultMessage` / `PageResult` 来自 `@spring-breeze/shared`，
  分页统一用 `PageRows`，见 `src/types/vo/common.ts`；当前 `src/api/` 下 448 处请求调用全部带泛型，
  明细见 [`API-TYPING-STATUS.md`](API-TYPING-STATUS.md)）；
- 样式使用 SCSS；页面级逻辑优先 composable（`src/composables/`），少挂 `globalProperties`：
  请求方法与 store 方法一律显式 import（`@/libs/axios` / `@spring-breeze/shared`），
  主题色（`config.mainColor`）与 `md5` 也改为显式引用；剩余 4 个全局属性已在
  `scripts/check-global-properties.mjs` 里白名单化，新增会被 precheck 拦下；
- 文件名统一 kebab-case，组件 import 不带 `.js` 扩展名（见 [`NAMING-CONVENTIONS.md`](./NAMING-CONVENTIONS.md)）；
- 本地存储 / cookie 键统一 camelCase，集中在 `src/constants/storage-keys.ts`，不要在业务代码里写字面量；
  商家专属键以 `seller` 开头（历史键 `seller_expiration_time` / `sellersiteName` / `sellerlogoImg`
  由 `migrateLegacyStorageKeys()` 在启动时迁移）。

## 目录约定

`src/` 按「职责」分目录，`views/` 只放页面与页面级组件：

| 目录 | 放什么 | 例子 |
|---|---|---|
| `api/` | 后端接口封装，泛型显式声明 | `api/goods.ts`、`api/verify.ts` |
| `constants/` | 常量、枚举、下拉数据、装修 schema | `constants/decorate-wap.ts`、`constants/editor/config.ts` |
| `utils/` | 无副作用的纯函数 | `utils/hotzone-geometry.ts`、`utils/decorate/cube-style.ts` |
| `types/` | 跨模块类型 | `types/decorate.ts`、`types/vo/common.ts` |
| `composables/` | 依赖 Vue 生命周期 / 有状态的复用逻辑 | `composables/use-site-settings.ts` |
| `styles/` | 全局与跨页面样式 | `styles/layout.scss`、`styles/decorate-panel.scss` |
| `views/` | 页面、页面级组件，以及**仅该页面使用**的资源 | 组件注册表 `views/shop/wap/template/index.ts`、指令 `views/shop/hotzone/directives/*.ts` |

判断标准：

- 被 **2 个以上页面**（或跨两个一级目录）引用 → 提到 `api` / `constants` / `utils` / `types` / `styles`；
- 只服务于单个页面或单个子系统 → 留在 `views/` 就近维护（如热区指令、装修组件注册表）；
- 文件名一律 kebab-case（含 `.scss`）；测试与被测文件同名同目录。

## 脚本

```powershell
pnpm --filter @spring-breeze/seller dev
pnpm --filter @spring-breeze/seller typecheck
pnpm --filter @spring-breeze/seller lint
pnpm --filter @spring-breeze/seller test
pnpm --filter @spring-breeze/seller build
```

开发端口见 `src/config/index.ts`（默认 `10002`）。

## TypeScript 迁移进度

目标与 manager 一致：`src/` 下全量 TypeScript。当前状态：

| 范围 | 状态 |
|---|---|
| `src/api/`（20 个文件） | ✅ 全 TS |
| `src/config/`、`src/main.ts`、`src/utils/regular`、`src/utils/message`、`src/utils/index` | ✅ 已转 TS 并补类型 |
| `src/utils/filters`、`src/utils/promotions` | ✅ 已转 TS；`xssFilter` 改为复用 shared 的 `sanitizeHtml`，删掉 `xss` 依赖 |
| `src/constants/`（card-key / goods-type / appointment / system-form） | ✅ 已转 TS，补了 `as const` 枚举与入参类型；system-form 补 FormField / FormFieldOption 并覆盖两种历史命名 |
| `src/views/breeze-dialog/wap`、`template/index`、`hotzone/**`（含 3 个指令）、`procurement/constants`、`my-components/verify`、`breeze-components/editor/*`、shop 的 template/config-panel 索引与样式模型 | ✅ 已转 TS |
| 组件（`.vue`） | ✅ 全部 `lang="ts"`（含 wap `config-panel` / `template` 原 16 个 Options 残留；面板已改 `defineComponent`） |
| 全量 TS | ✅ `src/` 下只剩 `utils/md5.js`（第三方，配 `md5.d.ts`；`allowJs: false` 下靠声明文件引用） |
| 类型严格度 | ✅ 与 manager 对齐：`allowJs: false` + `strictTemplates: true`；**完整 `strict`**（无 `noImplicitAny` / `strictNullChecks` 降级）；`LooseValue` **已清零并删除** `types/loose.ts`；`vue-augment` 去掉万能事件，draggable 走 `types/draggable.ts`；`scripts/check-loose-value-budget.mjs` 基线锁 0（接入 `ci:precheck`） |
| 装修配置 `shop/pc/config.ts`、`shop/wap/config.ts` | ✅ 已转 TS：在 `shop/types.ts` 定义 ComponentGroup / ComponentDefinition / ComponentInstance / CanvasRow / RowStyle / WapModelItem，config 只做数据标注 |
| `any` | ✅ 非测试代码 0 处（lint ratchet `--max-warnings 0`） |
| `@ts-nocheck` | ✅ **0 处**（原 200，已全部还清）：历史页面分批还债，`scripts/check-ts-nocheck-budget.mjs` 卡住上限，只减不增；每处必须写理由 |

唯一保留的 `.js` 是 `utils/md5.js`（第三方 MD5 实现，按 manager 惯例保留 `.js` + `md5.d.ts`）；`public/tinymce` 等第三方静态资源不算源码。
债务与改造过程中暴露的功能缺口见 [`docs/type-debt.md`](./docs/type-debt.md)。

> 历史背景：曾有一次批量迁移（`.js → .ts` + PascalCase → kebab-case + Options API → `<script setup>`）
> 在部分装修组件上被截断，导致 typecheck 4795 个错误。那批改动曾存到分支 `wip/seller-ts-migration`，
> 现已删除；`main` 上按「小步、可验证」的方式重新推进并已完成。

## 与 manager 的差异

| 项 | manager | seller |
|---|---|---|
| 端口 | 10003 | 10002 |
| 请求实例 | `libs/axios.ts`（刷新路径 `/passport/user/refresh/`） | `libs/axios.ts`（刷新路径 `/passport/login/refresh/`，跳登录带 `redirect`，超时 60s） |
| 全局提示 | `ElMessage` | `@/utils/message` 的 `Message` / `Notice` / `Modal`（兼容 view-design 老写法） |
| 装修器 | WAP/PC 页面装修 | WAP/PC 页面装修 + `shop/hotzone` 热区编辑器 |
