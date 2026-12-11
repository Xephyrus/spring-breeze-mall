# 缺陷模式扫描记录

对 `backend/` 的 **2461 个 production java 文件**做过几轮机械扫描，目标是找
「能静态识别、且错一次就出事」的写法。每轮都先做**自检**：拿已修过的真实缺陷当样本，
确认检测器抓得到；检测器自身写错会静默放过所有问题，比不扫更危险。

> 只看 production（排除 `src/test/`）；注释与字符串先掩码，避免把文档里的示例当代码。

---

## 1. 遍历中修改同一集合（已设闸）

已有独立闸门 `pnpm java:iterate:check`（`scripts/check-iterate-modify.mjs`），
全仓 **0 命中**。详见 [QUALITY-GATES.md](QUALITY-GATES.md) §3.5。

历史缺陷（都已修）：

| 位置 | 触发 |
|---|---|
| `PointsGoodsServiceImpl.removePromotions` | 控制器传 `Arrays.asList(...)`（定长），`ids.remove(id)` 抛异常 |
| `CouponRender` 两处 | `HashMap` 的 `entrySet()`/`values()` 遍历时 remove，残留两张券即炸 |

---

## 2. 不可变集合被修改

**0 命中。**

检测方式：变量被赋值为 `List.of`/`Arrays.asList`/`Collections.singletonList`/`List.copyOf`/`Set.of`/`Map.of`
之后，再对它调用 `add`/`addAll`/`remove`/`removeAll`/`clear`/`sort`/`set`。
（前两批修掉的 `Arrays.asList(...).remove()` 正是这一类，现在已无实例。）

---

## 3. `List.get(0)` 直接取值

production 共 **50 处**，筛掉附近有空判的，剩余 **17 处**，逐条核实后：

| 分类 | 数量 | 说明 |
|---|---|---|
| 已有兜底（误报） | 4 | `GoodsSkuServiceImpl.renderImages`（方法开头判空）、`OrderDeliverySupport.batchDeliver`（循环整体包在 try/catch，越界转业务错）、`GiftCardCashBatchSupport`（逐行判空 continue）、`GoodsSearchServiceImpl`（三元判空） |
| **真风险（已修）** | 6 | 见下表 |
| 暂不修（有理由） | 7 | 见 §3.2 |

### 3.1 已修（空集合一律「无操作」）

| 位置 | 触发条件 |
|---|---|
| `LiveCouponServiceImpl.saveBatchLiveCoupon` | 前端清空优惠券后保存 → 空列表 → 越界 |
| `LiveGoodsServiceImpl.saveBatchLiveGoodsArray` | 清空商品后保存 |
| `LiveGoodsServiceImpl.removeLiveGoods` | 批量删除时选中项已被别处删掉 |
| `VerificationServiceImpl.checkCreateVerification` | 管理员未配验证码图片 → 越界 → 500 |

验证码那处改为抛明确业务错误 `VERIFICATION_EXIST`，而不是让运维从 500 里猜「没配图」。

### 3.2 暂不修（7 处）

Excel 导入的行级 `get(0)`（外层 try/catch 已转业务错）、`GoodsImportV2*`（调用方已判空）、
`FullDiscountServiceImpl`（上级校验）、`GoodsImportServiceImpl` 的 `objects.get(3)`
（列数约定，改需先确认导入模板契约）。

---

## 4. `Optional.get()` 未判空

**0 命中。**

检测方式：只跟踪**声明为 `Optional<...>` 的变量**的 `.get()`，往前 12 行找
`isPresent`/`orElse`/`requireNonNull`。

> 第一版按 `\.get\(\)` 全文匹配，命中 111 处 —— 全是 `Map.get(key)`（字符串参数被掩码成空格后
> 看起来像空参）。**必须按变量类型跟踪，不能按方法名匹配。**

---

## 5. `catch` 里返回 null（吞异常）

17 处，**全部在工具类**（`Numbers`、`JsonUtil`、`Htmls`、`RedisCache`、`UserContext`），
语义是「解析失败给默认值」的显式约定，不是业务逻辑吞异常。不处理。

---

## 6. `String` / 金额用 `==` 比较

- `String` 用 `==`：**0 命中**；
- `Double`/金额用 `==`：8 处，全部是 `== 0` / `== 0D` 的**数值比较**或枚举比较，无引用比较误用。

---

## 7. `x.equals("字面量")`（接收者为 null 会 NPE）

3 处，全部核实为**已有前置判空**：

| 位置 | 前置 |
|---|---|
| `FileMagicValidator.fromContentType` | `Strings.isBlank(contentType)` 先返回 |
| `GoodsSearchParams` 两处 | `Strings.isNotEmpty(goodsStatus)` 包裹 |

---

## 8. 循环内逐个查库（N+1）

**76 处**，分布在 50 个文件。这是**性能问题不是正确性问题**，且大量是合法写法
（导出时逐行补名字、循环里只有一两条）。本轮不改，原因：

1. 修改需要逐处判断能否改成批量查询，风险远高于收益；
2. 没有查询次数监控，改完无法验证收益；
3. 更合适的做法是接 APM 看真实慢点，再针对性优化。

---

## 9. 事务自调用（`@Transactional` 方法在本类内被调用）

**结论：正则检测不可靠，需 AST；已人工核实出 1 处真问题并记录。**

检测思路：方法 A（无事务）调用本类方法 B（`@Transactional`）时，B 走的是 `this` 调用，
**不经过 Spring 代理，事务不生效**。

三轮迭代才把误报压下去：

| 版本 | 命中数 | 为什么错 |
|---|---|---|
| v1 | 53 | 把方法**声明**当成调用 |
| v2 | 171 | 同上，且按方法名匹配，`images.add(...)` 也命中了同类的 `add`（`@Transactional`） |
| v3 | 8 | 仍按方法名匹配，剩下 4 处是「别的对象的同名方法」误报 |

v3 的 8 处核实后：

| 位置 | 判定 |
|---|---|
| `DistributionMemberImportServiceImpl.importExcel` → `importOneRow` | **真问题**：`importExcel` 无事务，`importOneRow` 有 `@Transactional`，逐行导入失去「一行一个事务」的原子性 |
| `GoodsMarketAuditManager.updateGoodsStatus` → `notifyGoodsDelete` | **按设计可接受**：通知失败不应回滚状态更新 |
| `MemberExperienceServiceImpl.grant` → `refreshMemberGrade` | **实际无问题**：`grant` 的入口方法本身有 `@Transactional`，事务已存在 |
| 其余 5 处 | 误报（调用的是别的对象/集合的 `add`） |

### 为什么不做成闸门

`@Transactional` 自调用检测需要**类型解析**（判断 `x.add(...)` 里 `x` 到底是本类还是别的东西）。
纯文本正则做不到，勉强做出来就是上面 v2 那种 171 条噪音。要做只能引入 JavaParser/AST，
属于新增依赖与工具链改造，本轮不做。

### 待决策

`DistributionMemberImportServiceImpl` 的修法有两种，都需要改动事务边界：

1. 把 `importOneRow` 抽到独立 `@Component`，由 `importExcel` 注入调用（走代理）；
2. `importExcel` 整体加 `@Transactional`，让逐行导入要么全成要么全败（语义变化，需产品确认）。

---

## 附：几轮扫描共同的教训

1. **检测器必须先自检**：用已修的真实缺陷当样本，抓不到就不算通过；
2. **别按方法名匹配**：`get()`、`add()`、`equals()` 这些名字在 Java 里到处都是，
   必须结合接收者类型/表达式判断，否则噪音淹没结论；
3. **误报要给出「为什么是误报」**，否则下次还会有人当成缺陷去改；
4. **扫描结果先分类再动手**：本轮 17 处 `get(0)` 里只有 6 处真风险，
   直接按粗扫结果改代码会改出一堆无意义判空。
