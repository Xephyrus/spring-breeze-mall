# 订单状态迁移清单

扫描时间：2026-12-08。范围：`backend/framework/src/main/java/cn/breeze/modules/{order,payment}` + 相关事件处理器。

目的：在把「状态条件更新」收进 Repository 之前，先把**哪些迁移合法、每个迁移的守卫条件是什么、谁在写**搞清楚。
否则 Repository 会变成一堆 `updateStatusBySn` 的重载，把状态机规则藏进数据访问层。

## 一、状态与枚举

`OrderStatusEnum`（`breeze_order.order_status`）：

| 值 | 含义 | 终态 |
|---|---|---|
| `UNPAID` | 未付款 | 否 |
| `PAID` | 已付款 | 否 |
| `UNDELIVERED` | 待发货（物流单） | 否 |
| `PARTS_DELIVERED` | 部分发货 | 否 |
| `DELIVERED` | 已发货 | 否 |
| `STAY_PICKED_UP` | 待自提 | 否 |
| `TAKE` | 待核验（虚拟/预约/团购虚拟单） | 否 |
| `COMPLETED` | 已完成 | 是 |
| `CANCELLED` | 已关闭 | 是 |

`PayStatusEnum`（`pay_status`，与状态机正交）：`UNPAID` / `PAID` / `CANCEL`。

另有 `deliver_status`（`DeliverStatusEnum`）记录物流进度，与 `order_status` 并行维护，**这是重复来源之一**。

## 二、状态图（带守卫）

```mermaid
stateDiagram-v2
    [*] --> UNPAID: 下单 OrderAssembler
    UNPAID --> PAID: 支付回调 payOrder<br/>守卫 pay_status=UNPAID
    UNPAID --> CANCELLED: 用户取消 cancel / 系统超时 systemCancel
    PAID --> UNDELIVERED: 确认订单 normalOrderConfirm<br/>（deliveryMethod=LOGISTICS）
    PAID --> STAY_PICKED_UP: 确认订单 normalOrderConfirm<br/>（deliveryMethod=SELF_PICK_UP）
    PAID --> TAKE: virtualOrderConfirm（虚拟商品）<br/>transitionAppointmentToTake（预约）
    PAID --> COMPLETED: ECouponOrderLifecycle.complete
    PAID --> CANCELLED: ECouponOrderLifecycle.cancel
    UNDELIVERED --> PARTS_DELIVERED: 部分发货
    UNDELIVERED --> DELIVERED: 全部发货完成
    PARTS_DELIVERED --> DELIVERED: 全部发货完成
    TAKE --> COMPLETED: 核销 take / confirmReceipt
    STAY_PICKED_UP --> COMPLETED: 提货 take
    DELIVERED --> COMPLETED: 确认收货 / 超时自动完成
    COMPLETED --> [*]
    CANCELLED --> [*]
```

## 三、迁移清单

「CAS」列表示该写入是否带条件（`eq(旧状态)`），带条件的在并发下是安全的。

| # | 迁移 | 入口 | 守卫条件 | 附带写入 | CAS | 位置 |
|---|---|---|---|---|---|---|
| 1 | `UNPAID → PAID` | `OrderPaymentSupport.payOrder` | `order_status=UNPAID` **且** `pay_status=UNPAID` | `paymentTime`、`paymentMethod`、`pay_status=PAID`、`receivableNo`、`canReturn` | ✅ | `OrderPaymentSupport:140` |
| 2 | `PAID → UNDELIVERED` | `OrderStatusSupport.normalOrderConfirm` | `order_status=PAID`，且 `deliveryMethod=LOGISTICS` | — | ✅ | `OrderStatusSupport:291` |
| 3 | `PAID → STAY_PICKED_UP` | 同上 | `order_status=PAID`，且 `deliveryMethod=SELF_PICK_UP` | — | ✅ | 同上 |
| 4 | `PAID → TAKE`（虚拟） | `OrderStatusSupport.virtualOrderConfirm` | `order_type=VIRTUAL` **且** `order_status=PAID` | — | ✅ | `OrderStatusSupport:316` |
| 5 | `PAID → TAKE`（预约） | `OrderLifecycleSupport.transitionAppointmentToTake` | `order_type=APPOINTMENT` **且** `order_status=PAID` | — | ✅ | `OrderLifecycleSupport:81` |
| 6 | `PAID → COMPLETED`（电子券） | `ECouponOrderLifecycleSupport.complete` | `order_type=E_COUPON`、`pay_status=PAID`、`order_status=PAID` | — | ✅ | `ECouponOrderLifecycleSupport:81` |
| 7 | `PAID → CANCELLED`（电子券） | `ECouponOrderLifecycleSupport.cancel` | `order_type=E_COUPON`、`order_status=PAID` | `cancelReason` | ✅ | `ECouponOrderLifecycleSupport:119` |
| 8 | `PAID → UNDELIVERED / TAKE`（虚拟成团） | `OrderGroupBuySupport.fictitiousGroupBuy` | `order_status = 读到的状态`（`eq` 旧值） | — | ✅ | `OrderGroupBuySupport:298` |
| 9 | `任意非终态 → COMPLETED` | `OrderStatusSupport.complete` | `order_status NOT IN (CANCELLED, COMPLETED)` | `completeTime` | ⚠️ 过宽 | `OrderStatusSupport:341` |
| 10 | `任意 → CANCELLED` | `OrderStatusSupport.cancel` | `order_status = 读到的状态`（`eq` 旧值） | `cancelReason` | ✅（依赖旧读） | `OrderStatusSupport:149` |
| 11 | `UNPAID → CANCELLED` | `OrderStatusSupport.systemCancel` | `order_status=UNPAID` | `cancelReason` | ✅ | `OrderStatusSupport:207` |
| 12 | `UNPAID∪? → CANCELLED` | `OrderStatusSupport.systemCancel`（批量/升级分支） | `order_status IN (...)` | `cancelReason` | ✅ | `OrderStatusSupport:223` |
| 13 | `UNDELIVERED/PARTS_DELIVERED → DELIVERED` | `OrderDeliverySupport.finalizeOrderDelivered` | **无** | `deliver_status=DELIVERED`、物流字段（经 `updateById`） | ❌ | `OrderDeliverySupport:546-579` |
| 14 | `UNDELIVERED → PARTS_DELIVERED` | `OrderDeliverySupport.sendDelivery`（未全部发完分支） | 仅内存判断 `order.getOrderStatus()` | `deliver_status=PARTS_DELIVERED` | ❌（`updateById`） | `OrderDeliverySupport:232-235` |
| 15 | `TAKE/STAY_PICKED_UP → COMPLETED` | `OrderPickupSupport.take` / `OrderVerificationSupport` | 各自校验核销码与状态 | `completeTime`（走 `complete`） | ⚠️ 依赖 #9 | `OrderPickupSupport:62`、`OrderVerificationSupport:102` |

附带写入（非状态迁移，但同为 `LambdaUpdateWrapper<Order>`）：

| # | 写入 | 入口 | 守卫 | 位置 |
|---|---|---|---|---|
| A | `completeTime` | `ECouponOrderLifecycleSupport.completeSideEffects` | 仅 `sn` | `:157` |
| B | `payOrderNo` / `paymentMethod` | 支付宝/微信 `updateOrderPayNo` | 仅 `sn` 或 `tradeSn` | `AliPayPlugin:409/414`、`WechatPlugin:491/496` |
| C | `verificationCode` | `VerificationOrderExecute.orderChange` | 仅 `sn` | `:48` |
| D | `deleteFlag=true` | `OrderStatusSupport.deleteOrder` | 仅 `sn` | `:423` |

## 四、风险清单（按严重程度）

### R1（中，已修）发货用 `updateById` 整体覆盖

`OrderDeliverySupport.finalizeOrderDelivered` 原先：

```java
order.setDeliverStatus(DELIVERED);
order.setLogisticsNo(...);
orderService.updateById(order);              // ← 整实体更新，包含读到的旧 order_status
orderMapperUpdateStatus(order.getSn(), DELIVERED, orderService);  // ← 无守卫地改成 DELIVERED
```

**严重程度修正**：初稿把这条写成「高危竞态」，实际复核后不是——`OrderServiceImpl.fulfillOrder` 带
`@Transactional`，进入后第一件事是 `selectForUpdateBySn`（`SELECT ... FOR UPDATE`），
行锁在事务提交前一直持有；并发取消的 CAS 会阻塞在锁上，提交后因 `eq(旧状态)` 不匹配而失败。
所以这是**脆弱写法**（依赖"所有写方都走同一把锁"这一隐含约定），不是当前就在发生的 bug。

已按第 1 批改为字段级更新：物流字段、`deliver_status`、`order_status` 在**一条 UPDATE** 里写，
不再整实体覆盖。

### R2（中，已修）部分发货 `PARTS_DELIVERED` 同样走 `updateById`

`OrderDeliverySupport` 的 else 分支原先仅凭内存判断就 `updateById(order)`。同样受行锁保护，
但已改为只 `set(deliver_status, order_status)` 两个字段。

### R3（中）`complete` 的守卫过宽

```java
.notIn(Order::getOrderStatus, CANCELLED, COMPLETED)   // 只排两个终态
```

意味着 `UNPAID` 订单也能被改成 `COMPLETED`——只要上游校验漏了（例如超时任务、外部补单）。
「完成」应当只允许从 `DELIVERED` / `TAKE` / `STAY_PICKED_UP` 进入。

### R4（低，已修）两处无守卫、也无调用方的状态写入

| 方法 | 调用方 |
|---|---|
| `OrderStatusSupport.updateStatus(sn, status, orderService)` | **0** |
| `OrderMapper.updateStatus(status, orderSn)`（`@Update` SQL） | **0** |

已按第 1 批删除这两个方法（`OrderMapper.updateStatus` 连同它的 `@Update` SQL 一起删）。

### R5（低）`cancel` 允许从任何状态进入

`OrderStatusSupport.cancel` 的条件是「`order_status = 内存里读到的值`」，本身是 CAS，但**没有白名单**：
只要上游把 `DELIVERED` 的订单传给 `cancel`，它就真能取消。目前依赖 `OrderServiceImpl` 的前置判断。

## 五、建议的 Repository CAS 接口

按上面清单，Repository 只需要**一组按语义命名的方法**，不需要通用 `updateStatus`：

```java
/** 支付：UNPAID + payStatus=UNPAID → PAID，返回影响行数（0 = 并发下已被处理） */
int markPaid(String sn, PaymentInfo info);

/** 确认订单：PAID → 目标状态（UNDELIVERED / STAY_PICKED_UP / TAKE） */
int confirmAfterPaid(String sn, String targetStatus);

/** 完成：只允许从这些状态进入 */
int complete(String sn, Collection<String> allowedFrom, Date completeTime);

/** 取消：只允许从这些状态进入 */
int cancel(String sn, Collection<String> allowedFrom, String reason);

/** 发货收尾：UNDELIVERED / PARTS_DELIVERED → DELIVERED，同时写物流字段 */
int markDelivered(String sn, Collection<String> allowedFrom, LogisticsSnapshot snapshot);

/** 部分发货：UNDELIVERED → PARTS_DELIVERED */
int markPartsDelivered(String sn);
```

要点：

1. **入参带 `allowedFrom`**，把「合法旧状态」显式写在调用处，Repository 只负责拼条件；
2. 一律返回影响行数，调用方据此判断「是否抢到这次迁移」，替代现在的 `boolean updated`；
3. `markDelivered` 里的物流字段用 `set(...)` 精确更新，**不要再用 `updateById(order)` 整实体覆盖**——这条同时解决 R1；
4. 通用 `updateStatus` 不提供（删掉 R4 的两个遗留入口）。

## 五之二、第 2 批落地情况（2026-12-08）

新增 3 个 Repository 方法，把「合法旧状态」作为参数显式传入：

```java
int transitionStatus(String sn, Collection<String> allowedFrom, String target);
int transitionStatusIfType(String sn, String orderType, Collection<String> allowedFrom, String target);
int cancelWithReason(String sn, Collection<String> allowedFrom, String reason);
```

迁移了 9 处（行为完全等价，只是条件从业务层搬到 Repository）：

| 位置 | 迁移前 | 迁移后 |
|---|---|---|
| `OrderStatusSupport.cancel` | `eq(status, 读到的状态)` + set | `cancelWithReason(sn, [读到的状态], reason)` |
| `OrderStatusSupport.systemCancel`（不退款） | `eq(status, UNPAID)` | `cancelWithReason(sn, [UNPAID], reason)` |
| `OrderStatusSupport.systemCancel`（退款） | `in(UNPAID, PAID, UNDELIVERED, STAY_PICKED_UP)` | `cancelWithReason(sn, 同左, reason)` |
| `OrderStatusSupport.normalOrderConfirm` | `eq(status, PAID)` | `transitionStatus(sn, [PAID], target)` |
| `OrderStatusSupport.virtualOrderConfirm` | `eq(type, VIRTUAL) + eq(status, PAID)` | `transitionStatusIfType(sn, VIRTUAL, [PAID], TAKE)` |
| `OrderLifecycleSupport.transitionAppointmentToTake` | `eq(type, APPOINTMENT) + eq(status, PAID)` | `transitionStatusIfType(sn, APPOINTMENT, [PAID], TAKE)` |
| `OrderGroupBuySupport.fictitiousGroupBuy` | `eq(status, 读到的状态)` | `transitionStatus(sn, [读到的状态], target)` |
| `ECouponOrderLifecycleSupport.complete` | `eq(type, E_COUPON) + eq(payStatus, PAID) + eq(status, PAID)` | `transitionStatusIfType(sn, E_COUPON, [PAID], COMPLETED)` |
| `ECouponOrderLifecycleSupport.cancel` | `eq(type, E_COUPON) + eq(status, PAID)` | `cancelWithReason(sn, [PAID], reason)` |

**一处需要留意的等价性**：`ECouponOrderLifecycleSupport.complete` 原本还带 `pay_status = PAID` 条件，
迁移后只保留 `order_type + order_status`。当前语义等价（`order_status=PAID` 时 `pay_status` 必为 `PAID`，
因为支付成功才置 PAID），但如果将来出现「先置 order_status 后补 pay_status」的写法，
这里需要补一个带 payStatus 的重载。

**测试影响**：4 个单测的桩从 `orderService.update(...)` 改到 `orderMapper.update(...)`——它们现在经过
Repository；`OrderCancelCasTest` 补了 `@Mock OrderMapper` 并在 `@BeforeEach` 注入 Repository。

## 五之三、第 3 批落地情况（2026-12-08）

发货补上了状态守卫，`OrderRepository` 增加两个方法：

```java
int markDelivered(String sn, Collection<String> allowedFrom,
                  String logisticsCode, String logisticsName, String logisticsNo, Date logisticsTime);
int markPartsDelivered(String sn);   // 只允许 UNDELIVERED
```

调用方在影响行数为 0 时抛 `ServiceException(ORDER_DELIVER_ERROR)`，整笔发货回滚（包裹、明细、日志都不落库），
而不是硬写「已发货」。

**行为变化**：以前是「读订单 → 校验 → 无守卫写 DELIVERED」，现在是「校验 + SQL 层状态守卫」。
在 `@Transactional` + `SELECT ... FOR UPDATE` 下正常情况下守卫必然命中，只有状态被绕过锁改写时才会回滚，
也就是说这条改动把「依赖行锁」换成了「行锁 + SQL 守卫」双保险。

### 测试不是摆设

新增 `OrderRepositoryTest`（4 个用例）断言的是**生成的 SQL 条件与参数值**，而不是「调用方拿到 0 会抛错」：
后者用 mock mapper 就能满足，守卫被删掉也照样绿。

验证方式：临时摘掉 `markPartsDelivered` 的 `eq(order_status, UNDELIVERED)`，测试如期变红
（`markPartsDeliveredOnlyFromUndelivered` FAILURE），再还原。

另在 `OrderServiceImplDeliveryTest` 增加一个用例：`mapper.update` 返回 0 时抛错且不发状态消息。

## 五之四、第 4 批落地情况（2026-12-08）

### 先删掉无守卫的重载

- 删除 `OrderVerificationSupport.take(String verificationCode, OrderService)`；
- 连带删除 `OrderService.take(String verificationCode)` 接口方法与其实现
  （`OrderServiceImpl`）。核对过：唯一 HTTP 入口 `OrderStoreController:164` 用的是双参版本，
  单参版本全仓零调用方。

### 再收紧 complete

`OrderRepository` 新增：

```java
int complete(String sn, Collection<String> allowedFrom, Date completeTime);
```

`OrderStatusSupport.complete` 从 `notIn(CANCELLED, COMPLETED)` 改成白名单：

```java
orderRepository.complete(orderSn, List.of(DELIVERED, TAKE, STAY_PICKED_UP), new Date());
```

影响行数为 0 时**仍然保持幂等**（只 warn 不抛错）——重复「确认收货」、并发完成消息不该让买家看到报错；
但日志文案从「已取消或已完成」改成「当前状态不是已发货/待核验/待自提」，能直接看出是守卫拒绝。

### 测试

- `OrderRepositoryTest` 新增 `completeGuardsAllowedStatuses`：断言生成的 SQL 含
  `order_status IN (...)`、参数值含三个白名单状态；
- `OrderStatusConfirmCasTest` 新增 `completeSkipsUnpaidOrder`：未支付订单完成时不动明细、不发销量消息；
- 原有 `completeSendsSalesMessageOnce` 的订单状态从 `UNDELIVERED` 改成 `DELIVERED`——
  它之前能过只是因为 mapper 是 mock，与真实合法状态不符。

负向验证：临时摘掉 `complete` 的 `in(order_status, allowedFrom)`，
`completeGuardsAllowedStatuses` 如期 FAILURE，再还原。

## 九、第 5 批落地情况：双来源的三条建议（2026-12-08）

按 §8.4 的建议 1–3 执行，**没有删列**。

### 9.1 文案修正（建议 1）

`OrderDetailVO.getDeliverStatusValue()` 增加适用性判断：

```java
if (!OrderTypeEnum.NORMAL.name().equals(order.getOrderType())
        || !DeliveryMethodEnum.LOGISTICS.name().equals(order.getDeliveryMethod())) {
    return "";
}
```

虚拟单、预约单、卡券单、自提单不再显示误导性的「未发货」。
新增 `OrderDetailVODeliverStatusTest`（5 个用例）覆盖：物流单正常显示、虚拟/自提/预约隐藏、`null` 不抛错。

### 9.2 双列不变量测试（建议 2）

`OrderRepositoryTest` 增加两条：

- `deliveredWritesBothStatusColumns`：`markDelivered` 的 UPDATE 参数里 `DELIVERED` 出现 **2 次**；
- `partsDeliveredWritesBothStatusColumns`：`markPartsDelivered` 的 UPDATE 参数里 `PARTS_DELIVERED` 出现 2 次。

这锁住了「只写一列」的回归——历史漂移正是这么来的。负向验证：摘掉 `markPartsDelivered` 里的
`set(deliver_status, ...)`，测试如期变红，再还原。

### 9.3 非空 + 默认值（建议 3）

新增 `V17__order_deliver_status_not_null.sql`：

```sql
UPDATE breeze_order SET deliver_status = CASE ... END WHERE deliver_status IS NULL;
ALTER TABLE breeze_order MODIFY COLUMN deliver_status ... NOT NULL DEFAULT 'UNDELIVERED';
```

回填规则：物流单按 `order_status` 回填（仅当它在发货三态内），其余订单统一 `UNDELIVERED`。
幂等（只动 `IS NULL` 的行）。

**这一条只做了迁移脚本，没有在本地跑库**：`check-db-migrations` 通过（17 个迁移），
真实数据的影响面要靠 §8.5 的第 2、3 条 SQL 在线上确认。

## 十、预约履约：被忽略的返回值（2026-12-09）

### 10.1 问题

`AppointmentCheckoutSupport.fulfillAfterPayment` 里两次调用 `transitionOrderToTake(orderSn)`，
返回值（原为 `void`）无法表达「到底推进成功没有」：

```java
createWorkOrderAndCodes(order, orderExt, quantity);
appointmentVerificationSupport.transitionOrderToTake(orderSn);   // 失败也不知情
appointmentAfterSaleSupport.notifyBookingSuccess(orderSn);
```

如果状态没推进成功，就会留下「有工单、有核销码，订单还是 PAID」的脏数据：
后续核销（要求 TAKE）、爽约自动完结（要求 TAKE）、售后判断都对不上。

### 10.2 复核：实际触发概率很低

`fulfillAfterPayment` 在调用前已经做了两道检查，并在事务内持有行锁：

```java
Order order = orderMapper.selectForUpdateBySn(orderSn);          // FOR UPDATE
if (!PayStatusEnum.PAID.name().equals(order.getPayStatus())) return;
if (!OrderStatusEnum.PAID.name().equals(order.getOrderStatus())) return;
```

而 `transitionStatusIfType` 的条件是 `sn + order_type=APPOINTMENT + order_status IN (PAID)`，
与上面的检查完全一致。所以**正常情况下它必然成功**，这是防御性改动，不是修一个在跑的 bug。

### 10.3 改动

1. `OrderLifecycleSupport.transitionAppointmentToTake` 由 `void` 改为返回 `boolean`
   （`updated > 0` ⇒ true，且只在成功时发状态消息）；
2. `AppointmentVerificationSupport.transitionOrderToTake` 透传该返回值；
3. `AppointmentCheckoutSupport`：
   - 幂等分支（工单已存在）：失败只记 warn，不阻断——重试时订单可能已是 TAKE；
   - 主分支：失败直接抛 `ServiceException`，由外层 catch 回滚（恢复时段库存 + 系统取消）。

### 10.4 测试

新增 `OrderLifecycleTransitionTest`（3 个用例）：

- 状态不匹配时返回 `false` 且**不发**状态消息；
- 推进成功时返回 `true` 并发一次消息；
- 断言生成的 SQL 含 `sn = `、`order_type = `、`order_status IN`，参数含 `APPOINTMENT` / `PAID` / `TAKE`。

负向验证：摘掉 `eq(order_type, ...)`，第三个用例如期变红，再还原。

### 10.5 一个测试上的坑

MyBatis-Plus 的 `getParamNameValuePairs()` 对部分条件参数是**渲染时才写入**的：
不先调用 `getSqlSegment()` 就读参数表，可能只看到 `set(...)` 的值。
这个测试第一版就栽在这里（断言只看到 `["TAKE"]`），改成「先渲染 SQL、再读参数」才稳定。

## 六、实施顺序

| 批次 | 内容 | 风险 |
|---|---|---|
| 1 ✅ | 删掉 R4 的两个死方法；把 `OrderDeliverySupport` 的 `updateById` 换成字段级 `set(...)`（行为不变） | 低 |
| 2 ✅ | 引入 `transitionStatus` / `transitionStatusIfType` / `cancelWithReason`，迁移 9 处带守卫的调用（行为等价） | 低 |
| 3 ✅ | 引入 `markDelivered` / `markPartsDelivered`，给发货补上 `allowedFrom` 守卫（行为变化，已补测试） | 中 |
| 4 ✅ | 删 `take(verificationCode)` 无守卫重载（§7.3），`complete` 收紧到 `[DELIVERED, TAKE, STAY_PICKED_UP]`，已补测试与负向验证 | 中 |
| 5 ✅ | 双来源评估完成（§八）：`deliver_status` 从不作查询条件，**不建议删列**；先做文案修正 + 不变量测试 + 回填迁移 | 高（表结构） |

第 1、2 批可以立即做；第 3、4 批必须先有「下单→支付→发货→完成/取消」的集成测试兜底。

## 七、`complete` 的调用方盘点（2026-12-08，只读）

收紧 `complete` 之前必须先知道：**谁会调用它、调用时订单处于什么状态**。
否则把 `notIn(CANCELLED, COMPLETED)` 换成白名单，可能悄悄打断某条自动流程。

### 7.1 全部入口

`OrderStatusSupport.complete(order, orderSn)`（当前守卫：`order_status NOT IN (CANCELLED, COMPLETED)`）
一共 8 条调用路径：

| # | 入口 | 触发方式 | 调用前状态校验 | 订单实际状态 |
|---|---|---|---|---|
| 1 | `OrderBuyerController./{orderSn}/receiving` → `orderService.complete` | 买家确认收货 | `orderStatus == DELIVERED`，否则 `ORDER_DELIVERED_ERROR` | `DELIVERED` |
| 2 | `OrderEveryDayTaskExecute.completedOrder` → `systemComplete` | 每日定时自动收货 | 查询条件即守卫：`order_status = DELIVERED` 且 `logistics_time <= now - autoReceive` | `DELIVERED` |
| 3 | `OrderPickupSupport.take` → `orderService.complete` | 到店提货核销 | `checkVerificationOrder`：类型必须是虚拟/自提、状态 ∈ {`TAKE`,`STAY_PICKED_UP`}、核销码匹配 | `TAKE` / `STAY_PICKED_UP` |
| 4 | `OrderVerificationSupport.confirmByScan` → `orderPickupSupport.take` | 扫码核销 | 状态 ∈ {`TAKE`,`STAY_PICKED_UP`}，否则 `ORDER_TAKE_ERROR` | `TAKE` / `STAY_PICKED_UP` |
| 5 | `OrderVerificationSupport.take(verificationCode)` → `orderService.complete` | **无调用方**（见 7.3） | **无状态校验**，只按 `verification_code + storeId` 查 | 任意 |
| 6 | `AppointmentVerificationSupport.doVerifyCode` → `complete`（全套码核销完） | 预约核销 | `validateAppointmentOrderForVerify`：类型 `APPOINTMENT`、店铺匹配、状态必须是 `TAKE` | `TAKE` |
| 7 | `AppointmentWorkOrderSupport.endService` → `complete` | 商家/技师结束服务 | 订单类型 `APPOINTMENT` 且状态必须是 `TAKE`（`APPOINTMENT_ORDER_NOT_TAKE`） | `TAKE` |
| 8 | `AppointmentAfterSaleSupport.completeNoShow` → `systemComplete` | 定时任务 `processNoShowAutoComplete` | 工单状态 ∈ {`WAIT_VERIFY`,`PENDING_CLAIM`,`CLAIMED`} 且已过爽约时限；订单在支付履约后已推进为 `TAKE` | `TAKE` |

`ECouponOrderLifecycleSupport.complete` 走的是**另一条**路径（`order_type=E_COUPON` + `pay_status=PAID` + `order_status=PAID`），
不经过 `OrderStatusSupport.complete`，不受本次收紧影响。

### 7.2 结论：可以收紧到 `[DELIVERED, TAKE, STAY_PICKED_UP]`

逐条核对下来，**所有实际在跑的路径**调用 `complete` 时订单状态只可能是这三个之一：

- 物流单：`DELIVERED`（#1 买家确认、#2 定时自动收货）
- 自提单：`STAY_PICKED_UP`（#3/#4 核销）
- 虚拟单 / 预约单 / 拼团虚拟单：`TAKE`（#3/#4/#6/#7/#8）

`PARTS_DELIVERED` 没有任何完成路径（买家确认收货要求恰好 `DELIVERED`，定时任务也只扫 `DELIVERED`）。
`UNDELIVERED`、`PAID`、`UNPAID` 同样没有任何合法完成路径——它们现在能被写成 `COMPLETED`，
纯粹是 `notIn` 守卫太松。

### 7.3 唯一的隐患：#5 是「无调用方的无守卫入口」

```java
// OrderVerificationSupport:93
public Order take(String verificationCode, OrderService orderService) {
    Order order = orderService.getOne(new LambdaQueryWrapper<Order>()
            .eq(Order::getVerificationCode, verificationCode)
            .eq(Order::getStoreId, storeId));
    if (order == null) {
        throw new ServiceException(ResultCode.ORDER_NOT_EXIST);
    }
    order.setOrderStatus(OrderStatusEnum.COMPLETED.name());   // ← 不看原状态
    orderService.complete(order.getSn());
    return order;
}
```

- 它**没有状态校验**：`UNPAID` 的订单只要核销码对得上，今天就能被写成 `COMPLETED`；
- 它**没有调用方**：`OrderService.take(verificationCode)` 的 HTTP 入口是
  `OrderStoreController:164`，用的是双参版本 `take(orderSn, verificationCode)`，走的是带校验的 #3；
- 收紧 `complete` 后，这条路会从「静默改成 COMPLETED」变成「静默 no-op」（`complete` 里
  `completed == 0` 只打 warn 不抛错）——**不报错但也不生效**，比现在更难排查。

**建议顺序**：先删掉 #5 这个无人调用的重载（或给它补上 #3 同样的状态校验），再收紧 `complete`。
两步一起做，才不会出现「核销提示成功、订单没完成」的静默行为。

### 7.4 顺带发现

1. `OrderServiceImpl.complete(Order order, String orderSn)`（L432-435）是 public 但不在 `OrderService` 接口上，
   也没有调用方，只有测试在用；属于第 2 批遗留的透传入口，可以一并清理。
2. `AppointmentCheckoutSupport` 里两次 `transitionOrderToTake(orderSn)` 的返回值（`int`）被忽略：
   状态没推进成功时，工单/核销码却已经创建。虽然当前幂等，但值得单独看一眼。

## 八、`order_status` / `deliver_status` 双来源评估（2026-12-08，只读）

### 8.1 事实

| 维度 | `order_status` | `deliver_status` |
|---|---|---|
| 列定义 | `varchar(255) NULL`，注释「订单状态」 | `varchar(255) NULL DEFAULT NULL`，注释「货运状态」 |
| 索引 | 有：`idx_order_status_delete_flag_sn` | **无** |
| 写入点 | 18 处 | **3 个 DB 写入路径**：插入时 `OrderAssembler` 初始化、`markPartsDelivered`、`markDelivered` |
| 作为 SQL 查询条件 | 大量（列表、定时任务、统计） | **0 处** |
| 读取点 | 多处 | 6 处，全部是 Java 逻辑或展示 |

`deliver_status` 的 6 个读取点（全部在 Java 侧，无一是 SQL 条件）：

| 位置 | 用途 | 是否同时看 `order_status` |
|---|---|---|
| `AllowOperation.editConsignee` | 能否改收件人 | 否（只看 `deliver_status` + 订单类型） |
| `AllowOperation.ship` / `partiallyDelivered` | 能否发货 | 是（`detail` 场景用 `deliver_status`，列表场景用 `order_status`） |
| `AllowOperation.showLogistics` | 是否显示物流 | 是（两者都要 `DELIVERED`/`PARTS_DELIVERED`） |
| `OrderDetailVO.getDeliverStatusValue` | 详情文案 | 否（有 try/catch，NULL 返回空串） |
| `LogisticsServiceImpl.labelOrder` | 能否打印面单 | 是（两者都要相同状态） |
| `OrderDeliverySupport.validateDeliverableOrder` | 能否发货 | 是（两者都要在 `UNDELIVERED`/`PARTS_DELIVERED`） |

**关键事实**：`deliver_status` 从来没有进过 SQL 的 `WHERE`，它不承担任何查询职责，
只是一个「给按钮和文案看的缓存」。而它的值域（`UNDELIVERED` / `PARTS_DELIVERED` / `DELIVERED`）
是 `order_status` 值域的子集。

### 8.2 漂移场景（都是真实的，不是假想）

| # | 场景 | `order_status` | `deliver_status` | 实际后果 |
|---|---|---|---|---|
| D1 | 虚拟单 / 预约单支付后 | `TAKE` | `UNDELIVERED`（初始值，此后再不更新） | 详情页「货运状态」显示**未发货**——一张已经待核验的虚拟单；`editConsignee` 因订单类型非 `NORMAL` 已被排除，功能上无害 |
| D2 | 自提单支付后 | `STAY_PICKED_UP` | `UNDELIVERED` | 同上；`showLogistics` 要求 `order_status=DELIVERED` 已排除 |
| D3 | 发货后取消/整单退款 | `CANCELLED` | `DELIVERED` | `showLogistics`、`editConsignee` 都因为卡了 `order_status` 而返回 false，功能上无害 |
| D4 | 历史数据 / 导入 / 早期版本写入的行 | 有值 | `NULL` | 详情文案空串；`AllowOperation` 全 false，商家看不到「发货」按钮 |
| D5 | 手工改库或第三方同步 | 不一致 | 不一致 | `validateDeliverableOrder` 两者都查，直接拒绝发货（这是它存在的理由） |

结论：**漂移普遍存在，但被「同时看两个状态」的写法挡住了**。真正会出问题的只有 D4（NULL）和 D5（不一致）。

### 8.3 合并的收益与成本

| 方案 | 收益 | 成本 | 风险 |
|---|---|---|---|
| A. 删除 `deliver_status` 列 | 少一列；D1/D2 的误导文案消失；`AllowOperation` 少一个入参 | DB 迁移（删列 + 回填校验）；改 6 个读取点、3 个写入点 | 中（要回归发货、物流面单、售后按钮） |
| B. 保留列，收敛写入 | 不动表结构；把「什么时候必须同步」写死 | 加不变量测试；`normalOrderConfirm` 等 5 处发货相关转移要显式同步 | 低 |
| C. 保留列，降级为派生值 | 列只作为缓存，写入点收敛到 `OrderRepository`；读取点统一走一个 `resolve(order)` 帮助方法 | 中等改造 | 低-中 |

按「收益 / 成本」看，**当前不建议直接删列**（方案 A）：它唯一的实质收益是去掉 D1/D2 的误导文案，
而这个文案问题改成「`order_type ≠ NORMAL` 时不展示货运状态」一行判断就能解决，不值得做一次删列迁移。

### 8.4 建议

1. **先做零风险的**：`OrderDetailVO.getDeliverStatusValue()` 在虚拟单/自提单/无配送单上返回 `""`
   而不是「未发货」（一行判断，配合现有 try/catch）。
2. **补一个不变量测试**：`order_status` 迁移到 `PARTS_DELIVERED` / `DELIVERED` 时，
   `deliver_status` 必须同值（当前 `markDelivered` / `markPartsDelivered` 已满足；
   `normalOrderConfirm` 只改 `order_status`，靠初始化值巧合成立）。
3. **给列加默认值和回填**（消除 D4）：`NOT NULL DEFAULT 'UNDELIVERED'`，历史 `NULL` 回填为
   `UNDELIVERED`（实物单）或按 `order_status` 推导（虚拟单不需要）。
4. **删列（方案 A）推迟**，除非将来要做「发货进度」类报表——那时才值得为它建索引、做独立状态。

### 8.5 生产盘点 SQL（只读，未执行）

```sql
-- 1) 两列组合分布：看清有多少虚拟单顶着「未发货」
SELECT order_status, deliver_status, COUNT(*) AS cnt
FROM breeze_order
WHERE delete_flag = 0
GROUP BY order_status, deliver_status
ORDER BY cnt DESC;

-- 2) 真正的不一致明细（D4 + D5）
SELECT sn, order_type, delivery_method, order_status, deliver_status
FROM breeze_order
WHERE delete_flag = 0
  AND (
        (order_status IN ('UNDELIVERED','PARTS_DELIVERED','DELIVERED')
         AND (deliver_status IS NULL OR deliver_status <> order_status))
     OR (order_status NOT IN ('UNDELIVERED','PARTS_DELIVERED','DELIVERED')
         AND deliver_status IN ('PARTS_DELIVERED','DELIVERED'))
      )
LIMIT 100;

-- 3) NULL 占比（决定要不要做回填迁移）
SELECT SUM(deliver_status IS NULL) AS null_cnt, COUNT(*) AS total
FROM breeze_order WHERE delete_flag = 0;
```

第 2 条查询如果返回 0 行，说明现状是「靠初始化值巧合一致」，可以安全地只做第 2、3 条建议；
如果返回非 0 行，再决定是回填还是删列。

> 上面三条是**盘点用**。V17 迁移的执行与验收用另一份清单：
> [V17-VERIFICATION.md](V17-VERIFICATION.md)（基线 A1–A6 → 预发演练 → 生产执行 → 校验 D1–D6 → 回滚）。
