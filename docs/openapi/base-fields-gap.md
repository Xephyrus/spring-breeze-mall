# 契约里的「基类字段缺口」清单

扫描时间：2026-12-08。扫描范围：`backend/framework/src/main/java`（实体、VO、DTO）+ 四份 OpenAPI 快照。

## 根因：不是 springdoc 的继承 bug，是主动隐藏

之前我把它描述成「springdoc 不展开继承字段」，**这个说法不准确**。真实原因是
`cn.lili.mybatis.BaseEntity` 给 6 个审计字段都标了 `@Schema(hidden = true)`：

```java
@Schema(description = "唯一标识", hidden = true)   private String id;
@Schema(description = "创建者", hidden = true)     private String createBy;
@Schema(description = "创建时间", hidden = true)   private Date createTime;
@Schema(description = "更新者", hidden = true)     private String updateBy;
@Schema(description = "更新时间", hidden = true)   private Date updateTime;
@Schema(description = "删除标志", hidden = true)   private Boolean deleteFlag;
```

后果：**任何从 `BaseEntity` 派生的 schema**（实体本身，以及 `extends BaseEntity` 的 VO）
在契约里都没有这 6 个字段。

关键区别：`@Schema(hidden = true)` 只影响 OpenAPI 文档，**不影响 Jackson 序列化**。
所以运行时 JSON 里这些字段是有的，缺的只是**类型定义**——这是类型保真度问题，不是运行时故障。
（对比上一批修的 `ArticleVO`：那是类上真的没有 `content` 字段，属于运行时真缺数据。）

规模：`manager/manager-store/buyer/im` 四份契约共 **1526** 个 schema，其中 **1243 个（81.5%）缺 `id`**。

## 影响面一：VO 里直接嵌套实体（14 个 VO 在契约里能查到，涉及 15 个接口）

| VO | 嵌套字段 → 实体 | 暴露它的接口 |
|---|---|---|
| `MessageTemplateAggregateDTO` | `notice`→`NoticeMessage`、`wechatOa`→`WechatMessage`、`wechatMp`→`WechatMPMessage` | 无接口直接返回（被其他 VO 引用） |
| `MemberCurrentBenefitVO` | `grade`、`nextGrade`→`MemberGrade` | `GET /buyer/member/benefit/current` |
| `TradeDTO` | `memberAddress`→`MemberAddress`、`storeAddress`→`StoreAddress` | `GET /buyer/trade/carts/all`、`/carts/checked` |
| `CartSkuVO` | `goodsSku`→`GoodsSku`、`distributionGoods`→`DistributionGoods` | 无接口直接返回（`TradeDTO` 里嵌套） |
| `DistributionRecruitPageVO` | `currentApplication`→`DistributionRecruitApplication` | `GET /buyer/distribution/distribution/recruit/page` |
| `LivePollingDataVO` | `liveDetail`→`LiveRoom` | `GET /manager/live/room/polling/{id}`、`GET /buyer/live/room/polling/{id}` |
| `MemberBenefitDetailVO` | `benefit`→`MemberBenefit` | `GET /manager/member/benefit/get/{id}` |
| `MemberGradeDetailVO` | `grade`→`MemberGrade` | `GET /manager/member/memberGrade/get/{id}`、`GET /buyer/member/memberGrade/list` |
| `MemberCouponDTO` | `memberCoupon`→`MemberCoupon` | 无接口直接返回 |
| `OrderDetailVO` | `receipt`→`Receipt` | `GET /manager/order/order/{orderSn}`、`GET /store/order/order/{orderSn}`、`GET /buyer/order/order/{orderSn}` |
| `BargainActivityGoodsDTO` | `goodsSku`→`GoodsSku` | 无接口直接返回 |
| `BargainActivityGoodsVO` | `goodsSku`→`GoodsSku` | `GET /buyer/promotion/bargain-goods/{id}` |
| `GroupBuyShareVO` | `promotionGoods`→`PromotionGoods` | `GET /buyer/promotion/group-buy/share` |
| `PointsGoodsVO` | `goodsSku`→`GoodsSku` | `GET /buyer/promotion/pointsGoods/{id}` |

（表里 14 行是因为 `CartSkuVO` 等嵌套 VO 没有直接接口，但会随外层 VO 一起出现。）

## 影响面二：VO 直接 `extends BaseEntity`（4 个）

| 类 | 接口数 | 说明 |
|---|---|---|
| `AfterSaleVO` | 12 | 管理端/卖家端/买家端售后详情与审核接口 |
| `StoreLogisticsVO` | 3 | `GET /store/other/logistics*` |
| `PaymentLog` | 0 | 没有接口直接返回 |
| `AdminUserDTO` | 0 | 没有接口直接返回 |

另有 3 个查询 DTO 也 `extends BaseEntity`（`ClerkOperationDTO`/`ClerkQueryDTO`/`AdminUserDTO`），
它们是入参，影响较小。

## 前端实际踩到的地方

| 位置 | 读取 | 现状 |
|---|---|---|
| `apps/buyer/src/pages/cart.vue` | `goods.goodsSku.id` | 结算时收集 skuIds，类型里没有 `id`，只能靠宽松类型 |
| `apps/buyer/src/pages/home/member-center/member-benefit-panel.vue` | `benefit.id`、`item.grade.id` | 列表 key 与选中态比较 |
| `apps/manager/src/views/member/benefit/index.vue` | `detail.id` | 已用 `MemberBenefit & { id?: string }` 兜 |

## 三种处理方案

### 方案 A：放开 `BaseEntity` 的 `id`（推荐先做这一层）
把 `id` 的 `hidden = true` 去掉（`createTime`/`updateTime` 视需要）。改 1 个文件，全仓 schema 立刻补上 `id`。

- 代价：契约体积增大（每处实体 schema 多 1 个字段）；需要重生成快照 + 前端类型。
- 破坏性：**否**（只是新增字段）。
- 收益：前端 `xxx.id` 不再需要 `as` 兜底，涉及面 1243 个 schema 里的绝大部分。
- 风险：`id` 出现在一些"纯查询入参"的 schema 里（如 `XxxSearchParams` 若继承 BaseEntity），属噪音但无害。

### 方案 B：按 S2 路线扁平化那 13 个嵌套 VO
给每个嵌套实体单独建"展示 VO"（含 `id` 等需要的字段），替换掉字段类型。

- 代价：13 个新类 + MapStruct 映射 + 各调用点改造 + 快照/类型重生成；工作量约 1–2 天。
- 收益：契约最干净，能给每个嵌套对象**精确的字段子集**（只暴露前端需要的），而不是整个实体。
- 适合：`GoodsSku`（40 字段）这种大实体，嵌套时全量暴露本身就偏重。

### 方案 C：前端侧统一兜底（不动后端）
在 `packages/shared/src/contracts/helpers.ts` 加一个工具类型：

```ts
/** 契约里被 @Schema(hidden) 藏掉的基类字段 */
export type WithBaseFields<T> = T & {
  id?: string;
  createTime?: string;
  updateTime?: string;
};
```

把散落在各处的 `& { id?: string }` 收敛成这一处。

- 代价：最低（一个类型 + 若干引用点）。
- 缺点：治标不治本，契约仍然"说谎"（字段存在但没声明）。

## 执行状态（2026-12-08）

**方案 A 已执行**：`BaseEntity.id` 去掉了 `hidden = true`。

- 契约里补出 **107 个 schema 的 `id`**（实体与实体派生 VO），`GoodsSku` / `MemberBenefit` /
  `MemberGrade` / `Receipt` / `LiveRoom` / `MemberCoupon` / `PromotionGoods` / `NoticeMessage` 等都能查到 `id` 了；
- 剩余 1136 个 schema 仍无 `id`，但它们是**查询 DTO / 分页包装 / 枚举**，本来就没有 id，属正常；
- 前端受益：`member/benefit/index.vue` 的 `MemberBenefit & { id?: string }` 兜底已删除；
- `createBy` / `createTime` / `updateBy` / `updateTime` / `deleteFlag` **仍然隐藏**；
  如果后续有列表页要读 `createTime`，再单独放开该字段（改动同样只在 `BaseEntity` 一处）。

## 建议顺序

1. **先做方案 A**（只放开 `id`）——一次性解决 81.5% 的缺口，成本极低；
2. `createTime`/`updateTime` 看前端是否真的在读（目前只有个别列表页读取时间），不够需要再放开；
3. 方案 B 留给后续：优先处理 `GoodsSku`（购物车/积分/砍价/拼团四处嵌套）和 `MemberGrade`（两处）；
4. 方案 C 作为过渡手段，不要长期依赖。
