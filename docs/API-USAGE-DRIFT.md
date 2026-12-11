# 前端接口调用漂移检查

> 待办与本批未做的项集中登记在 [BACKLOG.md](BACKLOG.md)。

脚本：`scripts/check-api-usage-drift.mjs`　｜　用法：`pnpm api:usage:check`（CI 已接入）
豁免清单：`scripts/api-usage-allowlist.json`

---

## 1. 为什么还要第三层检查

仓库里已有两层契约保护，都**不覆盖前端自己写的 URL 字符串**：

| 层 | 脚本 | 保证什么 | 缺口 |
|---|---|---|---|
| 快照 | `check-openapi-freshness.mjs` | 快照 = 后端源码 | 与前端无关 |
| 类型 | `gen-api-contracts.mjs --check` | 生成的 TS 类型 = 快照 | 只管类型，不管**调用** |
| **调用**（本脚本） | `check-api-usage-drift.mjs` | 前端 `request({url, method})` 能映射到快照 | —— |

后端改了路由前缀、换了 HTTP 方法、删了接口，前端**照样编译通过、类型也对**，
只有点到那个按钮才会 404/405。类型检查与单元测试都看不见这类问题。

---

## 2. 判定规则

1. 只认 `request({ ... })` 里的 `url:` 字面量——`.vue` 里的路由配置也写 `url:`，
   不加这层过滤会把 566 处路由当成接口调用（首版就是这样，报告完全失真）；
2. 路径归一化成「形状」：`${id}`、`+ 拼接`、快照的 `{param}` 统一压成 `*`；
   - 拼接符在字面量之外（`` `/a/b/` + token ``）也能识别，会补一个动态段；
3. 匹配顺序：先按首段选快照（`buyer` / `manager` / `store` / `im`），
   命中失败再试**后缀匹配**——uniapp 的 baseURL 已含 `/buyer`，代码里只写 `/member/address`；
   - 后缀匹配要求**至少 2 段**且静态段完全相等，避免 `/detail` 这种短路径碰巧命中；
4. 分类：
   - **在用**：该 api 函数被别的文件 `import` 过 → 不一致就**失败**；
   - **只定义**：没人 import → 只提示「可清理」，默认不失败（`--strict` 才失败）；
   - **前缀明确但快照里没有** → 算**问题**（不能因为"匹配不上"就静默跳过）；
   - **前缀无法归属且后缀也匹配不上** → 计入「未归属」，只报告不失败。

### 为什么用「import」判断在用
页面里常有同名本地函数（`account-safe.vue` 自己写了一个空的 `getPwdStatus()`），
按函数名数次数会把废弃 api 误判成在用。

### 为什么扫描范围是动态发现
首版把应用名写死成 `apps/manager-store`，而实际目录叫 `apps/seller`；
uniapp 的源码在 `apps/uniapp/api/`（没有 `src/`）。两处都**静默漏扫**了。
现在改成：任何 `apps/<name>/{src,api}` 都存在即纳入。

---

## 3. 当前结果（2026-12-10）

```
扫描 1179 个前端文件，提取 418 处接口调用
✓ 与快照可映射 385 处（其中按后缀匹配 231 处）
· 未归属到快照 30 处（均在 apps/uniapp）
· 已在 allowlist 中豁免 3 处
```

### 3.1 本批清掉的 5 处废弃调用

| 位置 | 函数 | 问题 |
|---|---|---|
| `apps/buyer/src/api/account.ts` | `getPwdStatus` | 路径不存在；页面里只剩注释掉的调用 |
| `apps/buyer/src/api/account.ts` | `setUpdatePwdOrdinary` | 路径不存在；无人引用 |
| `apps/buyer/src/api/cart.ts` | `shippingMethod`（GET） | 后端只有 PUT；同文件已有正确的 `setShipMethod` |
| `apps/buyer/src/api/points-coupon.ts` | `listPointsCouponRecords` | 路径不存在；无人引用 |
| `apps/buyer/src/api/promotion.ts` | `getAvailableGiftCardCashMemberCards` | 路径不存在；无人引用 |

删除后调用点数 379 → 374（buyer 单应用口径）。

### 3.2 豁免的 3 处（带理由；积分兑券已于 2026-12-11 定案下架）

| 前端 | 事实 | 待决 |
|---|---|---|
| `POST /buyer/passport/member/wallet/set-password` | 后端实际是 `POST /buyer/wallet/wallet/set-password`，`password` 走 query、还要 `uuid` 头 | 见 §4 |
| `GET /buyer/promotion/pointsCoupon` | **后端完全没有这组接口**（只有 `pointsGoods` 积分商品） | **已定（2026-12-11）：下架前端**，见 BACKLOG §1 |
| `POST /buyer/promotion/pointsCoupon/{id}/exchange` | 同上 | 同上 |

积分兑券的调用链（下架前）：`pages/promotion/point-mall.vue` → `mallTab === 'coupons'` → 渲染
`points-coupon-mall.vue` → 调这两个接口。当时**页面可达**，切到「兑券」页签必然 404，
界面显示「暂无可兑换优惠券」。2026-12-11 决定先下架：页签与两个文件均已删除，详见 BACKLOG §1。

### 3.3 未归属的 30 处（uniapp，需人工）

全部在 `apps/uniapp/api/*`，两类：

1. **单段路径**（如 `/chances`、`/draw`、`/records`、`/message`）：
   后缀匹配要求 ≥2 段，单段无法可靠判定——`/chances` 实际对应
   `/buyer/promotion/lottery/{id}/chances`，但只凭 `/chances` 猜不出是哪个 `{id}`；
2. **后端确实没有**（如 `/advertisement`、`/goods/tags/*/goods`、`/after-sales/refunds`、
   `/goods/search/uplog`）：`buyer` 快照里搜不到这些片段，属 uniapp 侧历史接口。

它们不阻断门禁，是**待人工确认**的存量。

---

## 4. 为什么 `setPwd` 没修

顺着查下去发现服务端**从不校验钱包密码**：

| 事实 | 证据 |
|---|---|
| 设置密码 | `MemberWalletServiceImpl.setMemberWalletPassword` → `BCryptPasswordEncoder.encode` |
| 是否存在密码 | `checkPassword()` 只判断 `walletPassword` 非空 |
| **校验密码** | 全仓**无** `BCrypt.matches` 针对 `walletPassword` 的调用 |

只改前端 URL 会让「点击有反应、提示设置成功」，但功能仍不闭环，反而掩盖缺口。
需要产品确认：余额支付是否应校验支付密码？若应校验，后端要补 `matches`，
并固定为「BCrypt 比对 md5(密码)」，否则历史数据无法验证。

---

## 5. 修法

| 情况 | 做法 |
|---|---|
| 后端改了路由/方法 | 同步前端 URL 与方法 |
| 确认是废弃函数 | 删掉函数与其调用点 |
| 需要保留 | 写进 `scripts/api-usage-allowlist.json`，`reason` 必须写清原因与待决事项 |

豁免条目的 `file` 用仓库相对路径（正斜杠），`shape` 用脚本输出的形状串。

---

## 6. 已知边界

- **不校验参数位置**（query vs body）——`setPwd` 正栽在这里；
- **不校验 DTO 字段**：类型层由生成物覆盖，前端手写 interface 不在其内；
- **单段路径无法归属**（见 §3.3）；
- **后缀匹配是启发式**：要求 ≥2 段 + 静态段全等，仍可能把错路径匹配到同尾路径。
  所以它单独计数（`按后缀匹配`），不藏在「一致」里。
- **拼接式 URL 会被压成父路径形状**，与同路径其它方法撞车（已知失真）：
  `postRequest("/member/benefit/deliveries/" + id + "/retry")` 归一化后是
  `/member/benefit/deliveries`（`/` + 拼接被截断），与同路径的 `GET` 撞形状，
  于是被报成「快照只允许 GET，前端用了 POST」——**实际后端两个方法都有**。
  修法：**改用模板字符串**（`` `/member/benefit/deliveries/${id}/retry` ``），
  归一化为 `/member/benefit/deliveries/*/retry`，能对上快照的真实路径。
  2026-12-11 已按此修 `retryMemberBenefitDelivery` 并删掉对应豁免条目。

## 7. 未归属的 24 处逐一核实（2026-12-10）

核实方法：对每组路径的**完整尾段**（不是末段单词）在 `backend/` 全库 grep 映射注解，
再判断该函数是否被 uniapp 页面 import。

### 7.1 结论

| 类别 | 数量 | 说明 |
|---|---|---|
| 被页面引用（**真坏功能**） | **4** | 用户点到就会失败 |
| 未被引用（死代码） | **20** | 已删除（见 §7.3） |
| 后端全库命中 | **0**（除 lottery） | 不是「路径写错」，是**后端没有这套接口** |

### 7.2 被页面引用：4 处真坏功能（**3 处已处置，1 处待产品**）

| 路径 | 函数 | 调用页面 | 后端 | 处置 |
|---|---|---|---|---|
| `/members/member-nocice-logs/number` | `getNoReadMessageNum` | `pages/mine/msgTips/main.vue` | 无（站内信只有 `/buyer/message/member`） | **已移除调用与角标**（角标本来就永远不出现），留注释说明待后端补计数接口 |
| `/trade/logistics/message` | `getLogisticsMessages` | `pages/mine/msgTips/packageMsg/index.vue`（命名空间导入） | 无 | **整页删除**：该页只在 `pages.json` 里注册过，全仓无任何跳转（孤儿页） |
| `/passport/login/save/biology` | `setBiolofy` | `pages/mine/set/securityCenter/faceLogin.vue`、`fingerLogin.vue` | 无 | **两页删除**：同样是孤儿页；且登录侧**从未读取** `storage.getFaceLogin()`，即使开关能开也没有任何消费方 |
| `/promotion/pointsCoupon/{id}/exchange` | `exchangePointsCoupon` | `pages/promotion/point/PointsCouponMall.vue` | 无（只有 `pointsGoods`） | **已下架**（2026-12-11）：三端前端与 api 全部删除，见 [BACKLOG.md](BACKLOG.md) §1 |

孤儿页的判定依据（不是猜的）：

| 检查 | 结果 |
|---|---|
| `git grep "packageMsg" -- apps/uniapp` | 仅 `pages.json` 两条路由，**无任何 navigateTo** |
| `git grep "securityCenter/faceLogin\|fingerLogin" -- apps/uniapp/pages` | **0 处** |
| `git grep "getFaceLogin"` | 只有 `faceLogin.vue` 自己读，**登录侧无人消费** |
| `git grep "point/pointList"` | 首页 `tpl_integral.vue:191` 有 `navigateTo` → **可达** |


### 7.3 未被引用：**20 处死代码（已删除）**

`/after-sales/apply/cancel/order`（`applyCancelOrder`）、`/goods/search/uplog`（`getGoodsListUplog`）、
`/goods/tags/{id}/goods`（`getTagGoods`）、`/goods/tags/byid/{id}`（`getPlateformTagGoods`）、
`/advertisement`（`getAdvertisement`）、`/goods/categories/{id}/children`（`getCategory`）、
`/members/comments/additional`（`AppendCommentsOrder`）、
`/passport/find-pwd/send`（`sendFindPasswordSms`）、`/passport/find-pwd/valid`（`validFindPasswordSms`）、
`/passport/find-pwd/update-password`（`changePassword`）、
`/promotion/pointsCoupon/records`（`listPointsCouponRecords`）、
`/members/security/bind/send/{type}`（`sendBindMobileSms`）、`/members/security/bind/{type}`（`bindMobile`）、
`/members/security/send`（`sendMobileSms`）、`/members/security/exchange-bind`（`validChangeMobileSms`）、
`/members/security/exchange-bind/{type}`（`changeMobile`）、`/members/security/password`（`changePassword`）、
`/members/contract/step`（`contractStep`）、`/members/contract/authentication`（`authentication`）、
`/trade/carts/rebuy/{id}`（`reBuy`）。

> `changePassword` 在 `passport.ts` 与 `safe.ts` 各有一个，都是死代码。
> `safe.ts` 的 8 个导出全部命中，删除后整文件移除。

### 7.4 这批核实暴露的检查器缺陷（已修 3 处，1 处记为边界）

| 缺陷 | 表现 | 修法 |
|---|---|---|
| query 里的拼接被当成路径段 | `/members/sign?time=` + time → 形状变成 `/members/sign/*`，判成不存在 | 字面量含 `?` 时不补段 |
| 以变量为前缀的模板被剥成残段 | `${base}/${id}/chances` → 剥掉前导动态段后成 `/chances`，判成不存在 | 以 `${` 开头的模板单独计数（当前 25 处），不参与判定 |
| **命名空间导入被当成没引用** | `import * as API_Message from "@/api/message"` + `API_Message.getLogisticsMessages()`：只匹配 `import { fn }` 时判成死代码 | 增加 `import * as X` / 默认导入 + `X.fn` 的识别 |
| 单段路径无法归属 | `/message`、`/records` 这类无法可靠推断 | 后缀匹配要求 ≥2 段，单段计入「未归属」 |

前三条会把**正确的调用**判成错误（假阳性）。如果不逐条核实就照门禁输出改代码，
会改坏本来正常的接口。**新门禁上线前必须先逐条核对它的报错。**

### 7.5 一次真实事故：误删了仍在用的接口

按「21 处死代码」清单批量删除时，`getLogisticsMessages` 被删掉了——它被
`pages/mine/msgTips/packageMsg/index.vue` 通过**命名空间导入**调用，而检查器只认
`import { fn }`，把它判成了死代码。

**是 `pnpm ui:typecheck` 拦下的**：

```
pages/mine/msgTips/packageMsg/index.vue(86,15): error TS2339:
  Property 'getLogisticsMessages' does not exist on type 'typeof import(".../api/message")'
```

处置：恢复 `message.ts`、只删其余 20 个，并给检查器补上命名空间导入识别。

两条结论：

1. **先有类型闸门，再做批量删除**——顺序反了，这次就是「删错了却没人知道」；
2. 我的删除脚本第一版用括号配对找函数体，**把后续函数一起吞了**
   （`goods.ts` 10→3、`trade.ts` 25→3），靠「删除前后导出数比对」当场发现并 `git checkout` 还原；
   第二版改用 TypeScript AST 取 `getFullStart()/getEnd()`，每个文件的导出数都精确对上预期。

### 7.6 建议处置

1. **20 处死代码**：**已删除**（7 个文件共 12 个导出 + `safe.ts` 整文件 8 个）；
2. **4 处真坏功能**：需产品决定——删入口，还是补后端接口；
3. 两类都**不阻断门禁**（未归属只报告），不会卡住日常提交。


### 7.7 处置记录（2026-12-10）

| 动作 | 文件 | 说明 |
|---|---|---|
| 删 2 个孤儿页 + 路由 | `pages/mine/msgTips/packageMsg/{index,logisticsDetail}.vue` | 物流消息／订单跟踪，后端与入口都没有 |
| 删 2 个孤儿页 + 路由 | `pages/mine/set/securityCenter/{faceLogin,fingerLogin}.vue` | 面容／指纹登录，登录侧不消费该标记 |
| 删 3 个死函数 | `api/members.ts` `api/message.ts` `api/passport.ts` | `getNoReadMessageNum` / `getLogisticsMessages` / `setBiolofy` |
| 清理活页面死请求 | `pages/mine/msgTips/main.vue` | 去掉必然 404 的角标请求，注释写明待后端补计数接口 |

**顺带触发的预算下调**：`check-file-naming.mjs` 的 uniapp 非 kebab 预算随文件删除而下调
（files 111→108、dirs 7→6）——这个闸门在「数量变少」时也会失败，要求把上限一起调低，避免预算虚高。

**已处置（2026-12-11）**：积分兑券 —— 三端前端与 api 已下架（见 [BACKLOG.md](BACKLOG.md) §1）；
恢复时按上游后端移植，接口路径与旧前端一致。


> **2026-12-11 更新（重要）**：本节「上游从未实现积分兑券」的结论**已过期**。
> 上游在最近 88 个提交中补齐了完整实现（买家与管理端接口路径与我们前端**完全一致**），
> 另有会员分层、到货通知、电子发票等新能力。详见 [UPSTREAM-SYNC.md](UPSTREAM-SYNC.md)。

## 9. 与上游 lilishop 的对照（2026-12-11）

本地三个上游仓库：`F:/yibase/mall/{lilishop, lilishop-ui, lilishop-uniapp}`（最新提交 2026-11-16 ~ 11-20）。

### 9.1 结论：这 4 处功能**上游后端也从未实现**

| 功能 | 上游后端 | 上游 buyer-ui | 上游 manager-ui | 上游 uniapp | 我们后端 | 我们前端 |
|---|---|---|---|---|---|---|
| 未读站内信角标 | 无 | 无 | 无 | **有**（`members.js:400`） | 无 | 有（已清理） |
| 物流消息 | 无 | 无 | 无 | **有**（`message.js:79`） | 无 | 有（已删页） |
| 面容/指纹登录 | 无 | 无 | 无 | **有**（`passport.js:107`） | 无 | 有（已删页） |
| 积分兑券 | **无** | **有** | **有** | **有** | 无 | 有（三端都移植过；2026-12-11 已下架） |

逐项 grep 结果（上游 `lilishop` 后端）：`member-nocice-logs` / `logistics/message` /
`save/biology` / `pointsCoupon` 全部 **0 处**；SQL 里也没有 `points_coupon` 之类的表。

**所以这不是"我们移植时弄坏了"，而是上游本来就是「前端先行、后端没做」。**

### 9.2 上游 README 与代码不一致

`lilishop-ui/README.md:175` 与 `lilishop-uniapp/README.md:175` 都写着：

> 2026-11-14 | 积分兑换优惠券 | 支持配置积分兑券活动，买家可用积分兑换优惠券并查看兑换记录。

但后端没有任何兑券接口与表。**功能记录表不能作为"已实现"的依据**——这次差点据此去排查"我们哪里改坏了"。

### 9.3 积分兑券的模型意图（上游前端定义，供将来实现参考）

管理端表单字段：`couponId`、`name`、`points(兑换积分)`、`total(总兑换数量)`、`exchanged`、
`memberLimit(每人限兑)`、`startTime`、`endTime`、`enabled`、`published`。

买家端消费字段：`couponName`、`couponType`、`couponDiscount`、`price`、`consumeThreshold`、
`effectiveDays`、`rangeDayType`、`scopeType`、`points`、`remaining`、`memberLimit`、`couponEndTime`。

管理端调用 `/promotion/pointsGoods/coupons`（列表/保存/`{id}/status`/records），
买家端调用 `/buyer/promotion/pointsCoupon`（列表/`{id}/exchange`/records）——
**两端路径命名还不一致**，真要做需要先统一。

### 9.4 检查器第四个盲区：辅助函数写法

manager / seller 的 api 层大量使用 `getRequest("/path", params)` 而不是 `request({ url })`。
首版只认后者，**整类调用被漏扫**（积分兑券的管理端 4 条就是这样漏掉的）。

已补第二种写法（`get/post/put/deleteRequest`），扫描量 **370 → 1206 处**。

补上后新暴露 **76 处未归属**，抽查全部落在 manager：`/manager/siteNavigation`、`/manager/focus`、
`/manager/page`、`/setting/setting/all`、`/goods/parameters/category/{id}`、`/promotion/pointsGoods/coupons`
等——后端要么没有控制器，要么没有对应子路径。

> 判断方法修正：**不能拿"类级+方法级拼出来的完整路径"去 grep 注解**（注解是分开写的，
> 连续字符串永远 grep 不到）。要么用 OpenAPI 快照，要么解析注解再拼。

这批 76 处已核实完毕，见 [BACKLOG.md](BACKLOG.md) §2。

### 9.5 第五个改进：应用前缀感知匹配

上一步得出的「76 处未归属」**大部分是检查器自己的问题**：manager / seller 的 api 路径
不含 baseURL 前缀（manager 是 `/manager`、seller 是 `/store`、uniapp 是 `/buyer`），
而匹配只按形状猜，于是全部落空。

改成「先查各自的 axios 配置拿前缀，再按 `前缀 + 形状` 精确匹配」：

| 指标 | 改前 | 改后 |
|---|---|---|
| 未归属 | 76 | **0** |
| 可映射 | 1100 | 1097 |
| 在用但不一致 | 被未归属掩盖 | **暴露 24 处** |

前缀来源（确定性信息，非猜测）：

| 应用 | 前缀 | 出处 |
|---|---|---|
| manager | `/manager` | `apps/manager/public/config.js` 的 `BASE.PREFIX` |
| seller | `/store` | `apps/seller/public/config.js` 的 `BASE.PREFIX` |
| uniapp | `/buyer` | `apps/uniapp/config/api.ts` 的 `api.buyer = buyerHost + "/buyer"` |
| buyer | 无（路径自带 `/buyer`） | `BASE.API_DEV.buyer` 只有域名 |

**教训**：门禁报「未归属」时，先怀疑匹配规则，再怀疑业务代码。这 76 处里约 52 处是规则问题。

### 9.6 存量基线：24 处不一致已进 allowlist

前缀修好之后暴露出 **24 处在用但不一致**（真问题），但它们是**存量**，
直接让 `ci:precheck` 变红只会逼人绕过门禁。按仓库「质量闸只拦增量」的惯例处理：

- 24 处全部写进 `scripts/api-usage-allowlist.json`，`reason` 标注所属分类与
  `docs/BACKLOG.md §2`；
- 门禁只对**新增**的不一致失败；
- **修好一条就删一条**，让豁免清单只减不增（与 `check-file-naming` 的预算同思路）。

另：`allowlist` 里的 `shape` 必须是**归一化后**的形式（无尾斜杠、`${...}` 已转 `*`），
否则与内部形状对不上，会静默不生效——本批踩过一次。

积分兑券的处置也登记在 [BACKLOG.md](BACKLOG.md) §1（2026-12-11 决定：暂不实施，三端前端已下架）。

---

## 8. 自查记录

| 检查 | 结果 |
|---|---|
| 注入漂移（把 `editPwd` 的 URL 改错） | **exit 1**，并指出文件与函数 |
| 还原后 | exit 0 |
| 首版漏扫 seller / uniapp | 已修（动态发现） |
| 首版把路由配置当接口 | 已修（只认 `request({...})`） |
| 首版前缀已知但缺失被静默跳过 | 已修（改为报问题） |
| 首版把 query 拼接当路径段 | 已修（含 `?` 不补段） |
| 首版把 `${base}` 模板剥成残段 | 已修（单独计数） |
