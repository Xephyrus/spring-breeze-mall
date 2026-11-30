# @spring-breeze/seller

商家端（Vite + Vue 3 + TypeScript + SCSS + Element Plus）。

## 代码规范

前端约定对齐 [spring-equinox-mall code-style](../../../../spring-equinox-mall/docs/code-style.md) 的可落地部分，并与 `@spring-breeze/manager` 同构：

- `<script setup lang="ts">`，`defineProps` / `defineEmits` 使用类型声明
- 禁止新增 `any`；未知数据用 `unknown` + 类型守卫
- API 放在 `src/api/`，返回类型显式声明（`ResultMessage` / `PageResult` 来自 `@spring-breeze/shared`）
- 样式使用 SCSS；页面级逻辑优先 composable（如 `useTable`），少挂 `globalProperties`
- 文件 / 路由 / 菜单 `front_route` 统一 kebab-case（见 [`NAMING-CONVENTIONS.md`](./NAMING-CONVENTIONS.md)）

本仓已全量 TypeScript（务实规范）：不强制调整 SFC 块顺序；超大页按需拆分。装修大配置（`views/shop/**/config.ts` 等）可短期保留 `// @ts-nocheck`，逐步收紧。

迁移与冒烟：[`MIGRATION-SELLER.md`](./MIGRATION-SELLER.md)、[`SMOKE-SELLER.md`](./SMOKE-SELLER.md)。

## 脚本

```powershell
pnpm --filter @spring-breeze/seller dev
pnpm --filter @spring-breeze/seller typecheck
pnpm --filter @spring-breeze/seller lint
pnpm --filter @spring-breeze/seller test
pnpm --filter @spring-breeze/seller build
```

开发端口见 `src/config`（默认 `10002`）。
