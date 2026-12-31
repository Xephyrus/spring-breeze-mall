# 后端测试现状与债务（TEST-DEBT）

> 更新时间：2027-01-01
> 背景：`backend/pom.xml` 原来默认 `<skipTests>true</skipTests>`，CI 的后端 job 只在手动触发时
> `-DskipTests compile` —— **218 个测试类、840+ 个用例从来没在 CI 里跑过**。
> 强制开启后 framework 立刻暴露 4 failures + 68 errors（842 用例）。

## 一、当前状态：全部跑通，无隔离

| 指标 | 数值 |
|---|---|
| 四模块用例合计 | **1805**（framework 1599 + manager-api 106 + buyer-api 75 + im-api 25；另有 architecture-tests 22 例；Surefire 报告口径，0 失败） |
| `@Disabled` 隔离 | **0**（历史上隔离的 18 个类已全部解锁） |
| 默认跳过 / 条件启用 | 约 **27** 例（含需 `BREEZE_TEST_IT=true` 的 `@SpringBootTest` 集成测试，以及部分环境条件用例） |
| 默认行为 | `mvn test` 会真的跑测试；需要跳过用 `mvn -DskipTests package` |
| CI | `.github/workflows/backend.yml`：`backend/**` 变更即跑「四模块编译 + **四模块测试**」 |
| 近期补测 | 真实 MySQL 订单持久化 / 库存原子扣减；空库 Flyway 验收（`BREEZE_TEST_DB_BOOTSTRAP`）；统计空 `price_detail` 等 |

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

- `LoginFailLimitSupport` 写错包名（实际在 `cn.breeze.common.security.support`）；
- 批量清理断言把「每个会员各一次」写成了两次；
- 并发 CAS 用例把 `orders.update` 的返回值写成了 `Boolean`（应为 `int`）。

## 三、API 模块的测试（manager-api / buyer-api / im-api）

### 之前为什么只跑 framework

`mvnw -pl manager-api -am test` 会**卡住**：

```
Caused by: java.net.ConnectException: Connection timed out: connect
  at com.mysql.cj.jdbc.NativeSession.connect(...)
```

原因不是「需要数据库」这么简单，而是两层：

1. 测试配置里硬编码了某个开发者的局域网地址（`192.168.0.108:30306` / `:30379`）。
   这个地址不可路由，TCP 建连要等到超时才失败——所以是**挂住几分钟**而不是快速报错。
   实测 `mvn test` 跑了 4 小时还没结束（每次重连都再等一轮）。
2. 少数用例是**真·集成测试**：`@SpringBootTest` + 直接查库，并断言某个环境里
   已存在的具体数据（例如 `CartTest` 里写死了订单号 `O202102221363668802717351937`、
   `BillTest` 断言某店铺的结算单）。换个库必然失败，它们本来也不该在通用 CI 里跑。

### 现在怎么处理（2026-12-02）

| 项 | 做法 |
|---|---|
| 中间件地址 | 改成环境变量可覆盖、默认本机：`BREEZE_TEST_DB_URL` / `BREEZE_TEST_DB_USER` / `BREEZE_TEST_DB_PASSWORD` / `BREEZE_TEST_REDIS_HOST` / `BREEZE_TEST_REDIS_PORT` / `BREEZE_TEST_REDIS_PASSWORD`。默认 `127.0.0.1:3306` / `127.0.0.1:6379`，连不上是**快速失败**而不是超时挂死 |
| 10 个集成测试类 | 加 `@EnabledIfEnvironmentVariable(named = "BREEZE_TEST_IT", matches = "(?i)true")`，**默认跳过**；需要时 `BREEZE_TEST_IT=true` 并指好上面的变量 |
| 剩余用例 | 都是纯单测（mock 组件），直接跑 |
| CI | `backend.yml` 从 `-pl framework test` 改成 `./mvnw -B test`，四模块全跑；不需要 MySQL/Redis |

四模块实测（2026-12-02）：

| 模块 | 用例 | 跳过 | 失败 |
|---|---:|---:|---:|
| framework | 871 | 0 | 0 |
| manager-api | 96 | 14 | 0 |
| buyer-api | 58 | 7 | 0 |
| im-api | 19 | 0 | 0 |

### 顺带修好的 2 处测试腐化

这两个问题此前一直存在，只是因为测试从没跑过而没暴露：

1. `manager-api/.../FullDiscountExecuteGiftOrderTest`：3 个用例还在反射调用
   `giftOrderHandler(List, Order, OrderTypeEnum)`，而实现早已重构成
   `giftOrderHandlerWithQuantities(List, Map<String,Integer>, Order, OrderTypeEnum)`
   —— 报 `Method not found`。补上「每个赠品发 1 件」的数量表。
2. `buyer-api/.../CouponPackagePublicAccessTest`：`TestConfig` 提供的是
   `Cache<String>`，而 `BuyerSecurityConfig` 注入的是 `Cache<Object>`。
   Spring 6 对泛型做精确匹配，`Cache<String>` 不算候选 → 整个上下文起不来。
   改成 `Cache<Object>`。

### 还想做的（没做）

1. 那 10 个集成测试如果要进 CI，用 testcontainers（仓库已引 `org.testcontainers`，
   `framework` 里有 `testcontainers-mysql` / `testcontainers-mariadb`）起临时 MySQL，
   再把 `docker/init/mysql/breeze.sql` 导入——约 40 秒，但能让它们真正被验证；
2. 更省事的方向是**重写**这些用例：把「查某个已有订单」改成「先用测试自己造数据，
   再断言结果」，这样不依赖任何预置数据，也不需要 testcontainers 里灌 8.7 MB 种子。

### 空库迁移验收（2026-12-15）

`DatabaseBootstrapAcceptanceTest` 只从空 MySQL 跑 Flyway，断言 193 张业务表、品牌 logo/icon
默认设置、6 条验证码资源（3 RESOURCE + 3 SLIDER）、`breeze_notice_message` 新列、
微信订单同步表、菜单 kebab-case 数据以及旧 `li_` 表/索引名清零。它默认跳过；
CI 的 `Database migration acceptance (fresh Flyway + legacy baseline)` 步骤设置
`BREEZE_TEST_DB_BOOTSTRAP=true` 并用 `BREEZE_TEST_DB_BOOTSTRAP_JDBC_URL` 指向 MySQL
service 上自动创建的独立空库（未设置 URL 时才回退 Testcontainers）。

本地无 Docker 时，可在任意空库上运行：

```powershell
$env:BREEZE_TEST_DB_BOOTSTRAP = "true"
$env:BREEZE_TEST_DB_BOOTSTRAP_JDBC_URL = "jdbc:mysql://127.0.0.1:3306/空闲测试库"
$env:BREEZE_TEST_DB_BOOTSTRAP_USERNAME = "root"
$env:BREEZE_TEST_DB_BOOTSTRAP_PASSWORD = "..."
node scripts/backend-mvnw.mjs -pl framework -Dtest=DatabaseBootstrapAcceptanceTest test
```

### 核心订单持久化集成测试（2026-12-15）

`CoreOrderPersistenceIntegrationTest` 使用真实 MySQL + MyBatis 验证：
`OrderRepository.cancelWithReason` 的状态 CAS（错误状态/重复取消均返回 0）、
`breeze_order.order_sn` 唯一约束、`OrderItemRepository.closeItemsOnCancel`
的退款金额与售后/投诉终态字段。默认跳过；CI 使用 MySQL/Redis service 并设置
`BREEZE_TEST_CORE_IT=true`、`BREEZE_TEST_DB_URL/USER/PASSWORD` 后运行，
测试类以 `spring.flyway.enabled=true` 校验/补齐迁移（本地直接跑时若是空库则完成 V1–V22）。

`StockPersistenceIntegrationTest` 与它同批运行（同一个 `BREEZE_TEST_CORE_IT=true` 开关）：
用真实 `GoodsSkuMapper` 验证 `reduceStock` 的库存不足条件（返回 0 且不写负库存）、
`increaseStock`、以及两个线程同时扣 6 件/10 件库存时只能成功一笔，最终剩 4 件；
每条用例自造 `breeze_goods_sku` 行并在 finally 清理。

### 手工 breeze.sql 基线验收（2026-12-15）

`LegacyDumpMigrationAcceptanceTest` 先导入 `docker/init/mysql/breeze.sql` 到空库，
断言无自带 Flyway 历史；再以 V2 为 baseline 让 Flyway 只补跑 20 个迁移（V3–V22），
最后复用空库验收的 schema/种子/菜单断言。默认跳过；设置 `BREEZE_TEST_DB_LEGACY=true`
并用 `BREEZE_TEST_DB_LEGACY_JDBC_URL` 指向空库（或 `..._USERNAME/PASSWORD`）后运行。
CI 的 `Database migration acceptance (fresh Flyway + legacy baseline)` 同一步骤用 MySQL
service 执行它，随后核心订单/库存集成测试在同一 V22 库上运行。
历史补丁对账结论见 `DB/PATCH-RECONCILIATION.md`。

## 四、约定

1. 新测试**不要**再用 `ReflectionTestUtils.setField` 注入业务依赖 —— 构造器注入 + mock 组件，
   重构时才不会一改字段名就整片失效；
2. 需要 MyBatis-Plus 的 `LambdaUpdateWrapper` 时，记得 `@BeforeAll` 里
   `TableInfoHelper.initTableInfo(...)`，否则运行时报 `can not find lambda cache`；
3. Mockito 默认 `STRICT_STUBS`：多余的桩会直接失败，删掉不用的 `when(...)`；
4. 测试默认开启，别再靠 `skipTests` 让红灯消失。
