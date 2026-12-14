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
| `breezeDialog` 全局组件 | `typeof import("@/views/breeze-dialog/index.vue")["default"]` |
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

## buyer：LooseValue 已清零；完整 strict 待开

buyer 已完成：基础设施 TS、SFC 全量 `lang="ts"`、`allowJs: false`、`strictTemplates: true`、
`api.ts` 默认 `unknown`、`types/vo` 收窄助手、`LooseValue` **清零并删除** `types/loose.ts`、
`typecheck` / `lint` / `test` / `build` 门禁全绿。

尚未完成：打开 `noImplicitAny` / `strictNullChecks`（探针约 **741** 错）。

迁移期兜底：`DynRow`（=`any`）与 `asDict` 仍用于未建模表单 / 动态行。
业务形状逐步迁到 `apps/buyer/src/types/vo/domain.ts`（经 `common.ts` 再导出）。
**约定**：每次只改少量文件，改完必须 `typecheck` 0；禁止整仓机械替换 `DynRow → VoRow(unknown)`。
ratchet：`scripts/check-loose-value-budget.mjs` 对 buyer / seller 基线均为 **0**。

| 指标 | 数值 |
|---|---:|
| `LooseValue` / `LooseArray` | **0**（已删 `types/loose.ts`） |
| 严格模式探针错误（打开两个降级开关） | ~741 |
| `strict` 降级开关 | 2 个（`noImplicitAny: false` + `strictNullChecks: false`） |
| `vue-augment` | ✅ 已去万能事件；去掉全局 `onUpdate:modelValue` |
| `api.ts` / `types/vo` | ✅ 默认 `unknown`；`domain` VO + `asObject` / `asPage` / `DynRow` |

### buyer 批次

| 批次 | 内容 | 状态 |
|---|---|---|
| B0 | ratchet 纳入 buyer 基线 + 本文档说明 | ✅ |
| B1 | `vue-augment` 去 LooseValue / 万能事件；相关 v-model 收窄 | ✅ |
| B2 | `api.ts` 默认 `unknown` + 高频 VO / 收窄助手 | ✅ |
| B3 | pages：支付/购物车 → 订单/售后 → 会员/用户 → 其余 | ✅ |
| B4 | components + index-decorate | ✅ |
| B5a | 落地 `types/vo/domain.ts`，按页把 `DynRow` 换成具体 VO | ⏳ 进行中 |
| B5b | 打开完整 `strict`（`noImplicitAny` + `strictNullChecks`） | ⏳ |
| B6 | 删 `loose.ts`、buyer 基线锁 0、文档与门禁 | ✅ |

### B5a 已用 domain 的示例

| 文件 | 类型 |
|---|---|
| `pages/article/detail.vue` | `ArticleRow` |
| `pages/article/index.vue` | `ArticleCategory` / `ArticleRow` / `PageQuery` |
| `pages/home/order-center/my-address.vue` | `AddressRow` |
| `components/address-manage/index.vue` | `AddressRow` |
| `pages/login.vue` | `LoginForm` / `SmsLoginForm` / `TokenPair` / `MemberInfo` |
| `pages/coupon-center.vue` | `CouponRow` / `PageQuery` |
| `pages/shopping-cart.vue` | `GoodsSku` |
| `pages/home/member-center/member-msg/msg-detail.vue` | `MemberMessage` |
| `pages/home/member-center/member-msg/msg-list.vue` | `PageData<MemberMessage>` / `PageQuery` |
| `pages/home/user-center/my-tracks.vue` | `CollectRow` / `PageQuery` |
| `pages/home/user-center/coupons.vue` | `CouponRow` / `PageQuery` |
| `pages/home/member-center/profile.vue` | `MemberInfo` / `TokenPair` |
| `pages/forget-password.vue` | `SmsLoginForm` / `LoginForm` |
| `components/verify/index.vue` | `VerifyPuzzle` |
| `pages/home/member-center/point.vue` | `PointSummary` / `PageData` |
| `pages/home/member-center/modify-pwd.vue` | `LoginForm` / `VoRow` |
| `pages/sign-up.vue` | `LoginForm` |
| `pages/payment/pay-ment.vue` | `PayTradeDetail` |
| `pages/home/order-center/after-sale.vue` | `AfterSaleRow` / `LogisticsCompany` |
| `pages/home/member-center/complain-list.vue` | `ComplainRow` |
| `pages/home/member-center/complain-detail.vue` | `ComplainRow` |
| `pages/home/user-center/money-management.vue` | `WalletLogRow` / `RechargeRow` / `WithdrawRow` |
| `components/header/header.vue` | `MemberInfo` / `CartGoods` |
| `components/search.vue` | `string[]` 历史与建议 |
| `components/nav/cate-nav.vue` | `CategoryNode` |
| `components/map/index.vue` | `VoRow` |
| `components/drawer/main.vue` | `VoRow` |
| `components/index-decorate/model-form-item.vue` 等 | `DecorateSelected` |
| `components/index-decorate/model-list/carousel2.vue` | `MemberInfo` / `ArticleRow` |
| `components/index-decorate/model-list/seckill.vue` | `VoRow` / `GoodsSku` |
| `pages/shop-entry/*` | `ShopEntryForm` / `CategoryNode` |
| `pages/home/user-center/my-gift-cards.vue` | `GiftCardRow` / `PageQuery` |
| `pages/promotion/point-mall.vue` | `PointGoodsRow` / `CategoryNode` |
| `pages/store-list.vue` | `StoreRow` / `GoodsSku` / `PageQuery` |
| `pages/home/order-center/after-sale-detail.vue` | `AfterSaleRow` / `LogisticsCompany` |
| `pages/home/main.vue` | `OrderRow` / `CollectRow` |
| `pages/home/member-center/favorites.vue` 等 | `CollectRow` / `StoreRow` / domain VO |
| `pages/promotion/seckill.vue` | `VoRow` / `GoodsSku` |
| `pages/promotion/points-coupon-mall.vue` | `CouponRow` |
| `pages/promotion/point-goods-detail.vue` | `PointGoodsRow` / `GoodsSku` |
| `pages/home/user-center/pickup-card.vue` | `VoRow` / `AddressRow` / `Id` |
| `pages/home/order-center/complain.vue` | `ComplainRow` / `OrderItem` |
| `pages/home/order-center/apply-after-sale.vue` | `AfterSaleRow` / `OrderItem` |
| `components/goods-detail/store-side.vue` | `StoreRow` / `GoodsSku` |
| `components/nav/goods-class-nav.vue` | `CategoryNode` / `PageQuery` |
| `components/index-decorate/components/*` | `CategoryNode` / `GoodsSku` |
| `pages/merchant.vue` / `pages/index.vue` / `pages/goods-list.vue` | `StoreRow` / `GoodsSku` / `CouponRow` / `VoRow` |
| `components/drawer/drawer.vue` | `CartGoods` / `CouponRow` / `OrderRow` / `CollectRow` |
| `components/index-decorate/row-wrapper.vue` | `DecorateRow` / `VoRow` |
| `components/index-decorate/model-list/carousel.vue` | `MemberInfo` / `VoRow` |
| `components/index-decorate/components/user-benefits.vue` | `MemberInfo` + metrics 本地类型 |
| `pages/home/order-center/my-order.vue` | `OrderRow` / `PageQuery` |
| `pages/goods-detail.vue` | `GoodsSku` / `CategoryNode` |
| `pages/home/order-center/order-detail.vue` | `VoRow`（详情壳） |
| `pages/cart.vue` | `CartShop` / `CartGoods` / `CouponRow` / `PriceDetail` |
| `pages/payment/pay.vue` | `AddressRow` / `CartShop` / `PriceDetail` / `GiftCardRow` 等 |
| `components/goods-detail/show-goods.vue` | `GoodsSku` / `MediaItem` / `PromotionMap` / `SpecOption` |
| `components/goods-detail/show-goods-detail.vue` | DOM `HTMLElement` + `VoRow` 评价 |

**B5a 进度**：业务页 / 组件中的 `DynRow` 引用已清零；`types/vo/common.ts` 仍保留别名供过渡。下一步 B5b 打开 `noImplicitAny` / `strictNullChecks`。
