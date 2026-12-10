# 待办与待决策

集中登记「已知但故意未做」的项。每条都要写清：**现状、判定依据、启动需要什么、怎么验证**。
散落在各批提交说明里的待办，最终都要回到这里，否则下次没人找得到。

相关文档：[API-USAGE-DRIFT.md](API-USAGE-DRIFT.md)（契约漂移检查）、
[QUALITY-PLAN.md](QUALITY-PLAN.md)（分批记录）、[S4-SUMMARY.md](S4-SUMMARY.md)（收口交接）。

---

## 1. 积分兑券：前端三端齐全，后端从未实现

**状态**：暂不实施（2026-12-11 决定）。前端代码保留，不删不改。

### 现状

| 层 | 情况 |
|---|---|
| 后端 | **零实现**：无控制器、无实体、无表。`git grep pointsCoupon -- backend` = 0 |
| buyer（H5） | `apps/buyer/src/api/points-coupon.ts` + `pages/promotion/points-coupon-mall.vue` |
| manager | `apps/manager/src/api/points-coupon.ts` + `views/promotions/points-goods/points-coupon-manage.vue` |
| uniapp | `api/points-coupon.ts` + `pages/promotion/point/PointsCouponMall.vue`（经 `pointList.vue` 可达） |

用户可见后果：积分商城「兑券」页签显示「暂无可兑换优惠券」，兑换按钮必然失败。

### 判定依据（不是猜测）

1. **上游也没做**：`F:/yibase/mall/lilishop`（后端）grep `pointsCoupon` = 0 处，
   SQL 里无 `points_coupon` 类表；而 `lilishop-ui` 与 `lilishop-uniapp` 都有这组前端。
   → 这是上游「前端先行、后端未做」的规划功能，**不是我们移植时弄坏的**。
2. 上游 `README.md:175` 写「2026-11-14 积分兑换优惠券 已完成」，与代码矛盾。
   **功能记录表不能当作已实现的依据。**
3. 两端路径命名还不一致，真要做得先统一：
   - 管理端：`/promotion/pointsGoods/coupons`、`/{id}/status`、`/records`
   - 买家端：`/buyer/promotion/pointsCoupon`、`/{id}/exchange`、`/records`

### 启动时需要什么

| 项 | 内容 |
|---|---|
| 产品 | 定义业务规则：券从哪来（复用 `li_coupon`？）、库存怎么扣、兑换失败如何回滚、积分与券的兑换比例、每人限兑 |
| 数据 | 新表（活动 + 兑换记录），或复用 `li_coupon` 加兑换字段 |
| 接口 | 买家：列表 / 兑换 / 记录；管理：列表 / 保存 / 上下架 / 流水 |
| 前端 | 已有三端代码，主要是统一路径 + 对齐字段 |

### 上游前端定义的字段（可直接作为契约草案）

- 管理端表单：`couponId`、`name`、`points`（兑换积分）、`total`（总兑换数量）、`exchanged`、
  `memberLimit`（每人限兑）、`startTime`、`endTime`、`enabled`、`published`
- 买家端消费：`couponName`、`couponType`、`couponDiscount`、`price`、`consumeThreshold`、
  `effectiveDays`、`rangeDayType`、`scopeType`、`points`、`remaining`、`memberLimit`、`couponEndTime`

### 怎么验证「还没做」

```powershell
git grep -n "pointsCoupon" -- backend    # 应为 0
node scripts/check-api-usage-drift.mjs   # 应把这几条列为未归属
```

---

## 2. manager / seller 的 76 处未归属调用：待逐个核实

**状态**：待办（下一批）。

补上「辅助函数写法」（`getRequest("/path")`）后，扫描量 370 → 1206 处，
新暴露 76 处无法映射到快照的调用，抽查全在 manager：

| 路径 | 文件 | 后端情况（抽查） |
|---|---|---|
| `/siteNavigation/*`、`/focus/*`、`/page/*` | `api/pages.ts` | **无控制器** |
| `/setting/setting/all` | `api/setting.ts` | 快照里只有 `get/{key}`、`put/{key}` |
| `/goods/parameters/category/{id}` | `api/goods.ts` | 快照里只有 `/manager/goods/parameters/{id}` |
| `/promotion/pointsGoods/coupons*` | `api/points-coupon.ts` | 见第 1 节 |

### 启动时怎么做

1. 复跑：`node scripts/check-api-usage-drift.mjs --verbose`
2. 逐条判断是「孤儿页（无入口）」还是「可达页面」——方法见 API-USAGE-DRIFT.md §7.2
3. 孤儿页 → 删；可达页 → 先报告，再由产品决定

### 一条方法警示

**不要用「类级 + 方法级拼出的完整路径」去 grep 注解**：注解是分开写的
（`@RequestMapping("/manager/setting/setting")` + `@GetMapping("/all")`），连续字符串永远 grep 不到，
会得出「后端没有」的错误结论。要么查 OpenAPI 快照，要么解析注解再拼。

---

## 3. 钱包支付密码：前端路径错 + 服务端从不校验

**状态**：待产品决策（2026-12-11）。前端未改，allowlist 豁免中。

### 现状

| 项 | 事实 |
|---|---|
| 前端调用 | `POST /buyer/passport/member/wallet/set-password`，`data: { password: md5(密码) }` |
| 后端实际 | `POST /buyer/wallet/wallet/set-password`，**`password` 走 query**、还需 `uuid` 头 |
| 调用点 | `apps/buyer/src/pages/home/member-center/modify-pwd.vue` 的 `setPassword()`（可达） |
| 服务端校验 | **完全没有**：`setMemberWalletPassword` 只做 `BCrypt.encode`；全仓无针对 `walletPassword` 的 `BCrypt.matches` |

### 为什么只改前端不够

改了 URL 会让「点击有反应、提示设置成功」，但密码**存了之后没有任何地方校验**，
功能仍然不闭环，反而掩盖缺口。要么补齐校验链路，要么整块下架。

### 启动时需要产品确认

1. 余额支付是否应校验支付密码？若应，后端补 `matches` 调用；
2. 前端提交 `md5(密码)`、后端再 `BCrypt.encode` —— 将来校验必须固定为「BCrypt 比对 md5」，
   否则历史数据无法验证；
3. 若确认该功能废弃 → 前端三个密码函数（`account.ts` 的 `setPwd` 等）+ 页面入口一起删。

### 验证

```powershell
node scripts/check-api-usage-drift.mjs   # 该条应在 allowlist 中被豁免
git grep -n "walletPassword" -- backend  # 只有实体与设置字段，无 matches 调用
```

---

## 4. 其他已知待决策（来自 S4 交接）

| 项 | 处数 | 为什么没做 |
|---|---|---|
| `promotion` 三个静态工具类 | 22 | `GiftCardCash*Support` 是纯静态类（mapper 传参），收口前提是改成 Spring Bean，属设计变更 |
| `statistics` 报表参数 | 101 | 定版：67% 是报表参数对象，不是查询逻辑 |
| V17 迁移生产验证 | 1 | 需预发库权限；核查清单已备：[V17-VERIFICATION.md](V17-VERIFICATION.md) |
| 覆盖率 | — | 26% 之后边际成本陡增（生成代码 / 委派 SQL 的报表 / 20 依赖的巨型类），改为「改哪测哪」 |


---

## 记一条日志约定

新增待办时，**同时**做三件事，否则以后找不到：

1. 在这里加一条（现状 / 依据 / 启动条件 / 验证方法）；
2. 在触发它的那份文档里加交叉链接；
3. 如果门禁里有豁免（`scripts/api-usage-allowlist.json`），`reason` 里写「见 BACKLOG §N」。
