# Docker 历史补丁与 Flyway 对账（2026-12-15）

## 结论

`docker/init/mysql/patches/` 的 24 个 SQL 都是历史升级补丁，其**最终结构/种子效果
已包含在当前 `breeze.sql` 与 Flyway V1–V22 中**。这些补丁不再在新库初始化时自动执行。

直接继续自动执行会破坏全新 compose 初始化：`docker/init/mysql/999_apply_patches.sh`
按文件名排序先于 `breeze.sql` 执行，而 `2026-07-23-distribution-v2.sql` 第 39 行
`ALTER TABLE breeze_distribution` 没有基表不存在保护；在空库上实测报：

```text
ERROR 1146 (42S02) at line 39: Table 'breeze_recon_docker.breeze_distribution' doesn't exist
```

因此 `999_apply_patches.sh` 已改为只打印一条说明并退出；补丁文件原样保留，供存量库
手工参考。新环境统一由 Flyway 接管。

## 两条初始化路径的实测

环境：本机 MySQL 9.7 + Flyway 12.11.0；迁移源为 `backend/framework/src/main/resources/db/migration`。

| 路径 | 步骤 | 结果 |
|---|---|---|
| 全新空库（推荐） | Flyway V1–V22 | 应用 22 个迁移；193 张 `breeze_*` 表 + `flyway_schema_history` |
| 手工导入 `breeze.sql` | 先把 `docker/init/mysql/breeze.sql` 导入空库（189 张业务表，已是当前基线）；启动时 Flyway baseline V2，再补跑 V3–V22 | 应用 20 个迁移（不含 baseline）；最终 193 张业务表 + history |

对账结果：

1. 两条路径的 `mysqldump --no-data --compact --skip-comments --skip-dump-date`（去掉
   `AUTO_INCREMENT=N` 等非结构性差异后）内容**逐字节相同**，SHA-256 均为
   `74FB9BEB0C7296C9AB7C0F538B3B9BE808C255333C01E77E763C1906C72E7479`。
2. 对 193 张业务表逐一 `CHECKSUM TABLE`：**189 张完全一致**；只有以下 4 张不同，
   且行数都相同：
   - `breeze_notice_message`（11 行）
   - `breeze_timed_task`（23 行）
   - `breeze_verification_source`（6 行）
   - `breeze_wechat_mp_message`（7 行）
3. 对上述 4 张表逐行导出并比较：把 `'YYYY-MM-DD HH:MM:SS[.ffffff]'` 时间戳字面量替换为
   占位符后，行集合完全一致。差异只是两批迁移的执行时刻写进审计时间列（`create_time` /
   `update_time`），不是业务数据缺失。

由此确认：不需要再把 24 个历史 SQL 逐个搬进 Flyway，也不能在 dump 之后补跑它们
（当前 dump 已含这些列/表，再跑会因列已存在失败）。`patches/` 只作为旧库手工升级资料。

## 现有自动化

- `.github/workflows/backend.yml` 的 `Database migration acceptance (fresh Flyway + legacy baseline)`
  一步运行两个迁移测试类：`DatabaseBootstrapAcceptanceTest` 通过 JDBC URL 在 MySQL service
  上自动创建独立 `breeze_fresh_acceptance` 空库，验证 V1–V22、表数、seed 与品牌化数据；
  `LegacyDumpMigrationAcceptanceTest` 用空 `breeze` 库导入 `breeze.sql`，验证 Flyway
  baseline V2 后只补跑 20 个迁移，再用与空库路径相同的 schema/种子/菜单断言收口。
  随后 `CoreOrderPersistenceIntegrationTest` 与 `StockPersistenceIntegrationTest` 在这个
  V22 库上执行；CI 不再为全新路径额外启动 Testcontainers 容器（未设置 JDBC URL 时测试
  仍保留 Testcontainers 回退）。
- `docker/init/mysql-patches.contract.test.mjs` 的第一条契约测试已更新，守卫
  `999_apply_patches.sh` 不应再出现执行补丁的循环。

## 复跑提示

复跑时各自使用**独立空库**（不要把已含补丁的 `breeze.sql` 当成空库）：

- 空库：直接对空库运行 Flyway `migrate`；
- 手工基线路径：先把 `breeze.sql` 导入空库，再使用 `baselineOnMigrate=true`、
  `baselineVersion=2`、`placeholderReplacement=false` 运行 Flyway `migrate`；
- 最后分别导出两个库的无数据 DDL 并比较，再对 `information_schema.tables` 中的
  `breeze_*` 表做 `CHECKSUM TABLE`，对不一致的表按行比较并检查是否只有审计时间戳。
