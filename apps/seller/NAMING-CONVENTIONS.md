# 命名规范与改造记录

> 范围：`apps/seller`  
> 目标：与 [`apps/manager/NAMING-CONVENTIONS.md`](../manager/NAMING-CONVENTIONS.md) 对齐 — **统一 kebab-case**

---

## 一、规范

| 对象 | 规范 | 示例 |
|---|---|---|
| 视图文件 | kebab-case | `order-list.vue` |
| 组件文件 | kebab-case | `panel-goods-grid.vue`、`upload-pic-input.vue` |
| TS 模块 | kebab-case | `use-table.ts`、`add-item.ts` |
| 目录 | kebab-case | `goods-seller/`、`config-panel/` |
| 路由 path | kebab-case | `/order/order-list` |
| 路由 name | kebab-case | `order-list` |
| 菜单 `front_route` | kebab-case 的视图路径（不含扩展名） | `order/order/order-list` |

> 例外（保留原样）：`*.d.ts`、`403.vue` / `404.vue` / `500.vue`；历史模板文件名 `tpl_*.vue`（下划线为楼层 type 契约，与 manager 装修一致）。

组件 import **不带** `.js` 扩展名。

---

## 二、完成状态（✅）

| 项 | 结果 |
|---|---|
| 视图 / 组件 PascalCase | **0**（含 `shop/pc|wap|hotzone` 装修） |
| 业务源码 `.js` | **0** |
| `<script setup lang="ts">` | 页面组件已统一 |
| 菜单 SQL | `backend/DB/store-menu-kebab-*.sql` + docker init patches |

Windows 大小写不敏感：`Hotzone.vue → hotzone.vue` 需经临时文件名两步改名。
