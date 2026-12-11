# 质量闸门与本地复现（2026-12）

> 这份文档回答两个问题：**CI 到底会拦什么**，以及**在本地怎么一条条跑出来**。
> 配套：[QUALITY-PLAN.md](QUALITY-PLAN.md)（为什么这么设计）、
> [repository-inventory.md](repository-inventory.md)（当前收口进度）。

> 门禁豁免与待办：见 [BACKLOG.md](BACKLOG.md)。

## 1. 闸门清单

| 闸门 | 命令 | 拦什么 |
|---|---|---|
| 单测 + 架构测试 | `cd backend && mvnw.cmd -B test` | 编译、单测、ArchUnit 规则（含 Wrapper 禁用规则） |
| 质量预算 | `pnpm quality:java` | PMD / SpotBugs / 行覆盖率 / 宽捕获，**只拦增量** |
| 契约快照 | `pnpm openapi:check` | 接口契约的不兼容变更 |
| 契约类型 | `pnpm api:types:check` | 前端契约类型与后端不一致 |
| 接口调用漂移 | `pnpm api:usage:check` | 前端 `request({url, method})` 指向不存在的接口 |
| 前端类型 | `pnpm ui:typecheck` | 五个前端应用（buyer/manager/seller/im/uniapp）的 `vue-tsc` |
| 遍历中改集合 | `pnpm java:iterate:check` | `ConcurrentModificationException` 那类写法（见 §3.5） |
| 库表迁移 | `node backend/scripts/check-db-migrations.mjs` | 迁移文件命名、版本连续性 |
| 预检合集 | `pnpm ci:precheck` | 上述本地检查 + 大小写、密钥、临时文件、命名、未用代码等 |


## 2. 必须在提交前跑的四条

```powershell
cd backend; mvnw.cmd -B test            # 单测 + 架构
mvnw.cmd -B -Pquality test              # 生成 PMD/SpotBugs/JaCoCo 报告
cd ..
node scripts/check-java-quality.mjs     # 读报告，与基线比对
node scripts/check-openapi-freshness.mjs # 契约指纹
pnpm ci:precheck                        # 18 项预检
```

## 3. 三个容易漏的点

### 3.1 `ci:precheck` **不含** OpenAPI 新鲜度

`ci:precheck` 里有 `api:types:check`，但它校验的是**类型文件**是否最新，
不校验 `contract/` 下的 OpenAPI 快照指纹。

改过 `controller/**`、`entity/**`、`common/vo/**` 之后，必须另外跑：

```powershell
node scripts/check-openapi-freshness.mjs
```

CI 曾因为 `OrderDetailVO.java` 的一处字段变更红了「OpenAPI 快照已过期」，
而本地 `ci:precheck` 全绿 —— 就是这个差异。

### 3.2 质量闸「只拦增量」

`check-java-quality.mjs` 拿当前值与 `quality-baseline.json` 比较：

- PMD / SpotBugs / 宽捕获**不允许变多**；
- 覆盖率允许 0.2pp 以内的波动。

所以「修好一处、新增两处」会被拦下。要更新基线必须显式执行
`pnpm quality:java:baseline`，并在提交说明里写明为什么该更新。

### 3.3 覆盖率必须真的跑过 `-Pquality test`

`target/site/jacoco/jacoco.xml` 由 `-Pquality` 生成。只跑 `mvn test` 不会刷新报告，
`check-java-quality.mjs` 会因为报告过期而给出旧数字。


### 3.4 前端类型检查原先完全不在 CI 里

五个应用（buyer / manager / seller / im / uniapp）**各自早就有** `typecheck` 脚本
（`vue-tsc --noEmit`），但 `ci:precheck` 一个都没跑。

后果分两档：

- manager / seller 的 `build` 里带了 `vue-tsc`，所以只有在真跑构建时才暴露；
- uniapp 的构建交给 HBuilderX，**根本没有 tsc 环节**，类型错误可以长期潜伏。

现在统一由 `pnpm ui:typecheck`（`scripts/check-ui-types.mjs`）把五个应用串起来跑进 `ci:precheck`。
代价约 60 秒，换来的是「改了类型立刻红」。

> 为什么值得：本仓库做过多次「删死代码 / 改接口」的批量清理。
> buyer 端敢删是因为有类型兜底；**uniapp 侧 21 处死代码一直不敢动**，就是缺这一层。

> 各类缺陷模式的扫描方法与结果记录在 [DEFECT-SCAN.md](DEFECT-SCAN.md)。

### 3.8 @Transactional 必须声明 rollbackFor

Spring 默认**只对 RuntimeException 回滚**；抛受检异常时事务照常提交，典型后果是
「主表写了、明细没写」且不报错。全仓曾有 11 处裸 `@Transactional`，已全部补上。

闸门 `node scripts/check-transactional-rollback.mjs`（`pnpm java:tx:check`）：
只查独占一行的裸注解，跳过 `@TransactionalEventListener` 与
`@Transactional(propagation = NOT_SUPPORTED)`。**已自检**：临时把一处改回裸注解会失败。

### 3.7 OpenAPI 快照新鲜度也已进 precheck

CI 的 `OpenAPI snapshot freshness` 守门（`node scripts/check-openapi-freshness.mjs`）
此前只在 CI 跑。本地改了控制器却不重新生成快照，会等到 CI 才红。

现在 `ci:precheck` 也跑它（只算源码哈希，毫秒级），并保持「先 `gen-api-contracts --check`
再 `freshness`」的顺序——快照变了就重新生成契约类型（`node scripts/gen-api-contracts.mjs`）。

> 重新生成快照需要 MySQL + Redis：`corepack pnpm openapi:snapshot`（本地/回归环境执行）。
> 数据库凭据可用 `SPRING_DATASOURCE_*` 环境变量覆盖，无需改配置文件。

### 3.6 Java 格式（spotless）已进 precheck

CI 早就在跑 `spotless:check`（带 `ratchetFrom`，只查改动文件），但本地 `ci:precheck` 之前没有它，
于是出现过「本地全绿、CI 红在 Spotless」的情况：改完 Java 后跑了 `format:java`，
**之后又改了文件却没再格式化**。

现在 `ci:precheck` 末尾追加：

```
node scripts/backend-mvnw.mjs -B -q spotless:check
```

口径与 CI 一致（默认 `ratchetFrom=origin/main`，未提交改动同样参与检查——已实测：
故意加尾随空格的未提交文件会让它失败）。

> 代价：precheck 多约 30–40 秒（多模块 spotless check）。比"CI 红了再回来修"便宜。

### 3.5 「遍历中修改同一集合」单独设闸

2026-12 连续修了两处同源缺陷，表现都是 `ConcurrentModificationException`（接口直接 500）：

| 位置 | 触发条件 |
|---|---|
| `PointsGoodsServiceImpl.removePromotions` | 控制器传给的是 `Arrays.asList(...)`（定长），`ids.remove(id)` 直接抛异常 |
| `CouponRender` 两处 | `HashMap` 的 `entrySet()` / `values()` 遍历时 remove，**购物车残留两张券**就炸 |

这类代码**看起来完全合理**：改的确实是"当前这个元素"。
只有想到"集合里有几个元素、删的是不是最后一个"才会暴露——
而且单元素、末位元素都**不会**抛异常，所以手写用例很容易恰好通过。

因此把它做成静态闸 `pnpm java:iterate:check`（`scripts/check-iterate-modify.mjs`）：

- 覆盖三种写法：`for (T x : coll)`、`for (int i…)` 索引循环、`coll.forEach(x -> …)`；
- 结构性修改一律算：remove / removeAll / add / addAll / put / putAll / clear / compute / merge / sort；
- 豁免：显式 `iterator.remove()`、`removeIf()`、stream + collect。

**关键设计：闸门每次先自检。**
检测器自己写坏会静默放过所有问题，比不检查更危险。自检内置三段真实缺陷样本
（就是上面修掉的那三处）+ 一段合法写法，必须全部判定正确才继续扫描。

自检已经抓到过两次检测器自身的 bug：

1. 用正则匹配 `for (T x : coll)` 时，惰性量词在 `getStoreCoupons()` 的
   **第一个 `)`** 处截断，漏掉两处已知缺陷 → 改为**括号配对**解析循环头；
2. 只匹配"遍历表达式本身"，而删除发生在**父集合**上
   （`entrySet()` 遍历、删 `map`）→ 增加"剥掉 `entrySet()/values()/keySet()`"的候选。

当前结果：全仓 **2774 个 java 文件、711 个 for-each、137 个索引循环，0 命中**。

## 4. 覆盖率现状与提升路径

| 指标 | 当前 |
|---|---|
| 行覆盖率（framework） | **24.79%** |
| 基线 | 24.39% |
| 本轮新增测试 | +4（发票默认标记）、+5（付费会员订单条件） |

### 为什么现在优先提覆盖率

S4 阶段新建了 **54 个 Repository**，把「查询条件」从业务层集中到了数据层。
这让语义**可以被测**了——但如果只搬代码不补测试，等于把收益存着没兑现。

### 提升顺序（按性价比）

1. **新增的 Repository**：用条件断言测试（见 `PaidMemberOrderRepositoryTest`、
   `OrderRepositoryTest`）。这类测试**不需要数据库**，mock mapper 后断言
   `getSqlSegment()` 与参数值，一条用例能覆盖一个方法的全部分支。
2. **涉钱路径**：卡密分配、付费会员开通/续费、佣金结算。
3. **状态机**：订单状态迁移、售后状态迁移（`docs/order-status-transitions.md` 有清单）。
4. 其余 CRUD：价值最低，放最后。

### 反面教材（都真实发生过）

| 假测试 | 为什么绿 | 正确做法 |
|---|---|---|
| 断言「调用方拿到 0 会抛错」 | mock mapper 恒返回 0，守卫条件删掉也绿 | 断言生成的 SQL 条件与参数 |
| 断言「状态变成 VOIDED」 | 少清一个绑定字段也绿 | 逐字段核对（`voidAndUnbind` 漏过 `allocatedTime`） |
| 包级 ArchUnit 规则改写后仍绿 | 规则没生效（prettier 改了行） | 写一个**故意违规**的探针，确认它会红 |

### 变异验证：证明测试真的会红

条件断言测试写完**必须做一次手工变异**：把被保护的那一行删掉，确认测试变红。

```powershell
# 1. 删掉 repository 里的一行守卫（例如 .eq(状态, fromStatus)）
# 2. 跑对应测试，期望 FAILURE
# 3. git checkout -- 该文件还原
```

**变异本身也要验证「已应用」**：字符串替换不匹配时会静默不做修改，
结果是「变异没生效 → 测试绿 → 误以为测试有效」。

本轮真实发生过一次：第一次删守卫的替换没匹配上，测试照常绿，
差点得出「这个测试是假的」的错误结论；加上「替换前后都检查锚点」后，变异生效、测试如期变红。

已做过变异验证的用例：

| 测试 | 变异 | 结果 |
|---|---|---|
| `CardKeyRepositoryTest.releaseReservation...` | 删 `.set(allocatedTime, null)` | **红**（参数里只剩 3 个 null） |
| `DistributionOrderRepositoryTest.claimSettlementGuards...` | 删 `.eq(orderStatus, fromStatus)` | **红**（旧状态不在参数里） |
| `OrderRepositoryTest.markPaidRequiresBothUnpaidFlags` | 删 `.eq(payStatus, "UNPAID")` | **红**（只剩一个 UNPAID） |
| `StoreRepositoryTest.updateSalesConsignorWritesAllFiveFields` | 删 `.set(salesConsignorMobile, ...)` | **红**（SET 少一个字段） |
| `FreightTemplateRepositoryTest.deleteRequiresBothStoreAndId` | 删 `.eq(getStoreId, storeId)` | **红**（只剩 id 条件） |
| `NoticeMessageRepositoryTest.deleteBySceneCodeOrNodeLikeKeepsBothBranches` | 删 `.or()` | **红**（SQL 里没有 OR） |
| `PermissionRepositoryTest.departmentRoleCountChecksAllRoleIds` | `role_id` 误写成 `department_id` | **红**（关联列不对） |

## 5. CI 工作流

| 文件 | 覆盖 |
|---|---|
| `.github/workflows/backend.yml` | 后端编译、单测、架构测试 |
| `.github/workflows/ci.yml` | 前端构建、预检脚本、契约检查 |

两者都不缓存 `target/`，所以 CI 上的覆盖率报告是**全量重算**的，与本地一致。

## 6. 提交前自检清单

- [ ] `mvnw.cmd -B test` 全绿（framework / im-api / architecture-tests）
- [ ] `mvnw.cmd -B -Pquality test` 无新增 PMD / SpotBugs / 宽捕获
- [ ] `check-java-quality.mjs` 覆盖率未下降
- [ ] 改过 controller/entity/vo → 跑 `check-openapi-freshness.mjs`
- [ ] `pnpm ci:precheck` 全绿
- [ ] `pnpm format:java` 已执行（Spotless）
- [ ] `git status` 干净，无 `.tmp-*` 残留
