# 后端测试现状与债务（TEST-DEBT）

> 更新时间：2026-12-01
> 背景：`backend/pom.xml` 原来默认 `<skipTests>true</skipTests>`，CI 的后端 job 只在手动触发时
> `-DskipTests compile` —— **218 个测试类、840+ 个用例从来没在 CI 里跑过**。
> 强制开启后 framework 立刻暴露 4 failures + 68 errors（842 用例）。

## 一、当前状态：全部跑通，无隔离

| 指标 | 数值 |
|---|---|
| framework 用例 | **857+，0 失败，0 跳过**（耗时约 60-90 秒） |
| `@Disabled` 隔离 | **0**（本轮把历史上隔离的 18 个类全部解锁） |
| 默认行为 | `mvn test` 会真的跑测试；需要跳过用 `mvn -DskipTests package` |
| CI | `.github/workflows/backend.yml`：`backend/**` 变更即跑「四模块编译 + framework 测试」 |
| 近期补测 | `IpUtilsTest`（回环 → 局域网 IP）；`OrderStatisticsPriceDetailNullTest`（经营概况运费空 `price_detail` 不 NPE） |

## 二、历史隔离的 18 个类是怎么修好的

共同病因：测试用 `ReflectionTestUtils.setField / invokeMethod` 按**字段名/方法名**注入，
而这些字段/方法在重构中迁到了新的 Support 组件（或以构造器注入），于是报
`Could not find field` / `Method not found` / `NPE`。

修法统一为：**直接构造当前的组件，用构造器注入 mock，不再给 Service 塞私有字段**。

| # | 测试类 | 现在测的组件 | 关键改动 |
|---:|---|---|---|
| 1 | `CardKeyServiceImplAllocateByOrderTest` | `CardKeyAllocationSupport` | mapper 化：`cards.selectForAllocate/updateById`、`items.selectList`、`skus.selectById` |
| 2 | `CardKeyServiceImplReserveTest` | `CardKeyAllocationSupport` | 预占/确认/释放分三个用例；补 `TableInfoHelper` 初始化（LambdaUpdateWrapper 需要） |
| 3 | `CardKeyServiceImplFulfillTest` | `ECouponFulfillmentService` | 断言改为驱动下游组件：`allocation.allocateByOrder`、`lifecycle.complete/cancel`、`giftAlerts`、`orderLogs` |
| 4 | `CardKeyServiceImplVoidOnSystemFailureTest` | `CardKeyAllocationSupport` | 断言 `cards.update(null, wrapper)` 两次 + `pool.syncSkuStock` |
| 5 | `GoodsSkuServiceImplECouponStockTest` | 原 Service | 删掉一条已不再被调用的 strict stub（`UnnecessaryStubbingException`） |
| 6 | `OrderServiceImplAfterOrderConfirmRoutingTest` | 原 Service | `cardKeyService` → `eCouponFulfillmentService`；门禁用真实「已取消订单」触发 |
| 7 | `OrderServiceImplVirtualConfirmTest` | 原 Service | 同上，`cardKeyService` → `eCouponFulfillmentService` |
| 8 | `OrderServiceImplDeliveryTest` | `OrderDeliverySupport`（真实实例注入 Service） | `LogisticsService` → `LogisticsGatewaySupport`（包在 `system.support`） |
| 9 | `OrderServiceImplPayOrderTest` | `payOrder` 原样 + `OrderStatusSupport` | 两个 systemCancel 用例改测 `OrderStatusSupport`（含字段注入的 `orderMapper` 需反射补上） |
| 10 | `OrderServiceImplECouponCasTest` | `ECouponOrderLifecycleSupport` | `getBySn/update` → `orders.selectOne/update`；并发 CAS 用例按新调用次数断言 |
| 11 | `TradeServiceDependencyTest` | Spring 容器装配 | 叶子 mock 集合补「构造器参数类型」（原来只看 `@Autowired` 字段） |
| 12 | `FullDiscountServiceImplGiftValidationTest` | `FullDiscountServiceImpl` + `FullDiscountRender` | Service 用 `skuReads`（`GoodsSkuReadSupport`），Render 仍用 `GoodsSkuService` |
| 13 | `PickupCardOrderServiceImplTest` | `OrderQuerySupport` | `fillPickupOrderInfo` 已下沉到该组件 |
| 14 | `PickupCardStockTest` | 原 Service | `goodsService` → `stockAggregates`（`GoodsStockAggregateSupport`） |
| 15 | `PickupCardServiceImplTest` | 原 Service + 三个 Support | 可用性判断改静态方法 `GiftCardCashCredentialSupport.resolveMemberCardStatus`；取消退款改 `OrderPaymentSupport`；售后门禁改 `AfterSaleValidationSupport` |
| 16 | `MemberPasswordRevokeTest` | `MemberServiceImpl` + `MemberAccountSupport` | 拆两层：委托关系 + 缓存清理（4 种 token 前缀、批量次数、空/null） |
| 17 | `GoodsSearchServiceImplTest` | 原 Service | `promotionService` → `skuPromotionQueries`（`SkuPromotionQuerySupport`） |
| 18 | `StoreServiceImplDisableTest` | 原 Service | `goodsService` → `storeMarkets`（`GoodsStoreMarketSupport.underStoreGoods`） |

顺带修掉的测试自身错误：

- `LoginFailLimitSupport` 写错包名（实际在 `cn.lili.common.security.support`）；
- 批量清理断言把「每个会员各一次」写成了两次；
- 并发 CAS 用例把 `orders.update` 的返回值写成了 `Boolean`（应为 `int`）。

## 三、API 模块的测试（manager-api / buyer-api / im-api）

实测 `mvnw -pl manager-api -am test` 会卡在：

```
Caused by: java.net.ConnectException: Connection timed out: connect
  at com.mysql.cj.jdbc.NativeSession.connect(...)
```

即这些模块的测试是**集成测试**（起 Spring 上下文 + 连 MySQL / Redis），本地没有对应
测试库或 testcontainers 环境就跑不通，所以 CI 里暂时只跑 framework。

后续：

1. manager-api 31 个 / buyer-api 13 个 / im-api 4 个测试类先本地 triage；
2. 纯单测的搬进 framework 或标 `@Tag("unit")`；
3. 需要 DB 的用 testcontainers（仓库已引 `org.testcontainers`，pom 注释提到 `cn.lili.it.search`）；
4. 等这批稳定后再把 `-pl manager-api,buyer-api,im-api test` 加进 `backend.yml`。

## 四、约定

1. 新测试**不要**再用 `ReflectionTestUtils.setField` 注入业务依赖 —— 构造器注入 + mock 组件，
   重构时才不会一改字段名就整片失效；
2. 需要 MyBatis-Plus 的 `LambdaUpdateWrapper` 时，记得 `@BeforeAll` 里
   `TableInfoHelper.initTableInfo(...)`，否则运行时报 `can not find lambda cache`；
3. Mockito 默认 `STRICT_STUBS`：多余的桩会直接失败，删掉不用的 `when(...)`；
4. 测试默认开启，别再靠 `skipTests` 让红灯消失。
