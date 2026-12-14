# 拼音命名清除：后端 + 数据库 + 前端联合改造计划

> 状态：**已全部执行完成（2026-12）**。
>
> | 切片 | 内容 | 提交 |
> |---|---|---|
> | 3 | 40 个 Java 类名 + 包目录 | `2b2f583` |
> | 1 | 3 个枚举值 + V5（订单表 + 装修页 JSON） | `808c0be` |
> | 2 | 4 张表 + V6 | `dd4b789` |
> | 4 | 列名 / 字段名 / 接口 URL（无兼容别名） | `f3cdb05` |
> | 5 | 菜单与前端路由 + V8 | `05d415e` |
> | 1 收尾 | `CART_PINTUAN_*` 这类长标识符内的常量 | `a950193` |
> | 6 | 拼音闸门 `check-pinyin-naming.mjs` + 术语表 | `9699d53` |
>
> 终态：后端（排除 `db/migration` 历史）与五端前端的拼音残留**均为 0**，
> 闸门已接入 `ci:precheck`（36 项）。
>
> **本机库已跑通 V5–V9（2026-12-03）**：`flyway_schema_history` 到 v9；
> `breeze_menu` / `breeze_store_menu` 拼音残留查询为 0。途中修了两处列名错误：
> V5 用 `breeze_order.order_promotion_type`（不是 `promotion_type`）；
> V8 用 `breeze_menu.front_component`（不是 `component`）。
> V8 成功后 `front_route` 尾段、`name`/`permission`、以及整张 `breeze_store_menu` 仍有拼音，
> 由 `V9__rename_pintuan_kanjia_menu_residuals.sql` 处理。
> 详见 [`backend/DB/MIGRATIONS.md`](../backend/DB/MIGRATIONS.md)。
>
> 前端的标识符改名（`pintuan` → `groupBuy` 等）另见 `6bff790`、`fcceb41`、`1bd4d26`。

---

## 一、为什么不能只改前端

前端剩下的 205 处拼音，每一条都是**外部契约**：

| 类型 | 例子 | 只改前端的后果 |
|---|---|---|
| 接口 URL | `/promotion/pintuan`、`/promotion/kanJiaGoods` | 404 |
| 请求/响应字段 | `pintuanId`、`kanjiaSettlementPrice`、`kanJiaActivityId` | 字段对不上，静默变空 |
| 枚举值 | `"PINTUAN"`、`"KANJIA"` | 订单类型、装修页 type、购物车 way 全部失效 |
| 菜单/路由 | `promotions/manager-pintuan`（DB `breeze_menu.front_route`） | 菜单点开空白页 |

所以必须**数据层先动、代码层跟上、前端最后**，且每一步都要能独立回滚。

## 二、当前范围（实测）

### 后端
| 模块 | 处数 |
|---|---:|
| framework | 830 |
| manager-api | 145 |
| buyer-api | 66 |
| DB / config | 5 |

- **40 个 Java 类**文件名含拼音（`Pintuan`、`KanjiaActivity` 系列）
- 接口：`/manager/promotion/pintuan`、`/manager/promotion/kanJiaGoods`、
  `/buyer/promotion/pintuan`、`/buyer/promotion/kanjiaGoods`、`/store/promotion/pintuan`

### 数据库
| 对象 | 拼音 |
|---|---|
| 表 | `breeze_pintuan`、`breeze_kanjia_activity`、`breeze_kanjia_activity_goods`、`breeze_kanjia_activity_log` |
| 列 | `pintuan_rule`、`kanjia_price`、`kanjia_activity_id`、`kanjia_activity_goods_id`、`kanjia_member_id/name/face`、`kanjia_settlement_price`、`kanjia_refund_settlement_price` |
| 数据值 | `order.promotion_type` 里的 `PINTUAN` / `KANJIA`；`breeze_menu.front_route` 里的 `promotions/manager-pintuan` 等 |
| 枚举存储 | `breeze_kanjia_activity.status` 等字段存的是与 Java 枚举同名的字符串 |

### 前端（剩余）
| 端 | 处数 | 构成 |
|---|---:|---|
| manager | 64 | URL、`pintuanRule`、`kanjiaSettlementPrice`、`"PINTUAN"/"KANJIA"`、菜单 key |
| seller | 42 | 同上 |
| uniapp | 93 | URL、`kanJiaActivityId`、`pintuanMemberVOS`、枚举值 |
| buyer | 6 | 枚举值 `"KANJIA"` |
| im | 0 | — |

## 三、目标命名

| 中文 | 现状（三种拼法混用） | 目标 |
|---|---|---|
| 拼团 | `pintuan` / `PinTuan` / `PINTUAN` | `groupBuy` / `GroupBuy` / `GROUP_BUY`（kebab：`group-buy`；表：`group_buy`） |
| 砍价 | `kanjia` / `kanJia` / `KANJIA` | `bargain` / `Bargain` / `BARGAIN`（kebab：`bargain`；表：`bargain`） |

> 为什么不是 "team purchase" / "haggle"：`group buy`、`bargain` 是跨境电商（AliExpress、
> Pinduoduo 英文版）的既有术语，与 `seckill` / `coupon` / `full-discount` 这套现有词汇同源。

## 四、分六个可独立交付的切片

**顺序原则：数据层 → 领域层 → 接口层 → 前端 → 文档。每片结束必须全绿。**

### 切片 1：枚举值（DB 数据 + Java 枚举）
- Flyway 新迁移：`UPDATE` 存量数据
  - `order.promotion_type`、`breeze_kanjia_activity.*` 状态里的 `PINTUAN`/`KANJIA` 值
- Java：`PintuanEnum` / `KanJiaStatusEnum` 常量 `PINTUAN`→`GROUP_BUY`、`KANJIA`→`BARGAIN`
- **兼容**：反序列化用 `@JsonAlias` 接旧值；读取 DB 时对旧值做一次映射（读兼容、写新值）
- 验收：`./mvnw -o test`；起服务后旧订单详情页仍能显示类型

### 切片 2：表与列（DB schema）
- Flyway：`RENAME TABLE breeze_pintuan TO breeze_group_buy` 等 4 张表 + 9 个列
- Java 实体：`@TableName`、`@TableField`、`LambdaQueryWrapper` 字段引用
- 实体类字段可以改成 `groupBuyRule` 等（此时 JSON 输出会变 → 用 `@JsonProperty` 暂时保持旧名，
  或在切片 4 一起放开）
- 验收：`./mvnw -o test` + 手工起服务跑一次拼团/砍价列表

### 切片 3：Java 类名（40 个文件）
- `Pintuan*` → `GroupBuy*`、`Kanjia*/KanJia*` → `Bargain*`（含 `OrderPintuanSupport`）
- 只改类名与引用，不动字段名与 URL（所以编译通过即安全）
- 验收：`./mvnw -o test` 全绿（这一步纯机械，编译即证明）

### 切片 4：字段名 + 接口 URL
- 字段：`pintuanId`→`groupBuyId`、`pintuanRule`→`groupBuyRule`、`kanjiaPrice`→`bargainPrice`、
  `kanjiaSettlementPrice`→`bargainSettlementPrice` 等
- URL：`/promotion/pintuan`→`/promotion/group-buy`、`/promotion/kanJiaGoods`→`/promotion/bargain-goods`
- **兼容策略**：URL 保留旧路径别名一个版本（`@RequestMapping({"/group-buy", "/pintuan"})`），
  JSON 字段用 `@JsonAlias` 接旧名；前端与 uniapp 同批改
- 验收：后端测试 + 四端 typecheck/build + uniapp eslint

### 切片 5：菜单与路由
- Flyway：`breeze_menu` 的 `path` / `front_route` / `component` 改新路径（参照已有 `menu-kebab-names.sql` 的做法）
- 前端：`manager/router/router.ts` 的 path/name、`libs/lazy-loading.ts` 的 `VIEW_ALIASES` key
- 验收：菜单逐个点开（装修页、拼团、砍价 3 个入口）

### 切片 6：文档与闸门
- 新增 `scripts/check-pinyin-naming.mjs`：按术语表扫描（`pintuan|kanjia|kanJia`），
  白名单只放「兼容别名」与历史迁移脚本；基线只降不升，接入 `ci:precheck`
- `docs/naming-convention.md` 增加术语表一节（中英对照），避免下次又出现第三种拼法

## 五、风险与回滚

| 风险 | 控制 |
|---|---|
| 存量数据里的枚举值改漏 | 迁移脚本用 `WHERE` 精确匹配 + 迁移后 `SELECT COUNT(*)` 校验；先备份 `breeze_order`、`breeze_kanjia_activity` |
| 老客户端（未更新的 uniapp / 浏览器缓存）打旧 URL | 切片 4 保留旧 URL 别名与 `@JsonAlias`，观察一个版本再删 |
| 菜单改路径后用户书签失效 | 保留旧路径 301/别名映射，或接受（内网后台，影响面小） |
| 一次改太多导致无法定位问题 | 六片各自独立提交，每片都能单独 revert |
| 表改名后备份/报表脚本、`V1__baseline_schema.sql` 与新迁移不一致 | 新迁移只做增量；`V1` 不改（Flyway 校验和历史一致），基线重建时另起 `V*.sql` |

## 六、工作量与建议

| 切片 | 预估改动 | 说明 |
|---|---|---|
| 1 枚举 | ~150 处 | 最敏感（存量数据） |
| 2 表/列 | ~400 处 + 1 迁移 | 机械但面广 |
| 3 类名 | 40 个文件 + ~300 引用 | 纯机械，编译兜底 |
| 4 字段/URL | ~400 处前后端 + 兼容层 | 前后端必须同批上线 |
| 5 菜单 | ~20 处 DB + 6 处前端 | 需人工点菜单 |
| 6 文档/闸门 | 新增 1 脚本 + 1 节文档 | 防回潮 |

**建议按切片推进，每片一个提交、一次 `./mvnw -o test` + `corepack pnpm ci:precheck`。**
不要合并成一次大提交 —— 出问题时无法定位是数据、实体、还是接口层。
