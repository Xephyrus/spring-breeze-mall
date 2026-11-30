# @spring-breeze/seller

商家端（Vite + Vue 3 + TypeScript + SCSS + Element Plus）。

## 代码规范

约定与 manager 对齐（见 [`../manager/README.md`](../manager/README.md)）：

- `<script setup lang="ts">`，`defineProps` / `defineEmits` 使用类型声明；
- 禁止新增 `any`；未知数据用 `unknown` + 类型守卫；
- API 放在 `src/api/`，返回类型显式声明（`ResultMessage` / `PageResult` 来自 `@spring-breeze/shared`，
  分页统一用 `PageRows`，见 `src/types/vo/common.ts`）；
- 样式使用 SCSS；页面级逻辑优先 composable（`src/composables/`），少挂 `globalProperties`；
- 文件名统一 kebab-case，组件 import 不带 `.js` 扩展名。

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
| `src/views/lili-dialog/wap`、`template/index`、`hotzone/**`（含 3 个指令）、`procurement/constants`、`my-components/verify`、`lili-components/editor/*`、shop 的 template/config-panel 索引与样式模型 | ✅ 已转 TS |
| 组件（`.vue`） | ✅ 全部 `lang="ts"` |
| 剩余 `.js`（3 个：shop 的 pc / wap 装修配置、`utils/md5.js`） | ⏳ 装修配置是数据 schema（pc 35 KB / wap 15 KB），单独一批处理；`md5.js` 是第三方算法，按 manager 惯例保留 `.js` + `md5.d.ts` |
| `any` | ✅ 非测试代码 0 处（lint ratchet `--max-warnings 0`） |

> 历史背景：曾有一次批量迁移（`.js → .ts` + PascalCase → kebab-case + Options API → `<script setup>`）
> 在部分装修组件上被截断，导致 typecheck 4795 个错误。那批改动已完整保存到分支
> `wip/seller-ts-migration`，`main` 上按「小步、可验证」的方式重新推进。

## 与 manager 的差异

| 项 | manager | seller |
|---|---|---|
| 端口 | 10003 | 10002 |
| 请求实例 | `libs/axios.ts`（刷新路径 `/passport/user/refresh/`） | `libs/axios.ts`（刷新路径 `/passport/login/refresh/`，跳登录带 `redirect`，超时 60s） |
| 全局提示 | `ElMessage` | `@/utils/message` 的 `Message` / `Notice` / `Modal`（兼容 view-design 老写法） |
| 装修器 | WAP/PC 页面装修 | WAP/PC 页面装修 + `shop/hotzone` 热区编辑器 |
