# 前端接口调用漂移检查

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

### 3.2 豁免的 3 处（带理由，需产品决策）

| 前端 | 事实 | 待决 |
|---|---|---|
| `POST /buyer/passport/member/wallet/set-password` | 后端实际是 `POST /buyer/wallet/wallet/set-password`，`password` 走 query、还要 `uuid` 头 | 见 §4 |
| `GET /buyer/promotion/pointsCoupon` | **后端完全没有这组接口**（只有 `pointsGoods` 积分商品） | 删前端页签 还是 补后端 |
| `POST /buyer/promotion/pointsCoupon/{id}/exchange` | 同上 | 同上 |

积分兑券的调用链：`pages/promotion/point-mall.vue` → `mallTab === 'coupons'` → 渲染
`points-coupon-mall.vue` → 调这两个接口。**页面可达**，切到「兑券」页签必然 404，
界面显示「暂无可兑换优惠券」。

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

---

## 7. 自查记录

| 检查 | 结果 |
|---|---|
| 注入漂移（把 `editPwd` 的 URL 改错） | **exit 1**，并指出文件与函数 |
| 还原后 | exit 0 |
| 首版漏扫 seller / uniapp | 已修（动态发现） |
| 首版把路由配置当接口 | 已修（只认 `request({...})`） |
| 首版前缀已知但缺失被静默跳过 | 已修（改为报问题） |
