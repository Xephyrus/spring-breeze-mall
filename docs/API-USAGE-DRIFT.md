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
只有点到那个按钮才会 404/405。这类问题在类型检查与单元测试里都看不见。

---

## 2. 它怎么判定

1. 从前端 `apps/*/src` 里抓 `url: "..."` 字面量，取同一 `request({...})` 里的 `method: Method.X`；
2. 路径归一化成「形状」：`${id}`、`+ 拼接`、快照的 `{param}` 统一压成 `*`；
   - 拼接符在字面量之外（`` `/a/b/` + token ``）也能识别，会补一个动态段；
   - **快照的静态段可以匹配前端的动态段**（前端常把常量写进模板，如 `add/GOODS/${id}`）；
3. 按首段选择快照（`manager` / `buyer` / `im` / `store`→`manager-store`）；
4. 分类：
   - **在用**：该 api 函数被别的文件 `import` 过 → 不一致就**失败**；
   - **只定义**：没人 import → 只提示「可清理」，默认不失败（`--strict` 才失败）。

### 为什么用「import」而不是「函数名出现次数」
页面里经常有同名本地函数（例如 `account-safe.vue` 自己写了一个空的 `getPwdStatus()`），
按名字数会把已废弃的 api 误判成「在用」。按 import 判定与重名无关。

---

## 3. 当前结果（2026-12-10）

```
扫描 835 个前端文件，提取 379 处接口调用
✓ 与快照一致 154 处
· 已在 allowlist 中豁免 1 处
· 只定义、未被引用 7 处（可清理）
```

### 3.1 在用但不一致（1 处，已豁免）

| 前端 | 实际后端 | 状态 |
|---|---|---|
| `POST /buyer/passport/member/wallet/set-password`（`api/account.ts` 的 `setPwd`） | `POST /buyer/wallet/wallet/set-password`，且 `password` 走 **query**、还需 `uuid` 头 | 见 §4 |

调用点：`apps/buyer/src/pages/home/member-center/modify-pwd.vue` 的 `setPassword()`。
现状是**点了没反应**——路径不存在，`res.message` 不会是 `success`，页面静默无提示。

### 3.2 只定义、未被引用（7 处，可清理）

| 路径 | 文件 | 问题 |
|---|---|---|
| `GET /buyer/passport/member/wallet/check` | `api/account.ts` `getPwdStatus` | 后端无此路径（页面里只剩注释掉的调用） |
| `GET /buyer/passport/member/wallet/update-password/ordinary` | `api/account.ts` `setUpdatePwdOrdinary` | 后端无此路径 |
| `GET /buyer/trade/carts/shippingMethod` | `api/cart.ts` `shippingMethod` | 后端只有 **PUT**；同文件已有正确的 `setShipMethod`（PUT） |
| `GET /buyer/promotion/pointsCoupon` | `api/points-coupon.ts` | 后端无此路径 |
| `POST /buyer/promotion/pointsCoupon/${id}/exchange` | `api/points-coupon.ts` | 后端无此路径 |
| `GET /buyer/promotion/pointsCoupon/records` | `api/points-coupon.ts` | 后端无此路径 |
| `GET /buyer/promotion/giftCardCash/memberCard/available` | `api/promotion.ts` | 后端无此路径 |

这些是**历史遗留的废弃函数**，没人 import，所以不会触发线上故障；
但它们是「看起来能用其实不能用」的陷阱（下一个人照着抄就会中招），建议清掉。

---

## 4. 为什么 `setPwd` 没在本批修

顺着这条线查下去发现服务端**从不校验钱包密码**：

| 事实 | 证据 |
|---|---|
| 设置密码 | `MemberWalletServiceImpl.setMemberWalletPassword` → `BCryptPasswordEncoder.encode` |
| 是否存在密码 | `checkPassword()` 只判断 `walletPassword` 非空 |
| **校验密码** | 全仓 **无** `BCrypt.matches` 针对 `walletPassword` 的调用；`walletPassword` 只出现在实体与短信模板字段里 |

也就是说，支付密码目前是「设置完就存着，没人比对」。
只改前端 URL 会让「点击有反应、提示设置成功」，但**功能仍然没有闭环**，
反而掩盖真实缺口。这需要与产品确认：

1. 支付密码是否需要在余额支付时校验？如果要，后端得补 `matches` 调用；
2. 前端提交的是 `md5(密码)`，后端 `BCrypt.encode` 会再包一层——
   将来校验必须固定为「BCrypt 比对 md5」，否则历史数据无法验证；
3. 若确认该功能已废弃，则前端这一整块（`account.ts` 的三个密码函数 + 页面入口）应一起删。

在上述任一决定落地前，先把它挂在 `api-usage-allowlist.json` 里**带理由豁免**，
既不让门禁长期红着，也不让它悄悄消失。

---

## 5. 修法

| 情况 | 做法 |
|---|---|
| 后端改了路由/方法 | 同步前端 URL 与方法 |
| 确认是废弃函数 | 删掉函数与其调用点 |
| 需要保留（如跨版本兼容） | 写进 `scripts/api-usage-allowlist.json`，`reason` 必须写清为什么 |

豁免条目的 `file` 用仓库相对路径（正斜杠），`shape` 用脚本输出的形状串。

---

## 6. 已知边界

本脚本**不做**这些判断，别指望它替代人工：

- 参数名/参数位置（query vs body）是否匹配——`setPwd` 正是栽在这里；
- 请求/响应 DTO 字段是否对得上（类型层由 `gen-api-contracts` 的生成物覆盖，
  但前端手写 interface 不在此列）；
- 拼接出来的动态段到底传的是什么（只当成一个 `*`）。

参数位置这一条值得单独做，但要先有稳定的「前端传参风格」约定，否则误报率会很高。
