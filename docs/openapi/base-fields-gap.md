# 契约里的「基类字段缺口」清单

扫描时间：2026-12-08。扫描范围：`backend/framework/src/main/java`（实体、VO、DTO）+ 四份 OpenAPI 快照。

## 根因：不是 springdoc 的继承 bug，是主动隐藏

之前我把它描述成「springdoc 不展开继承字段」，**这个说法不准确**。真实原因是
`cn.breeze.mybatis.BaseEntity` 给 6 个审计字段都标了 `@Schema(hidden = true)`：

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

## 补扫：集合字段里嵌套实体（上一版清单漏了）

第一版扫描只匹配了 `private GoodsSku goodsSku;` 这种**单值**字段，漏掉了 `List<MemberBenefit>` 这类集合。
补扫后新增 **33 处集合嵌套**，涉及 27 个 VO/DTO：

| VO | 字段 | 实体 |
|---|---|---|
| `AdminUserVO` | `roles` / `menus` | `Role` / `Menu` |
| `ClerkVO` | `roles` / `menus` | `StoreRole` / `StoreMenu` |
| `CartVO` | `couponList` | `MemberCoupon` |
| `TradeDTO` | `canUseCoupons` | `MemberCoupon` |
| `CategoryVO` | `brandList` | `Brand` |
| `CouponVO` / `GroupBuyVO` / `FullDiscountVO` | `promotionGoodsList` | `PromotionGoods` |
| `CouponActivityDTO` | `memberDTOS` / `couponActivityItems` | `Member` / `CouponActivityItem` |
| `DistributionBuyerGradeListVO` | `grades` | `DistributionGrade` |
| `FreightTemplateVO` | `freightTemplateChildList` | `FreightTemplateChild` |
| `GoodsParamsDTO` / `GoodsParamsVO` | `categoryParameterList` | `CategoryParameter` |
| `LivePollingDataVO` | `goodsList` / `liveCoupon` / `liveCouponReceives` | `LiveGoods` / `LiveCoupon` / `MemberCoupon` |
| `MemberCurrentBenefitVO` / `MemberGradeDetailVO` | `benefits` | `MemberBenefit` |
| `OrderComplaintVO` | `orderComplaintCommunications` | `OrderComplaintCommunication` |
| `OrderDetailVO` / `OrderVO` | `orderItems` / `orderLogs` | `OrderItem` / `OrderLog` |
| `OrderPackageVO` | `orderPackageItemList` | `OrderPackageItem` |
| `ProcurementOrderVO` | `items` | `ProcurementOrderItem` |
| `RoleVO` | `roleMenus` | `RoleMenu` |
| `SeckillVO` | `seckillApplyList` | `SeckillApply` |
| `StockOutboundVO` | `items` | `StockOutboundItem` |
| `AfterSalePriceDetailDTO` | `joinPromotion` | `BasePromotions` |
| `AppointmentGoodsExtVO` | `slotTemplates` | `AppointmentSlotTemplate` |

好消息：**大部分实体已经有对应的扁平 VO**（S2 那轮的产物），所以改造不需要新建类，只需替换类型 + 映射：

| 已有 VO | 实体 | 缺 VO（需要新建） | 实体 |
|---|---|---|---|
| `MemberGradeVO` | `MemberGrade` | `PromotionGoods` | `PromotionGoods` |
| `MemberBenefitVO` | `MemberBenefit` | `FreightTemplateChild` | `FreightTemplateChild` |
| `GoodsSkuVO` / `GoodsSkuBriefVO` | `GoodsSku` | `CategoryParameter` | `CategoryParameter` |
| `ReceiptVO` | `Receipt` | `OrderPackageItem` | `OrderPackageItem` |
| `LiveRoomVO` | `LiveRoom` | `StockOutboundItem` | `StockOutboundItem` |
| `MemberCouponVO` | `MemberCoupon` | `ProcurementOrderItem` | `ProcurementOrderItem` |
| `OrderItemVO` / `OrderLogVO` | `OrderItem` / `OrderLog` | `AppointmentSlotTemplate` | `AppointmentSlotTemplate` |
| `RoleVO` / `MenuVO` / `RoleMenuVO` | `Role` / `Menu` / `RoleMenu` | `BasePromotions` | `BasePromotions` |
| `BrandVO` / `MemberVO` / `DistributionGradeVO` | 对应实体 | | |
| `LiveGoodsVO` / `LiveCouponVO` / `DistributionGoodsVO` | 对应实体 | | |
| `MemberAddressVO` / `StoreAddressVO` / `BillVO` | 对应实体 | | |
| `NoticeMessageVO` / `WechatMessageVO` / `WechatMPMessageVO` | 对应实体 | | |
| `DistributionRecruitApplicationVO` / `CouponActivityItemVO` / `SeckillApplyVO` | 对应实体 | | |

## 方案 B 进度

第一刀（已落地）：`PointsGoodsVO.goodsSku`、`BargainActivityGoodsVO.goodsSku` 从 `GoodsSku` 实体改为
新建的精简视图 `GoodsSkuBriefVO`（17 个字段，覆盖买家端读取的
`id/goodsName/thumbnail/price/quantity/intro/sellingPoint/goodsType/weight` 等）。

- 契约 diff 判定为**破坏性**（`goodsSku` 类型变了），已在 `breaking-allowlist.json` 登记 3 条并写明理由；
- `BargainActivityGoodsDTO` 暂未改：它要经 MapStruct 反向映射成 `BargainActivityGoods` 实体，
  动它风险大于收益；
- 后端 1050 测试、三端 typecheck、三端单测、质量闸全过。

下一批候选（按收益排序）：

1. `CartSkuVO.goodsSku`（购物车，`GoodsSku` 41 字段 × 每行）—— 但 `CartSkuVO` 的 Java 逻辑大量依赖
   实体方法（`rebuildBySku`、价格计算），要改成「逻辑用实体、序列化用精简视图」，工作量和风险都大；
2. `OrderDetailVO.orderItems` / `OrderVO.orderItems`（`OrderItem`）；
3. `LivePollingDataVO` 的三个集合 + `liveDetail`；
4. `AdminUserVO` / `ClerkVO` 的 `roles`/`menus`（已有 VO，纯替换）。

## 方案 B 第二批：（1）权限域 +（3）直播轮询

### 已改

| VO | 字段 | 由 → 改为 |
|---|---|---|
| `AdminUserVO` | `roles` / `menus` | `List<Role>` / `List<Menu>` → `List<RoleVO>` / `List<MenuVO>` |
| `ClerkVO` | `roles` / `menus` | `List<StoreRole>` / `List<StoreMenu>` → `List<StoreRoleVO>` / `List<StoreMenuVO>` |
| `LivePollingDataVO` | `liveDetail` | `LiveRoom` → `LiveRoomVO` |
| `LivePollingDataVO` | `goodsList` | `List<LiveGoods>` → `List<LiveGoodsVO>` |
| `LivePollingDataVO` | `liveCoupon` | `List<LiveCoupon>` → `List<LiveCouponVO>` |
| `LivePollingDataVO` | `liveCouponReceives` | `List<MemberCoupon>` → `List<MemberCouponVO>` |

这四类 VO 都是实体的**超集**（只多 `id` / `createTime`），所以响应字段没有丢失，
契约 diff 判为「类型变化」，已在 `breaking-allowlist.json` 登记 14 条。

直播部分还顺带改了缓存：`LivePollingDataCacheServiceImpl` 现在缓存的是展示视图，
不再把 `LiveRoom` / `LiveGoods` / `LiveCoupon` 实体（含后台配置字段）写进 Redis 并下发。

### 判定为「不做」的一处

| VO | 字段 | 原因 |
|---|---|---|
| `OrderDetailVO.orderItems` / `OrderVO.orderItems` | `List<OrderItem>` | 现有 `OrderItemVO` 只有 13/31 个字段，前端在读 `goodsName`（88 处）、`unitPrice`、`flowPrice` 等。换成 `OrderItemVO` 会直接丢字段，属于**倒退**。要做必须先补 VO 字段，另开一批。 |
| `OrderDetailVO.orderLogs` | `List<OrderLog>` | `OrderLogVO` 只缺 `createBy`，理论上可换；但它和 `orderItems` 在同一个外层 VO 里，等订单这块一起改更省事。 |

### 剩余

| 优先级 | 目标 | 说明 |
|---|---|---|
| 1 | `CartSkuVO.goodsSku`（`GoodsSku` 41 字段） | 收益最大，但购物车逻辑依赖实体方法，需要「逻辑用实体、序列化用视图」的改造 |
| 2 | `OrderVO` / `OrderDetailVO` 的 `orderItems` | 先补 `OrderItemVO` 到 31 字段，或另建 `OrderItemBriefVO` |
| 3 | `TradeDTO` 的 `canUseCoupons` / `memberAddress`、`CartVO.couponList` | 购物车链路，与上面的 `CartSkuVO` 一起做更合适 |
| 4 | 剩余集合嵌套（`CouponVO`/`GroupBuyVO`/`FullDiscountVO` 的 `promotionGoodsList`、`SeckillVO.seckillApplyList` 等） | 其中 `PromotionGoods` 等实体还没有扁平 VO，需先建类 |

## 方案 B 第三批：秒杀明细 + 购物车为何不做

### 已改：`SeckillVO.seckillApplyList`

`List<SeckillApply>` → `List<SeckillApplyVO>`（17 字段，是实体 15 字段的超集，只多 `id`/`createTime`/审核状态文案）。
赋值点在 `SeckillServiceImpl`，加一层 `PromotionConvertMapper::toSeckillApplyVO`。
契约 diff 判为类型变化，已在 allowlist 登记 2 条（manager / manager-store）。

### 判定不做：`CartSkuVO.goodsSku`

这一项是方案 B 里收益最大的（购物车每行 41 个字段），但**目前做不了**，原因是结构性的：

1. `CartSkuVO` 的 Java 逻辑大量依赖实体方法：`rebuildBySku`、`purchasePrice`/`utilPrice` 计算、
   分销计算、促销校验（`CartPromotionCheckSupport`、`CartCouponSupport` 等）都调
   `cartSkuVO.getGoodsSku().getPrice()` 这类方法；
2. **购物车数据本身以 `CartSkuVO` 的 JSON 形式存在 Redis 里**，读缓存后还要接着用实体字段做计算。
   如果把 `goodsSku` 换成精简视图（或加 `@JsonIgnore`），缓存回读时实体会丢，购物车逻辑直接崩。

也就是说，这里不是「换个类型」的问题，而是「缓存模型 = 响应模型」的问题。真要改，得先把
购物车缓存拆成独立的持久化模型（`CartSkuCache` 之类），再让响应走精简视图——那是独立一轮的改造，
不适合塞进现在的批次。

同理，挂在购物车链路上的这几个也一并跳过：

- `TradeDTO.canUseCoupons`（`List<MemberCoupon>`）
- `TradeDTO.memberAddress` / `storeAddress`
- `CartVO.couponList`（`List<MemberCoupon>`）
- `CartSkuVO.distributionGoods`

### 剩余清单

| 优先 | 目标 | 说明 |
|---|---|---|
| 1 | `OrderVO.orderItems` / `OrderDetailVO.orderItems` | 需先把 `OrderItemVO` 从 13 补到 31 字段（或建 `OrderItemBriefVO`） |
| 2 | `CouponVO` / `GroupBuyVO` / `FullDiscountVO` 的 `promotionGoodsList` | `PromotionGoods` 还没有扁平 VO，需先建类 |
| 3 | `OrderPackageVO.orderPackageItemList`、`StockOutboundVO.items`、`ProcurementOrderVO.items` | 对应实体都没有 VO，需先建类 |
| 4 | 购物车链路（`CartSkuVO` / `TradeDTO` / `CartVO`） | 需先拆缓存模型，见上 |

## 方案 B 第四批：订单 `orderItems` 为什么也不做

本来打算把 `OrderVO.orderItems` / `OrderDetailVO.orderItems` 换成 `List<OrderItemVO>`，
补齐 `OrderItemVO` 缺的字段即可。实际比对后发现**字段名对不上**，不是补字段能解决的：

| 实体 `OrderItem` | 现有 `OrderItemVO` |
|---|---|
| `goodsName` | `name` |
| `unitPrice` | 无（只有 `goodsPrice`） |
| `subTotal` / `tradeSn` / `flowPrice` / `priceDetail` | 无 |
| `cardsKeys` / `cardKeyFulfillStatus` … | 无 |

前端读取情况（`apps/*/src` 内计数）：

```
item.goodsName 88   item.skuId 59   item.goodsId 51   item.image 15   item.num 12
item.sn 11          item.unitPrice 6   item.specs 6   item.goodsPrice 2   item.flowPrice 1
```

如果直接换成 `OrderItemVO`，`goodsName` 会变成 `name`，88 处调用全挂；如果给 VO 补一个
`goodsName` 字段和实体同名，那 VO 里就同时有 `name` 和 `goodsName` 两套语义，比现状更糟。

**结论**：订单 `orderItems` 需要一次「统一字段命名 + 前端跟随」的重构，属于产品级改动，
不适合继续当作方案 B 的字段替换来做。

## 方案 B 收口评估

安全子集已经做完（3 批、6 个 VO、20 个字段），剩下的全部撞上结构性约束：

| 剩余目标 | 阻塞点 |
|---|---|
| `OrderVO` / `OrderDetailVO` 的 `orderItems` | 字段命名不兼容（见上） |
| `CartSkuVO` / `TradeDTO` / `CartVO` | 购物车缓存模型即响应模型 |
| `CouponVO` / `GroupBuyVO` / `FullDiscountVO` 的 `promotionGoodsList` | `PromotionGoods` 无 VO，实体字段多且被促销逻辑依赖 |
| `OrderPackageVO` / `StockOutboundVO` / `ProcurementOrderVO` 的 items | 对应实体均无 VO |
| `AfterSalePriceDetailDTO` / `AppointmentGoodsExtVO` | 分别是入参与预约域内部结构，收益低 |

**建议**：方案 B 到此收口。它的目标（不让接口整包吐实体）在收益明显的地方已经达成，
剩余部分要么需要先拆缓存模型、要么需要产品级字段重命名，继续硬推性价比很低。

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
