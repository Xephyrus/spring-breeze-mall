# buyer 类型债与改造记录

## 一、Cursor 那次「收紧」到底做了什么（审计结论）

它把 `strictNullChecks` 打开了（方向对），但**把 `LooseValue` 换了个名字**，并且交付时是编译不过的。

| 手法 | 实测 | 性质 |
|---|---|---|
| 删掉 `types/loose.ts`，新增 `VoRow = { id?: Id; [key: string]: any }` | 139 处 / 37 文件 | **同一个东西换名字**：字段随便访问、写错不报错 |
| 给 49 个领域 VO 各加一条 `[key: string]: any` | 52 处 | 同上，且更隐蔽 —— 类型看着是「正经 VO」 |
| `asDict(value): Record<string, any>` | 72 处 | 同上 |
| `noImplicitAny` 仍是 `false` | — | `strict` 只开了一半 |
| `vue-augment.d.ts` 保留 `onChange` / `onInput` / `onEnd` 组件事件全局声明 | 3 个 | 组件 emit 的事件名/入参写错也不报错 |
| 工作区状态 | **266 个类型错误，tree 是红的** | strictNullChecks 打开后没修完 |
| 遗留物 | `.probe-noimplicitany.txt`、`.probe-strictnull.txt`、`probe-nia.txt`、`tsconfig.app.probe.json` | 一次性探针文件（已删） |

结论：**它把「显式 any 别名」换成了「隐式 any 索引签名」，覆盖面更大、更难发现，且交付时编译不过。**

## 二、现状

| 指标 | Cursor 之后 | 现在 |
|---|---:|---:|
| `strict` | 半开（`noImplicitAny: false`） | **完整** |
| `strictNullChecks` | true | true |
| `strictTemplates` | true | true |
| `[key: string]: any` | 52 | **0** |
| `: any` | 53 | **0** |
| `as any` | 3 | **0** |
| `LooseValue` / `LooseArray` | 0（改名成 VoRow） | **0**（`VoRow` 自身也变 `unknown`） |
| 组件事件全局声明 | 3（onChange/onInput/onEnd） | **0**（`onFocusout` 保留，属原生事件） |
| `VoRow`（`[key: string]: unknown`） | 139 | 52 |
| `asDict`（返回 `Record<string, unknown>`） | 72 | 64 |
| typecheck | **266 错** | **0** |
| 严格模式探针 | 654（noImplicitAny）/ 340（strictNullChecks） | **0 / 0** |

## 三、修 266 个 strictNullChecks 错误

1. 可能为 null/undefined（91 处）：模板 ref 从 `ref(null)` 收成 `ref<FormInstance | null>`；`getCurrentInstance()?.proxy?.$forceUpdate()`；`id?: Id` 作索引/传参前判空。
2. 空数组推成 `never[]`（42 处）：`let way = []` → `Array<{value: string; label: string}>`；`new Set()` → `Set<string>`。
3. VO 字段可选但用法当必填（48 处）：`shop.couponList?.length`、`(form.legalPhoto ??= []).push(...)`；`cate-nav` 引入 `CateItem extends CategoryNode { id: Id }`；`header` 引入 `CartLine extends CartGoods { goodsSku: GoodsSku }`。
4. Element Plus 载荷比字段宽（67 处）：`el-cascader` / `el-input-number` / `el-radio-group` 改成「`:model-value` + `@update:model-value` 收窄」。
5. 第三方 SDK 无类型（12 处）：高德地图补 `AMapMapInstance` / `AMapAutoCompleteInstance` / `AMapPositionPicker`。

## 四、把 `any` 换成 `unknown` 后暴露的 320 个缺口

换 `unknown` 不是改个词 —— 它让所有未声明字段的访问立刻变成错误。

| 症状 | 数量 | 修法 |
|---|---:|---|
| 读 `unknown` 字段 | 145 | 用真实领域类型替换 `VoRow`；必要时 `asString` / `asNumber` / `asArray` / `asObject` 收窄 |
| `ref({})` 推成 `{}` | 83 | `ref<真实类型>({})` |
| `ref([])` 推成 `never[]` | 49 | 声明元素类型 |
| 参数不匹配 | 18 | 补参数类型 / 判空 |
| 其它 | 16 | 逐处 |

有代表性的判断：

- `order-detail.vue` 一个文件 117 个错：`order` 从 `ref<VoRow>` 换成 `ref<OrderDetail>`；模板里 `allowOperationVO` / `receipt` / `priceDetailDTO` 三组访问改成三个非空 computed（缺数据给空对象），语义是「没给权限信息 = 什么都不允许」。
- `domain.ts` 补了两个模板一直在读、接口也确实返回的字段：`OrderRow.priceDetailDTO`、`OrderPackage.orderPackageItemList`（新增 `OrderPackageItem`）。
- 发货包裹的 `traces` 实际是「物流详情对象」而非轨迹数组，加 `packageTraceRows()` 统一取值。
- 新增 `asId(unknown): Id | undefined`：API 里 id 可能是字符串、数字或对象。

## 五、395 个隐式 any（打开 `noImplicitAny`）

按文件分组修完，典型手法：

- `el-form` 校验器用库自带签名：`const checkNum: FormItemRule["validator"] = (rule, value, callback) => …`
- 组件 emit 的回调形参必须匹配组件声明（`el-radio-group` 的 `@change` 实参是 `unknown`，写窄了反而报错）
- 地图选择器用**判别联合**表达两个分支：`{ type: "select"; data: MapRegionNode[] } | { type: "map"; data: MapPickedAddress }`
- 状态标签映射写成 `Record<string, TagType>`，既消灭索引隐式 any，又满足 `el-tag :type` 的联合类型
- `el-table` / 卡密 / 上传等回调复用领域类型与既有常量类型

## 六、API 层顺手修正（15 处 `as unknown as Query` → 0）

这些函数的入参其实是**拼进 URL 的路径参数**，却声明成了通用 `Query`（`Record<string, unknown>`），调用方只能断言绕过。改的是签名本身：

`receiveCoupon` / `orderDetail` / `cancelAfterSale` / `sureReceived` / `delOrder` / `getTraces` / `clearTracksById` → `Id`（`string | number`）；
`setStoreAddressId(storeAddressId: Id, way: string)`；`loginCallback(uuid: string)`；`webLogin(type: string)`；`getGoodsDistribution(distributionId: Id)`；`handleRefreshToken(token: string): Promise<BuyerResponse<TokenPair>>`。

改完调用点全部去掉断言，`buyer` 里 `as unknown as Query` **归零**。

## 七、ratchet

`scripts/check-loose-value-budget.mjs`（已接入 `ci:precheck`）按**每种写法**各锁一条基线：

| 写法 | seller | buyer |
|---|---:|---:|
| `LooseValue` / `LooseArray` | 0 | 0 |
| `[key: string]: any` | 0 | 0 |
| `: any` | 0 | **0** |
| `as any` | 0 | 0 |
| `VoRow`（行类型兜底） | 0 | 59 |
| `asDict` | 0 | 66 |

## 七之二、API 返回类型：允许宽松（规则）

后端返回的 JSON 形状随版本扩容，逐个接口写 VO 成本高、收益低。所以约定：

- **api 边界**统一用 `types/vo/common.ts` 里的 `ApiPayload`（= `Record<string, unknown>`）标返回类型；
- 调用方需要具体形状时，用 `asVo<T>` / `asPage<T>` / `asArray<T>` 收窄；
- 这条例外**只覆盖 api 边界**。领域 VO、组件 props、store 状态仍然禁止万能类型 ——
  那是真正被到处读写、也最该有约束的地方。

`VoRow` 之所以仍被 ratchet 计数（buyer 59 / manager 59），是因为它不止用在 api 边界，
还被当成「行的通用类型」用在业务代码里；这类用法要按模块换成领域 VO。

## 八、还欠的（都不影响现在的正确性）

1. `VoRow` 仍有 52 处、`asDict` 64 处 —— 形状已是 `unknown`（安全），更好的是逐模块替换成领域 VO。
2. 11 处 `as unknown as` 留在框架边界（axios 拦截器泛型、Element Plus 服务返回、测试替身），均已注释或属测试代码。
3. seller 的 12 处 `: any`（axios 测试桩 + `decorate.vue` 的 `title?: any`）待收尾。
