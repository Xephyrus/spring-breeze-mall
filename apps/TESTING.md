# 前端单元测试（Vitest）

> 更新时间：2026-12-31
> 覆盖：manager / seller / im / buyer 四个 web 应用 + `packages/shared`；uniapp 用 `scripts/test-*.mjs`

## 一、为什么现在才加

前端长期只有「typecheck + lint + build」三道门，这三道门都**不验证行为**：
函数逻辑写错（金额少个 0、时间分支错位、发货方式判断反了）照样全绿。
这一轮把 Vitest 接上，先覆盖「纯函数 + 业务规则」这类最容易静默出错的地方。

## 二、结构

```
apps/<app>/vitest.config.ts     # 与 vite.config.ts 分开：@ 别名 + vue 插件 + jsdom
apps/<app>/src/**/*.spec.ts     # 测试与被测代码同目录（含 *.vue 的组件测）
packages/shared/vitest.config.ts
packages/shared/test/*.spec.ts
apps/uniapp/scripts/test-*.mjs  # uniapp 显示算法（不接 Vitest）
```

单独建 `vitest.config.ts` 而不是把 `test` 段塞进 `vite.config.ts`：后者的压缩、按需组件、
雪碧图等插件对单测没意义，还会拖慢启动甚至干扰解析。组件测需要 `@vitejs/plugin-vue`，
以及 `@vue/test-utils`（catalog 统一版本）。

## 三、怎么跑

```bash
pnpm --filter @spring-breeze/manager test   # 单端
pnpm --filter @spring-breeze/seller test
pnpm --filter @spring-breeze/im test
pnpm --filter @spring-breeze/buyer test
pnpm test:shared                            # shared 包（test/*.spec.ts，kebab-case）
pnpm --filter @spring-breeze/uniapp test    # uniapp 脚本套件
```

CI 里四个应用的 job 各有一个 `Test (vitest)` 步骤；`precheck` job 里跑 `pnpm test:shared`。

## 四、覆盖清单（约 449 个 Vitest 用例 + uniapp 脚本）

| 端 | 约用例数（`it`/`test`） |
|---|---:|
| manager | 184 |
| seller | 90 |
| buyer | 38 |
| im | 34 |
| shared | 103 |
| uniapp | 15 个 `scripts/test-*.mjs` |

| 位置 | 被测函数 | 为什么值得测 |
|---|---|---|
| `apps/manager/src/utils/filters.spec.ts` | `formatPrice` / `secrecyMobile` / `unixToDate` / `unixWhether` | 列表与详情页大量复用；错了就是「金额少个 0」「手机号没打码」 |
| `apps/manager/src/utils/after-sale-review.spec.ts` | `validateAfterSaleReview` / `validatePlatformRefundRemark` | 平台售后审核备注与实退金额；漏校验会空备注入库 |
| `apps/manager/src/utils/promotions.spec.ts` | `formatPromotionCouponValidityHtml` | 活动券有效期文案；错了列表显示 `-` 或漏长期有效 |
| `apps/seller/src/utils/order-fulfill.spec.ts` | 校验 / payload / **弹窗 UI 分支**（方式选择器、物流/备注/拆单表、待发数量） | 发货弹窗条件渲染与提交路径；错了会漏物流或拆单表 |
| `apps/seller/src/utils/after-sale-review.spec.ts` | 校验 + **详情 UI 分支**（审核表单显隐、确认收货、时间线、状态色） | 售后处理意见/进度条；错了会该审不审或时间线错位 |
| `apps/seller/src/utils/goods-specs.spec.ts` | `formatGoodsSpecs` | SKU JSON / 纯文本规格；过滤 images，错了订单行空白或脏数据 |
| `apps/im/src/utils/date.spec.ts` | `formatDate` / `formatDateShort` | 六个时间分支（刚刚/今天/昨天/前天/星期/完整日期），跨天跨年最易错 |
| `apps/seller/src/constants/system-form.spec.ts` | `normalizeField` / `parseFormSchema` / `addOption` / `hasOptions` | 预约表单 schema 要同时吃蛇形与驼峰两种历史结构；错了表现为「配好的字段打开后变样」 |
| `apps/seller/src/views/shop/hotzone/utils/index.spec.ts` | `dealEdgeValue` / `dealTL` / `dealBR` / `handleEgdeCollisions` / `decimalPoint` | 热区拖拽的边界与最小尺寸：错了会飞出画布或被压成 0 宽，存进库后极难修 |
| `apps/buyer/src/plugins/filters.spec.ts` | `unitPrice` / `unixToDate` / `unitAddress` / `secrecyMobile` / `goodsDisplayPrice` | 买家端价格与地址展示，用户直接可见 |
| `apps/buyer/src/utils/theme.spec.ts` | `normalizeTheme` / 缓存过期 / `fetchAndApplyTheme` 并发 | 主题缺字段打底、缓存 1h、并发单飞；错了站点换色不生效 |
| `apps/buyer/src/utils/iconMap.spec.ts` | `resolveIcon` | 旧 iView type → EP 图标；未知 type 必须回退 InfoFilled |
| `apps/manager/src/libs/axios.spec.ts` | 请求/响应拦截器、403 单飞刷新、网络错误提示 | **登录态**是最高频故障点：并发 403 若刷新多次，refreshToken 被消费后整站掉登录 |
| `apps/buyer/src/utils/requestError.spec.ts` | `markHandledRequestError` / `catchHandledRequestError` / `setupRequestErrorHandling` | 防止「已提示的请求错误」被重复弹窗，同时保证程序异常不被静默吞掉 |
| `apps/seller/src/libs/axios.spec.ts` | 请求/响应拦截器、403 单飞刷新、seller 专属刷新路径与 redirect 跳登录 | seller 与 manager 是**两份独立实现**（刷新路径、跳登录带 redirect 都不同），必须各测各的 |
| `apps/im/src/utils/request.spec.ts` | token 注入、401 清缓存 reload、403 弹框与 `skipAuthDialog` 静默、400 提示 | 客服端没有刷新机制，401/403 分支写错会表现成「聊天页反复弹窗 / 无限 reload」 |
| `apps/manager/.../page-decoration/types.spec.ts` | `parsePageData` / `findWapComponent` / `findPcComponent` / `get*Options` / `is*Type` | page_data 脏数据解析与查找失败会让整页装修崩掉 |
| `apps/manager/.../page-decoration/wap/template/panel-style.spec.ts` | `hasPanelStyle` | 面板样式哨兵：只看 paddingTop 会导致「只改圆角不生效」 |
| `apps/manager/.../page-decoration/wap/template/cube-style.spec.ts` | `cubeWrapperStyle` / `cubeImgStyle` / `cubeGapStyle` | 魔方预览 /2 换算与渐变分支，老数据缺字段必须保底空对象 |
| `apps/manager/.../page-decoration/wap/video-style.spec.ts` | `ensureVideoItem` / `getVideo*` / `getAspectPadding` | 视频楼层圆角、渐变、宽高比缺省补全，面板与预览共用 |
| `apps/manager/.../page-decoration/pc/config.spec.ts` | `createRow` / `createComponent` | PC 行/组件实例深拷贝与 defaultRowHeight，污染定义表会全站串数据 |
| `apps/manager/.../page-decoration/wap/page-ops.spec.ts` | `mergePageData` / `resolveInsertModel` / `cloneModel` / `copyFloorAt` / `moveFloorAt` 等 | H5 装修交互：魔方默认风格、楼层克隆移动、画布样式 |
| `apps/manager/.../page-decoration/pc/row-ops.spec.ts` | `normalizeRows` / `canMergeRows` / `mergeRowWithPrev` / `suggestWidthRatio` | PC 行高规范化与同行合并，错了布局会乱 |
| `apps/manager/.../live/composables/use-chat.spec.ts` | `useChat` 初始化 / 收消息 / 未读 / 重 init / 清理 | 直播 IM 门面特征测试；mock SDK，钉住连接与未读语义 |
| `apps/manager/.../live-chat/message-list.spec.ts` | 去重 / 排序 / 上限裁剪（先 sort 再删） | 无 id 误去重、乱序旧消息挤掉新窗口 |
| `apps/manager/.../live-chat/scroll.spec.ts` | 贴底判定 / 清未读 / `resetScrollState` | 上滑阅读与重 init 后阅读位置 |
| `apps/manager/.../live-chat/format-message.spec.ts` | `formatReceivedMessage` / `isDisplayableMessage` | 系统/自定义/欢迎语分支与空文本过滤 |
| `apps/manager/.../live-chat/im-auth.spec.ts` | `resolveImCredentials` | 缺 AppId / 缺凭证 / 本地签 |
| `apps/manager/src/utils/print.spec.ts` | `printElement` title 转义 | 发货单打印 iframe，防 title 注入 |
| `apps/manager/.../config-panel/panel-ops.spec.ts` | `moveListItem` / `removeListItem` / `formatDecorateLinkText` / `applySelectedLink` / `applySelectedMoreUrl` | 各业务面板共用列表/链接操作；越界或清洗错会清空画布链接 |
| `apps/manager/.../config-panel/panel-blank.spec.ts` | 默认高度打底、`update:options` | 辅助空白缺省高度为 0 时画布看不见间距 |
| `apps/manager/.../page-decoration/wap/controls/slider-field.spec.ts` | rpx 折半提示、`update:modelValue` | 面板滑块数值错一半，画布间距/高度翻倍 |
| `apps/manager/.../controls/color-field.spec.ts` 等 | color / gradient / segment 输入与重置 | 装修通用控件；颜色重置错了面板会脏数据 |
| `apps/manager/src/components/list-action-bar.spec.ts` | right slot 条件渲染 | 无次要操作时不应留空 flex 占位 |
| `apps/buyer/src/components/card/index.spec.ts` | Tabs / More 条件渲染、`_Change`、路由跳转 | 首页卡片交互；tab 切错或 More 不跳很显眼 |
| `apps/buyer/src/utils/orderFulfill.spec.ts` | `isNoDeliveryPackage` / `isNoDeliveryOrder` / `getFulfillmentModeLabel` | 买家履约展示：无需配送判断错了会空物流或文案错 |
| `apps/buyer/src/utils/buyerLogin.spec.ts` | `shouldOpenNewTab` | 装修跳转：商品详情应新开，站内页不应 |
| `apps/im/src/components/global/loading.spec.ts` | 默认 / 自定义 loading 文案 | 会话区空载提示 |
| `apps/uniapp/scripts/test-appointment-goods.mjs` | 预约类型/规格/时段/部分退款/操作权限 | 约满仍可点、售后金额算错、结算误要地址 |
| `apps/uniapp/scripts/test-gift-card.mjs` | 面值/有效期/选中态/操作文案 | 礼品卡列表与结算勾选展示 |
| `apps/uniapp/scripts/test-foundation.mjs` | `formatPrice` / `secrecyMobile` / `countTimeDown` / `parseGoodsImageUrl` 等 | 金额打码、倒计时、相册 JSON/URL 解析 |
| `apps/uniapp/scripts/test-display-format.mjs` | `noPassByName` / `formatGoodsSpecs` / 状态文案 / `goodsDisplayPrice` | 列表规格与单品立减价；错了用户看到默认规格或原价 |
| `apps/uniapp/scripts/test-live-setting.mjs` | `resolveSdkAppId` | 直播 IM AppId 解析失败会静默跳过聊天 |
| `apps/uniapp/scripts/test-decorate-link.mjs` | `resolveDecorateLink` | 装修跳转只认固定 type+id；错了会跳空页或外链 |
| `apps/uniapp/scripts/test-order-delivery.mjs` | `shouldLoadDelivery` / `getPackageTitle` / `getDeliveryEntryText` | 无需配送/整单/拆单入口文案 |
| `apps/uniapp/scripts/test-distribution-status.mjs` | `isActiveDistributor` / `resolveRecruitPageGate` | 分销资格与招募闸门；22000 不能 fail-open |
| `packages/shared/test/sanitize.spec.ts` | `sanitizeHtml` | 富文本 XSS 面：脚本 / onerror / javascript: / iframe 必须被剥掉 |
| `packages/shared/test/validators.spec.ts` | `validatePassword` / `validateMobile` / `validateIDCard` / `isInteger` / `isMoney` | 四个端共用的表单校验：漏校验是脏数据进库，过严是用户填不进去 |
| `packages/shared/test/http.spec.ts` | `createHttpClient`（拦截器 + 12 个请求方法） | 请求层要收敛到这一份实现，行为必须与各端现有实现逐条一致 |
| `packages/shared/test/regexp.spec.ts` | 正整数 / 非负整数 / integerRule / 常用正则 | 原独立 `regexp.test.mjs` 已并入 Vitest |
| `packages/shared/test/money.spec.ts` / `privacy.spec.ts` | `formatPrice` / `unitPrice` / 手机号打码等 | 从各端 Foundation/filters 下沉后的唯一实现 |
| `packages/shared/test/decorate-normalize-rows.spec.ts` | `normalizeDecorationRows` / `compWidthRatio` | PC 装修自动清空白行/拆行/合并；阈值与手动合并对齐、显式宽度 0、id 比较 |
| `packages/shared/test/table-pager.spec.ts` 等 | `TablePager` / `PriceColorScheme` / `SetPassword` | 管理端共用组件（文件名 kebab-case） |
| `apps/uniapp/scripts/test-goods-type.mjs` | `isECoupon` / `hasECouponInCheckout` / 卡密履约行 | 卡密结算免地址、履约明文展平；错了用户拿不到卡或被要地址 |

当前各端 Vitest 用例数：manager **157**、seller **85**、im **22**、buyer **38**、shared **89**（合计约 **391**）。

uniapp 脚本（16）：`lottery-wheel` / `payment-success` / `goods-sku` / `order-evaluation` / `loading` / `mqtt-app-runtime` / `check-bankno` / `goods-type` / `appointment-goods` / `gift-card` / `foundation` / `display-format` / `live-setting` / `decorate-link` / `order-delivery` / `distribution-status`。

## 五、写测试的几个约定

1. **测行为，不测实现**：断言输入输出，不要 mock 出一个「刚好通过」的内部调用序列；
2. **时间相关的用假定时器**：`vi.useFakeTimers()` + `vi.setSystemTime()`，否则测试会在早上/深夜跑出不同结果
   （`apps/im/src/utils/date.spec.ts` 就是例子）；
3. **不要为了测试改生产代码**：如果被测函数依赖 DOM 或全局状态，先考虑它是否该拆成纯函数（装修器 `page-ops` / `row-ops` / `panel-ops` 就是例子）；
4. **新增业务规则时顺手加用例**：尤其是「审核 / 退款 / 发货 / 权限」这类 if 密集的地方；
5. **测试文件命名**：`*.spec.ts` + **kebab-case**（与源码一致）；应用内与被测文件同目录，shared 放在 `packages/shared/test/`；
6. **组件测 stub Element Plus**：只测本组件行为，用轻量 stub 代替 `el-*`，不要全量注册 EP；需要全局属性（如 `$mainColor`）时在 `global.config.globalProperties` 里补。

## 六、还没覆盖的（按收益排序）

| 方向 | 说明 |
|---|---|
| 大表单网络副作用 | 发货 / 售后的**校验与 UI 分支**已抽出单测；真正打 API、关弹窗、刷新详情仍在页面里（适合 e2e） |
| 装修器其它业务面板 | 共用 `panel-ops` + `panel-blank` 已测；更重的 goods/promotion 面板交互仍可按需加组件测 |
| uniapp 平台耦合逻辑 | 已有 16 个脚本；依赖 `uni` / store 的登录跳转、剪贴板等仍不适合 Node 脚本 |
|