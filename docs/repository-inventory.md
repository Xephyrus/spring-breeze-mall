# Repository 收口盘点（2026-12-09）

> 本文是 S4「Repository 收口」阶段的**权威盘点**。此前各批提交说明里的进度数字
> 是逐批累加的，扫描范围随批次变化，不等于全域总量；以本文的数字为准。

## 1. 现状总览

| 指标 | 数值 |
|---|---|
| 已建 Repository 文件 | **54** 个（member 18、goods 14、distribution 9、appointment 6、file 2、order 2、promotion 2、connect 1） |
| framework 内剩余 Wrapper | **722** 处（不含 repository 包） |
| manager-api / buyer-api 剩余 | **27** 处（多为定时任务与 listener 的一次性查询） |
| im-api | 0 |

## 2. 全域分布（framework，排除 repository 包）

「query-support」= 泛型 `<Object>`/`<T>` 或 `<*VO>`/`<*Params>` 报表参数；
这类按约定**留在业务层**，不算欠账。

| 域 | 总数 | query-support | 可收 | 状态 |
|---|---|---|---|---|
| `promotion` | 136 | 45 | 91 | 券/卡未做（涉一次性凭证） |
| `statistics` | 101 | 72 | 29 | **已定版**：报表参数域 |
| `distribution` | 60 | 13 | 47 | 主干完成，长尾未做 |
| `member` | 60 | 10 | 50 | 主干完成，长尾未做 |
| `order` | 56 | 10 | 46 | 主干完成；`aftersale`(17) 未做 |
| `goods` | 37 | 8 | 29 | 主干完成，长尾未做 |
| `store` | 30 | 7 | 23 | **已定版**：主干完成，剩 7 处 query-support |
| `message` | 29 | 4 | 25 | **已定版**：主干完成 |
| `permission` | 25 | 6 | 19 | **已定版**：主干完成 |
| `live` | 24 | 6 | 18 | **已定版**：主干完成 |
| `search` | 22 | 12 | 10 | **已定版**：多表搜索构造器属 query-support |
| `im` | 20 | 5 | 15 | **已定版**：主干完成 |
| `page` | 19 | 14 | 5 | 装修页，多为参数 |
| `wallet` | 18 | 1 | 17 | **已定版**：余 1 处为自定义聚合的 Wrapper 传参 |
| `procurement` | 16 | 4 | 12 | **已定版**：主干完成 |
| `wechat` | 13 | 2 | 11 | 主干完成；同步流水 7 处为状态机，保持原样 |
| `system` | 11 | 0 | 11 | **已清零** |
| `wxchannels` | 11 | 6 | 5 | **已定版**：搜索参数属 query-support |
| `payment` | 10 | 0 | 10 | **已清零** |
| `stock` | 10 | 0 | 10 | **已清零** |
| `finance` | 6 | 0 | 6 | **已清零** |
| `connect` | 5 | 0 | 5 | 部分（已建 1 个 Repository） |
| `(core)` | 3 | 3 | 0 | 框架层 |

## 3. 已完成的部分（按域）

### `file` / `appointment`：0 处
两域由 ArchUnit 规则 12 的**包级谓词**保护，新增 Wrapper 会直接让构建失败。

### `order`：主干 0，整域剩 56
`cn.breeze.modules.order.order` 的 service/support 已清零，剩余构成：

| 文件 | 处数 | 性质 |
|---|---|---|
| `OrderQuerySupport` | 8 | 约定内的动态查询例外 |
| `*SearchParams`（4 个） | 8 | query-support |
| `StoreFlowServiceImpl` | 6 | 待收 |
| `OrderComplaintServiceImpl` | 4 | 待收 |
| 其余 1–2 处 | 12 | 待收 |

`aftersale`(17)、`trade`(1) 子包**从未开工**。

### `goods`：132 → 37（已定版为「主干完成」）
14 个 Repository。剩余 8 处 query-support + 29 处长尾（`StudioServiceImpl` 等）。

### `member`：155 → 60（已定版为「主干完成」）
18 个 Repository。会员、等级、权益、评价、店员、角色、分组、地址、收藏、足迹、
发票、经验、付费会员全部走 Repository。剩余 10 处 query-support + 50 处长尾。

### `distribution`：106 → 60（已定版为「主干完成」）
9 个 Repository。关系、订单、招募、导入、统计 V2 已收。
剩余 13 处 query-support + 47 处长尾（含 `DistributionBankCardServiceImpl` 6 处涉提现）。

### `statistics`：107 → 101（**已定版，不再收**）
72/107 是报表参数（`getQueryWrapper(param)` + 联表 SQL 别名），搬进 Repository 会让
数据层持有别名知识。只收了 6 处独立计数。

### `promotion`：152 → 136
2 个 Repository（`PromotionGoods`、`SeckillApply`）。券/卡/抽奖未做 —— 涉一次性凭证核销。

## 4. 数字口径的更正

前几批提交说明里的「order 103 → 8」等数字，扫的是 `modules/order/order` 这一个子包，
不是整个 `order` 域。**以本文第 2 节的数字为准。**

教训：进度数字必须与**扫描口径**一起报，否则「已收 95%」可能只是换了个分母。

## 5. 结构性例外（明确不再收）

| 类型 | 例子 | 原因 |
|---|---|---|
| 泛型基类 | `AbstractPromotionsServiceImpl<T>` 6 处 | `QueryWrapper<T>` 无法绑定具体实体 |
| 工具类 | `PromotionTools` 9 处 | 返回 `Consumer<QueryWrapper<T>>`，绑定字符串列名 |
| 报表参数 | `statistics` 72 处、各域 `*SearchParams` | 参数对象 → 联表 SQL，搬进数据层反而更脆 |
| 自定义 SQL 参数 | `StoreFlowMapper` 2 处 | mapper 接口本身签名接收 Wrapper |
| Wrapper 工厂 | `buildMemberQueryWrapper` 等 | 返回 Wrapper 对象供调用方分页 |

## 6. 建议的后续优先级

1. **收尾工作**（推荐先做）：文档、CI、覆盖率。当前行覆盖率 24.77%，是最大的质量短板。
2. `order/aftersale`(17)：售后与退款，与订单主干同族，共识成本低。
3. `wallet`(18) / `payment`(10) / `finance`(6)：涉钱，需要像卡密那样逐项核对语义。
4. `message`(29) / `permission`(25) / `live`(24)：纯 CRUD，机械但安全。
5. `promotion` 券/卡(91)：一次性凭证核销，风险最高，建议最后做。
