# OpenAPI 快照

这里存放三个后端服务（manager-api / buyer-api / im-api）的接口契约快照，用于在 CI 里拦住
**破坏性接口变更**。它们由脚本生成，不要手改。

## 为什么要有快照

接口契约此前只有 Swagger UI 能看。改了参数名、删了响应字段、把可选参数改成必填——代码能编译、
测试能过、前端上线才炸。快照入库后，CI 会把「这次提交的快照」和「基线提交的快照」做 diff：

- **破坏性**：删接口 / 删参数 / 新增必填参数 / 请求体从可选变必填 / 响应少字段 / 响应字段类型变化
- **新增**：加接口 / 加可选参数 / 响应多字段（不阻断）

## 怎么生成

生成需要启动三个服务（springdoc 是运行时按已注册的 HandlerMethod 生成文档的），
所以要在有 MySQL / Redis 的环境执行：

```bash
# 起服务（没起就自己起，生成完关掉）
pnpm openapi:snapshot

# 复用已经在跑的服务
node scripts/openapi-snapshot.mjs --no-start
```

产出本目录下的四个文件：

| 文件 | 来源 | 分组 |
|---|---|---|
| `manager.json` | manager-api `/v3/api-docs/manager` | 管理端 |
| `manager-store.json` | manager-api `/v3/api-docs/store` | 商家端 |
| `buyer.json` | buyer-api `/v3/api-docs` | 买家端 |
| `im.json` | im-api `/v3/api-docs` | IM |

## 为什么 CI 不自己生成

backend.yml 跑在 `ubuntu-latest` 上，没有 MySQL / Redis（集成测试默认跳过），
起不了应用就生成不了文档。所以 CI 只做两件不需要数据库的事：

1. **新鲜度**：`contract.sha256` 记录了「决定契约的源码」的哈希（三个 api 模块的 `controller/**`、
   framework 的 `entity/**` 与 `common/vo/**`）。源码变了但快照没重新生成 → 哈希对不上 → 报错，
   提示先跑 `pnpm openapi:snapshot`。
   为什么不看「git diff 里有没有 docs/openapi」：有些改动能不改变契约（例如补 `@Validated`），
   重新生成也不会产生 diff，按文件变更判断会误报。
2. **破坏性 diff**：`git archive` 取出基线提交里的快照，和当前快照对比，有破坏性变更就红。

确实需要不兼容变更时，本地跑 diff 看清单，提交说明里写清迁移方案，并在 PR 里说明。

## 破坏性变更的判定口径

`check-openapi-diff.mjs` 把「破坏性」限制在调用方会直接炸的几类：

| 破坏性 | 例子 |
|---|---|
| 接口被删除 | `GET /x` 没了 |
| 参数被删除 / 从可选变必填 / 新增必填参数 | `pageSize` 从可选变必填 |
| 请求体从可选变必填 | `@RequestBody(required=false)` → `@Valid @RequestBody` |
| 响应里的字段被删 / 字段类型变化 | `BrandVO.name` 没了 |
| **响应体外形变化** | `List<X>` → `ResultMessage<List<X>>`（接口还在、字段没少，但 JSON 结构变了） |

最后一条是补上的：只比「字段有没有少」会漏掉最常见的破坏——响应从数组变成 `{success,result}` 包裹。
判口径是「形状 + 顶层 schema 名」，字段增删仍按上面的粒度分（加字段算新增、删字段算破坏）。

## 确实要破坏兼容时：登记放行

不要关掉门禁。在 `docs/openapi/breaking-allowlist.json` 里逐条登记：

```json
{
  "entries": [
    {
      "spec": "manager.json",
      "operation": "GET /manager/goods/brand/all",
      "reason": "裸返回 List 改为 ResultMessage 包裹；前端 5 处调用已按 Array.isArray 兼容"
    }
  ]
}
```

`reason` 要写清「为什么必须破坏」和「调用方怎么迁移」。未登记的破坏性变更照样让 CI 变红。

## 本地对比

```bash
# 对比基线提交（默认 origin/main 里的版本需要自己 checkout 出来）
node scripts/check-openapi-diff.mjs --base <旧快照目录>

# 确认是有意的破坏，临时放行
node scripts/check-openapi-diff.mjs --base <旧快照目录> --allow-breaking
```

## 快照是规范化过的，而且只保留结构

`openapi-snapshot.mjs` 会：

1. **递归排序对象键**，对 `required` / `tags` / `parameters` 这类语义无序的数组排序，
   去掉 `servers`（带端口）——否则同一份文档两次生成会出现大量纯噪声 diff；
2. **删掉人类可读描述**（`description` / `summary` / `title` / `example` / `externalDocs` / `x-*`），
   只留契约结构：路径、方法、参数名、`required`、类型、枚举、schema 字段；
3. **单行压缩**（`JSON.stringify` 不带缩进）。缩进本身占这份快照近一半体积，
   而结构 diff 由 `check-openapi-diff.mjs` 负责、不依赖文本行，所以不追求人眼可读。

体积从 2.57MB 降到约 1.0MB。

**保留** `operationId`（SDK 生成的锚点）与 `tags`（按模块分组）——两者不是散文。

**一个坑**：删描述必须按「位置」判断，不能只按 key 名。`properties` 下面的 key 是业务字段名，
确实有 DTO 的字段就叫 `description` / `title`（`TimedTaskVO.description`、`StoreMenu.title`）。
按名字全局删会把这些真实字段删掉，破坏性 diff 门禁当场报了 58 项。

## 契约指纹

> 指纹在计算前会把文件内容统一成 LF 再哈希。`.gitattributes` 强制 `eol=lf`，CI（Linux）
> checkout 出来全是 LF，而开发机的 Windows 工作区可能残留 CRLF——不归一化的话，同一份代码在两边
> 会算出不同指纹，CI 会误报「上百个文件改了」。2026-12-08 修过一次这个坑（当时误报 672 个文件）。


`contract.sha256` 是生成快照时顺带写出的，一行一个文件（`sha256 相对路径`，按行排序）。
它让 CI 在没有数据库的情况下也能判断「快照有没有跟上源码」。

本地随时可以自查：

```bash
node scripts/check-openapi-freshness.mjs          # 过期则 exit 1 并列出变更文件
node scripts/openapi-fingerprint.mjs              # 只更新指纹（不重启服务）
```

## 生成前端类型

`scripts/gen-api-contracts.mjs` 把快照转成 TypeScript 类型，输出到
`packages/shared/src/contracts/`（`manager.d.ts` / `manager-store.d.ts` / `buyer.d.ts` / `im.d.ts`）。

```bash
pnpm api:types          # 生成/覆盖
pnpm api:types:check    # 校验是否最新（已接进 ci:precheck）
```

前端按路径别名引用：

```ts
import type { components, paths } from "@spring-breeze/shared/contracts/manager";

// 实体：直接用后端 schema，不再手写一份
type BrandVO = components["schemas"]["BrandVO"];

// 接口响应：用「路径 + 方法」定位，而不是 operationId
// （operationId 由 springdoc 按方法名生成，重名会加 _2/_3 后缀，新增同名方法就会漂移）
type BrandListResponse = paths["/manager/goods/brand/all"]["get"]["responses"][200]["content"]["*/*"];
```

## 前端类型化的推进情况

`apps/manager` 的 API 层已逐域接入契约（见 `docs/QUALITY-PLAN.md` 的 S2 第 55–63 批）。
判断某个调用该不该标类型，只有一条标准：**契约里能不能推导出具体形状**。

| 情况 | 做法 |
|---|---|
| 返回具体 VO / 分页 / 数组 | 标 `ApiResult<PathResponse<paths, "/路径", "get">>` |
| 后端返回 `ResultMessage<Object>`（Map、任意 JSON） | 保持宽松，并在函数上方写明原因 |
| 写接口返回 `ResultMessage<null>` | 标 `null` |
| 端点在后端根本不存在 | 删掉（若是唯一入口，先确认零调用） |

### 推进过程中暴露的两类系统性问题

**1）基类字段被 `@Schema(hidden = true)` 隐藏。**
`BaseEntity` 把 `id` / `createTime` / `updateTime` / `createBy` / `updateBy` / `deleteFlag` 全标了 hidden，
所以任何从它派生的 schema 在契约里都没有这些字段（运行时 JSON 里其实有，属类型保真度问题）。
完整清单与处理方案见 [base-fields-gap.md](./base-fields-gap.md)。
实体型 schema 会丢 `BaseEntity` 的 `id` / `createTime` 等；例如 `MemberBenefit` 的 schema 里没有 `id`，
前端编辑只能用 `MemberBenefit & { id?: string }` 兜。
真正的解法是让 VO 扁平化、不要在 VO 里直接暴露实体——S2 已经把「Controller 返回值」扁平化了，
但「VO 内部嵌套的实体」还没处理完。

**2）VO 字段缺失会让页面静默失败，而且可能造成数据损坏。**
实例（已修复）：`ArticleVO` 原本只有 `id/title/articleCategoryName/sort/openStatus`，没有 `content` 和 `categoryId`，
但编辑文章页读取 `res.result.content` 并把它提交回去——打开编辑器内容永远是空的，
保存就会把原内容覆盖成空；卖家端公告详情也因此永远渲染空白。
现在 `ArticleVO` 补上了 `categoryId` / `content` / `type`（列表 SQL 只 select 部分列，列表里 `content` 为 null），
并有 `ArticleVoMappingTest` 守住映射。

这类问题**不会**被 typecheck 发现（页面读的是宽松返回值），只有把 API 层类型收紧之后才会暴露出来——
这就是逐域类型化的主要收益。

冒烟用例：`apps/manager/src/api/contracts-smoke.ts`——类型对不上时 `typecheck` 先报错。
