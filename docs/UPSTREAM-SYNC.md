# 上游同步记录（2026-12-11）

三个上游仓库已 `git pull` 到最新：

| 仓库 | 拉前 HEAD | 拉后 HEAD | 新增提交 | 最新提交时间 |
|---|---|---|---|---|
| `lilishop`（后端） | `5ac340280` | **`5ac340280`** | **88**（此前已快进） | 2026-12-11 `Merge gitee master into github master` |
| `lilishop-ui`（H5/管理端） | `f58a776f` | **`d40e711a`** | **122** | 2026-12-11 `feat(buyer): 优化 PC 买家端购物主链路…` |
| `lilishop-uniapp`（移动端） | `42105f4` | **`a21fb52`** | **45** | 2026-12-10 `修复小程序我的订单顶部状态栏未铺满全宽问题` |

合计 **255 个提交**。我们仓库（`spring-breeze-mall`）是以更早的提交为基线分出来的，
因此这份记录同时是「我们需要跟进什么」的清单。

---

## 1. 结论被推翻：积分兑券上游**已经实现**

之前 [API-USAGE-DRIFT.md](API-USAGE-DRIFT.md) §9 的结论是「上游前端先行、后端从未实现」。
**这条对当前上游已经不成立**——他们在最近的提交里补齐了完整实现。

### 1.1 实现范围（10 个文件）

| 层 | 文件 |
|---|---|
| 实体 | `PointsCoupon`（`breeze_points_coupon`）、`PointsCouponRecord`（`breeze_points_coupon_record`） |
| VO | `PointsCouponVO` |
| Mapper | `PointsCouponMapper`（`lockActivity` 用 `SELECT … FOR UPDATE`）、`PointsCouponRecordMapper`（按 `memberId + requestId` 幂等查询） |
| Service | `PointsCouponService` + `PointsCouponServiceImpl`（280 行） |
| Controller | `PointsCouponBuyerController`、`PointsCouponManagerController` |
| 测试 | `PointsCouponServiceImplTest` |

### 1.2 关键路径与我们的前端**完全一致**

| 端 | 上游后端路径 | 我们前端现有调用 |
|---|---|---|
| 买家 | `/buyer/promotion/pointsCoupon`（列表）、`/{id}/exchange`、`/records` | ✅ 一模一样 |
| 管理 | `/manager/promotion/pointsGoods/coupons`（含 `/{id}/status`、`/records`） | ✅ 一模一样 |

也就是说：**只要把后端搬过来并建表，我们三端前端立刻可用**，不需要改前端调用。

### 1.3 实现质量（值得学的地方）

- **三重行锁**：按会员、活动、券模板顺序加锁，扣积分 / 扣库存 / 发券 / 写流水同事务；
- **请求幂等**：`requestId` 先查 `PointsCouponRecord`，重复请求返回原结果；
- **服务端定价 + 客户端确认**：`exchange` 带 `expectedPoints`，与库中价格不一致就报「兑换积分已变化，请刷新后重新确认」，
  防止用户看到旧价格点下去按新价扣分；
- **积分扣减要验**：扣分后显式确认本次新增了一条积分流水（注释写明"现有积分切面可能吞掉流水异常"）；
- **拒绝免费券**：`checkCoupon` 会拒绝 0 元券，防止「免费领取绕过积分」；
- **明确的产品语义**（写进类注释）：每次一张、仅纯积分；**成功后不退兑**，券使用或过期不返还积分，也不恢复活动累计限额。

### 1.4 移植成本

| 项 | 说明 |
|---|---|
| 后端代码 | 10 个文件基本可直接搬（依赖的 `MemberCoupon`/`Coupon`/积分流水在我们的仓库都有） |
| 数据库 | 上游**没有带建表 DDL**，需自己写迁移：`breeze_points_coupon`、`breeze_points_coupon_record`（V18） |
| 限流 | 用了 `@LimitPoint`，我们已有该基础设施（`backend` 里 17 处） |
| 前端 | **无需改动**（路径已对齐） |
| 估算 | 半天搬代码 + 半天写迁移与联调；风险点是积分扣减链路要与我们的积分流水实现对齐 |

**结论**：Q3 从「删前端」改成「**可移植**」，且优先于「删」——因为删掉运营位比搬一套后端更"亏"。

---

## 2. 上游新增的能力（我们没有）

| 能力 | 上游规模 | 我们的状态 |
|---|---|---|
| **会员分层** `MemberClassification` | 后端 3 个文件（Mapper / Controller / Execute）+ manager 8 个 Vue 页 | 无 |
| **到货通知** `GoodsArrivalNotice` | 后端 3 个文件 + 三端组件/页面 | 无 |
| **电子发票** `ElectronicInvoice` | 后端 5 个文件（Service/Impl/Setting/定时同步）+ 管理端设置页 | 无 |
| uniapp 抽奖领取页 | `pages/promotion/lottery/claim.vue` | 无 |
| uniapp 支付订单页 | `pages/order/paymentOrders.vue` | 无 |

这些都是**完整功能块**（不是零散修补），跟进任何一个都是独立立项的体量。

---

## 3. 需要警惕：上游 88 个后端提交里有多条订单/售后缺陷修复

> 已逐条审计，结论见 [UPSTREAM-AUDIT.md](UPSTREAM-AUDIT.md)：**我们确认存在 3 个同类缺陷**
> （售后剩余可退件数被覆盖、列表页取消状态集、店铺列表透出关闭/删除店铺）；
> 「退款金额重复累计」核实后**在我们仓库不成立**。

我们与上游同源，**这些缺陷很可能也在我们仓库里**。抽样列出（均为 2026-12-10 前后）：

| 上游提交 | 缺陷 |
|---|---|
| `1f1f03fb6` | 售后退款金额**重复累计**、退款时间缺失 |
| `34dfe9467` | 售后申请页「剩余可退件数」被覆盖回原购买件数 |
| `79baaaad1` | 订单列表「部分发货」错误允许取消；待自提待核销漏判 |
| `6742ac1b2` | XSS 清洗误伤中文全角标点 |

**这几条都属于「金额/状态判断错误」**，与我们这轮修掉的缺陷是同一类。
建议作为下一阶段的第一优先级：逐条比对我们仓库的对应实现，确认是否已存在同样问题。

---

## 4. 行动项

| 优先级 | 事项 | 依据 |
|---|---|---|
| **P0** | 审计上游 88 个后端提交里的缺陷修复，确认我们是否同样存在问题（尤其退款重复累计、可退件数、部分发货取消） | §3 |
| **P1** | 移植积分兑券（10 个文件 + V18 迁移），前端不用改 | §1 |
| P2 | 评估会员分层 / 到货通知 / 电子发票 是否跟进（各自独立立项） | §2 |
| P3 | 其它：把上游 `PointsCouponServiceImplTest` 一并搬来，保持测试同步 | §1.1 |

## 5. 给文档的影响

- [API-USAGE-DRIFT.md](API-USAGE-DRIFT.md) §9 的「上游从未实现」结论**已过期**，本次在其后追加更正；
- [PRODUCT-DECISIONS.md](PRODUCT-DECISIONS.md) Q3 的建议由「删」改为「移植优先」；
- [PHASE-SUMMARY.md](PHASE-SUMMARY.md) §8 的下一步增加本条。
