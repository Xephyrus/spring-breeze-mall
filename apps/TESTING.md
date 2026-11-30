# 前端单元测试（Vitest）

> 更新时间：2026-11-30
> 覆盖：manager / seller / im / buyer 四个 web 应用 + `packages/shared`

## 一、为什么现在才加

前端长期只有「typecheck + lint + build」三道门，这三道门都**不验证行为**：
函数逻辑写错（金额少个 0、时间分支错位、发货方式判断反了）照样全绿。
这一轮把 Vitest 接上，先覆盖「纯函数 + 业务规则」这类最容易静默出错的地方。

## 二、结构

```
apps/<app>/vitest.config.ts     # 与 vite.config.ts 分开：只留 @ 别名 + jsdom
apps/<app>/src/**/*.spec.ts     # 测试与被测代码同目录
packages/shared/vitest.config.ts
packages/shared/test/*.spec.ts
```

单独建 `vitest.config.ts` 而不是把 `test` 段塞进 `vite.config.ts`：后者的压缩、按需组件、
雪碧图等插件对单测没意义，还会拖慢启动甚至干扰解析。

## 三、怎么跑

```bash
pnpm --filter @spring-breeze/manager test   # 单端
pnpm --filter @spring-breeze/seller test
pnpm --filter @spring-breeze/im test
pnpm --filter @spring-breeze/buyer test
pnpm test:shared                            # shared 包（regexp + sanitize）
```

CI 里四个应用的 job 各有一个 `Test (vitest)` 步骤；`precheck` job 里跑 `pnpm test:shared`。

## 四、覆盖清单（147 个用例）

| 位置 | 被测函数 | 为什么值得测 |
|---|---|---|
| `apps/manager/src/utils/filters.spec.ts` | `formatPrice` / `secrecyMobile` / `unixToDate` / `unixWhether` | 列表与详情页大量复用；错了就是「金额少个 0」「手机号没打码」 |
| `apps/seller/src/utils/order-fulfill.spec.ts` | `validateFulfillForm` / `canShowShipButton` / `resolveDefaultFulfillmentMode` 等 + `formatGoodsSpecs` | 发货表单规则是纯 if 集合，商家端排查成本高 |
| `apps/im/src/utils/date.spec.ts` | `formatDate` / `formatDateShort` | 六个时间分支（刚刚/今天/昨天/前天/星期/完整日期），跨天跨年最易错 |
| `apps/buyer/src/plugins/filters.spec.ts` | `unitPrice` / `unixToDate` / `unitAddress` / `secrecyMobile` / `goodsDisplayPrice` | 买家端价格与地址展示，用户直接可见 |
| `apps/manager/src/libs/axios.spec.ts` | 请求/响应拦截器、403 单飞刷新、网络错误提示 | **登录态**是最高频故障点：并发 403 若刷新多次，refreshToken 被消费后整站掉登录 |
| `apps/buyer/src/utils/requestError.spec.ts` | `markHandledRequestError` / `catchHandledRequestError` / `setupRequestErrorHandling` | 防止「已提示的请求错误」被重复弹窗，同时保证程序异常不被静默吞掉 |
| `apps/seller/src/libs/axios.spec.ts` | 请求/响应拦截器、403 单飞刷新、seller 专属刷新路径与 redirect 跳登录 | seller 与 manager 是**两份独立实现**（刷新路径、跳登录带 redirect 都不同），必须各测各的 |
| `apps/im/src/utils/request.spec.ts` | token 注入、401 清缓存 reload、403 弹框与 `skipAuthDialog` 静默、400 提示 | 客服端没有刷新机制，401/403 分支写错会表现成「聊天页反复弹窗 / 无限 reload」 |
| `packages/shared/test/sanitize.spec.ts` | `sanitizeHtml` | 富文本 XSS 面：脚本 / onerror / javascript: / iframe 必须被剥掉 |
| `packages/shared/test/validators.spec.ts` | `validatePassword` / `validateMobile` / `validateIDCard` / `isInteger` / `isMoney` | 四个端共用的表单校验：漏校验是脏数据进库，过严是用户填不进去 |
| `packages/shared/test/http.spec.ts` | `createHttpClient`（拦截器 + 12 个请求方法） | 请求层要收敛到这一份实现，行为必须与各端现有实现逐条一致 |

当前各端用例数：manager **22**（filters 10 + axios 12）、seller **25**（order-fulfill 14 + axios 11）、im **20**（date 12 + request 8）、buyer **22**（filters 14 + requestError 8）、shared **58**（regexp 17 + sanitize 9 + validators 12 + http 20）。

## 五、写测试的几个约定

1. **测行为，不测实现**：断言输入输出，不要 mock 出一个「刚好通过」的内部调用序列；
2. **时间相关的用假定时器**：`vi.useFakeTimers()` + `vi.setSystemTime()`，否则测试会在早上/深夜跑出不同结果
   （`apps/im/src/utils/date.spec.ts` 就是例子）；
3. **不要为了测试改生产代码**：如果被测函数依赖 DOM 或全局状态，先考虑它是否该拆成纯函数；
4. **新增业务规则时顺手加用例**：尤其是「审核 / 退款 / 发货 / 权限」这类 if 密集的地方；
5. **测试文件命名**：`*.spec.ts`，与被测文件同目录，便于 `include: ["src/**/*.spec.ts"]` 一网打尽。

## 六、还没覆盖的（按收益排序）

| 方向 | 说明 |
|---|---|
| Vue 组件测试 | 需要 `@vue/test-utils`；适合表单校验、条件渲染这类交互逻辑 |

| 装修器（page-decoration） | 数据结构复杂、纯逻辑多（组件增删、样式合并），收益很高但工作量不小 |
| uniapp | 构建走 HBuilderX，Vitest 接入成本高，暂用 `scripts/test-*.mjs` 覆盖关键算法 |
