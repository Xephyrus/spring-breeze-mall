# 阶段总结：契约清理 + 测试补强 + 缺陷扫描

**范围**：`dae6f421..22da9fdf`，共 **30 个提交**、79 个文件、+6058 / −1710 行。
（`dae6f421` 是「前端接口调用漂移检查」；本阶段从它开始，到 `22da9fdf` 的缺陷扫描记录为止。）

---

## 1. 结论

| 维度 | 阶段开始 | 现在 | 变化 |
|---|---|---|---|
| framework 用例 | 1239 | **1413** | +174 |
| 全部后端用例（执行数） | 1449 | **1583** | +134 |
| 行覆盖率（质量闸口径） | 26.09% | **28.61%** | +2.52pp |
| PMD | 106 | **105** | −1 |
| SpotBugs | 209 | 209 | — |
| 宽捕获 | 384 | 384 | — |
| 修复的生产缺陷 | — | **7 个** | 见 §4 |
| 新增静态闸 | 2 个 | **3 个** | 见 §5 |

全部用例分布：framework 1413、manager-api 101（跳过 14）、buyer-api 61（跳过 7）、
im-api 25、architecture-tests 12。

> 覆盖率有两种口径：质量闸（`check-java-quality.mjs`）报 **28.61%**，
> jacoco 原始合计为 30.36%，差异来自闸门对生成代码/委派 SQL 的排除，见
> [QUALITY-GATES.md](QUALITY-GATES.md) §3.3。

---

## 2. 主线一：前端契约清理

### 2.1 新增第三层契约保护

`check-api-usage-drift.mjs`（`pnpm api:usage:check`）：把前端 `request({url, method})`
和 `getRequest("/path")` 的调用，与 OpenAPI 快照对账。

它在这个阶段里**自己修了 6 次**，每次都值得记：

| 缺陷 | 表现 |
|---|---|
| 漏扫 `apps/seller`（写死成 `manager-store`） | 扫描量 374 → 418 |
| 把 `.vue` 路由配置的 `url:` 当接口调用 | 566 处误报 |
| 前缀已知但路径缺失被静默跳过 | 改为报问题 |
| 只认 `export function`，漏 `export const fn = (` | 半边调用不可见 |
| query 里的拼接被当路径段 | `/members/sign?time=` 被判不存在 |
| `${base}` 模板被剥成残段 | `/chances` 等被判不存在 |
| 只按模块**文件名**统计引用 | manager 的调用算到 seller 头上 |
| 应用前缀未参与匹配 | 76 处"未归属"里 52 处是规则问题 |
| 注释掉的代码被当真实调用 | 虚报十余条 |

**当前结果**：1106 处调用，可映射 1094、豁免 11、疑似 0、未归属 0、exit 0。

### 2.2 清理成果

| 项 | 数量 |
|---|---|
| 删除未被引用的 api 导出 | **108 个**（88 + 20） |
| 删除孤儿页面 | 6 个（uniapp 4 + seller 1 + 1 个空目录） |
| 整块清掉的半成品功能 | 2 个（uniapp 面容/指纹登录、seller 草稿箱） |
| 命名预算下调 | `apps/uniapp` files 111→108、dirs 7→6 |
| VoRow 预算下调 | manager 57→56 |

**「前端先行、后端未实现」的功能**（已登记 [BACKLOG.md](BACKLOG.md)）：

积分兑券（三端 UI 齐全、后端零实现，上游 `lilishop` 也没有）、
钱包支付密码（前端路径错 + 服务端从不校验）、
manager/seller 的 11 处调用不一致（其中 5 处是「卖家端只读接口被前端当可写」）。

---

## 3. 主线二：后端测试补强（16 个测试类、+174 例）

按「核心链路 + 覆盖最低」挑目标，每批都做**变异验证**：

| 类 | 行数 | 用例 | 变异 | 修出的缺陷 |
|---|---|---|---|---|
| `OrderPriceServiceImpl` | 44 | 5 | 2 | — |
| `CartTradeCacheSupport` | 46 | 10 | 2 | — |
| `PromotionGoodsRepository` | 45 | 10 | 3 | — |
| `SeckillServiceImpl` | 70 | 9 | 2 | — |
| `GroupBuyServiceImpl` | 129 | 11 | 2 | — |
| `PointsGoodsServiceImpl` | 96 | 12 | 2 | **1** |
| `BargainActivityGoodsServiceImpl` | 124 | 14 | 2 | — |
| `OrderStatusSupport` | 214 | 13 | 2 | — |
| `SkuFreightRender` | 105 | 13 | 2 | — |
| `CouponRender` | 82 | 13 | 2 | **1**（两处） |
| `MemberCouponSignServiceImpl` | 146 | 10 | 2 | — |
| `RsaKit` | 135 | 14 | 2 | — |
| `WxPayKit` | 767（198 可执行） | 24 | 2 | — |
| `CommissionRender` | 42 | 9 | 2 | **1** |
| 直播服务（空集合） | — | 4 | 1 | **3** |
| 验证码配置 | — | 3 | — | **1** |

---

## 4. 修掉的 7 个生产缺陷

| # | 位置 | 症状 | 触发条件 |
|---|---|---|---|
| 1 | `PointsGoodsServiceImpl.removePromotions` | `UnsupportedOperationException` → 500 | 删除时有一个 id 已被别处删掉（控制器传 `Arrays.asList` 定长列表） |
| 2 | `CouponRender.checkMemberExistCoupon` | `ConcurrentModificationException` → 500 | 购物车残留 ≥2 张券 |
| 3 | `CouponRender.renderCoupon` | 同上 | 同上（且删除的元素不在末位） |
| 4 | `CommissionRender` | NPE + 结算价错配 | `skuList` 为空，或多件商品时读的是第一件的促销信息 |
| 5 | `LiveCouponServiceImpl.saveBatchLiveCoupon` | `IndexOutOfBounds` | 清空优惠券后保存 |
| 6 | `LiveGoodsServiceImpl.saveBatchLiveGoodsArray` / `removeLiveGoods` | 同上 | 清空商品后保存 / 删除已被删掉的项 |
| 7 | `VerificationServiceImpl.checkCreateVerification` | `IndexOutOfBounds` → 500 | 管理员未配验证码图片（现改为明确业务错误） |

另有 **1 处已定位未修**：`DistributionMemberImportServiceImpl.importExcel`（无事务）
调用本类 `@Transactional importOneRow`，逐行导入失去原子性。
两种修法都要改事务边界，见 [DEFECT-SCAN.md](DEFECT-SCAN.md) §9。

---

## 5. 新增的静态闸

| 闸门 | 命令 | 保护什么 | 自检 |
|---|---|---|---|
| 前端类型 | `pnpm ui:typecheck` | 五个应用的 `vue-tsc`（此前**完全不在 CI 里**） | 变异注入验证 |
| 遍历中改集合 | `pnpm java:iterate:check` | `ConcurrentModificationException` 那类写法 | **每次运行先自检**（4 段样本） |
| 接口调用漂移 | `pnpm api:usage:check` | 前端调不存在的接口 | 注入漂移验证 |

三者都已接进 `ci:precheck`。

---

## 6. 文档产出

| 文档 | 内容 |
|---|---|
| [BACKLOG.md](BACKLOG.md) | 待办与待决策集中登记（积分兑券、钱包密码、76→24 处契约不一致、草稿箱、其他） |
| [DEFECT-SCAN.md](DEFECT-SCAN.md) | 8 类缺陷模式的扫描方法、结果、**检测器自身的误报教训** |
| [API-USAGE-DRIFT.md](API-USAGE-DRIFT.md) | 第三层契约检查的规则、24 处核实、与上游 lilishop 的对照 |
| [QUALITY-GATES.md](QUALITY-GATES.md) | 闸门清单 + §3.4（前端类型盲区）+ §3.5（遍历改集合） |
| `README.md` | 技术栈与协议徽章（版本均对过 `pom.xml`/catalog/`package.json`） |

---

## 7. 方法：这一阶段真正学到的

1. **先建闸，再批量删。** 前端类型闸门上线后立刻在下一批抓出一次误删（`exchangePointsCoupon`）；
   如果顺序反过来，就是"删错了没人知道"。
2. **删除脚本必须校验前后数量。** 用括号配对删函数时把后续函数一起吞了
   （`goods.ts` 10→3、`trade.ts` 25→3），靠导出数比对当场发现；第二版改用 TypeScript AST。
3. **变异测试能测出"无效用例"。** 23 个变异里 2 个曾存活，根因相同：
   用例落在边界内的"顺利路径"上（整除的续重、末位删除的集合）。
4. **`contains` 只能证明"条件在"，不能证明"条件对"。** 方向性语义（时间窗先后、取整方向）必须断言顺序。
5. **门禁报"未归属"时，先怀疑规则，再怀疑代码。** 76 处里 52 处是匹配规则问题。
6. **检测器必须自检。** 缺陷扫描器三次把自己的误报当结论：
   `Map.get()` 误判成 `Optional.get()`、方法声明误判成调用、按方法名匹配命中同名方法。
7. **静态检查做不了一般性类型推断就别硬做。** 事务自调用检测需要类型解析，
   硬用正则的结果是 171 条噪音；这类只能引入 AST，否则不做。
8. **功能记录表不能当"已实现"的依据。** 上游 README 写着"积分兑换优惠券已完成"，后端零实现。
9. **预算类闸门两个方向都管。** 删了代码必须同步下调预算，否则额度虚高。
10. **覆盖率到一定阶段是"边际收益递减"的。** 每批 +0.1~0.2pp 时，
    价值已经从"发现缺陷"转到"防回归"，此时更该按风险挑目标（状态机、金额、资金流）。

---

## 8. 下一步（按优先级）

> 需要产品/运维/技术负责人拍板的项，已整理成可逐条回答的清单：[PRODUCT-DECISIONS.md](PRODUCT-DECISIONS.md)。


| 优先级 | 事项 | 前置 |
|---|---|---|
| **P0** | **审计上游 88 个后端提交里的缺陷修复** —— 已出结论：**3 个同类缺陷确认存在**，1 个（退款重复累计）不成立 | [UPSTREAM-AUDIT.md](UPSTREAM-AUDIT.md) |
| **P1** | **移植积分兑券**（上游已实现，接口路径与我们前端一致） | 见 [UPSTREAM-SYNC.md](UPSTREAM-SYNC.md) §1 |
| 高 | `DistributionMemberImportServiceImpl` 的事务边界 | 需确认「逐行原子」还是「整批原子」 |
| 高 | 契约层 11 处不一致（卖家只读被当可写） | 需产品回答「商家端是否允许改类目/单位/审核商品/代付」 |
| 中 | 积分兑券、钱包支付密码 | 需产品决定做还是删 |
| 中 | V17 迁移预发验证 | 需预发库权限，清单已备 [V17-VERIFICATION.md](V17-VERIFICATION.md) |
| 低 | N+1（76 处） | 建议先接 APM 看真实慢点，再针对性优化 |
| 低 | 剩余 0% 覆盖的薄封装（微信 API 工具类） | 收益低，暂不做 |
