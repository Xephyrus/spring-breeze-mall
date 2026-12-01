# @spring-breeze/im

即时通讯前端（Vite + Vue 3 + TypeScript + SCSS + Element Plus）。

## 代码规范

前端约定对齐 [spring-equinox-mall code-style](../../../../spring-equinox-mall/docs/code-style.md) 的可落地部分，并与 `@spring-breeze/manager` 同构：

- `<script setup lang="ts">`，`defineProps` / `defineEmits` 使用类型声明
- 禁止新增 `any`；未知数据用 `unknown` + 类型守卫（透传/历史 JSON 可用 `LooseValue`）
- API 放在 `src/api/`，返回类型显式声明（`ResultMessage` / `PageResult` 来自 `@spring-breeze/shared`）
- 样式使用 SCSS（全仓统一，无 Less）；`vite.config.ts` 通过 `scss.additionalData` 全局注入 `src/assets/css/variable.scss`
- 页面级逻辑优先 composable，少挂 `globalProperties`

本仓已全量 TypeScript（务实规范）：不强制调整 SFC 块顺序；超大页按需拆分。`vue-tsc`（strict + strictTemplates）/ eslint / vitest 均已通过。

## 脚本

```powershell
pnpm --filter @spring-breeze/im dev
pnpm --filter @spring-breeze/im typecheck
pnpm --filter @spring-breeze/im lint
pnpm --filter @spring-breeze/im test
pnpm --filter @spring-breeze/im build
```

开发端口见 `vite.config.ts`（默认 `8000`）。

## 相关文档

- [MIGRATION-BASELINE.md](./MIGRATION-BASELINE.md) — 迁移前基线（历史快照）与当前状态
- [MIGRATION-IM.md](./MIGRATION-IM.md) — 分阶段迁移记录
- [SMOKE-IM.md](./SMOKE-IM.md) — 冒烟清单（含 typecheck / lint / build）
