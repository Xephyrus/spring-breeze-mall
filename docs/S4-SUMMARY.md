# S4 Repository 收口 —— 阶段交付说明

日期：2026-12-09　｜　范围：`backend/framework` 为主，含少量 `manager-api` / `buyer-api`
配套：[repository-inventory.md](repository-inventory.md)（盘点与剩余）、
[QUALITY-GATES.md](QUALITY-GATES.md)（闸门与本地复现）、
[QUALITY-PLAN.md](QUALITY-PLAN.md)（分批记录）

> 待办与待决策集中登记：[BACKLOG.md](BACKLOG.md)。

## 1. 这一阶段做了什么

把 MyBatis-Plus 的 `Wrapper` 构造从业务层搬进**意图命名的 Repository**：

```java
// 之前：业务层拼接查询条件
List<Order> orders = orderService.list(new LambdaQueryWrapper<Order>()
        .eq(Order::getMemberId, memberId)
        .eq(Order::getPayStatus, "PAID"));

// 之后：调用方只表达意图
List<Order> orders = orderRepository.listPaidByMember(memberId, "PAID");
```

**结果**：新建 **54** 个 Repository；五个主干域（order / goods / member / distribution / promotion）
的核心路径已完成；`file` 与 `appointment` 两域由 ArchUnit 规则**包级保护**，新增 Wrapper 会直接失败。

## 2. 收口的边界（明确不搬的部分）

| 类型 | 例子 | 原因 |
|---|---|---|
| 泛型基类 | `AbstractPromotionsServiceImpl<T>` | `QueryWrapper<T>` 无法绑定具体实体 |
| 工具类 | `PromotionTools` | 返回 `Consumer<QueryWrapper<T>>`，绑定字符串列名 |
| 报表参数 | `statistics` 72 处、各域 `*SearchParams` | 参数对象 → 联表 SQL；搬进数据层会让它持有别名知识 |
| mapper 接口自带 Wrapper | `StoreFlowMapper` | 签名本身接收 Wrapper |
| Wrapper 工厂 | `buildMemberQueryWrapper` | 返回 Wrapper 供调用方分页 |
| 依赖行锁的批量动作 | 卡密 `selectForAllocate`、逐张 `updateById` | 时序假设属于业务层 |

**还删掉了三个「假封装」方法**（`listDistributionOrders(wrapper)` 等）——它们只是把
Wrapper 转手给 mapper，让业务层误以为自己在用工具类。

## 3. 过程中发现的真实缺陷

| 缺陷 | 影响 | 状态 |
|---|---|---|
| 发票设为默认时 `UPDATE ... SET` 无 set 子句 | MySQL 语法错误，新增/编辑发票设默认必失败 | **已修** + 4 个测试 |
| `voidAndUnbind` 漏清 `allocatedTime` | 作废卡密仍残留分配时间 | **已修**（收口时对照原实现发现） |
| 直播间 `goodsId`（Integer）与 `goods_id`（varchar）隐式转换 | 语义可疑 | 保留原语义 + 注释标记待确认 |
| 订单 `complete(Order,String)` 无调用方 | 死代码 | 记录，未删 |

## 4. 三处「看起来一样、其实不同」的查询被显式区分

收口最大的价值不是少几行代码，而是把**语义差异写进方法名**：

| 场景 | 之前 | 现在 |
|---|---|---|
| 手机号查会员 | `selectOne(w)` vs `selectOne(w, false)`，只差一个 boolean | `findByMobile`（重复抛错）vs `findFirstByMobile`（容忍脏数据） |
| 加锁查付费订单 | 同一个「加锁查单」 | `lockBySn`（支付回调，**不**限会员）vs `lockBySnAndMember`（买家取消，**必须**限会员） |
| openid 绑定 | 两段几乎相同的条件 | `findByUnionIdAndType`（openid 是否被占）vs `findByUserIdAndType`（会员是否已绑） |

这三处如果被「去重」，后果分别是：重复手机号不再暴露、掉单或越权取消、重复绑定或抢占他人绑定。

## 5. 一致的验证方式

每一批都跑同一套闸门，没有「先攒着最后一起验」：

```powershell
cd backend; mvnw.cmd -B test               # framework 1081 / im 25 / arch 12
mvnw.cmd -B -Pquality test
node scripts/check-java-quality.mjs        # PMD 106 / SpotBugs 209 / 覆盖率 24.79%
node scripts/check-openapi-freshness.mjs
pnpm ci:precheck
```

每批一个提交，提交后立即 push，`git status` 保持干净。

## 6. 遗留与建议

| 项 | 数量 | 建议 |
|---|---|---|
| 全域剩余 Wrapper | framework 722 + api 27 | 见盘点文档第 2 节 |
| 从未开工的域 | 9 个（`wallet`/`payment`/`finance` 涉钱） | 涉钱三域需逐项核对语义 |
| `order/aftersale` | 17 | 与订单主干同族，成本最低的下一块 |
| `promotion` 券/卡 | 91 | 一次性凭证核销，风险最高，建议最后做 |
| **行覆盖率** | 24.79% | **最大短板**，优先补新增 Repository 的条件测试 |

## 7. 第二阶段追加（2026-12-10）

第二阶段把剩余 11 个域扫了一遍。净结果：**Repository 54 → 96**，
覆盖率 **24.79% → 25.17%**，framework 测试 **1081 → 1163**。

### 7.1 已清零的域

| 域 | 起始 | 现在 | 说明 |
|---|---|---|---|
| `file` / `appointment` | 66 | **0** | ArchUnit 包级保护 |
| `system` | 11 | **0** | APP 版本、物流、行政区划 |
| `stock` | 10 | **0** | 出库单状态机（5 个 CAS） |
| `payment` | 10 | **0** | 退款幂等 + 支付单号回写 |
| `finance` | 6 | **0** | 导出条件（count + page 同一组条件） |

### 7.2 已定版（剩余全是 query-support）

`store`(7) / `message`(4) / `permission`(6) / `live`(6) / `im`(5) / `procurement`(4) /
`wxchannels`(6) / `search`(12) / `wallet`(1) / `wechat`(9)。

### 7.3 新增的三类结构性例外

第一阶段已列 6 类，第二阶段又确认 3 类，**都不是「没做」而是「不该做」**：

| 新增例外 | 例子 | 原因 |
|---|---|---|
| **静态工具类（mapper 传参）** | `GiftCardCashCredentialSupport`(11)、`GiftCardCashBatchSupport`(6)、`GiftCardCashTradeSupport`(5) | 没有可注入的依赖；收口前提是改成 Spring Bean（设计改动，牵连所有静态调用方） |
| **嵌套 OR 的状态筛选** | `pageActivity` 的 `NORMAL` 分支（三层 OR） | 搬进 Repository 要把整个参数对象也搬进去 |
| **字段集依赖分支的同步流水** | `WechatOrderSyncJournal`(7) | 字段集随 `SUCCESS`/`SKIPPED` 分支变化，收口要引入 Map 或大量重载 |

### 7.4 第二阶段发现的语义陷阱

| 陷阱 | 后果 | 处理 |
|---|---|---|
| 退款幂等两个口径（售后单号 / 订单号+售后单号） | 取消退款售后单号固定 `ORDER_CANCEL`，合并后第二次退款被静默跳过，**用户拿不到钱** | 两个方法并存 + 注释 |
| 券核销 CAS 少「仍是 NEW」 | 同一张券被两个订单同时抵扣 | 断言落在 SQL 上 |
| 出库单 5 个状态推进 | 重复审核 = 重复扣库存 | 全部 CAS + 变异验证 |
| `custom_words.disabled` 取值相反（1=启用） | 改成 0 会让线上分词词典瞬间清空 | 保留 + 测试钉住 |
| 两个导出的单边时间条件不同 | 统一处理会让商家对账对不上 | 注释区分 |

### 7.5 方法论教训（第二阶段）

1. **变异存活 = 测试无效**：三次出现「写完了测试全绿，但删掉被保护的代码还是全绿」。
   其中券核销那次，测试只断言「update 被调用 2 次」——删掉状态守卫照样调用 2 次。
   **要断言条件本身，不是调用次数。**
2. **MyBatis-Plus 参数懒填充**（踩了 5 次）：`getParamNameValuePairs()` 必须先
   `getSqlSegment()`。
3. **数构造参数不能全文 grep `private final`**：`WechatPlugin` 内部还有嵌套类带 7 个字段。
4. **"${...}" 与反引号在生成脚本里会炸**：改用 `write` 工具或字符串拼接。

### 7.6 仍待决策

| 项 | 处数 | 选项 |
|---|---|---|
| `promotion` 三个静态工具类 | 22 | 改成 Spring Bean 才能收；需评估调用方影响面 |
| `promotion` 其余活动类 | 79 | 多为 `*SearchParams` 工厂 |
| `order/aftersale` | 17 | 从未开始，与订单主干同族 |
| `statistics` | 101 | 定版：67% 是报表参数对象 |
| ~~`getMemberCouponsPage` 疑似错位~~ | 1 | **已确认并修复**（S5 第 5 批）：`mc.scope_type` 取值写成 `promotionStatus`，只传 `scopeType` 时拼出 `= null`，列表永远为空 |

### 待执行：V17 迁移核查

生产/预发执行用的只读核查清单已备好：[V17-VERIFICATION.md](V17-VERIFICATION.md)（基线 → 演练 → 执行 → 校验 → 回滚）。

### 一条方法论教训

本轮两次出现「先报方案、后看代码」：

1. 建议「statistics 域 80 处可收」→ 实际 67% 是报表参数；
2. 建议「从 `AbstractPromotionsServiceImpl` 入手」→ 它是泛型基类，无法绑定实体。

以及一次口径错误：报「order 已收 92%」时扫描范围只是 `modules/order/order` 一个子包。

**结论**：动手前先按构成拆分，进度数字必须与扫描口径一起报。
