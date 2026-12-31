# 待办与待决策

集中登记「已知但故意未做」的项。每条都要写清：**现状、判定依据、启动需要什么、怎么验证**。
散落在各批提交说明里的待办，最终都要回到这里，否则下次没人找得到。

决策请示清单：[PRODUCT-DECISIONS.md](PRODUCT-DECISIONS.md)（每项可选 A/B、附建议）。

相关文档：[API-USAGE-DRIFT.md](API-USAGE-DRIFT.md)（契约漂移检查）、
[QUALITY-PLAN.md](QUALITY-PLAN.md)（分批记录）、[S4-SUMMARY.md](S4-SUMMARY.md)（收口交接）。

---

## 1. 积分兑券：三端前端已下架，等移植上游后端

**状态**：**暂不实施，前端已下架**（2026-12-11 决定）。后端仍无 Java 实现；上游已补齐，
所以恢复方式是「搬后端 + 从 git 历史恢复前端」，不是「重新写一套」。

### 现状：三端前端已删

| 端 | 删除的文件 | 同时去掉的入口 |
|---|---|---|
| buyer（H5） | `apps/buyer/src/api/points-coupon.ts`、`pages/promotion/points-coupon-mall.vue` | `point-mall.vue` 的「积分兑券」页签（`PointsCouponMall` 导入、`mallTab === 'coupons'` 分支、tab 项） |
| manager | `apps/manager/src/api/points-coupon.ts`、`views/promotions/points-goods/points-coupon-manage.vue` | `points-goods.vue` 的「积分兑换券」页签（`PointsCouponManage` 导入与分支）。它**是积分商品列表页里的一个 tab，不是独立子路由**——`router.ts` 与 `breeze_menu` 都没有它的条目，所以路由/菜单无需改动 |
| uniapp | `apps/uniapp/api/points-coupon.ts`、`pages/promotion/point/PointsCouponMall.vue` | `point/pointList.vue` 的兑券切换（`mallTab`、`couponMallRef`、下拉刷新与触底加载的兑券分支）。`pages.json` 里**本来就没有**该页 route（它是嵌在 `pointList` 里的组件，不是页面） |

另删 `scripts/api-usage-allowlist.json` 里 5 条豁免（buyer 列表、buyer 兑换、manager coupons、
manager coupons status、uniapp 兑换）。

后端事实（2026-12-11 核实）：`backend/**/*.java` 里 `pointsCoupon` 仍是 **0 处**（无控制器、无实体、无 Service）；
但两张表 `breeze_points_coupon`、`breeze_points_coupon_record` **已在 V1 基线里**
（`backend/framework/src/main/resources/db/migration/V1__baseline_schema.sql`，源头是重新拉取的上游
`breeze.sql`，所以「后端连表都没有」这个旧说法已不成立）。

### 恢复方式：搬上游后端，前端从 git 历史取回

[UPSTREAM-SYNC.md](UPSTREAM-SYNC.md) §1 的结论：上游 Lilishop 已实现完整后端，共 10 个文件
（实体 `PointsCoupon`/`PointsCouponRecord`、`PointsCouponVO`、两个 Mapper、`PointsCouponService` + Impl、
买家与经理两个 Controller、`PointsCouponServiceImplTest`），关键设计：

- 表：`breeze_points_coupon`（活动）、`breeze_points_coupon_record`（兑换流水，`member_id + request_id` 唯一）；
- **`requestId` 幂等**：重复请求返回原结果，不会重复扣分；
- **三重行锁**：按会员 → 活动 → 券模板顺序加锁，扣积分 / 扣库存 / 发券 / 写流水同事务；
- **服务端定价 + 客户端确认**：`exchange` 带 `expectedPoints`，与库里价格不一致就报
  「兑换积分已变化，请刷新后重新确认」；
- 成功后**不退兑**，券过期也不返还积分。

**接口路径与我们删掉的前端完全一致**：

| 端 | 上游后端路径 | 我们旧前端调用 |
|---|---|---|
| 买家 | `/buyer/promotion/pointsCoupon`（列表）、`/{id}/exchange`、`/records` | 一致 |
| 管理 | `/manager/promotion/pointsGoods/coupons`、`/{id}/status`、`/records` | 一致 |

即：前端只要**从 git 历史恢复**就能用，不需要照着接口重写。

### 待办

| # | 事项 | 说明 |
|---|---|---|
| 1 | 移植上游后端 10 个文件 | 依赖的 `MemberCoupon`/`Coupon`/积分流水我们都有；`@LimitPoint` 基础设施也有（backend 17 处）。风险点是积分扣减链路要与我们的积分流水实现对齐 |
| 2 | 写 V18 迁移 | 新库已有这两张表（V1 基线）；**V1 应用早于基线更新的老库**需要 `CREATE TABLE IF NOT EXISTS` 补表。菜单只在「改用上游独立页」时才要补 `breeze_menu` 条目——沿用我们旧前端的话，兑券是「积分商品」页里的 tab，当前菜单权限 `/manager/promotion/pointsGoods*` 已覆盖 |
| 3 | 前端用 git 历史恢复 | 六个文件（buyer 2、manager 2、uniapp 2）。做法：`git log --diff-filter=D --oneline -- '<path>'` 找删除提交，再 `git show <sha>^:<path> > <path>` 取回 |
| 4 | 恢复顺序 | 先恢复 `api/points-coupon.ts`，再恢复组件——§2.9 的 `TS2305` 就是这么来的 |
| 5 | 恢复后跑门禁 | `node scripts/check-api-usage-drift.mjs`（这 5 条调用应能直接映射到快照，不必再进 allowlist）、`node scripts/check-ui-types.mjs` |

### 怎么验证「确实下架了」

```powershell
git grep -n "pointsCoupon\|PointsCouponMall\|PointsCouponManage" -- apps   # 应为 0
git grep -n "points-coupon" -- apps scripts                               # 应为 0（文档里的历史记录除外）
node scripts/check-api-usage-drift.mjs   # exit 0，且不再报「已失效」豁免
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
| `/store/member`（GET/POST）、`/store/member/delByIds/{ids}` | 快照只有 `/store/member/evaluation`、`footprint`、`user`、`storeAddress`。**2026-12-11 已按决策删除**：页面本就不存在（`views/member/` 只有会员评价页），会员列表相关 api 已陆续删净 |
| `/store/shop`、`/store/article-category*` | 快照 0 条。`/store/shop`（店铺列表）**2026-12-11 已按决策删除**：Q1 已删 api，页面/路由/菜单确认无残留；`article-category` 另立一项完善，不在本批处置范围 |
| `/store/goods/draftGoods/page`、`draftGoods/save` | 快照 0 条（草稿箱未实现） |
| `/store/user/admin/enable|disable/{id}` | 快照 `/store/user/admin` 0 条 |
| `/store/goods/spec*`、`spec-values/*` | 规格管理未在卖家端开放 |
| `/store/distribution/goods/delByIds/{ids}` | 只有 `cancel/{id}`（单个），批量删除不存在 |
| `/store/appointment/service-staff/{id}/status` | 只有 `{id}` DELETE、`enabled` GET |
| `/manager/other/message/delByIds/{ids}`、`/manager/other/pageData/pageType/{p}`、`/manager/setting/setting/all` | 快照无对应路径。其中 `/manager/other/pageData/pageType/{p}`（装修按类型取数据）**2026-12-11 已按决策删除**：连带删掉只靠它取数的「开屏/弹窗广告装修」两个组件；另两条仍待处置 |
| `/manager/promotion/pointsGoods/coupons*`、`/promotion/pointsCoupon*` | 积分兑券，三端前端已下架，见 §1 |

#### D. 检查器自身的问题（不是业务问题）

| 现象 | 原因 |
|---|---|
| `GET /`（`apps/manager/src/api/shops.ts` `getBillPage`） | url 是空串/变量拼接，归一化后只剩 `/`，无法判定 |

### 2.3 处置顺序建议

1. **先修 B 类**（4 处，路径明确、单 id 映射，风险低）；
2. **A 类需产品回答**一个问题：商家端是否允许改类目 / 改计量单位 / 审核商品 / 代付？
   答"不允许" → 前端删这些入口；答"允许" → 后端补接口；
3. **C 类**逐块判断是「孤儿页」还是「可达页」（方法见 API-USAGE-DRIFT.md §7.2）。
4. `draftGoods`（草稿箱）：已定「不做」，残留已清空，见 §5。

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

> 2026-12-11 后半段该功能整体下架（§1），上面这两个文件已按决策删除；
> 本节的教训与门禁的弱信号仍然有效。

### 2.7 顺带修掉的两个检查器缺陷

| 缺陷 | 后果 | 修法 |
|---|---|---|
| 引用统计只按模块**文件名** | manager 的 `@/api/logistics` 调用被算成 seller 定义的引用（Windows 绝对路径反斜杠导致应用名恒为空） | 统一 `appNameOf()` 归一化路径，只统计同应用内引用 |
| 豁免在**分类前**就跳过 | 失效豁免也被算作「命中」，豁免清单只增不减 | 豁免只作用于**阻断项**，并输出「已失效的豁免」提示删除 |

当前 allowlist：**1 条**（历史 11 条 → 删掉积分兑券 5 条（§1）→ 3 条卖家端路径修好后删除 →
2026-12-11 再删 `/other/pageData/pageType/*` 与 `/member/benefit/deliveries` 两条，
只剩钱包支付密码 §3）。

> **2026-12-11 已按决策删除的两条豁免核实结果**
>
> | 条目 | 结果 |
> |---|---|
> | `/other/pageData/pageType/*`（`api/other.ts` `getOpenHomeData`） | 后端确实没有该端点、快照 0 条 → 删函数；只靠它取数的「开屏/弹窗广告装修」两个组件一并删除 |
> | `/member/benefit/deliveries`（`api/member.ts` `retryMemberBenefitDelivery`） | **误判**：后端 `GET /manager/member/benefit/deliveries` 与 `POST .../{id}/retry` 都真实存在。原因是拼接式 URL 被归一化成父路径形状、与同路径 GET 撞车。已把调用改成模板字符串并删掉本条豁免，页面保留 |

### 2.5 存量基线：24 处已进 allowlist

这 24 处是**存量**而非本批引入。直接让 `ci:precheck` 变红只会逼人绕过门禁，
所以按仓库「质量闸只拦增量」的惯例：

- 全部写进 `scripts/api-usage-allowlist.json`，每条 `reason` 标注分类与本节；
- 门禁只对**新增**的不一致失败；
- **修好一条就删一条**，让豁免清单只减不增。

当时豁免 26 条（24 存量 + 积分兑券 2 + 钱包密码 1，其中含重复文件）。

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

## 5. 草稿箱（draftGoods）：不做，残留已清空

**状态**：**不做**（2026-12-11 定）。后端从未实现，我们与上游都没有；seller 端残留已清空，
`draftId`/`draftGoods`/`getDraftGoodsDetail` 均为 0 处。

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
| `api/goods.ts` 的 `getDraftGoodsDetail` | `GET /goods/draftGoods/{id}`，后端没有这个接口 |
| `goods-operation-sec.vue` 的 `draftId` 分支 | 见下方「残留清理」 |
| `goods-operation.vue` 的 `route.query.draftId` | 步骤条入口只认 `id` / `copyId` |

### 残留清理（2026-12-11）

- `GET_GoodData(id, draftId)` 去掉 `draftId` 参数，三元「草稿详情 / 正常详情」改为只走
  `getGoods(id)`；`if (!draftId)` 包裹、`!draftId && !copyId` 条件对去掉 `draftId`，
  其余语义（复制商品不看 `marketEnable`/`scheduledUpperTime`）原样保留。
- `onMounted` 里 `route.query.id || route.query.draftId` 改为只看 `id`，`?copyId=` 分支不变；
  编辑页 `props.firstData.tempId` 模板分支仍在（全仓无人赋值，属另一处死路径，本次未动）。
- 删后商品编辑页对 `?id=` / `?copyId=` 的行为等价，只是 `?draftId=` 这个死入口不再生效。

### 如果将来要做

需要：草稿表（或 `goods` 加 `is_draft`）+ 保存/列表/详情/删除四个接口 + 用 git 历史恢复
列表页、路由、导航映射与编辑页 `draftId` 分支。
上游前端当时只有列表/详情/删除，**没有保存**，所以「照抄上游」也拼不出完整流程。

---

## 6. 彻底移除 fastjson（支付宝 SDK；兼容层已隔离）

### 现状（2027-01-01）

- **业务迁移已完成**（2027-01-01 再核验 + 回归）：业务源码对 `com.alibaba.fastjson` /
  `fastjson2` 的 import 为 0；JSON 入口统一是 `JsonUtil`（Jackson 3）。本轮以核验、
  文档对齐与回归为主；支付宝兼容层隔离见下。
- **风险缓解（已做）**：`dependencyManagement` 将支付宝所需的 `com.alibaba:fastjson`
  覆盖为 **Fastjson2 1.x 兼容层 `2.0.67`**（同包名，引擎为 fastjson2，autoType 默认关闭）。
- **隔离（已做）**：新建 `backend/alipay-sdk-bridge`：
  - `alipay-sdk-java` 正常传递（业务编译需要 `com.alipay.api.*`），并排除其自带 1.x；
  - Fastjson2 兼容层 `2.0.67` 为 **optional**，再 unpack 到 `target/classes` + shade
    进 bridge jar，使 `framework` / `*-api` 的 Maven 依赖树不再出现 fastjson；
  - 业务 `import com.alibaba.fastjson*` 由 `check-json-imports.mjs` 禁止。
  这是**依赖树 / 源码入口隔离**，不是独立 ClassLoader。
- 截至 2026-12-31，Maven Central 最新 `alipay-sdk-java` 仍声明 `1.2.83_noneautotype`，
  官方未去掉 fastjson。

### 目标

官方 SDK 不再依赖任何 fastjson 变体后，删除 bridge 内的兼容层与父 POM 的
`fastjson-version` / `com.alibaba:fastjson` dependencyManagement；门禁改为
「全仓依赖树出现 `com.alibaba:fastjson` / `com.alibaba.fastjson2` 即失败」。

### 启动条件

- 支付宝 SDK 发布新版本，POM 不再依赖 `com.alibaba:fastjson`（优先 Jackson 等）；
  用 `dependency:tree` 确认传递链消失后再删兼容层。

### 实施步骤

1. 跟踪 `alipay-sdk-java`；升级后从 `alipay-sdk-bridge` 去掉 fastjson 兼容层依赖与 shade includes。
2. 若官方长期不换 JSON，可再评估独立进程隔离；**不得**回退到 fastjson 1.x。
3. 同步更新安全公告与本条。

### 验证方法

```bash
node backend/scripts/check-json-deps.mjs
node backend/scripts/check-json-imports.mjs
# bridge 单测：兼容层 + fastjson2 引擎存在
cd backend && ./mvnw -pl alipay-sdk-bridge test
```

---

## 7. Hutool 清零（已完成，2027-01-01）

**状态：已完成。** `cn.hutool:hutool-all` 已从 `framework/pom.xml` 移除；源码无
`import cn.hutool`；ArchUnit `noHutoolDependency` 为零容忍硬规则。

替代入口：`Strings` / `CollUtils` / `DateUtil` / `Digests` / `Cryptos` /
`cn.breeze.common.excel`（POI）/ `QrCodeKit`（ZXing）/ `HttpClientUtils` 等。
记录见 [`backend/UPGRADE-NOTES.md`](../backend/UPGRADE-NOTES.md)「移除 hutool-all」、
[`backend/CODE-STYLE.md`](../backend/CODE-STYLE.md) §11、[`docs/QUALITY-PLAN.md`](QUALITY-PLAN.md) 度量表。

验证：`pnpm arch:java`；`dependency:tree -Dincludes=cn.hutool:*` 为空；
`CryptosTest` / `ExcelRoundTripTest` / `CouponPackageQrCodeTest` 绿。

**旁注（同日续做）**：commons-lang3 / Guava / xkcoding `HttpUtils`（simple-http）
业务引用已清零；出站 HTTP 统一 `HttpClientUtils`；ArchUnit 已加对应硬规则。
传递 jar（MinIO→Guava、POI→lang3）仍可在 classpath，但不允许业务 import。

同日再收：业务 Gson / commons-codec 引用清零；删除 `UserAgentUtils`、`xk-time`
直接依赖；`dom4j` 因支付宝 SDK 服务窗 Schema 类仍引用而保留 2.1.3；ArchUnit 增加
`noGsonDependency` / `noCommonsCodecDependency`。
微信工具类出站 HTTP 也已收口到 `HttpClientUtils`（仅该工具类保留对 Apache HC 的 import）。

再收：剩余 `HttpURLConnection`（媒体上传 / 快递鸟 / 华为短信）与 TIM 的 JDK
`HttpClient` 一并迁到 `HttpClientUtils`；微信 AES/CBC 进 `Cryptos`，业务不再 import
BouncyCastle；ArchUnit 增加 BC / HttpURLConnection / JDK HttpClient（仅支付
delegate）/ ZXing（仅 `QrCodeKit`）守门。能力库（POI / MinIO / 云 SDK / mqtt 等）保留。

---

## 记一条日志约定

新增待办时，**同时**做三件事，否则以后找不到：

1. 在这里加一条（现状 / 依据 / 启动条件 / 验证方法）；
2. 在触发它的那份文档里加交叉链接；
3. 如果门禁里有豁免（`scripts/api-usage-allowlist.json`），`reason` 里写「见 BACKLOG §N」。
