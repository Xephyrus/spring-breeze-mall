# seller api 类型化状态

> 更新时间：2026-12-01
> 目标：对齐 manager README 里「API 放在 `src/api/`，返回类型显式声明」的约定
> 方法：先工具覆盖形状确定的调用，再人工处理需要 VO 的部分（同 manager 的 A 阶段）

## 一、结论

| 项 | 数值 |
|---|---:|
| api 文件 | 20 |
| 导出函数 / 常量 | 465 |
| 带显式泛型的请求调用 | **448** |
| 未标泛型的请求调用 | **0** |

`src/api/` 下所有请求调用现在都带 `<T>`；其中 **181 个详情类用 `VoRow` 兜底**
（`{ id?, [key: string]: unknown }`），需要精确结构时再逐模块建 VO。

## 二、覆盖明细

| 做法 | 泛型 | 数量 | 说明 |
|---|---|---|---:|---|
| 动作型 | `null` | 219 | `post/put/delete/*WithNoForm`，后端只返回确认，调用方不读 `result` |
| 详情兜底 | `VoRow` | 181 | 单对象返回；字段由后端契约决定，先用通用行类型 |
| 导出 / 下载 | `Blob` | 17 | `getRequest(url, params, "blob")` + `downloadBlob()` |
| 后端分页 | `PageRows` | 16 | URL 含 `getByPage` |
| 列表 | `VoRow[]` | 12 | URL 以 `/all`、`/list` 结尾 |
| 上传 | `string` | 3 | 返回文件访问地址 |

前 5 类是**脚本完成**（可重复执行、只覆盖形状确定的）；第 2 类的「兜底」是刻意选择，
理由见第四节。

## 三、类型地基

| 文件 | 内容 |
|---|---|
| `src/types/api.ts` | `Query` / `ApiParams` / `PageQuery` / `ApiResult<T>` / `ApiPage<T>` / `Id` |
| `src/types/vo/common.ts` | `VoRow` / `PageRows<T>` / `CategoryNode` / `RegionNode` |

调用示例：

```ts
getRequest<PageRows>("/goods/brand/getByPage", params)   // res.result.records 有类型
postRequest<null>("/goods/brand/insertOrUpdate", params)  // 只关心成功与否
getRequest<VoRow>(`/order/order/${id}`)                   // 需要字段时再局部断言
```

## 四、为什么不继续做精确 VO

要给 181 个详情接口逐一对上后端 VO，成本是：

- 每个模块要先读后端 `*VO` 类（seller 没有 manager 那样的 `VO-CONTRACTS.md` 沉淀）；
- 前端调用方大多只取 1-2 个字段，还会立刻 `as` 成表单模型，精确 VO 的收益被断言吃掉；
- 后端字段仍在演进，VO 会反复改。

manager 的 A 阶段也是停在同一位置（601 个函数标到 66%）。seller 这里用 `VoRow` 兜底，
至少能让「拼错字段名」「多写了一层 result」这类错误暴露出来，而不用 `any` 蒙混。

## 五、下一步（按收益排序）

| 方向 | 说明 |
|---|---|
| 高频模块建 VO | 商品、订单、采购：这三个模块的详情页读字段最多，优先建 VO 收益最高 |
| `ApiPage<T>` 落地 | 现在分页统一标 `PageRows`，若要带 `records: Goods[]`，把 `PageRows` 换成 `ApiPage<Goods>` |
| 请求层收敛 | manager / seller / buyer / im 各有一份 axios 实现，`packages/shared/src/http.ts` 是收敛目标（已有单测） |
