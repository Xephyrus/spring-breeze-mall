# V17 迁移核查清单（生产 / 预发）

对象：`backend/framework/src/main/resources/db/migration/V17__order_deliver_status_not_null.sql`
配套：[order-status-transitions.md](order-status-transitions.md) §八（双来源评估）、§8.5（盘点 SQL）

---

## 0. 这份清单解决什么

V17 只做两件事，**不改值域、不合并 `order_status`**：

1. 把 `breeze_order.deliver_status IS NULL` 的行回填（按 `order_status` 推导，其余给 `UNDELIVERED`）；
2. 把该列改成 `NOT NULL DEFAULT 'UNDELIVERED'`。

动机是一个已经在线上表现的缺陷：`deliver_status` 为 NULL 时
`OrderDetailVO.getDeliverStatusValue()` 返回空串、`AllowOperation` 判定全部为 false，
**商家看不到「发货 / 改收件人」按钮**。

这条清单的目的：在预发与生产各跑一遍，用**只读 SQL** 确认迁移「该改的改了、不该动的没动」，
并在出问题时能判断是回填错了、还是 ALTER 有问题。

### 0.1 清单本身的核对结果（2026-12-10，只读源码）

清单里的 SQL 与 V1 baseline 逐项对齐过，避免生产窗口里因为"列名不对"白跑一趟：

| 核对项 | 结果 |
|---|---|
| `breeze_order` 列数 | 58 |
| 清单引用的 8 个列（`id`/`sn`/`delete_flag`/`order_status`/`deliver_status`/`order_type`/`delivery_method`/`create_time`） | **全部存在** |
| `deliver_status` 在该表中出现次数 | 1（无同名列冲突） |
| 表默认字符集 / 校对集 | `utf8mb3` / `utf8mb3_general_ci` —— 与 V17 的 ALTER 一致 |
| 行格式 | `ROW_FORMAT = DYNAMIC` |
| 表索引 | 3 个（主键 + `delete_flag/create_time` + `order_status/delete_flag/sn`），**没有任何索引引用 `deliver_status`** |

**最后一条的意义**：既然没有索引依赖该列，ALTER 只需重建表数据、不涉及二级索引重建，
耗时与磁盘估算可以按「表大小」而不是「表大小 + 索引大小」来算。
不过**生产实际索引可能已与 baseline 不同**（线上加过索引是常态），
所以 A2 之后建议补一条：

```sql
SHOW INDEX FROM breeze_order WHERE Column_name = 'deliver_status';
```

返回非空 → 说明生产有 baseline 之外的索引依赖该列，重建成本要相应上调。

---

## 1. 执行前提

| 项 | 要求 |
|---|---|
| 账号 | **只读账号**跑第 3、6 节；写操作只给迁移执行者 |
| 环境顺序 | 先在**预发**完整走一遍（第 2、3、4、6 节），再生产 |
| 备份 | 迁移前对 `breeze_order` 做逻辑备份（至少 `sn` + 两列），见 A6 |
| 时间点 | 记录「迁移开始 / 结束」时间，第 6 节要用 |

> **回填不可逆**：`UPDATE` 之后无法区分「这一行原本是 NULL」还是「本来就是 `UNDELIVERED`」。
> 所以 **A6 必须在执行前跑**，把 NULL 行的 `sn` 落盘，否则回滚时恢复不了原状。

---

## 2. 阶段 A：迁移前基线（只读，务必执行并保存结果）

### A1. 表规模（决定窗口与是否需要分批）

```sql
SELECT COUNT(*) AS total_rows FROM breeze_order;
SELECT COUNT(*) AS live_rows FROM breeze_order WHERE delete_flag = 0;
```

### A2. 列当前定义（**字符集必须核对**）

```sql
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT,
       CHARACTER_SET_NAME, COLLATION_NAME
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'breeze_order'
  AND COLUMN_NAME = 'deliver_status';
```

**判定**：

- 期望 `IS_NULLABLE = YES`、`COLUMN_DEFAULT = NULL`、`CHARACTER_SET_NAME = utf8mb3`、
  `COLLATION_NAME = utf8mb3_general_ci`；
- **若字符集或校对集不是 `utf8mb3 / utf8mb3_general_ci` → 先停下**。
  V17 的 `ALTER` 硬编码了 `CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci`，
  与当前不一致时会**顺带把列字符集/校对集改掉**，进而影响该列上的索引与 JOIN 的 collation。
  这种情况要先把 V17 改成与生产一致（或不写字符集），再执行。

### A3. NULL 行数（回填的影响面）

```sql
SELECT SUM(deliver_status IS NULL) AS null_cnt, COUNT(*) AS total
FROM breeze_order WHERE delete_flag = 0;
```

**判定**：

- `null_cnt = 0` → 回填是空操作，风险只剩 ALTER 本身；
- `null_cnt` 较大（经验阈值：**> 10 万**）→ 建议把回填改成**分批**执行（见 §5 说明），
  避免一个长事务撑大 undo 并阻塞。

### A4. 两列组合分布（看清有多少虚拟单顶着「未发货」）

```sql
SELECT order_status, deliver_status, COUNT(*) AS cnt
FROM breeze_order
WHERE delete_flag = 0
GROUP BY order_status, deliver_status
ORDER BY cnt DESC;
```

**保存这份结果**：第 6 节 D4 要拿它做 diff。

### A5. 真正的不一致明细（决定"现状是巧合还是已经错了"）

```sql
SELECT COUNT(*) AS inconsistent_cnt
FROM breeze_order
WHERE delete_flag = 0
  AND (
        (order_status IN ('UNDELIVERED','PARTS_DELIVERED','DELIVERED')
         AND (deliver_status IS NULL OR deliver_status <> order_status))
     OR (order_status NOT IN ('UNDELIVERED','PARTS_DELIVERED','DELIVERED')
         AND deliver_status IN ('PARTS_DELIVERED','DELIVERED'))
      );
```

**判定**：

- `0` → 现状是「靠初始化值巧合一致」，V17 只是把巧合变成约束；
- `> 0` → 这些行在迁移后**仍会保持不一致**（V17 只填补 NULL，不纠正已有的错值）。
  需要单独决定是否清理，**不要**顺手在 V17 里改，否则迁移变成不可预期的数据订正。

### A6. 落盘 NULL 行的 `sn`（回滚依据，**必须做**）

```sql
-- 导出为文件保存，不要只看计数
SELECT sn, order_type, delivery_method, order_status
FROM breeze_order
WHERE deliver_status IS NULL
ORDER BY sn;
```

---

## 3. 阶段 B：预发演练

在预发库按 Flyway 正常流程执行 V17，然后：

1. 跑第 6 节全部查询，逐条对照预期；
2. **重跑一次迁移脚本**（手工执行同一份 SQL），确认「回填幂等」：
   第二次 `UPDATE` 的影响行数应为 **0**；
3. 跑应用侧冒烟（第 7 节）。

> `ALTER TABLE ... MODIFY` 重复执行不会报错（列已是 NOT NULL 时无变化），
> 但 Flyway 已记录版本不会重跑；手工重跑的目的只是验证 `UPDATE` 的幂等。

---

## 4. 阶段 C：生产执行

### C1. 窗口与耗时

`deliver_status` 从 `NULL` 改为 `NOT NULL` **不是 INSTANT 变更**：InnoDB 需要**重建表**
（MySQL 8.0 为 INPLACE 重建，期间允许并发 DML，但要求额外磁盘空间约等于表大小）。

- 先确认磁盘余量 ≥ 表大小 × 1.2；
- 大表（> 500 万行）建议放到低峰窗口，并在执行前用 A1 的行数估算耗时；
- 执行期间监控 `SHOW PROCESSLIST` 与 `information_schema.INNODB_TRX`。

### C2. 执行顺序

1. 再跑一次 A3（确认 NULL 数与 A6 一致，防止基线之后又有新 NULL 写入）；
2. 执行 V17（Flyway 或按文件原样执行）；
3. 立即跑第 6 节校验，**在 30 分钟内完成**，以便及时回滚。

---

## 5. 分批回填（仅当 A3 判定 `null_cnt > 10 万`）

把 V17 的第一条 `UPDATE` 拆成按主键区间循环，其余不变：

```sql
-- 每批 5000 行，重复执行直到影响行数为 0
UPDATE breeze_order
SET deliver_status = CASE
        WHEN order_type = 'NORMAL'
             AND delivery_method = 'LOGISTICS'
             AND order_status IN ('UNDELIVERED','PARTS_DELIVERED','DELIVERED')
            THEN order_status
        ELSE 'UNDELIVERED'
    END
WHERE deliver_status IS NULL
ORDER BY id
LIMIT 5000;
```

> 注意：`UPDATE ... LIMIT` 不保证每批命中不同行，但 `deliver_status IS NULL` 条件本身
> 会把已回填的行排除在外，所以循环是收敛的。分批改法要**同步改 V17 文件**，
> 否则 Flyway 记录与实际执行的 SQL 不一致。

---

## 6. 阶段 D：迁移后校验（只读）

### D1. 列定义已收敛

```sql
SELECT IS_NULLABLE, COLUMN_DEFAULT, CHARACTER_SET_NAME, COLLATION_NAME
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'breeze_order' AND COLUMN_NAME = 'deliver_status';
```

**预期**：`IS_NULLABLE = NO`、`COLUMN_DEFAULT = 'UNDELIVERED'`、
字符集/校对集与 A2 **完全一致**（若 A2 是 `utf8mb3_general_ci`，这里也应是）。

> 字符集与 A2 不一致 → ALTER 顺带改了字符集，按 §8 异常表处理。

### D2. 无 NULL 残留

```sql
SELECT COUNT(*) AS null_cnt FROM breeze_order WHERE deliver_status IS NULL;
```

**预期**：`0`。

### D3. 行数未变（没有误删/误插）

```sql
SELECT COUNT(*) AS total_rows FROM breeze_order;
SELECT COUNT(*) AS live_rows  FROM breeze_order WHERE delete_flag = 0;
```

**预期**：与 A1 **完全一致**。

### D4. 分布 diff（新增值只能来自 NULL 行）

```sql
SELECT order_status, deliver_status, COUNT(*) AS cnt
FROM breeze_order
WHERE delete_flag = 0
GROUP BY order_status, deliver_status
ORDER BY cnt DESC;
```

**预期**：

- 原来 `deliver_status IS NULL` 的那一组**消失**；
- 该组的行数**等于** A3 的 `null_cnt`，且按 §5 规则拆到了
  「`NORMAL` + `LOGISTICS` → 等于 `order_status`」与「其余 → `UNDELIVERED`」两组；
- 其余各组的行数**不应减少**。

### D5. 回填规则逐条抽验

```sql
-- 应为 0：物理发货单里，回填值与 order_status 不一致的行
SELECT COUNT(*) AS wrong_normal
FROM breeze_order
WHERE delete_flag = 0
  AND order_type = 'NORMAL' AND delivery_method = 'LOGISTICS'
  AND order_status IN ('UNDELIVERED','PARTS_DELIVERED','DELIVERED')
  AND deliver_status <> order_status;

-- 应为 0：非物理发货单里，回填值不是 UNDELIVERED 的行
SELECT COUNT(*) AS wrong_other
FROM breeze_order
WHERE delete_flag = 0
  AND NOT (order_type = 'NORMAL' AND delivery_method = 'LOGISTICS')
  AND deliver_status <> 'UNDELIVERED'
  AND sn IN (<A6 导出的 sn 列表>);
```

> 第二条必须限定在 A6 的 `sn` 列表内：非物理单本来就可能被业务改成别的值，
> 不加限定会把正常数据算成错误。

### D6. 值域检查（不能出现枚举外的值）

```sql
SELECT deliver_status, COUNT(*) AS cnt
FROM breeze_order WHERE delete_flag = 0
GROUP BY deliver_status;
```

**预期**：只出现 `UNDELIVERED` / `PARTS_DELIVERED` / `DELIVERED`。

补充两点（已核对源码）：

- `DeliverStatusEnum` 里还定义了 `RECEIVED("已收货")`，但**代码中 0 处写入**
  （`setDeliverStatus` 只写上面三个值）。若生产出现 `RECEIVED`，说明有外部写入或历史数据，
  需单独查来源，**不算迁移失败**。
- `order_status` 的值域里**没有** `RECEIVED`（`OrderStatusEnum.RECEIVED` 0 处引用），
  所以 V17 的回填 `CASE` 不会漏掉「已收货」这种情形。

---

## 7. 应用侧冒烟（迁移的真正目的）

| 检查 | 通过标准 |
|---|---|
| 商家后台 → 订单列表 → 未发货订单 | 「发货」按钮**可见**（迁移前若为 NULL 则不可见） |
| 商家后台 → 订单详情（虚拟单/自提单） | 货运状态文案**不为空** |
| 买家端 → 订单详情 | 展示正常，无空白/报错 |
| 已发货订单再执行发货 | 仍被正确拒绝（V17 不动发货守卫） |

---

## 8. 异常判定与处置

| 现象 | 可能原因 | 处置 |
|---|---|---|
| D1 字符集与 A2 不一致 | V17 硬编码了 `utf8mb3`，生产原本不是 | 立即评估 collation 影响；必要时 `MODIFY` 回原字符集 |
| D2 `null_cnt > 0` | 回填未覆盖（A3 之后又有新 NULL 写入） | 重跑回填 SQL；确认是否有并发写入了 NULL |
| D3 行数变化 | ALTER 期间有业务写入，或误执行了其它脚本 | 对比 `create_time` 区间定位新增/丢失行 |
| D5 `wrong_normal > 0` | 回填规则与实现不一致 | 按 A6 的 `sn` 逐行比对，用 A1 基线判断是回填错还是迁移中被改 |
| D6 出现枚举外的值 | 历史脏数据 | 记录并单独清理，不要回滚迁移 |
| 应用报「货运状态不能为空」 | 有代码路径仍在写 NULL | 定位该写入点，补 `UNDELIVERED` 默认值 |

---

## 9. 回滚步骤

前提：**A6 已落盘**。否则回填无法区分「原本 NULL」与「本来就是 UNDELIVERED」。

```sql
-- 1) 把列改回可空
ALTER TABLE breeze_order
    MODIFY COLUMN deliver_status varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci
        NULL DEFAULT NULL COMMENT '货运状态';

-- 2) 把 A6 里的 sn 恢复为 NULL（只在确认这些行原本是 NULL 时执行）
UPDATE breeze_order SET deliver_status = NULL
WHERE sn IN (<A6 导出的 sn 列表>);

-- 3) 回滚 Flyway 记录（由发布流程决定，不要手工删 schema_history）
```

> 若 A6 没做：**只做第 1 步**，把列改回可空即可。
> 已回填的值保持不动（它们与业务语义一致，不影响功能）。

---

## 10. 签字

| 阶段 | 执行人 | 时间 | 结果 | 备注 |
|---|---|---|---|---|
| A 基线 | | | | |
| B 预发演练 | | | | |
| C 生产执行 | | | | |
| D 校验 | | | | |
| 应用冒烟 | | | | |

---

## 附：这套清单依据的事实

| 事实 | 来源 |
|---|---|
| V17 只回填 NULL + 加默认值，不改值域 | `V17__order_deliver_status_not_null.sql` |
| baseline 中该列为 `utf8mb3_general_ci NULL DEFAULT NULL` | `V1__baseline_schema.sql`（`breeze_order.deliver_status`） |
| 该列从不参与 SQL 查询，只在 Java 侧做按钮权限与文案 | `docs/order-status-transitions.md` §八 |
| NULL 导致按钮消失、`AllowOperation` 全 false | 同上 §8.1 / §8.2 |
| 双列不一致的真实场景（D4/D5） | 同上 §8.2 |
| 生产盘点 SQL 原稿 | 同上 §8.5 |
| `DeliverStatusEnum` = UNDELIVERED / PARTS_DELIVERED / DELIVERED / RECEIVED，其中 RECEIVED 无写入点 | `order/order/entity/enums/DeliverStatusEnum.java` + `git grep DeliverStatusEnum.RECEIVED` |
| `OrderTypeEnum.NORMAL`、`DeliveryMethodEnum.LOGISTICS` 字面量 | 两个枚举类 |
| `setDeliverStatus` 只有 3 个写入点 | `OrderAssembler` / `OrderDeliverySupport` |

> 以上字面量均已逐条核对：清单里的 SQL 条件用的就是枚举名本身，没有拼写偏差。

---

## 9. 本地库跑通记录（2026-12-11）

项目目前只有本地环境（无预发/生产库），按决策「在本地数据库跑通即可」，执行了以下核查：

| 步 | 方式 | 结果 |
|---|---|---|
| 迁移前基线 | A1/A2 只读 SQL | `breeze_order` 1 行；`deliver_status` 已是 `varchar(255) NOT NULL DEFAULT 'UNDELIVERED'` |
| 迁移状态 | `flyway_schema_history` | 最高版本 **17**，共 16 条成功记录；V17 于 2026-12-09 01:54:54 应用成功 |
| 校验和 | Flyway `validate()` | `Successfully validated 18 migrations` —— 磁盘迁移文件与已应用记录 checksum 一致 |
| 重跑幂等 | Flyway `migrate()` | `Schema breeze is up to date. No migration necessary.`（executed=0） |
| D1 列定义 | information_schema | `nullable=NO default=UNDELIVERED cs=utf8mb3 coll=utf8mb3_general_ci` ✓ |
| D2 NULL 残留 | `COUNT(*) WHERE deliver_status IS NULL` | **0** ✓ |
| D3 行数 | 总数 / 有效数 | total=1、live=1（与 A1 一致）✓ |
| D4 分布 | 按 `order_status × deliver_status` 分组 | 只剩 `UNDELIVERED/UNDELIVERED = 1`，NULL 组已消失 ✓ |
| D5 回填规则 | 物理发货单里回填值与 `order_status` 不一致的行 | **0** ✓ |

**Flyway 提示**：`Using MySQL 9.7 which is newer than the version Flyway has been verified with (9.4)`。
仅告警，不影响执行；升级 Flyway 或调整 MySQL 小版本时留意它是否变成错误。

### 9.1 生产/预发仍需做的事

本地跑通**不能替代**预发演练：本地库只有 1 行数据，测不出 DDL 重建耗时、磁盘占用与锁等待。
上生产前仍需按 §2–§6 在预发完整走一遍（尤其 A6 逻辑备份与 A1 行数估算）。
