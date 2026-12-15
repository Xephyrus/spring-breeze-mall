# 数据库变更管理（Flyway 已接入）

> 更新时间：2026-12-03

## 一、现状

| 项 | 现状 |
|---|---|
| 建库（全量） | **Flyway V1（结构）+ V2（种子数据）**，从原 `docker/init/mysql/breeze.sql` 拆出来的。空库启动会自动建库；容器里的 `breeze.sql` 仍保留作「不走 Flyway 的兜底导入」 |
| 增量变更 | **Flyway 迁移**，`manager-api` 启动时自动执行 |
| 迁移目录 | `backend/framework/src/main/resources/db/migration/` |
| 版本记录 | 库里的 `flyway_schema_history` 表 |
| 执行者 | **只有 `manager-api`**；`buyer-api` / `im-api` 显式 `spring.flyway.enabled=false` |

### 两条路怎么分工

```
空库（新环境，什么都不导）：
  应用启动 → Flyway 发现 schema 为空 → 不 baseline → 从 V1 依次执行
             V1 建 189 张表 → V2 灌 27120 条种子数据 → V3 建索引 → V4 补设置
             （实测 8 秒建出完整库）

已有环境（docker 里导过 breeze.sql + patches 的库）：
  应用启动 → 库非空且无 schema_history → 记为 baseline v2（结构+数据都已具备）
             → 跳过 V1/V2，只补跑 V3（幂等）/ V4（幂等）
```

`baseline-on-migrate: true` + `baseline-version: 2` 是这两个场景同时成立的关键：
Flyway 只在「schema 非空」时 baseline；「空 schema」会老老实实从 V1 开始执行。

## 二、已有迁移

| 版本 | 文件 | 大小 | 内容 |
|---|---|---:|---|
| V1 | `V1__baseline_schema.sql` | 313 KB | 189 张表 + 8 条热表索引（原 dump 的 DDL，**去掉了 DROP TABLE**） |
| V2 | `V2__seed_data.sql` | 8.1 MB | 27120 条 INSERT（原 dump 的 DML） |
| V3 | `V3__index_hot_tables.sql` | 3.8 KB | 13 个热表二级索引（幂等，存量库可重放） |
| V4 | `V4__setting_defaults.sql` | 31.7 KB | 33 项 `breeze_setting` 默认值（幂等） |
| V5 | `V5__rename_pintuan_kanjia_enum.sql` | — | 枚举值 `PINTUAN`→`GROUP_BUY`、`KANJIA`→`BARGAIN`（订单/`order_item`/促销商品/流水/装修 JSON） |
| V6 | `V6__rename_pintuan_kanjia_tables.sql` | — | 4 张表去拼音（`breeze_pintuan`→`breeze_group_buy` 等） |
| V7 | `V7__rename_pintuan_kanjia_columns.sql` | — | 相关列去拼音 |
| V8 | `V8__rename_pintuan_kanjia_menu_paths.sql` | — | `breeze_menu` 的 path / front_route / front_component 前缀去拼音 |
| V9 | `V9__rename_pintuan_kanjia_menu_residuals.sql` | — | 补齐 `name` / `permission` / front_route 尾段，并覆盖 `breeze_store_menu` |
| V10 | `V10__fix_menu_front_route_residuals.sql` | — | 修 `breeze_menu.front_route` 残留 |
| V11 | `V11__create_specification_tables.sql` | — | 规格/规格值两张表 |
| V12 | `V12__rename_member_recycle_front_route.sql` | — | 会员回收站菜单前端路由改名 |
| V13 | `V13__unique_business_keys.sql` | 6.8 KB | **业务唯一键**：5 个 sn + 结算周期唯一索引，另补 5 个查询索引（幂等，见三点六节） |

> **列名踩坑（2026-12-03，V5 / V8）**：
> - V5 初版误写 `breeze_order.promotion_type`，真实列名是 `order_promotion_type`
> - V8 初版误写 `breeze_menu.component`，真实列名是 `front_component`
>
> 两者都会 `Unknown column` → `flyway_schema_history.success=0`，之后每次启动
> `Validate failed: Detected failed migration to version N`。
> **从未成功过的**迁移允许改 SQL，再删失败记录重跑：
> `DELETE FROM flyway_schema_history WHERE version IN ('5','8') AND success=0;`
> （已成功的版本仍禁止改文件，`validate-on-migrate` 会因校验和失败。）

> **V9 为什么还要一层（2026-12-03）**：V8 用 `REPLACE(..., 'promotions/pintuan', ...)` 只会改前缀，
> `promotions/pintuan/pintuan` 会变成 `promotions/group-buy/pintuan`（尾段仍拼音）；
> 且 `name` / `permission` 整列、商家端 `breeze_store_menu` 都没动。V9 做片段级替换并补 store 菜单。

V1/V2 由 `docker/init/mysql/breeze.sql` 一次性拆分而来（脚本已删除，产物手工维护）；
V3 对应原来的 `backend/DB/2026-11-30-index-hot-tables.sql`，V4 对应
`backend/DB/init-setting-defaults.sql`，两份原文件保留给「不想起服务、只想手工补库」的场景。

⚠️ V1 里**故意不含** `DROP TABLE IF EXISTS`：原 dump 每条建表前都有 DROP，
放进迁移里一旦有人在有数据的库上手工执行就是 189 张表全没。

## 三、和当初方案（2026-11-30 版）的四点修正

原方案见本文件的上一版，落地时改了四处，都是实测踩出来的：

### 0. 依赖必须是 `spring-boot-starter-flyway`，不能只引 `flyway-core`

这是最容易踩的坑，单独列在最前面：

**Spring Boot 4 把自动配置从 `spring-boot-autoconfigure` 拆成了独立模块。**
Flyway 的自动配置在 `org.springframework.boot:spring-boot-flyway` 里，
只引 `org.flywaydb:flyway-core` 时——服务**照常启动、日志里一行 Flyway 都没有、迁移静默不执行**，
不报错也不提示，非常难发现（本轮实测就卡在这里：第一次启动成功、库里却没有 `flyway_schema_history`）。

正确写法（`framework/pom.xml`）：

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-flyway</artifactId>   <!-- 含自动配置 + flyway-core -->
</dependency>
<dependency>
  <groupId>org.flywaydb</groupId>
  <artifactId>flyway-mysql</artifactId>                 <!-- MySQL 方言，不引会报 Unsupported Database -->
</dependency>
```

顺便记一笔：Spring Boot 4 的同类拆分还有 `spring-boot-jdbc`、`spring-boot-webmvc` 等，
以后加任何「自带自动配置」的中间件，都要找对应的 `spring-boot-starter-*`。

### 1. V2 必须幂等，不能照抄原补丁

原方案写的是「`V2__index_hot_tables.sql` 内容与 `backend/DB/2026-11-30-index-hot-tables.sql` 相同」。
但那个脚本自带说明是**「一次执行」设计，重复执行会报 Duplicate key name**。

而本仓库的开发库里 **13 个索引已经全建过了**（手工跑过那份脚本）。如果 V2 照抄，
存量库首次启动 `manager-api` 就会在 `ADD INDEX` 上失败，整个服务起不来。

所以 V2 改成了 `information_schema` 查重 + 动态 SQL 的写法：

```sql
DROP PROCEDURE IF EXISTS `breeze_flyway_add_index`;
CREATE PROCEDURE ... IF NOT EXISTS (SELECT 1 FROM information_schema.statistics ...) THEN 建索引
CALL breeze_flyway_add_index('breeze_category', 'idx_category_parent_id', '`parent_id`');
DROP PROCEDURE IF EXISTS `breeze_flyway_add_index`;
```

临时存储过程在迁移末尾删掉，库里不留对象。

**实测**：在索引已全部存在的 `breeze` 库上连跑 **3 次**，都成功、目标索引 13/13、无残留存储过程。

### 2. `baseline-version` 用整数，不用日期；拆库后从 1 抬到 2

原方案给的是 `baseline-version: 1`，我中途试过用日期（`20261128`，即最后一个 docker 补丁的日期），
但那样 `V1/V2/V3` 的版本号体系（整数递增）和 baseline 就对不上了，最终统一用整数。
把 `breeze.sql` 拆成 V1（结构）+ V2（种子）之后，baseline 相应抬到 **2**：已有库这两步都已经具备，直接跳过。

### 3. 配置放 `manager-api` 的 jar 里，不放 `backend/config/`

原方案写「`backend/config/application.yml` 加上述配置」。

但 `backend/config/` 是 Spring Boot 的**外部配置目录**，只在工作目录是 `backend/` 时才被加载，
而且它是可选的——部署环境不一定带这个目录。配置放那里的话，一旦目录缺失，
`manager-api` 会退回 Flyway 默认值（`baseline-on-migrate=false`），
在已有库上直接报「found non-empty schema but no schema history table」启动失败。

所以完整配置写在 `manager-api/src/main/resources/application.yml`（打进 jar，一定存在）。

## 三点五、落地验证（2026-12-02，本机 MySQL 9.7）

### 补充：V5–V9 + 本机默认地址（2026-12-03）

| 步骤 | 结果 |
|---|---|
| 各 `*-api` / `config` 基线地址 | 默认改为 `127.0.0.1`（MySQL `3306` / Redis `6379`），不再指向旧集群 |
| `pnpm dev:manager-api`（dev） | 连本机库；`Successfully applied 1 migration … now at version v9`；Tomcat `:8887` |
| 菜单残留 | `breeze_menu` / `breeze_store_menu` 拼音查询均为 0（`group-buy` / `bargain` 已对齐） |
| `pnpm dev:buyer-api` / `dev:im-api` | 均 `Started *Application`，Redis `127.0.0.1:6379`，端口 `:8888` / `:8885` |

不是「配好了就算」，是真起服务跑过的：

| 步骤 | 结果 |
|---|---|
| 起 `manager-api`（dev profile，连本机 `breeze`） | 首次：`Successfully baselined schema with version: 1` → `Migrating to "2 - index hot tables"` → `Migrating to "3 - setting defaults"` → `Successfully applied 2 migrations, now at version v3` → 应用启动成功（27 s） |
| `flyway_schema_history` 内容 | `1 / 1 / BASELINE / success=1`，`2 / 2 / SQL / success=1`，`3 / 3 / SQL / success=1` |
| 迁移效果 | 13 个目标索引 `13/13`，`breeze_setting` 40 行，临时存储过程残留 `0` |
| 二次启动 | `Current version of schema: 3` → `Schema is up to date. No migration necessary.` → 启动成功 |
| 单跑 SQL 幂等性 | V2 连跑 3 次、V3 连跑 2 次，均成功且无副作用（在索引/设置本就齐全的库上） |

已知的无害告警（写进 V2 文件注释里了）：

```
DB: PROCEDURE breeze.breeze_flyway_add_index does not exist (SQL State: 42000 - Error Code: 1305)
```

这是 MySQL 对 `DROP PROCEDURE IF EXISTS`（过程本就不存在）的正常告警，不是失败。

另外 Flyway 11 会提示 `Using MySQL 9.7 which is newer than the version Flyway has been verified with`
——也只是提示，迁移本身正常。

### 补充验证：`breeze.sql` 拆成 V1/V2（2026-12-02）

| 场景 | 操作 | 结果 |
|---|---|---|
| 全新空库 | 建空库 → 指向它启动 `manager-api` | 日志 `All configured schemas are empty; baseline operation skipped` → 依次执行 `V1 baseline schema` / `V2 seed data` / `V3 index hot tables` / `V4 setting defaults` → `Successfully applied 4 migrations, now at version v4`（**7.98 秒**）→ 应用启动成功 |
| 已有库 | 清掉 `flyway_schema_history` 后启动 | `Successfully baselined schema with version: 2` → 只跑 V3/V4 → `now at version v4` → 应用启动成功 |
| 数据一致性 | 空库建好后与「直接导入原 dump」的库逐项对比 | 表数 189 = 189；`breeze_admin_user` 1 = 1；`breeze_menu` 138 = 138；`breeze_setting` 33 = 33；13 个热表索引 13/13 |
| 幂等性 | V3、V4 各连跑 2 次 | 均成功、无副作用 |

顺带一个部署注意点：迁移文件改名后必须 **`mvn clean package`**。
只跑 `package` 时 `target/classes/db/migration` 里会残留旧版本的迁移文件
（`V1__baseline.sql` / `V2__index_hot_tables.sql` …），Flyway 会因为版本号重复而启动失败。


## 三点六、业务唯一键约束（V13，2026-12-05）

### 为什么加

2026-12-05 这轮并发审计修掉的 16 个问题里，13 个是同一个模式：**读 → 判断 → 无条件写**。
代码层已经补了条件更新 / 行锁 / 分布式锁，但根因是这些业务键在数据库层没有唯一约束——
任何漏网路径都会静默写出重复行，而且不会报错。

V13 加的是「代码本来就假定唯一」的键：

| 索引 | 表 | 含义 | 重复的后果 |
|---|---|---|---|
| `uk_order_sn` | `breeze_order` | 订单号 | `getBySn` 抛 TooManyResults；支付回调重复记账 |
| `uk_order_item_sn` | `breeze_order_item` | 子订单号 | 库存回退、评价、售后定位错乱 |
| `uk_trade_sn` | `breeze_trade` | 交易号 | 整笔交易被支付两次 |
| `uk_after_sale_sn` | `breeze_after_sale` | 售后单号 | 退款被发起两次 |
| `uk_recharge_sn` | `breeze_recharge` | 充值单号 | 余额被加两次 |
| `uk_bill_store_start` | `breeze_bill` | 店铺 + 结算周期起点 | **同一周期两张结算单 = 结算两次** |

另外补了 5 个查询索引（`breeze_member_coupon_sign`、`breeze_member_evaluation`、`breeze_after_sale`、`breeze_recharge`），
都是「先查后写」里高频、但表上没有二级索引的过滤条件。

### 上线前必须做的一件事

迁移**遇到重复数据会失败**（`SIGNAL SQLSTATE '45000'`，报错信息带表名与重复组数）。
这是有意的：业务键重复说明数据已经错了，索引加不上去。发布前先在目标库跑只读审计：

```bash
mysql -u<user> -p --default-character-set=utf8mb4 --table <DB> \
  < backend/DB/2026-12-05-unique-business-keys-audit.sql
```

第一条汇总查询的 `dup_groups` **必须全部为 0** 才能发布。不为 0 时：

1. 跑脚本里对应的「定位重复行」查询，看清是谁、什么时候写进来的；
2. 按业务含义合并/作废（订单、结算单、售后都有关联流水，**不要**直接删）；
3. 重跑审计直到全 0，再启动应用。

### 迁移失败了怎么恢复

Flyway 会在 `flyway_schema_history` 留一条 `success=0` 的记录，之后每次启动都会
`Validate failed: Detected failed migration to version 13`。清理完数据后：

```sql
DELETE FROM flyway_schema_history WHERE version = '13' AND success = 0;
```

再重启即可（V13 是幂等的：已建好的索引不会重复创建，已通过的检查不会重跑建索引）。

### 数据模型缺口已补：V14 给评价表加子订单维度

`breeze_member_evaluation` 原来只有 `order_no`（订单号），而评价的唯一单位是「子订单」。
V14 补上 `order_item_sn` 列并加唯一索引：

| 步骤 | 说明 |
|---|---|
| 加列 | `order_item_sn varchar(255) NULL`，历史行允许为空 |
| 回填 | 按 `order_no + goods_id + sku_id` 反查 `breeze_order_item`，**只有能唯一定位到一个子订单时才回填**；同订单同商品同规格对应多个子订单时留空，不猜 |
| 唯一索引 | `uk_member_evaluation_order_item_sn`（唯一索引允许多个 NULL，历史空值不会互相冲突） |

代码侧同步：`MemberEvaluation` 增加 `orderItemSn` 字段，构造时显式从 DTO 赋值；
`addMemberEvaluation` 捕获 `DuplicateKeyException` 转成「已评价」，
`comment_status` 条件更新仍是第一道闸。

**历史重复评价**：如果同一子订单已经被评价多次（第五节那个并发问题可能留下的数据），
唯一索引加不上去，V14 会报「唯一索引创建失败：breeze_member_evaluation 有 N 组重复数据」。
先跑 `backend/DB/2026-12-05-unique-business-keys-audit.sql` 的 **2.7** 查询定位，
人工确认保留哪一条后再重跑。

> **MESSAGE_TEXT 长度坑（2026-12-05）**：MySQL 的 `SIGNAL ... SET MESSAGE_TEXT` 上限是
> **128 字符**，超了会报 `Data too long for condition item 'MESSAGE_TEXT'`，错误信息完全
> 看不出是重复数据导致的。V13/V14 初版消息都超了，已一起改短。
> 如果某个环境已经把旧版 V13 跑过（校验和因此变化），启动会报 checksum mismatch，
> 执行 `flyway repair`（或删掉 `flyway_schema_history` 里 version=13 的记录后重跑）即可。


## 四、新增一次 schema 变更怎么做

1. 在 `backend/framework/src/main/resources/db/migration/` 新建 `V<下一个整数>__<snake_case 描述>.sql`；
2. **已合入的迁移文件不再修改**（`validate-on-migrate: true` 会校验校验和，改了启动就失败）；
3. 迁移必须对「表/列/索引已存在」和「不存在」两种状态都安全——
   因为存量库可能已手工执行过等价 SQL；
4. 启动一次 `manager-api`，确认 `flyway_schema_history` 里出现该版本且 `success=1`；
5. 不要自动把 Flyway 迁移复制到 `docker/init/mysql/patches/`：历史补丁已停止自动执行
   （2026-12-15 对账，见 [`PATCH-RECONCILIATION.md`](PATCH-RECONCILIATION.md)）。
   如果确实是存量库手工修复，请放 `backend/DB/YYYY-MM-DD-*.sql`（幂等）并在文档说明。

### 常用校验 SQL

```sql
-- 迁移历史
SELECT installed_rank, version, description, success, installed_on
FROM flyway_schema_history ORDER BY installed_rank;

-- 找「成功但没记录」的异常
SELECT * FROM flyway_schema_history WHERE success = 0;
```

## 五、历史遗留项与现行结论（2026-12-15）

| 事项 | 为什么不做 |
|---|---|
| 24 个 docker 历史补丁的最终效果 | ✅ 2026-12-15 已对账：当前 `breeze.sql` + V1–V22 已包含，两条路径 193 张业务表 schema 一致。`999_apply_patches.sh` 不再执行补丁（历史分布补丁在基表不存在时报 1146），详见 [`PATCH-RECONCILIATION.md`](PATCH-RECONCILIATION.md) |
| 菜单 kebab 那 7 个数据修复 | ✅ 已由 V22 覆盖（热表索引由 V3 覆盖）；`patches/` 仅保留为存量库手工参考 |
| CI 里跑 `flyway migrate` | ✅ 已加 `DatabaseBootstrapAcceptanceTest`（Testcontainers 空库 V1–V22）并在 `.github/workflows/backend.yml` 执行；本地也可用空库 JDBC URL 跑 |

## 六、临时约定（Flyway 之外的手工脚本）

1. 一次性修库脚本仍可放 `backend/DB/YYYY-MM-DD-<内容>.sql`，**必须幂等**；
2. 不要再用这类脚本改结构——结构变更走 Flyway 迁移；
3. 数据修复类脚本（如菜单 kebab）可以继续手工执行，执行完在 README 的补丁表里标状态。

### 只读审计脚本（发布前/出问题时跑）

| 脚本 | 用途 | 什么时候跑 |
|---|---|---|
| `backend/DB/2026-12-05-unique-business-keys-audit.sql` | 业务唯一键重复检测 + 索引自检 | **每次发布前**（`dup_groups` 必须全 0） |
| `backend/DB/2026-12-06-money-consistency-audit.sql` | 资金一致性：已支付无流水、超退、负余额、礼品卡越界、退款与售后状态不同步 | 发布前、对账、资金投诉排查 |

两个脚本都只读，返回空结果集表示没有问题。

### 迁移守门（CI）

`backend/scripts/check-db-migrations.mjs` 已接入 `pnpm ci:precheck`，检查：

1. 文件名 `V<整数>__<snake_case>.sql`、版本号唯一；
2. 禁止 `DROP TABLE` / `DROP DATABASE` / `TRUNCATE`；
3. `SIGNAL ... MESSAGE_TEXT` 静态字面量不超过 128 字符（MySQL 硬上限，超了会报
   `Data too long for condition item 'MESSAGE_TEXT'`，真实原因完全看不出来）；
4. **V13 起**：`ADD INDEX` / `ADD COLUMN` 必须查 `information_schema`（迁移要能重放）；
5. **V13 起**：新建表必须带 `UNIQUE KEY`（业务唯一键是并发问题的根防线）；
6. 文件非空、以换行结尾。

V1–V12 是历史档案（已执行、不可改），所以 4/5 只对新增迁移生效。

### 生产升级清单（含 Redis）

迁移只管数据库；下面这些是「只改代码/只改缓存」时容易漏的步骤，按顺序做：

1. **备份**：`mysqldump` 全库 + Redis `BGSAVE`（或云厂商快照）。
2. **跑两份只读审计**（见上一节），有重复业务键先清理，否则 V13/V14 会 fail-fast。
3. **处理 Redis 里的旧缓存**。2026-12-05 的教训：迁移前 fastjson 写入的缓存带 `@type`、
   且可能没有 TTL（`{ONLINE_MEMBER}_` 就是），升级后读不出来会让定时任务持续报错。
   现在序列化器已做兼容（`@type` 归一成 `@class`，读不出类型按未命中处理），
   但**主动清理**更稳：
   ```bash
   # 找出没有 TTL 的旧 key（这些最可能是历史遗留）
   redis-cli --scan --pattern '*' | while read k; do
     [ "$(redis-cli ttl "$k")" = "-1" ] && echo "$k"
   done
   ```
   - **只删缓存语义的 key**（如 `{ONLINE_MEMBER}_`、`{setting}::*`、各类列表缓存）——
     它们都能从库里重建；
   - **不要随手删 `{ACCESS_TOKEN...}` / `{REFRESH_TOKEN...}`**：那等于把所有人踢下线，
     确实要清会话再删；
   - 升级窗口内清空整个 Redis 也是安全的（缓存可丢、会话重建），但要在维护窗口做。
4. **部署新版本**，确认启动日志里 `Successfully applied N migrations` 或
   `Schema is up to date`。
5. **跑一次 `pnpm regression`**（本机/预发）：它会起三套服务、做冒烟断言、
   观察 120 秒日志，能覆盖「服务起不来 / 定时任务报错 / 鉴权链失效」这类只有运行时才暴露的问题。
6. 生产观察：`ERROR` 日志、定时任务执行状态（`breeze_timed_task.last_exec_status`）、
   资金一致性审计脚本再跑一遍。
