# 待办与待决策

集中登记「已知但故意未做」的项。每条都要写清：**现状、判定依据、启动需要什么、怎么验证**。
散落在各批提交说明里的待办，最终都要回到这里，否则下次没人找得到。

决策请示清单：[PRODUCT-DECISIONS.md](PRODUCT-DECISIONS.md)（每项可选 A/B、附建议）。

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

## 2. manager / seller 的调用不一致：24 处待分类处置

**状态**：已核实，待逐项处置（2026-12-11）。

### 2.1 怎么从「76 处未归属」变成「24 处真不一致」的

首版检查器只按「路径形状」猜，manager/seller 的路径**不含 baseURL 前缀**（manager 是
`/manager`、seller 是 `/store`、uniapp 是 `/buyer`），所以 76 处全被判成「未归属」。

翻各自的 axios 配置拿到真实前缀后（这是确定性信息，不是猜的），改成「应用前缀 + 形状」精确匹配：

| 指标 | 改前 | 改后 |
|---|---|---|
| 未归属 | 76 | **0** |
| 可映射 | 1100 | 1126 |
| 在用但不一致 | 未暴露 | **24** |

### 2.2 24 处的分类

#### A. 卖家端「只读接口被前端当作可写」（需产品确认商家是否该有这些权限）

| 前端调用 | 快照实际 | 证据 |
|---|---|---|
| `DELETE /store/goods/category/del/{id}` | 只有 `GET /store/goods/category/all`、`/{categoryId}/brands` | `CategoryStoreController` 只有这两个方法 |
| `POST /store/goods/category/disable/{id}` | 同上 | 同上 |
| `POST /store/goods/goodsUnit` | `GET /store/goods/goodsUnit`（新增只有 manager 有 `POST /manager/goods/goodsUnit`） | 对比两个控制器 |
| `PUT /store/goods/{id}/auth` | 快照里 `auth` 相关 0 条 | 商品审核可能只允许平台做 |
| `POST /store/order/order/{sn}/pay` | `/store/order/order` 只有 GET；`/pay` 0 条 | 商家代付未实现 |

#### B. 路径写错但有等价接口（可修，需逐个核对后端签名与参数）

| 前端调用 | 正确目标 | 备注 |
|---|---|---|
| `GET /store/other/logistics/getByPage` | `GET /store/other/logistics` | 列表接口不带 `getByPage` 后缀 |
| `DELETE /store/other/logistics/delete/{id}` | `DELETE /store/other/logistics/{id}` | 单 id，映射直接 |
| `PUT /store/other/logistics/{id}` | `PUT /store/other/logistics/{logisticsId}/updateStoreLogistics` | 需确认请求体字段一致 |
| `POST /store/other/logistics/save` | `POST /store/other/logistics/{logisticsId}` | 语义是「绑定」而非「新增」 |

#### C. 功能未实现（前端有、后端没有）

| 前端调用 | 情况 |
|---|---|
| `/store/member`（GET/POST）、`/store/member/delByIds/{ids}` | 快照只有 `/store/member/evaluation`、`footprint`、`user`、`storeAddress` |
| `/store/shop`、`/store/article-category*` | 快照 0 条 |
| `/store/goods/draftGoods/page`、`draftGoods/save` | 快照 0 条（草稿箱未实现） |
| `/store/user/admin/enable|disable/{id}` | 快照 `/store/user/admin` 0 条 |
| `/store/goods/spec*`、`spec-values/*` | 规格管理未在卖家端开放 |
| `/store/distribution/goods/delByIds/{ids}` | 只有 `cancel/{id}`（单个），批量删除不存在 |
| `/store/appointment/service-staff/{id}/status` | 只有 `{id}` DELETE、`enabled` GET |
| `/manager/other/message/delByIds/{ids}`、`/manager/other/pageData/pageType/{p}`、`/manager/setting/setting/all` | 快照无对应路径 |
| `/manager/promotion/pointsGoods/coupons*`、`/promotion/pointsCoupon*` | 积分兑券，见 §1 |

#### D. 检查器自身的问题（不是业务问题）

| 现象 | 原因 |
|---|---|
| `GET /`（`apps/manager/src/api/shops.ts` `getBillPage`） | url 是空串/变量拼接，归一化后只剩 `/`，无法判定 |

### 2.3 处置顺序建议

1. **先修 B 类**（4 处，路径明确、单 id 映射，风险低）；
2. **A 类需产品回答**一个问题：商家端是否允许改类目 / 改计量单位 / 审核商品 / 代付？
   答"不允许" → 前端删这些入口；答"允许" → 后端补接口；
3. **C 类**逐块判断是「孤儿页」还是「可达页」（方法见 API-USAGE-DRIFT.md §7.2）。
4. `draftGoods`（草稿箱）值得单独确认：这是常见功能，可能只是没做。

### 2.6 复核结果：24 处里只有 11 处真在用

用「同应用内才算引用」修正后（manager 与 seller 都有 `api/logistics.ts`，
此前 manager 页面的调用被算到 seller 的定义上），24 处重新分类：

| 分类 | 数量 | 说明 |
|---|---|---|
| **真在用且不一致** | **11** | 见 allowlist（每条 reason 有出处） |
| 死代码（无引用） | 13 | 函数存在但没有任何页面调用 |

**已删除**（seller 端 4 个物流函数，全部无引用）：
`getLogisticsPage`、`delLogistics`、`updateLogistics`、`addLogistics`
（seller 的物流配置页从未调过它们；manager 端同名函数在 `views/logistics/index.vue` 里真实在用，未动）。

**剩余 9 处死代码**（待下一批清理，均在建/删名单上）：
`manager/api/index.ts: deleteMessage`、`manager/api/shops.ts: getBillPage`、
`seller/api/distribution.ts: delDistributionGoods`、`seller/api/goods.ts: delCategory/disableCategory/authGoods`、
`seller/api/index.ts: enableUser/addGoodsUnit`、`seller/api/member.ts: getMemberListData/addMember`、
`seller/api/pages.ts: saveArticleCategory/updateArticleCategory`。

### 2.8 死代码清理完成（2026-12-11）

用「同应用内 import 才算引用」判定后，累计删除 **88 个未被引用的 api 导出**
（21 个文件，**452 行删除 / 0 行业务新增**），覆盖：

- manager：`pages.ts` 的 8 个页面装修接口（siteNavigation/focus/page 整块后端就没有）、
  `promotion.ts` 4 个、`index.ts` 6 个、`shops.ts` 2 个等；
- seller：`goods.ts` 15 个（规格/参数/草稿箱）、`index.ts` 17 个（短信/邮件/部门角色）、
  `pages.ts` 10 个、`member.ts` 4 个等；
- uniapp：`order.ts` 的 `selectedShipMethod`。

清理同时暴露出 **检查器把注释掉的代码当成真实调用**（`getSpecValuesListData` 等整段在
`//` 里），修法是提取前用等长空格清空注释：调用数 1206 → 1106，虚报消失。

### 2.9 一次误删被 typecheck 拦下（重要教训）

删到 uniapp 时，`api/points-coupon.ts` 的 `exchangePointsCoupon` 被判成「未引用」而删除，
但 `PointsCouponMall.vue` **确实在用它**——门禁的 refs 计算漏判了。
`pnpm ui:typecheck` 立刻报：

```
PointsCouponMall.vue(43,29): error TS2305:
  Module '"@/api/points-coupon"' has no exported member 'exchangePointsCoupon'
```

处置：恢复该函数、加回 allowlist，并给门禁加**弱信号**：
同应用里只要有人 `import` 过这个模块（哪怕没点名该函数），就不判「死代码」，
降级为「疑似」单列，不参与自动清理。

> 这也是为什么每次删除后都必须跑 `pnpm ui:typecheck`：
> 它是**唯一能证明"删掉的导出没有破坏任何 import"**的闸门。

### 2.7 顺带修掉的两个检查器缺陷

| 缺陷 | 后果 | 修法 |
|---|---|---|
| 引用统计只按模块**文件名** | manager 的 `@/api/logistics` 调用被算成 seller 定义的引用（Windows 绝对路径反斜杠导致应用名恒为空） | 统一 `appNameOf()` 归一化路径，只统计同应用内引用 |
| 豁免在**分类前**就跳过 | 失效豁免也被算作「命中」，豁免清单只增不减 | 豁免只作用于**阻断项**，并输出「已失效的豁免」提示删除 |

当前 allowlist：**11 条**（原来 26 条，删掉 15 条失效）。

### 2.5 存量基线：24 处已进 allowlist

这 24 处是**存量**而非本批引入。直接让 `ci:precheck` 变红只会逼人绕过门禁，
所以按仓库「质量闸只拦增量」的惯例：

- 全部写进 `scripts/api-usage-allowlist.json`，每条 `reason` 标注分类与本节；
- 门禁只对**新增**的不一致失败；
- **修好一条就删一条**，让豁免清单只减不增。

当前豁免 26 条（24 存量 + 积分兑券 2 + 钱包密码 1，其中含重复文件）。

### 2.4 怎么复跑

```powershell
node scripts/check-api-usage-drift.mjs --verbose   # 未归属 + 在用不一致全列出
```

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

## 5. 草稿箱（draftGoods）：前端半成品，已清理到零表面

**状态**：已清理（2026-12-11）。后端从未实现，我们与上游都没有。

### 核实过程

| 检查 | 结果 |
|---|---|
| 上游 `lilishop` 后端 | `draftGoods`/`DraftGoods`/`draft_goods` 全 **0 处** |
| 我们后端 | 同样 0 处（无控制器、无实体、无表） |
| 前端「保存草稿」 | `saveDraftGoods` **无任何引用**（草稿根本产生不了） |
| 草稿列表页 `draft-goods.vue` | `router` 里**没有路由**，全仓**无引用** → 孤儿页 |
| `goods-draft-operation-edit` 路由 | 只为 `?draftId=` 服务，而后端没有生成草稿的入口 |

### 删除的内容

| 项 | 说明 |
|---|---|
| `views/goods/goods-seller/draft-goods.vue` | 孤儿列表页（无路由、无引用） |
| `router.ts` 的 `goods-draft-operation-edit` | 指向一个不存在的草稿流程 |
| `seller-navigation.ts` 的导航映射 | 同上 |
| `api/goods.ts` 的 `getDraftGoodsListData`、`deleteDraftGoods` | 删页后无人引用 |

### 保留的内容（及其理由）

- `getDraftGoodsDetail` + `goods-operation-sec.vue` 里的 `draftId` 分支：
  它挂在**在用的商品编辑页**里，只有手工拼 `?draftId=` 才会进入；
  删除要动一个 3000 行的核心文件，收益小而风险大，**暂留**。
  若确定不做草稿箱，下次改那个文件时顺手删。

### 如果将来要做

需要：草稿表（或 `goods` 加 `is_draft`）+ 保存/列表/详情/删除四个接口 + 恢复列表页与路由。
上游前端当时只有列表/详情/删除，**没有保存**，所以「照抄上游」也拼不出完整流程。

---

## 记一条日志约定

新增待办时，**同时**做三件事，否则以后找不到：

1. 在这里加一条（现状 / 依据 / 启动条件 / 验证方法）；
2. 在触发它的那份文档里加交叉链接；
3. 如果门禁里有豁免（`scripts/api-usage-allowlist.json`），`reason` 里写「见 BACKLOG §N」。
