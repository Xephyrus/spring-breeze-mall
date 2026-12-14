# 后端优化清单（2026-12-12）

全部结论都来自当前仓库的实测数据（`target/` 下的 jacoco / PMD / SpotBugs 报告 + `git grep` 统计），
不是凭印象列的。

现状基线：**framework 1450 例**、行覆盖率 **29.05%**、PMD **105**、SpotBugs **209**、宽捕获 **384**。

---

## P0：能直接暴露真实缺陷的（建议先做）

> **P0-1 进展（2026-12-12 第二轮）**：37 条已降到 **8 条**（framework SpotBugs 205 → 168；全仓 209 → 173）。
> 修掉的真缺陷：Redis 哨兵模式读错节点（**启动即 NPE**）、MQTT 客户端为空仍 publish、
> 导出 finally 里对 null 流 close（掩盖真实异常）、IM 会话构造传 null、限流 assert 生产失效、
> 防重拦截器用 NPE 当控制流、SpEL 结果 null、热词 ZSet 脏数据、7 处 keySet 遍历。
> 第二轮又清掉 5 条：RedisConfig 的 getter 重复调用（nodes/password 各取一次）、
> HotWords 的 ZSet score 为 null、LocalDataPathResolver 的 user.dir 为 null。
>
> 剩余 8 条（第二轮补充）：`LocalFileController` ×3（含内部类）、`LocalFilePlugin`、
> `VerificationServiceImpl`、`VerificationSourceServiceImpl`、`LocalDataPathResolver`、`HotWordsServiceImpl`。
> 都集中在**文件路径与流**的 getter 返回值上，需要针对「哪个 getter 可能返回 null」逐条演练，
> 不宜直接排除——下一轮单独做。

> **收口（2026-12-12）**：`NP_*` / `WMI_*` 已从 **37 条清零**（framework SpotBugs 205 → 160，
> 全仓 209 → 165）。最后 8 条都在「文件路径 / 流」上，修法统一为**把可能为 null 的 getter 只取一次并显式判空**：
> `Path.getFileName()`（根路径下为 null）、`Path.getParent()`（同）、`getScore()`（ZSet 脏数据）。
> 其中 `LocalFilePlugin` 的 `Files.createDirectories(target.getParent())` 是真实的 NPE 路径（key 落在根目录一层时）。

### 1. SpotBugs 里 38 条「疑似真 bug」

| 类型 | 条数 | 含义 |
|---|---|---|
| `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` | 30 | 某个 getter/方法返回值可能为 null，后面直接解引用 |
| `WMI_WRONG_MAP_ITERATOR` | 8 | 遍历 `keySet()` 却用 `map.get(key)`（漏了 `entrySet`，大 Map 上是性能问题，语义也可能错） |

这两类比其它 SpotBugs 类型（`SS_SHOULD_BE_STATIC`、`RCN_REDUNDANT_NULLCHECK`）价值高得多：
**前者是 NPE 候选，后者是明确的写法错误**。建议逐条核实，真问题修掉并补测试，误报加 `@SuppressFBWarnings` 并注明理由。

> 成本：中（30+8 条要逐条看上下文）；风险：低。

### 2. 26 组 ResultCode 码值重复 ✅ 已修（2026-12-12）

`ResultCode` 共 439 个常量，其中 **26 个数字被两个语义共用**：

```
11001  GOODS_ERROR              / GOODS_NOT_EXIST
20002  BRAND_NAME_EXIST_ERROR   / USER_NOT_EXIST
20003  BRAND_USE_DISABLE_ERROR  / USER_NOT_LOGIN
20004  BRAND_NOT_EXIST          / USER_AUTH_EXPIRED
34006  WALLET_WITHDRAWAL_FROZEN_AMOUNT_INSUFFICIENT / WALLET_APPLY_ERROR
...
```

前端只能靠 `message` 区分语义，而 message 是给人看的文案、随时会改。**同一个 code 对应两种处理分支时，
前端要么写死文案匹配（脆弱），要么两个分支写一样（错）**。

**已修（2026-12-12）**：26 个重复项重新分配码值；保留前端已依赖的 `USER_NOT_LOGIN`(20003)、
`USER_AUTH_EXPIRED`(20004)、`USER_NOT_EXIST`(20002)、`GOODS_NOT_EXIST`(11001)，
其余（`BRAND_*`、`GOODS_ERROR`、`APPOINTMENT_*`、`WALLET_APPLY_ERROR` 等）移到同区间空闲码。
并加闸门 `pnpm java:resultcode:check`（已进 precheck）。

> 成本：小（改常量 + 前端如有硬编码需同步）；风险：低但**对外契约有变化**，需要确认没有外部系统按旧码判断。

### 3. 22 处 `@Transactional` 未写 `rollbackFor`

`@Transactional` 默认只对 `RuntimeException` 回滚。抛出受检异常时**事务会提交**，
典型后果是「主表写了、明细没写」。共 402 处 `@Transactional`，其中 22 处没写。

> 成本：极小（一行改动 × 22）；风险：低。建议顺手统一成 `rollbackFor = Exception.class`。

### 4. 17 处无参 `list()` 全表查询 ✅ 高风险两处已改分页

Excel 导入、菜单、权限这些「小表」可以接受，但这几处有真实风险：

| 位置 | 风险 |
|---|---|
| `MemberNoticeSenterServiceImpl:72` `memberService.list()` | **会员全表**读进内存，量大直接 OOM |
| `MarketingStatisticsServiceImpl:57` `couponService.list()` | 券全表，统计接口会随数据量变慢 |
| `SeckillServiceImpl:81` `this.list()` | 秒杀活动全表 |
| `AdminUserServiceImpl:75/76`、`MenuServiceImpl:128` | 权限/菜单表小，可接受，但每次请求都全量查 |

> **已修（2026-12-12）**：会员与券这两处「会随数据增长」的已改成分页累加
> （`MemberNoticeSenterServiceImpl` 500/页、`MarketingStatisticsServiceImpl` 1000/页），
> 行为不变、内存有界。其余（角色/部门/菜单/秒杀活动）是**小字典表**（通常 < 数百行），
> 全量读取是有意为之，保留并在代码里注明；秒杀 `init()` 是演示数据重建，同样保留。

> 成本：小~中（改成条件查询或加缓存）；风险：低。

---

## P1：结构性收口（会持续影响改动成本）

### 5.1 实测：payment/order 的宽捕获基本已收敛（2026-12-12）

动手前的假设是「payment/order 里大量吞异常」。**实测推翻了这个假设**：

| 模块 | 总数 | 外抛 | 仅日志 | 静默 |
|---|---|---|---|---|
| payment | 42 | 18 | 21 | **3** |
| order | 27 | 4 | 15 | **8** |

而这 11 处「静默」全部是**不影响金额的展示兜底**（收银台标题、`OrderDetailVO` 的空串、
`Order` / `OrderBaseVO` 的 null、`OrderSimpleVO` 的原值），上一批已逐处加注释说明。

**结论：P1-5 在 payment/order 范围内没有「必须马上改」的项。**

> 这里要更正一个方法论错误：**「宽捕获 384 处」这个数字本身不构成待办**。
> 它是框架内所有 `catch (Exception)`，其中大部分是合理兜底（外抛或记录日志）。
> 按数量派活会做大量无用功，必须先按「外抛 / 仅日志 / 静默」分类，再看静默项是否涉及金额与状态。

真正还值得收紧的：

1. 其余模块的宽捕获（member 26、common 23、wechat 17、goods 16…）尚未分类；
2. **21 处「仅日志」缺上下文**——只写 `log.error(e)`，没有订单号/渠道/流水号。
   日志里没有可定位的键，等于没记。

后续处理原则：

1. 能外抛的优先外抛（调用方需要知道失败）；
2. 必须兜底的，日志里带上**可定位的键**（订单号/流水号/渠道/商品 id）；
3. 纯展示兜底保持现状 + 注释，不给数据载体（entity/VO）挂 logger。

### 5.2 日志「可定位键」清理（2026-12-12）

工具：`scripts/check-log-context.mjs`（含自检：多行日志带占位符的案件必须判为「有键」）。

| 批次 | 处理 | 命中变化 |
|---|---|---|
| 起点 | — | 153 |
| 定时任务 | `OrderEveryDayTaskExecute` 8 处：补子任务名 + orderSn/orderItemSn，逐单兜底 | 146 |
| 支付回调 | `AliPayPlugin` 4 处、`WechatPlugin` 3 处：补 outBizNo / out_trade_no / paidMemberSn / uri | 138 |
| 物流 | 快递鸟 4、快递100 3：补 expNo / orderSn / url | 145 |
| 微信提现退款 | `WechatTransferSupport` 3、`WechatRefundSupport` 1：补 withdrawApplyId / uri | 135 |
| 直播/库存/短信 | `TencentLiveUtil` 3、`GoodsSkuStockExcelSupport` 2、`HuaweiSmsPlugin` 1（手机号脱敏） | **129** |

剩余 ~129 处经抽查多为**基础设施/工具类**（Cookie、二维码、RSA、HTTP 封装），
本来就没有业务键可记；这些**标记为已评审、无需补键**，不再逐个改。
判定标准：日志所在方法体内是否**存在能定位到一次业务操作**的标识（单号/会员/商品/渠道）。

### 5. 232 处宽捕获 `catch (Exception e)`（framework 内）

按模块分布：payment **41**、member 26、common 23、order 23、wechat 17、goods 16…

payment 与 order 的宽捕获最该收：这两块「吞异常」的后果是**钱和单据状态不一致却没日志**。
建议策略：先统计每处是否 `log` 了、是否 rethrow；对「吞掉且不记录」的逐一改成
`catch (具体异常)` + 记录关键上下文（订单号/流水号）。

> 成本：中；风险：中（改动异常路径可能暴露之前被隐藏的错误——这恰恰是价值）。

> 迁移步骤、踩坑清单与批次顺序见 [`SERVICEIMPL-MIGRATION.md`](SERVICEIMPL-MIGRATION.md)。

### 6.1 首个迁移样本 + 只降不升的闸门（2026-12-12）

**样本**：`MemberNoticeLogService`（全仓注入点只有 1 处，风险最低）。

| 层 | 改动 |
|---|---|
| 接口 | 不再 `extends IService<T>`，显式声明业务需要的 5 个方法 |
| 实现 | 去掉 `extends ServiceImpl`，改 `@RequiredArgsConstructor` + 注入 `MemberNoticeLogRepository` |
| 数据访问 | 新增 `MemberNoticeLogRepository`：`findById` / `listAll` / `page` / `saveOrUpdate` / `deleteByIds` |
| 调用方 | 控制器无需改动（方法名与签名保持一致） |

**闸门**：`scripts/check-serviceimpl-budget.mjs`（`pnpm java:serviceimpl:check`），已进 `ci:precheck`。
规则是**只降不升**：当前 162，新代码若再继承就失败并列出违规文件。
**已自检**：临时给一个类加回 `extends ServiceImpl<...>` → 闸门报「162 → 163」并失败。

> 之所以先加闸门再迁移：163 个类要分很多批，**如果一边迁移一边新增，数字永远下不去**。

**第二批：wxchannels 订单/退款**（`WxChannelOrderServiceImpl`、`WxChannelRefundServiceImpl`）
接口各自只剩 `page` + `getById`，方法委托给已有的 `WxChannelRepository`（补了 `pageOrders`/`findOrderById`/`pageRefunds`/`findRefundById`）。
控制器零改动。基线 162 → **160**。

**第三批：search 热词/自定义分词**（`HotWordsHistoryServiceImpl`、`CustomWordsServiceImpl`）
新增 `HotWordsHistoryRepository`（聚合查询 + 批量落库）与 `CustomWordsRepository`（增删改查 + 忽略重复批量插入）；
`CustomWordsServiceImpl` 原来靠 `ServiceImpl` 的 logger，迁移后显式加 `@Slf4j`。
每日任务的 `saveBatch` 语义保留（逐条 insert，单条失败不影响整批）。基线 160 → **158**。

后续批次建议（按注入点数量排序，先易后难）：
`wxchannels`(4 类) → `file`(2) → `search`(2) → `system`(7) → `permission`(7) → `procurement`(9) → …
注入点 ≤2 的先做；每批 3~5 个类，**每批都跑全量门禁 + `--update` 收窄基线**。

### 6. 163 个类仍 `extends ServiceImpl`

S4「Repository 收口」只做了一部分。`ServiceImpl` 把 `list/save/updateById` 等通用方法直接暴露给调用方，
导致「业务层可以随意绕过 Repository 的约束」。
建议按模块分批：先做统计/财务这类写操作少的，再做订单/支付这类核心的（每批都要有测试兜底）。

> 成本：大（单模块 0.5~1 天）；风险：中高，必须分批 + 每批跑全量测试。

### 7. 2 个控制器超过 300 行

`MemberBuyerController`（384）、`GoodsStoreController`（350）。
控制器里出现业务分支（例如登录、绑定、优惠券发放）就该下沉到 Support/Service。

> 成本：小~中；风险：低。

### 8. 导入批次状态用字符串字面量

`DistributionMemberImportServiceImpl` 里 `"PROCESSING"` / `"SUCCESS"` / `"FAIL"` / `"DONE"` 散落，
拼错不会被编译器发现。建议枚举化（`ImportBatchStatusEnum`）。

> 成本：小；风险：低（注意兼容库里已有字符串值）。

---

## P2：性能与可观测性（要先有数据，再动手）

### 9. 76 处循环内查库（N+1）

**不建议现在盲改**。慢 SQL 上报已经接上（`breeze_sql_slow_total{statement}`），
先跑一周真实流量，按 `statement` 标签排序出 TopN，**只改上榜的**。
理由：这 76 处里大量是「循环里只有一两条」的导出补名字，改了没收益还可能引入 bug。

### 10. 深分页

后台列表用的是 `LIMIT offset, size`。数据量大后翻到后面会明显变慢。
同样等慢 SQL 数据；确认后对**订单/日志**这类大表改游标分页（`WHERE id < lastId`）。

### 11. 关键业务指标

现在只有慢 SQL 指标。建议补：
- 支付回调成功率/失败数（按渠道）
- 下单失败原因分布
- 库存扣减失败次数
- 售后申请→完成耗时

> 这些指标比「类覆盖率」更能反映系统健康度。

---

## P3：覆盖率（按风险挑，不按数字挑）

现状 29.05%。0% 的大块，按「值不值得补」排序：

| 未覆盖 | 行数 | 建议 |
|---|---|---|
| `modules.statistics.serviceimpl` | 1720 | **值得**：报表金额算错没人发现 |
| `modules.payment.kit.plugin.alipay` | 669 | **值得**：支付回调/退款 |
| `modules.finance.serviceimpl` | 417 | **值得**：结算、对账 |
| `modules.permission.serviceimpl` | 294 | 中等：权限判断错会越权 |
| `modules.connect.request` | 380 | 低：第三方请求封装 |
| `modules.live.util` | 224 | 低 |
| `*ConvertMapperImpl`（MapStruct 生成） | 1900+ | **不该用测试去补**，见下条 |

### 12. 方法论修正：jacoco 排除 MapStruct 生成类

当前 jacoco 的 `excludes` 只排了 `AliPayApi.java`，**没排 MapStruct 生成的 `*ConverterImpl`**。
而 `PromotionConvertMapperImpl`（867 行）、`OrderConvertMapperImpl`（612 行）等生成类
占了未覆盖行的一大块——它们是编译产物，写测试去覆盖没有意义。

建议在 jacoco 里加 `**/*ConvertMapperImpl.class`、`**/*MapperImpl.class` 排除。
**注意**：这会让覆盖率数字明显上升，但那只是口径修正，不是代码变好。要在提交信息里说清楚。

---

## 不建议现在做的（说明理由）

| 项 | 为什么不做 |
|---|---|
| 金额 `Double` → `BigDecimal` 全量迁移 | 上游做了，但那是跨模块重构（实体、DTO、计算、序列化、前端展示全要动）。先确认有没有真实精度事故 |
| 给 76 处 N+1 全部改批量 | 没有慢 SQL 数据支撑，改了无法验证收益 |
| 用测试去覆盖 MapStruct 生成类 | 提高的是数字不是质量 |
| 一次性把 163 个 `ServiceImpl` 迁完 | 单批风险高、回滚成本大，必须按模块渐进 |

---

## 建议的推进顺序

1. **P0-1** SpotBugs 的 30 + 8 条（可能真 bug，先修这个）
2. **P0-3** 22 处 `@Transactional` 补 `rollbackFor`（一行改动）
3. **P0-2** 26 组重复码值（需要确认无外部依赖）
4. **P0-4** 4 处有风险的全表查询
5. **P1-5** payment / order 的宽捕获收紧
6. **P1-7/8** 大控制器拆分、状态枚举化
7. **P2-9/10** 等慢 SQL 数据再动性能
8. **P3-12** jacoco 口径修正（单独一个提交，写清楚是口径变化）

每批照旧：先写测试（或先让检查器复现）→ 改动 → 变异验证 → 全量门禁 → 中文提交。
