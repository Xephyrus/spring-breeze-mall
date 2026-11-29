# 数据库变更管理（现状 + 迁移到 Flyway 的方案）

> 更新时间：2026-11-30

## 一、现状

| 项 | 现状 |
|---|---|
| 建库 | `docker/init/mysql/lilishop.sql`（189 张表 + 种子数据，导入约 40 秒） |
| 增量变更 | 手工 SQL 补丁，按 README「增量补丁顺序」逐个人工执行（`backend/DB/*.sql`） |
| 版本记录 | **没有**。库里没有 `schema_version` 之类的表，靠文档表格 + 人记 |
| 迁移工具 | 无（pom 里没有 Flyway / Liquibase） |

### 这套机制的问题

1. **靠人记顺序**：README 里已有 11 个补丁文件，新人搭环境要照着表逐个跑，漏一个就是隐性 bug；
2. **幂等靠自觉**：有的补丁写成幂等（`INSERT ... ON DUPLICATE`），有的直接 `ALTER TABLE`，重复执行会报错；
3. **多服务竞争**：4 个 API 共用同一个库，谁先启动谁执行？现在没有答案，全靠「人工先跑 SQL」；
4. **CI 覆盖不到**：schema 变更加不进 CI，只能人工验证（本轮补索引时，我是在临时库导入种子 SQL 才验证的）。

## 二、本轮已做的（不引入工具的最小改进）

1. 新增 `backend/DB/2026-11-30-index-hot-tables.sql`：13 个热表二级索引（分类/SKU/相册/收藏/文章/菜单/消息）；
2. 同步写进 `docker/init/mysql/lilishop.sql` 末尾，**新装环境与本地库一致**；
   （已用临时库 `lilishop_verify` 完整导入验证：189 张表 + 索引齐全，40 秒）
3. README「增量补丁顺序」补第 11 项；
4. 索引生效验证：`EXPLAIN` 显示 `Covering index lookup ... using idx_goods_sku_goods_id`。

## 三、迁移到 Flyway 的方案（待执行）

### 3.1 目录与命名

```
backend/framework/src/main/resources/db/migration/
  V1__baseline.sql          # 空文件；用于把「已有库」标记为已迁移
  V2__index_hot_tables.sql  # 本轮索引（内容与 backend/DB/2026-11-30-index-hot-tables.sql 相同）
```

- 版本号 `V<n>__<snake_case描述>.sql`；**已合入的迁移文件不再修改**，只追加新版本；
- 补丁类脚本（含数据修复，如 `menu-kebab-*.sql`）改用 `R__`（repeatable）或单独 `data/` 目录，
  避免每次改文件都要求版本递增。

### 3.2 关键配置

```yaml
spring:
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true      # 已有库首次启动时建 schema_history 并标记 baseline
    baseline-version: 1            # 与 V1 对齐
    validate-on-migrate: true
    # 4 个服务共用库：只让 manager-api 执行迁移，其它服务 validate only
```

**只让一个服务执行迁移**是关键：4 个 API 同时启动时，Flyway 会抢锁（MySQL 上靠
`schema_history` 的 `SELECT ... FOR UPDATE`），虽然自带锁，但把执行者限定为 `manager-api`
（运维统一入口）最稳；其它服务设 `spring.flyway.enabled=false`，避免启动顺序问题。

### 3.3 落地步骤（建议一次做完）

1. `framework/pom.xml` 加 `flyway-core` + `flyway-mysql`（Spring Boot 4 管理版本）；
2. 建 `db/migration/V1__baseline.sql`（空）与 `V2__index_hot_tables.sql`；
3. `backend/config/application.yml` 加上述配置，`manager-api` 单独 `enabled: true`，
   buyer/im 显式 `enabled: false`；
4. 本地验证：现有库启动 manager-api → 确认 `schema_history` 出现 V1/V2 记录、索引已建；
5. **新库验证**：空库启动 → Flyway 从头建表？目前没有「建表脚本」的 Flyway 版本，
   所以新库仍然先导入 `lilishop.sql` 再让 Flyway 只做增量（这一步要写进 README 的建库流程）；
6. CI 增加一步：用 `lilishop_verify` 临时库 + `flyway migrate` 验证迁移脚本能干净执行。

> 第 5 步意味着**短期内 Flyway 只接管「增量」**，不接管「初始建库」。彻底方案是把
> `lilishop.sql` 的 DDL 拆成 V1（结构）+ V2（种子数据），但那是一次大改，需要单独排期。

### 3.4 为什么不现在就上

- 迁移工具会改变 4 个服务的启动语义（启动时可能执行 DDL），需要发布会/回滚方案配合；
- 现有 11 个补丁脚本里有数据修复类（菜单 kebab 重命名），要不要纳入 Flyway 需要有人拍板；
- 更重要的是：**先把索引这类「纯增量」用当前机制落地**（本轮已做），再迁移工具，风险最小。

## 四、临时约定（Flyway 上线前）

1. 新增 schema 变更：写 `backend/DB/YYYY-MM-DD-<内容>.sql`，**必须幂等**（`CREATE TABLE IF NOT EXISTS`、
   `INSERT ... ON DUPLICATE KEY`、索引先查 `information_schema`）；
2. 同步更新 `docker/init/mysql/lilishop.sql`，否则新装环境与老库不一致；
3. 在 README「增量补丁顺序」里追加一行（顺序号 + 文件名 + 一句话说明）；
4. 改完用临时库导入验证一次（`lilishop_verify`），不要只在开发库上试。
