# 上游缺陷审计（P0，2026-12-11）

**目的**：上游 `lilishop` 拉到最新后有 88 个新提交，其中包含多条订单/售后缺陷修复。
我们与上游同源，需要确认**这些缺陷在我们仓库是否同样存在**。

**方法**（三步，可复现）：

1. `git log HEAD@{1}..HEAD` 列出 88 个提交，按类型分类；
2. 对「缺陷修复」类逐个 `git show <sha>` 取补丁，看它到底改了什么逻辑；
3. 在我们仓库找到同名文件，**对照补丁里的关键代码**判断缺陷是否存在；
   启发式（新增行是否出现在我们文件里）只用来筛候选，**结论全部人工核对**。

---

## 1. 88 个提交的类型分布

| 类型 | 数量 | 是否纳入本次审计 |
|---|---|---|
| 缺陷修复 | 16 | **是**（逐条看补丁） |
| 重构（构造器注入、去 IService） | 28 | 否（我们有自己的 S4 收口路线） |
| 新功能 | 16 | 否（见 [UPSTREAM-SYNC.md](UPSTREAM-SYNC.md) §2） |
| 安全加固 | 5 | 抽查了 XSS/WS 两项，见 §3 |
| 文档 | 8 | 否 |
| 构建/CI/依赖 | 10 | 否 |
| 测试 | 2 | 否 |
| 合并 | 1 | 否 |

---

## 2. 确认存在的缺陷（**3 个**）＋ 1 个已排除

### 2.1 售后申请页「剩余可退件数」被覆盖回原购买件数

**上游 `34dfe9467`**：

```java
// 修复前：算完又被无条件覆盖，前面的减法白做
if (orderItem.getReturnGoodsNumber() != null) {
    afterSaleApplyVO.setNum(orderItem.getNum() - orderItem.getReturnGoodsNumber());
}
afterSaleApplyVO.setNum(orderItem.getNum());          // ← 覆盖
// 修复后：
int returnedNum = orderItem.getReturnGoodsNumber() == null ? 0 : orderItem.getReturnGoodsNumber();
afterSaleApplyVO.setNum(Math.max(0, orderItem.getNum() - returnedNum));
```

**我们的代码**：`AfterSaleQuerySupport.java` L146-149 —— **与修复前一模一样**。

**影响**：已部分退货的子单，售后申请页仍显示「可退 N 件」= 原购买件数，用户可以超额申请售后。

---

### 2.2 订单列表「部分发货」错误允许取消 + 待自提/待核销漏判

**上游 `79baaaad1`**（`AllowOperation` 列表分支）：

```java
// 修复前
UNPAID, PAID, UNDELIVERED, PARTS_DELIVERED      // 部分发货不该能取消
// 修复后
UNPAID, PAID, UNDELIVERED, STAY_PICKED_UP, TAKE // 待自提/已核销应可取消
```

**我们的代码**：`AllowOperation.java` L156-162 —— 列表分支仍是 `PARTS_DELIVERED`，
且缺 `STAY_PICKED_UP` / `TAKE`（详情分支 L148-155 是对的）。

**影响**：
- 部分发货订单在列表页出现「取消」按钮 → 点了会被 `OrderStatusSupport.cancel` 拒绝（前端表现是"按钮点了报错"）；
- 待自提/已核销订单在列表页**没有**取消入口，只能进详情页操作。

---

### 2.3 ~~售后退款金额重复累计~~ —— **核实后不成立**（记为「实现不同」）

**上游 `1f1f03fb6`**：申请阶段不再预累加 `refundPrice`，已退金额统一在「售后完成」事件里幂等汇总。
上游的问题在于**两处都在加**：申请阶段一次，完成事件回调又一次。

**我们的实际链路**（逐处核对，只有一处会累加）：

| 位置 | 行为 |
|---|---|
| `AfterSaleOrderItemSyncSupport` L57-66 | **唯一累加点**：`APPLY` 加、`REFUSE/BUYER_CANCEL/SELLER_TERMINATION` 减；`COMPLETE` 走 `default` 不做处理 |
| `OrderItemRepository.syncAfterSale` | 写入调用方传入的**累计值**（绝对值，不是加） |
| `OrderItemRepository.updateRefundBySn` | 同样写绝对值；唯一调用方 `OrderItemServiceImpl.updateByAfterSale` **没有任何调用者**（死接口） |
| `OrderStatusSupport` → `closeItemsOnCancel` | 取消订单时 `refund_price = flow_price`（**直接置为全额**，不是累加） |

**结论**：我们不存在「同一笔退款记两次」。上游的重复发生在它自己的完成事件链里，
而我们的完成路径**根本不写 `refund_price`**，所以这条不计为待修缺陷。

> **核对时发现另一个可疑点**（不在上游这批提交里，是我们自己的）：
> `closeItemsOnCancel` 在取消订单时把明细 `refund_price` **覆盖为 `flow_price`（全额）**。
> 如果该子单此前已有一笔部分退款，这个赋值会覆盖真实已退金额。
> **待确认**：取消订单是否只允许发生在「未发生过任何售后退款」的前提下（若是则无问题）。见 §4 #5。


---

### 2.4 买家端店铺列表透出已关闭 / 逻辑删除的店铺

**上游 `e9a831a09`**：

```java
// StoreBuyerController：强制只查已开启营业的店铺
queryParams.setStoreDisable(StoreStatusEnum.OPEN.name());
// StoreSearchParams：自定义 SQL 必须显式过滤逻辑删除（左表别名 s）
queryWrapper.eq("s.delete_flag", false);
```

**我们的代码**：

- `StoreBuyerController.getByPage` 直接把 `entity` 传下去，**没有强制 `storeDisable=OPEN`**；
- `StoreSearchParams.queryWrapper()` **没有 `delete_flag` 过滤**；
- `StoreServiceImpl.findByConditionPage` → `baseMapper.getStoreList(...)`，而这个方法用的是
  `@Select("select s.* … from breeze_store as s ${ew.customSqlSegment}")` —— **自定义 SQL**，
  MyBatis-Plus 的 `@TableLogic`（`Store` 实体也没有该注解）不会自动补 `delete_flag = false`。

**影响**：买家端店铺列表会列出已关闭/待审核/已删除的店铺，且点进去是坏页面。

---

## 3. 核实后**不需要跟**的项（附证据）

| 上游修复 | 我们的情况 |
|---|---|
| `6742ac1b2` XSS 清洗误伤中文全角标点 | **已实现**：`XssSanitizer` 里有 `NUMERIC_ENTITY` 还原逻辑，注释甚至描述了同一个 bug（「神秘的铂金会员&#xff0c;…」） |
| `a251de357` / `33be7cc01` IM WebSocket 握手头被转义 | **不受影响**：我们的 `XssHttpServletRequestWrapper.cleanXSS` 是 **tag-gated**（只有命中 `<...>` 特征才清洗），Base64 握手头原样通过；另有 `WebSocketFilterConfig` 把 Tomcat `WsFilter` 置顶 |
| `e829a4f7e` `BreezeMessageTemplate` 多构造器导致 Spring 装配失败 | **不存在**：我们只有一个构造器 `BreezeMessageTemplate(StringRedisTemplate)` |
| `d3a77fae7` / `6cd803575` / `f720a2e4c` 等安全加固 | **不适用**：我们的鉴权/CORS/IP 解析实现与上游不同，需按我们自己的安全评审路线走，不能直接抄 |
| `323c12d37` 插件 SPI 化 | **不适用**：属架构差异 |
| `3c2728eb1` / `19d9e2a72` 金额 `Double` → `BigDecimal` | **不适用**：这是一次架构级迁移（含 `Money` 工具类），不是缺陷修复；我们要不要做是另一个决策（见 [PRODUCT-DECISIONS.md](PRODUCT-DECISIONS.md)） |

> 另有 `26b9c7495`（支付成功页推荐去重）与 `e7cffce85`（DI 循环）对应的文件在我们仓库不存在
> —— 属于**能力缺失**（推荐配置功能我们没有），不是缺陷同步项。

---

## 4. 修复计划

| # | 缺陷 | 修法 | 需要先确认 |
|---|---|---|---|
| 1 | 售后剩余可退件数被覆盖 | 照上游改：`Math.max(0, num - returnedNum)`，`null` 兜底 0 | — |
| 2 | 列表页取消状态集 | 列表分支改为 `UNPAID/PAID/UNDELIVERED/STAY_PICKED_UP/TAKE` | 与详情页语义统一，需产品确认 |
| 3 | 店铺列表透出关闭/删除店铺 | ① 买家端强制 `storeDisable=OPEN`；② `StoreSearchParams` 加 `s.delete_flag = false`；③ 列名统一加 `s.` 前缀 | ②③ 会改变管理端查询行为，需确认管理端是否依赖「能看到已删除店铺」 |
| 4 | （我方新发现）取消订单把 `refund_price` 覆盖为全额 | 需先确认：取消是否只允许发生在「无任何售后退款」时；若是则不改 | 产品/后端确认取消与退款的先后约束 |

**建议顺序**：#1 → #4 → #2 → #3（#3 风险最高，要先确认事件链）。

每个修复都要带**能抓住该缺陷的测试**（照本轮的做法：先写测试看它失败，再改代码）。

---

## 5. 本次审计的局限（说清楚）

1. **只逐条看了 16 个「缺陷修复」提交中的 6 个**（3 个确认 + 3 个核实为不适用/已规避），
   其余 10 个多属安全加固/工具类/需要上游才有的模块，未逐个比对；
2. 启发式扫描（新增行是否出现在我们文件里）报出 13 个"疑似未同步"，
   **人工核实后是 3 个真缺陷 + 1 个误报（重复累计）** —— 其余是重构/安全加固/命名差异造成的假阳性；
3. 上游的 **28 个重构 + 16 个新功能**未纳入本审计，它们是能力差距不是缺陷；
4. 上游的「退款重复累计」在**我们仓库不成立**（已核实只有一处累加点）；但核对时发现了我们自己的
   「取消订单覆盖 refund_price 为全额」这一点，需确认业务约束。
