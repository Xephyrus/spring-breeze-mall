# 前端类型债（buyer / seller）

记录「已经知道、但本轮没做完」的类型缺口，避免它们再次被隐藏。

## seller（本轮已清零的部分）

| 项 | 状态 |
|---|---|
| 视图层 `LooseValue` | ✅ 0（81 → 0，涉及 15 个文件） |
| `defineComponent` 覆盖率（wap 装修面板） | ✅ 10/10 面板 + 3 个模板 |
| `vue-augment` 万能事件（`onClick?: (...args: any[]) => any` 等 18 个） | ✅ 已删，只保留原生 DOM 事件（带真实 `MouseEvent` / `KeyboardEvent`） |
| `data-*` / `aria-*` | ✅ 真实取值类型 |
| `group` / `sort` / `handle` / `zonesInit` / `image` / `onlyImage` / `mediaType` / `reviewed` | ✅ 从全局删除（前三个由 `types/draggable.ts` 精确声明；后五个下沉到组件或确认为死声明） |
| `liliDialog` 全局组件 | ✅ `typeof import("@/views/lili-dialog/index.vue")["default"]` |

## seller 剩余唯一宽松点：`onUpdate:modelValue`

`apps/seller/src/types/vue-augment.d.ts` 里：

```ts
"onUpdate:modelValue"?: (...args: LooseArray) => void;
```

**为什么还留着**：Element Plus 2.14.8 把一批组件的模型载荷写得比业务字段宽，删掉它会一次性暴露 **100 个错**。不是「懒得改」，而是每处都要判断「是字段该放宽，还是模板该收窄」。

### 剩余 100 处的分布（2026-12 实测）

| 数量 | 载荷 → 目标 | 组件 | 处理方式 |
|---:|---|---|---|
| 16 | `string \| number \| boolean \| undefined` → `string` | `el-radio-group` | 字段放宽为 `string \| number`，或模板收窄 |
| 16 | `string \| number \| boolean` → `boolean` | `el-switch` | 用 `:model-value="Boolean(x)"` + `@update:model-value="v => (x = Boolean(v))"` |
| 10 | `number \| undefined` → `number` | `el-input-number` | 字段改为 `number?`（允许清空，语义正确） |
| 7 | `TabPaneName` → `string` | `el-tabs` | `ref<string \| number>`，用到的地方 `String(...)` 收窄 |
| 7 | `CascaderValue \| null \| undefined` → `string` | `el-cascader` | 按 cascade 的 `emitPath` 配置收窄 |
| 7 | `string \| number \| boolean \| undefined` → `string \| undefined` | `el-radio-group` | 同第 1 类 |
| 6 | `string \| number \| boolean \| undefined` → `number` | `el-radio-group`（数字值） | 同第 1 类 |
| 5 | `CheckboxValueType` → `boolean` | `el-checkbox` | 单选用 `el-radio` 或收窄 |
| 5 | `string` → `number` | `el-select` / `el-input-number` 混用 | 逐处判断 |
| 4 | `string \| null` → `string \| undefined` | 表单字段 | 字段类型改成 `string \| null` |
| 4 | `CascaderValue \| null \| undefined` → `(string \| number)[]` | `el-cascader` 多选 | 同第 5 类 |
| 3 | `CheckboxGroupValueType` → `string[]` | `el-checkbox-group` | 字段改成 `CheckboxGroupValueType` |

> 已完成的部分：`el-tabs` 24 处、`el-input-number` 5 处（本轮到 100 之前修的）。

## seller 已修的真 bug（类型改造过程中暴露出来的）

| 位置 | 问题 |
|---|---|
| `shop/wap/index.vue` | `:group="{ …, animation: 150 }"` —— `animation` 属于 draggable 本身，放 group 里 Sortable 不读，**拖拽动画从未生效** |
| `goods-operation-sec.vue` | `draggableItemKey` 返回对象，而 `item-key` 必须是 `string \| number` |
| `promotion/live/add-live.vue` | `@selectedGoods` 与子组件 emit 的 `selectedGoodsData` 不一致；且子组件是只读详情视图，**「添加直播商品」链路无可用入口** |
| `shop/wap/template/tpl_hot_area.vue` | 把 `zonesInit` / `image` / `@changeZone` 传给了「弹窗包装」，**底图与热区从未渲染** |
| `shop/pc/index.vue` | `:only-image` / `:media-type` 传给 `oss-manage`，组件不认 → **素材选择器未按类型过滤**（功能缺口，待补） |
| 6 处 `el-date-picker @change` | EP 2.14.8 类型里没有 `change`，改用 `@update:model-value` |
| `tpl_hot_area` 的 `@change` | hotzone 组件 emit 的是 `changeZone` |

## buyer

尚未开始（497 处 `LooseValue`）。seller 全部收口后再动。
