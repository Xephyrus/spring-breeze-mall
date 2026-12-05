# S1 阶段总结：字段注入 → 构造器注入

> 结论：**主代码 `@Autowired` 1521 → 1（-99.9%），字段注入的架构基线归零，规则从「冻结豁免」变成硬规则。**
> 12 个提交、558 个主代码文件、1520 个字段；每一步都跑全量测试 + 真实服务回归。

---

## 一、数据对比

| 指标 | S1 前 | S1 后 | 变化 |
|---|---|---|---|
| `@Autowired`（主代码） | 1521 | **1** | -99.9% |
| `@RequiredArgsConstructor` | 40 | **567** | +527 |
| `private final` 字段 | — | 1892 | — |
| 字段注入 ArchUnit 冻结基线 | 490.5 KB | **0 KB** | 规则变硬 |
| 测试 | 1030 / 101 / 59 / 25 | 1030 / 101 / 59 / 25 / 架构 5 | 全绿不变 |
| PMD 违规 | 112 | 112 | 持平 |
| SpotBugs | 223 | 221 | -2 |
| 行覆盖率 | 25.35% | 25.57% | +0.22pp |

唯一保留的 `@Autowired`：`LotteryServiceImpl` 构造器上——该类有生产/测试两个构造器，
Spring 必须靠注解知道用哪个，这是正确用法。

产物：`docs/QUALITY-PLAN.md` 里「S1 进度」表逐批记录了范围与卡点。

---

## 二、12 个提交的路线

| 提交 | 范围 | 文件 | 字段 |
|---|---|---|---|
| `c1481fc7` | statistics（试点：最干净的一类） | 14 | 44 |
| `7080330c` | wechat / system / store / permission / live | 34 | 105 |
| `2bf4779e` | payment / appointment / wallet / procurement / im / verification / sms / wxchannels / message / page / stock / system | 51 | 170 |
| `f5d778dc` | connect / finance / file / search / logistics | 7 | 20 |
| `b5cd0592` | promotion | 20 | 91 |
| `9bf0a844` | **Controller 批**（manager / buyer / im 249 个控制器 + 其它） | 305 | 552 |
| `ba5220a1` | member / distribution | 63 | 212 |
| `9653b890` | order（第一批，避开 3 个懒装配服务） | 27 | 107 |
| `e96a1c6c` | 零散收尾（RedisCache、TokenUtil、两个抽象基类等） | 21 | 24 |
| `5a977480` | 4 个懒装配服务 + 单行注入 + 冗余注解 | 33 | 75 |
| `ffd70dfa` | promotion 抽象基类 + 7 个子类显式 `super` | 15 | 3(+7 子类) |
| `7f923d4b` | cart/member support 收尾 | 15 | 22 |

规模：**558 个主代码文件 + 110 个测试文件**，`+16051 / -15514` 行（含 spotless 格式化改动）。

---

## 三、五类特殊形态与处理方式

### 1. 抽象基类：Lombok 不会转发 super 参数

涉及 `AbstractDelayQueueListen`、`AbstractDelayQueueMachineFactory`、`AbstractPromotionsServiceImpl`。

```java
// 基类
protected AbstractPromotionsServiceImpl(PromotionGoodsService pgs, ...) { this.pgs = pgs; }
// 子类
public GroupBuyServiceImpl(..., PromotionGoodsService pgs, ...) {
    super(pgs, ...);
    this.xxx = xxx;
}
```

promotion 基类有 7 个子类，每个都要把 3 个基类依赖透传。基类字段必须 `protected`，
否则子类引用不到。

### 2. 多构造器：必须保留 `@Autowired`

`LotteryServiceImpl` 有生产 9 参与测试用带 `Clock` 的 10 参两个构造器。去掉注解后单测全绿，
但 `pnpm regression` 启动 manager-api 直接失败：

```
Failed to instantiate [LotteryServiceImpl]: No default constructor found
```

**这是「真实服务回归」价值的直接证据**——单测不覆盖 Spring 装配。

### 3. 懒 getter：改成非赋值回退

`OrderServiceImpl` / `AfterSaleServiceImpl` / `CartServiceImpl` / `MemberServiceImpl` 里
`getXxxSupport()` 会 `new` 一个 support 并赋给字段（字段不能 final）。改成：

```java
// TODO(注入改造): 测试改成显式装配后删除这个回退
return this.orderPaymentSupport != null ? this.orderPaymentSupport : new OrderPaymentSupport(...);
```

字段可 final、Spring 优先注入、测试里"没注入就现造"的行为不变。
**代价**：14 处过渡分支留在代码里（Order 4 / Member 4 / AfterSale 3 / Cart 3），属技术债。

### 4. 非 private 字段：脚本匹配不到

`MiniProgramBuyerController` 的注入字段是 **public**：

```java
public ConnectService connectService;
```

脚本只匹配 private，注解被删但字段没 final → Spring 不再注入 → 运行时 NPE。
单测和回归都没覆盖这些小程序接口，**是 SpotBugs 的 `NP_UNWRITTEN_PUBLIC_OR_PROTECTED_FIELD`
（buyer-api 9 条）指出来的**。改成 private final 后告警消失。

同类问题还有 5 个把 `@Autowired private T n;` 写在一行的文件，单独一批处理。

### 5. 测试用 setter / 空无参构造

迁移过程中删掉 6 个「只定义、无人调用」的测试 setter（`setMemberTokenGenerate`、
`setArticleService` 等），以及多处「无参构造 + 全参构造」组合里的空无参——
final 字段下空无参不合法。

---

## 四、测试侧的处理

| 情况 | 处理 |
|---|---|
| 测试 `new X()` 后反射注入 mock | 补构造器参数（传 null），反射注入保持不变 |
| final 字段能否反射赋值 | 实测 Java 25 下 `setAccessible(true)` 可写 final 实例字段 → 测试逻辑不用改 |
| 测试扫描 `@Autowired` 字段装配 mock | 改成扫描**构造器参数**（2 个测试类） |
| 测试断言字段名 | 改断言**类型名**（构造器注入的报错信息只有类型） |
| 测试直接构造控制器 | 改成 `new XxxController(service)` |

---

## 五、过程中犯的错（都记下来）

| 错 | 后果 | 发现方式 |
|---|---|---|
| 抽象基类直接加 Lombok | 7 个子类编译失败 | 编译 |
| 空无参构造被当成"有参构造" | `RedisCache` 缺构造器 | 编译 |
| 按行替换 `skip` 数错 | 测试的 mock 注册循环被删 | 测试失败 |
| 删 setter 误删类结尾 `}` | 语法错误 | 编译 |
| 参数个数按 final 字段算，忽略内部类字段 | `WechatPlugin` 补成 15 参（实际 8） | 编译 |
| `GoodsSearchService` 包名写错（在 search 不在 goods） | import 失败 | 编译 |
| 脚本把基类依赖算进子类自有依赖 | 构造器参数重复 | 编译 |

**共同点：全部靠编译或测试立即暴露，没有一条流到提交。**
这也是为什么每批都必须真编译 + 真跑测试，不能只看脚本输出。

---

## 六、门禁联动

- **ArchUnit 字段注入规则**：冻结基线 490.5 KB → 0 KB。0 KB 意味着规则从"允许存量"
  变成"零容忍"——以后任何新增 `@Autowired` 字段都会直接让架构测试失败。
- 每次迁移后重新冻结（`-Darchunit.freeze.refreeze=true`），确保基线只减不增。
- 质量预算（PMD/SpotBugs/覆盖率）每批都跑，口径变化都会在提交信息里说明
  （例如 `EI_EXPOSE_REP2` 全局排除，是构造器注入后的系统性误报，不是修了 bug）。

---

## 七、遗留债务

| 项 | 数量 | 说明 |
|---|---|---|
| 非赋值回退 TODO | 14 处 | 4 个服务的测试靠它；测试改显式装配后删除 |
| `LotteryServiceImpl` 的 `@Autowired` | 1 | 双构造器正确用法，长期保留 |
| 测试类里的 `@Autowired` | 35 | `@SpringBootTest` 正常用法，不在范围 |

---

## 八、S1 剩余三项（尚未开始）

| 项 | 现状 | 计划做法 | 风险 |
|---|---|---|---|
| `cn.hutool` 引用 | **499** | `CharSequenceUtil`→自有 Strings、`CollUtil`→Collections、`DateUtil`→java.time；已有 ArchUnit 规则挡新增 | 低（机械，但面广） |
| `BeanUtils.copyProperties` | **128** | → MapStruct（先支付/订单/店铺/会员） | 中（字段改名会静默失效，需逐字段核对） |
| `catch (Exception)` | **379** | 逐处归类：能抛就抛、兜底要日志+错误码；边界层白名单 | 中高（改动异常语义，必须有测试兜底） |

建议顺序：**hutool → BeanUtils → catch**。
hutool 最机械、且已有 ArchUnit 规则兜底；catch 改动最容易影响业务语义，放最后。

---

## 九、给下一步的经验

1. **先扫再迁**：每批先跑一个扫描脚本，分类「无构造器 / 有显式构造器 / 懒初始化 /
   非 private 字段 / 单行注解」，不同类型不同处理，比一把梭安全得多。
2. **每批一个域**：控制器批一次 552 字段是例外（它们最同质），其余按域 ≤ 200 字段。
3. **验证链路固定**：`编译 → 测试编译 → 全量测试 → 重新冻结 → pnpm regression → 质量预算`。
   其中 regression 抓到了单测抓不到的 Spring 装配问题（2 次）。
4. **脚本每次重建**：一次性迁移脚本不留在仓库（`.tmp-*.mjs`），避免被当成稳定工具。
5. **提交信息写清口径变化**：基线数字变大/变小要说明是"修了问题"还是"调整了口径"。
