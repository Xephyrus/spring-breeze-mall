# S4 Repository 收口 —— 阶段交付说明

日期：2026-12-09　｜　范围：`backend/framework` 为主，含少量 `manager-api` / `buyer-api`
配套：[repository-inventory.md](repository-inventory.md)（盘点与剩余）、
[QUALITY-GATES.md](QUALITY-GATES.md)（闸门与本地复现）、
[QUALITY-PLAN.md](QUALITY-PLAN.md)（分批记录）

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

### 一条方法论教训

本轮两次出现「先报方案、后看代码」：

1. 建议「statistics 域 80 处可收」→ 实际 67% 是报表参数；
2. 建议「从 `AbstractPromotionsServiceImpl` 入手」→ 它是泛型基类，无法绑定实体。

以及一次口径错误：报「order 已收 92%」时扫描范围只是 `modules/order/order` 一个子包。

**结论**：动手前先按构成拆分，进度数字必须与扫描口径一起报。
