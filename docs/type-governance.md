# 前端类型治理：口径、边界与已放弃的尝试

这份文档记录 spring-breeze-mall 四个前端应用的**类型严格度治理**结果。它不是「怎么用 TS」的教程，
而是回答三个问题：

1. 现在的口径是什么、有没有守住？
2. 哪些地方**故意**还是宽的，为什么？
3. 哪些看起来该改、实际改了会亏？—— 都试过，记录在此，免得后人重走。

> 一句话结论：**业务类型必须有形状；后端下发的整套 DTO / 页面 JSON 允许宽；「宽」只允许用
> `unknown`，不允许用 `any`。**

---

## 一、现在的口径

| 端 | `typecheck` | `LooseValue` | `LooseRecord` | `VoRow` | `asDict` | `[key:string]: any` | `: any` | `as any` |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| **seller** 商家端 | 0 错 | **0** | **0** | **0** | **0** | **0** | **0** | **0** |
| **buyer** PC 买家端 | 0 错 | **0** | **0** | 59 | 66 | **0** | **0** | **0** |
| **manager** 平台端 | 0 错 | 23 | 35 | 59 | **0** | **0** | **0** | **0** |
| **im** 客服端 | 0 错 | **0** | **0** | **0** | **0** | **0** | **0** | **0** |

`seller` 与 `im` 两端**已无任何万能类型**。

数字不是靠肉眼守的：`scripts/check-loose-value-budget.mjs`（已接入 `ci:precheck`）对
**7 种写法 × 4 个端 = 28 条基线**逐条检查，且**只允许降、不允许升**——只要实际值比基线少，
脚本会失败并要求你把基线调低（防止有人偷偷放松）。

## 二、三类边界：什么该写死，什么可以宽

治理过程里反复出现的判断只有三类。按这个分类，每个 `any` 都有明确去处。

### 1. 业务类型 —— 必须写形状

领域对象、组件 props、store 状态、函数入参。这是**真正被到处读写、也最该有约束**的地方。

判断方法：**如果你能说出这个对象有哪几个字段，就该写出来。**

例子：

```ts
// 改前：谁都能往里塞任何字段
type GoodsRow = LooseRecord;

// 改后：模板读什么就写什么
type GoodsRow = {
  id?: string | number;
  goodsName?: string;
  goodsType?: string;
  marketEnable?: string | boolean | number;
  authFlag?: string | number;
  price?: string | number;
  original?: string | number;
};
```

写出来的收益往往不是「类型好看」，而是**暴露真 bug**：`goods.vue` 把数字 id 直塞
`FormData.append`（只接受 `string | Blob`），`goods-review` 里
`row.memberId || row.buyerId || row.userId || row.member_id` 三个历史字段名，
`shop-detail` 的 `legalPhoto` 是逗号分隔字符串却喂给 `el-image` 的 `preview-src-list`（要数组）——
这些在 `any` 下全都静默通过。

### 2. 后端整套 DTO / 页面 JSON —— 允许宽

字段上百个、随版本扩容、团队并不拥有它的演进。逐个写 VO 成本高、收益低，且极易写成
「抄一遍字段名」的自我欺骗。

允许的形式**只有一个**：`Record<string, unknown>`（读字段得到 `unknown`，必须收窄），
**不允许** `any` / `Record<string, any>`（读出来直接当任何类型用）。

属于这一类的（都是有意的）：

| 位置 | 是什么 |
|---|---|
| `manager/libs/axios.ts` 的 `<T = LooseValue>` | api 泛型默认值 |
| `manager/types/api.ts` 的 `ApiResult<T>` / `ApiPage<T>` | api 结果壳 |
| `manager/utils/use-table.ts` 的 `<T = LooseValue>` | 列表页泛型默认值 |
| `manager/views/order/order-detail.vue` 的 `OrderDetailInfo` | 订单详情 DTO（文件内已注明） |
| `manager/views/page-decoration/**` 的楼层 `data` | 装修器下发的页面 JSON |
| `buyer/types/vo/common.ts` 的 `VoRow` / `asDict` | buyer 的行类型兜底（见第四节） |

四端另外都导出了 `ApiPayload = Record<string, unknown>`，作为 api 边界**唯一允许的宽松点**。

### 3. 第三方库的类型垫片 —— 能修就别垫

典型是 `declare module "js-audio-recorder";`：一行字把整个库变成 `any`。

实际情况是：**这个包自带了正确的 `index.d.ts`**，只是 `package.json` 没有 `types` 字段，
TS 解析不到。处理方式是照包内真实 API 补一份声明（`im/src/types/js-audio-recorder.d.ts`），
而不是垫 `any`。垫完之后 `recorder` 是 `Recorder | null`，9 处调用点全部需要判空——
而这 9 处原本都是潜在的空指针。

同类还有：`vuedraggable`（自带 d.ts 声明 `emits: any[]`）、`tinymce`（项目已声明 `TinyMceEditor`
却仍用 `LooseValue`）、Element Plus 的宽回调载荷（`el-tabs` v-model、`el-switch`、`el-date-picker` 等，
正确做法是 `:model-value` + `@update:model-value="(v) => x = 收窄(v)"`）。

## 三、试过但**主动回退**的改动

这几条都是「看起来该改」，实际改了亏。记录下来，避免重复劳动。

| 改动 | 结果 | 结论 |
|---|---|---|
| `manager/libs/axios.ts` 的 11 处 `<T = LooseValue>` → `unknown` | **206 个错误** | api 泛型默认值，属数据边界 |
| `manager/utils/use-table.ts` 的 `<T = LooseValue>` → `unknown` | **269 个错误** | 每个列表页的 `data` 都变 `unknown[]` |
| `manager/views/order/order-detail.vue` 的 `OrderDetailInfo` → `Record<string, unknown>` | 21 个错误 | 模板密集读 DTO，改宽即全红；文件内已注明是数据边界 |
| `page-decoration` 楼层 `data` 收成结构化接口 | 报错呈爆炸式 | 楼层 JSON 形状随组件类型变，属页面 JSON |

判断标准很简单：**如果一次改动炸出上百个错误，那不是「代码不严格」，而是「这个边界本来就该宽」。**
正确动作是**回退并在文档里写明原因**，而不是硬扛——硬扛的代价通常是一堆 `as unknown as`，
比原来的 `any` 更难读。

## 四、已知遗留

| 项 | 位置 | 说明 |
|---|---|---|
| `VoRow` / `asDict` 各 59 / 66 处 | `buyer` | buyer 的行类型兜底。按第一节分类属「api 边界」，暂留；若要清，应按模块换成领域 VO（seller 已完整做过一遍，见 `225fe0e`） |
| `VoRow` 59 处 | `manager` | 同上 |
| `LooseValue` 23 / `LooseRecord` 35 | `manager` | 集中在 `page-decoration`（楼层 JSON）与 `order-detail`（订单 DTO） |

**建议：如无明确收益，不要再碰这几项。** 若将来要动，先看第三节。

## 五、新代码怎么写

1. **能说出字段就写出来。** 不要为省事写 `Record<string, unknown>`。
2. **api 返回值用 `ApiPayload` / `unknown`，不要用 `any`。** 需要具体形状时在调用处
   用 `asVo<T>` / `asPage<T>` / `asArray<T>` 收窄（四端都导出了这套助手）。
3. **函数入参宁可 `unknown` 再收窄，也不要 `any`。** 前者编译器会逼你判空，后者不会。
4. **第三方库缺类型时，照它真实 API 补声明，不要垫 `any`。** 垫 `any` 等于关掉整个库的检查。
5. **不要新增全局兜底类型**（`[key: string]: any` 的全局事件、`LooseValue` 别名、
   全局 catch-all 组件事件）。im / manager 的 `vue-augment.d.ts` 里各删过 10 个万能事件，
   删完才发现里面有几个是**从未触发过的死监听**。
6. **提交前跑 `corepack pnpm ci:precheck`。** 基线只降不升，改了宽类型会立刻红。

## 六、怎么验证

```bash
# 单端类型检查
corepack pnpm --filter @spring-breeze/<app> typecheck

# 宽类型预算（28 条基线，只降不升）
node scripts/check-loose-value-budget.mjs

# 全量门禁（含 lint / test / build / 基线）
corepack pnpm ci:precheck
```

## 七、配套文档

| 文档 | 管什么 |
|---|---|
| [`docs/naming-convention.md`](naming-convention.md) | **命名**：camelCase 规范、四类例外（落库 JSON / 第三方配置 / 第三方协议 / 数据来源）、`check-naming.mjs` 闸门 |
| 本文 | **类型严格度**：万能类型的口径、三类边界、已回退的尝试 |
