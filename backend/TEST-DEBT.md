# 后端测试现状与债务（TEST-DEBT）

> 更新时间：2026-11-30
> 背景：`backend/pom.xml` 原来默认 `<skipTests>true</skipTests>`，CI 的后端 job 只在手动触发时
> `-DskipTests compile` —— 也就是说 **218 个测试类、840+ 个用例从来没在 CI 里跑过**。
> 一旦强制开启，framework 立刻暴露 **4 failures + 68 errors（842 用例）**。

## 一、已处理（本轮）

### 1. 默认开启测试

`backend/pom.xml`：`<skipTests>true</skipTests>` → `<skipTests>false</skipTests>`。
需要跳过时仍可用 `mvnw -DskipTests package`（发布打包流程不受影响）。

### 2. 修复一个「测试过时」导致的断言失败

`RetiredDiscountPromotionTest.currentPromotionsDoNotAdvertiseRetiredActivities`

- 原断言：`getCurrentPromotion()` 只包含 `SECKILL` 一个 key
- 实际行为：生产代码对 `FULL_MINUS` / `FULL_RATE` / `FULL_GIFT` 做了 `putIfAbsent("…", new ArrayList<>())`
  —— 这三个是「满减/满折/满赠」的细分类型，旧前端依赖它们始终存在（空列表）
- 结论：**测试过时**，不是产品缺陷。已把断言改为：不含退役类型（`FLASH_DISCOUNT` / `NTH_ITEM_DISCOUNT`）、
  含 `SECKILL`、三个 FULL_* key 存在且为空。

### 3. 隔离 18 个「测试桩失效」的类（`@Disabled`）

失败原因统一：测试用 `ReflectionTestUtils.setField / invokeMethod` 按**字段名/方法名**注入，
而这些字段/方法在后续重构中改名或移除，于是报
`Could not find field 'xxx' of type [null]` / `Method not found: xxx`。

| # | 测试类 | 失效的注入点（示例） |
|---:|---|---|
| 1 | `CardKeyServiceImplAllocateByOrderTest` | `orderService` 等字段已变 |
| 2 | `CardKeyServiceImplFulfillTest` | `orderService` |
| 3 | `CardKeyServiceImplReserveTest` | `orderService` |
| 4 | `CardKeyServiceImplVoidOnSystemFailureTest` | `orderService` |
| 5 | `GoodsSkuServiceImplECouponStockTest` | 库存字段 |
| 6 | `MemberPasswordRevokeTest` | `memberAccounts` |
| 7 | `OrderServiceImplAfterOrderConfirmRoutingTest` | 路由依赖字段 |
| 8 | `OrderServiceImplDeliveryTest` | `logisticsService` |
| 9 | `OrderServiceImplECouponCasTest` | 券相关依赖 |
| 10 | `OrderServiceImplPayOrderTest` | 支付依赖 |
| 11 | `OrderServiceImplVirtualConfirmTest` | 虚拟商品依赖 |
| 12 | `TradeServiceDependencyTest` | 交易依赖 |
| 13 | `FullDiscountServiceImplGiftValidationTest` | 满折依赖 |
| 14 | `PickupCardOrderServiceImplTest` | 提货卡依赖 |
| 15 | `PickupCardServiceImplTest` | `resolveMemberCardStatus` / `refundCanceledOrderBySplit` 方法已改名 |
| 16 | `PickupCardStockTest` | 库存依赖 |
| 17 | `GoodsSearchServiceImplTest` | `promotionService` |
| 18 | `StoreServiceImplDisableTest` | 店铺依赖 |

隔离后 framework：**834 用例、0 失败、93 skipped**（skipped 全在这 18 个类里），耗时约 55 秒。
随后又按下面「已解锁」一节的姿势解锁了 3 个类，当前为 **848 用例、0 失败、84 skipped**。

## 二、修复姿势（逐个类做，不要一把梭）

1. 打开测试的 `setUp()`，把 `ReflectionTestUtils.setField(service, "oldName", mock)` 里的
   `oldName` 换成**当前实现里真实的字段名**（`Ctrl+点击` 字段可确认）；
2. 方法调用类（`invokeMethod`）同理换成当前方法名/签名；
3. 如果该依赖已经被抽成独立组件（如 `MemberAccountSupport`、`SkuPromotionQuerySupport`），
   优先 mock 组件而不是给 Service 塞私有字段 —— 这样以后重构不会再断；
4. 移除类上的 `@Disabled`，`mvnw -pl framework test -Dtest=该测试类` 验证。

## 三、后续建议

| 事项 | 说明 |
|---|---|
| 逐步解锁这 18 个类 | 每个约 10-20 分钟；优先 `OrderServiceImpl*` / `PickupCard*`（业务核心） |
| 其余模块的测试未验证 | `manager-api` 31 个、`buyer-api` 13 个、`im-api` 4 个测试类目前**没有在 CI 跑**，需要同样做一轮 triage 后再加进 CI |
| 测试里少用反射注入 | 新测试优先「构造器注入 + mock 组件」，避免字段改名就失效 |
| CI 已接入 framework 测试 | `.github/workflows/backend.yml`：`backend/**` 变更即跑 `./mvnw -pl framework test`（约 1-2 分钟，含 Maven 缓存） |

## 四、API 模块的测试（manager-api / buyer-api / im-api）

实测 `mvnw -pl manager-api -am test` 会在几分钟后卡在：

```
Caused by: java.net.ConnectException: Connection timed out: connect
  at com.mysql.cj.jdbc.NativeSession.connect(...)
```

即这些模块的测试是**集成测试**（起 Spring 上下文 + 连 MySQL / Redis），本地没有对应
测试库或 testcontainers 环境就跑不通，CI 里也就不能直接加。

结论与后续：

1. **CI 目前只跑 framework 的单元测试**（834 用例，约 1 分钟）—— 这部分不依赖外部服务；
2. manager-api 31 个 / buyer-api 13 个 / im-api 4 个测试类先本地 triage：
   - 纯单元测试的搬进 framework 或标 `@Tag("unit")`；
   - 需要 DB 的用 testcontainers（仓库已引 `org.testcontainers`，pom 里注释提到 `cn.lili.it.search`）；
3. 等这批能稳定跑起来，再把 `-pl manager-api,buyer-api,im-api test` 加进 `backend.yml`。

---

## 二之二、已解锁（2026-11-30）

| 测试类 | 原来为什么挂 | 怎么修的 | 用例数 |
|---:|---|---|---:|
| `MemberPasswordRevokeTest` | `MemberServiceImpl.revokeMemberTokens` 已改为委托给 `MemberAccountSupport`，测试还在 `@InjectMocks` 里等 `cache.vagueDel`，`memberAccounts` 为 null → NPE | 拆成两层验证：① `MemberServiceImpl` 委托给 support（`@Mock MemberAccountSupport` + verify）；② 直接 `new MemberAccountSupport(mapper, cache, loginFailLimitSupport)` 验证买家/商家 × Access/Refresh 四种前缀清理、批量次数、空列表与 null 不触发缓存操作 | 5 |
| `GoodsSearchServiceImplTest` | 字段 `promotionService` 已在重构中换成 `skuPromotionQueries`（促销查询抽成 `SkuPromotionQuerySupport`） | 注入点与桩改成 `SkuPromotionQuerySupport.getGoodsSkuPromotionMap(...)`，断言同步改名 | 7 |
| `StoreServiceImplDisableTest` | 字段 `goodsService` 已换成 `storeMarkets`（`GoodsStoreMarketSupport.underStoreGoods`） | 注入 `GoodsStoreMarketSupport`，verify `underStoreGoods("store-1")` | 1 |

余下 15 个类的修法同理，但改动更大（`CardKeyServiceImpl*` 拆出了 `cardKeyAllocationSupport` / `cardKeyPoolSupport`，
`OrderServiceImpl*` 的履约逻辑搬进 `OrderDeliverySupport` 的构造器注入）—— 这类应该**改成直接测新的 Support 组件**，
而不是继续给 Service 塞私有字段。