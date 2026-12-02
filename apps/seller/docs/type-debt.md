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
| ratchet | `scripts/check-loose-value-budget.mjs`，seller 基线锁 **0**，已接入 `ci:precheck` |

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

## buyer：进行中（对齐 seller 完整 strict）

buyer 已完成：基础设施 TS、SFC 全量 `lang="ts"`、`allowJs: false`、`strictTemplates: true`、
`typecheck` / `lint` / `test` / `build` 门禁全绿。

尚未完成：与 seller 同级的 **LooseValue 清零 + 打开 `noImplicitAny` / `strictNullChecks`**。

**硬约束（推进时）**：禁止新增 `LooseValue` / `LooseArray` / `type Xxx = any`；边界用 `unknown` + 收窄或真实 VO。
ratchet：`scripts/check-loose-value-budget.mjs` 对 `apps/buyer/src` 设可递减基线（当前 **339**），只减不增。

| 指标 | 数值 |
|---|---:|
| `LooseValue` / `LooseArray` | **339** 处 / **75** 文件 |
| 严格模式探针错误（打开两个降级开关） | ~741 |
| `strict` 降级开关 | 2 个（`noImplicitAny: false` + `strictNullChecks: false`） |
| `types/loose.ts` | 仍保留（buyer 过渡用） |
| `vue-augment` | ✅ 已去 LooseValue；原生事件用真实 Event；去掉全局 `onUpdate:modelValue` |
| `api.ts` / `types/vo` | ✅ 默认 `unknown`；`asObject` / `asPage` / `asArray` / `asDict` / `DynRow` |

### buyer 建议批次（对齐 seller）

| 批次 | 内容 | 状态 |
|---|---|---|
| B0 | ratchet 纳入 buyer 基线 + 本文档说明 | ✅ |
| B1 | `vue-augment` 去 LooseValue / 万能事件；相关 v-model 收窄 | ✅ |
| B2 | `api.ts` 默认 `unknown` + 高频 VO / 收窄助手 | ✅ |
| B3 | pages：支付/购物车 → 订单/售后 → 会员/用户 → 其余 | ⏳ 进行中 |
| B4 | components + index-decorate | ⏳ |
| B5 | 打开完整 `strict`（`noImplicitAny` + `strictNullChecks`） | ⏳ |
| B6 | 删 `loose.ts`、buyer 基线锁 0、文档与门禁 | ⏳ |

> 说明：曾尝试机械批量剥离 `LooseValue`，会在未配套收窄的前提下把 typecheck 拉爆（数百错）。
> 后续按页面/组件分批替换，每批保持 `typecheck` 为 0 后再递减 ratchet。
