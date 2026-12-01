# 前端类型债（buyer / seller）

记录「已经知道、但还没做完」的类型缺口，避免它们再次被隐藏。

## seller：已收口 ✅

| 项 | 结果 |
|---|---|
| `LooseValue` / `LooseArray` | **0**（起点 81，涉及 15 个文件） |
| `types/loose.ts` | **已删除** |
| 视图层 `LooseValue` | **0** |
| `vue-augment` 万能事件（`onClick?: (...args: any[]) => any` 等 18 个） | **已删**，只保留原生 DOM 事件（带真实 `MouseEvent` / `KeyboardEvent`） |
| `data-*` / `aria-*` | 真实取值类型（`string \| number \| boolean \| null \| undefined`） |
| `group` / `sort` / `handle` | 由 `types/draggable.ts` 精确声明 |
| `zonesInit` / `image` | 下沉到热区编辑器自己 `defineProps` |
| `onlyImage` / `mediaType` / `reviewed` | 确认为死声明，已删除 |
| `liliDialog` 全局组件 | `typeof import("@/views/lili-dialog/index.vue")["default"]` |
| `"onUpdate:modelValue"` 全局兜底 | **已删**（删后暴露的 127 处真实类型不匹配已全部修完） |
| `strict` 降级开关 | **0**（`noImplicitAny` / `strictNullChecks` 都跟随 `strict: true`） |
| 严格模式错误 | **0** |
| ratchet | `scripts/check-loose-value-budget.mjs`，基线锁 0，已接入 `ci:precheck` |

### seller 的 `defineComponent` 覆盖

wap 装修面板 10 个 + 3 个模板全部从「裸对象字面量 `export default {}`」改成
`defineComponent({...})`。改造前全仓 0 个 `defineComponent`，`this` 在方法里是隐式 `any`
（这也是严格模式下 53 个 TS7006 的来源）。

## seller 已修的真 bug（类型改造过程中暴露出来的）

| 位置 | 问题 |
|---|---|
| `shop/wap/index.vue` | `:group="{ …, animation: 150 }"` —— `animation` 属于 draggable 本身，放 group 里 Sortable 不读，**拖拽动画从未生效** |
| `goods-operation-sec.vue` | `draggableItemKey` 返回对象，而 `item-key` 必须是 `string \| number` |
| `promotion/live/add-live.vue` | `@selectedGoods` 与子组件 emit 的 `selectedGoodsData` 不一致；且子组件是只读详情视图，**「添加直播商品」链路无可用入口** |
| `shop/wap/template/tpl_hot_area.vue` | 把 `zonesInit` / `image` / `@changeZone` 传给了「弹窗包装」，**底图与热区从未渲染**；改为引用编辑器本体 |
| `shop/pc/index.vue` | `:only-image` / `:media-type` 传给 `oss-manage`，组件不认 → **素材选择器未按类型过滤**（功能缺口，待补） |
| 6 处 `el-date-picker @change` | EP 2.14.8 类型里没有 `change`，改用 `@update:model-value` |
| `tpl_hot_area` 的 `@change` | hotzone 组件 emit 的是 `changeZone` |
| `panel-ad-cube` / `panel-title` 的 `linkText` | 对空串取 `.___type`，未选链接时走进 undefined 分支 |

## seller 遗留的功能缺口（与类型无关，单独记录）

- **素材选择器不按图片/视频过滤**：`oss-manage` 没有 `mediaType` / `onlyImage` prop。
  要支持得给它补过滤逻辑（组件里已有 `isImage` / `isVideo` 判定，可复用）。
- **直播间添加商品无入口**：原 `callBackData` 依赖一个不存在的 emit，死代码已删；
  要恢复该功能需要补一个商品选择器。

## buyer：SFC / strictTemplates 已齐，完整 strict 尚未开始

buyer 已完成：基础设施 TS、SFC 全量 `lang="ts"`、`allowJs: false`、`strictTemplates: true`。
尚未做的是与 seller 同级的 **LooseValue 清零 + 打开 `noImplicitAny` / `strictNullChecks`**。

起点（实测）：

| 指标 | 数值 |
|---|---:|
| `LooseValue` / `LooseArray` | 497 处 / 82 个文件 |
| 严格模式错误（打开两个开关） | 741 |
| `strict` 降级开关 | 2 个（`noImplicitAny: false` + `strictNullChecks: false`） |

分布（严格模式错误按目录）：

| 目录 | 错误数 |
|---|---:|
| `pages/home` | 251 |
| `pages`（顶层页） | 136 |
| `components/index-decorate` | 73 |
| `pages/payment` | 60 |
| `components/goods-detail` | 48 |
| `pages/shop-entry` | 43 |
| `components/map` | 27 |
| `components/nav` | 25 |
| `pages/promotion` | 21 |
| 其余 | 57 |

计划按 seller 的同一套路子分 5 批：payment → cart/order → member → goods/components → index-decorate。
