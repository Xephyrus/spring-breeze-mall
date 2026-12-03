# 代码风格：可读性优先

> 命名规范见 [`naming-convention.md`](naming-convention.md)，目录规范见 [`project-layout.md`](project-layout.md)。
> 本文管**排版与代码形态** —— 目标是让人扫一眼就能读懂，而不是把屏幕填满。

---

## 一、为什么单独定这份规范

`apps/im` 里曾经出现过这些问题，都不是"能不能跑"的问题，而是**读起来费劲**：

| 现象 | 实际例子 |
|---|---|
| 死代码长期堆积 | `talk-panel.vue` 里 `onCopy` 一个函数 **85 行**，从未被调用 |
| 导入即不用 | `import { asVo }`、`import OtherLink`、`import { ContextMenuEntry }` |
| 声明即不用 | `const userId = ref(0)`、`const page = ref(1)` |
| 工具替换留下的字面量 `\n` | `clickTab: (id, data, index) =>\n clickTab(...)` 被拼成一行 |
| 一行塞多件事 | 对象属性、语句、注释挤在一起，改一处要看半天 |

这些问题的共同点：**不影响运行，但持续消耗每个读代码的人**。所以单独立规范、并让工具兜住能兜的部分。

## 二、硬规则（可检查）

### 1. 未使用的代码零容忍

- **局部变量、参数、导入、类型**只要没用到，就删。
- `apps/im` 已开启 `noUnusedLocals` / `noUnusedParameters`，`typecheck` 会直接失败。
- 其它端尚未开启（历史包袱），但**新代码不要留**；迁移到该端时同步开启。

```ts
// ✗ 导入即不用
import { asVo } from "@/types/vo";

// ✗ 声明即不用
const userId = ref(0);

// ✓ 需要保留但确实不用（回调签名占位）
emit(_event: string, data: unknown) {}
```

> 用 `_` 前缀表示"签名要求但我不使用"，TS 与 ESLint 都默认放行。

### 2. 不要保留注释掉的代码

要留就留能解释"为什么"的注释，不要留死代码——需要时从 git 历史找。

```ts
// ✗
// const oldHandler = () => { ... };
// editor.on("init", oldHandler);

// ✓ 说明约束，而不是留尸体
// TinyMCE 在容器进入 DOM 之前 init 会拿到空节点（表现为编辑区塌陷），所以放到 onMounted
```

### 3. 禁止字面量 `\n`

自动化替换容易把换行写成字符 `\n`，看起来像一行、实际少了一个换行，读代码时非常刺眼。
**出现即视为错误**，改回真正的换行。

## 三、排版规则（评审时检查）

### 1. 一个对象，一行一个属性

```ts
// ✗ 挤在一起
const channels = { COUPON_CENTER: "coupon", SECKILL: "seckill", GROUP_BUY: "group" };

// ✓ 多属性就换行
const channels = {
  COUPON_CENTER: "coupon",
  SECKILL: "seckill",
  GROUP_BUY: "group",
};
```

> 例外：三元表达式里的 `{ a: 1 }` 这类**单属性**对象可以内联。

### 2. 声明之间留空行，相关的聚在一起

```ts
// ✗
const page = ref(1);
const pageSize = ref(13);
const emojiItem = computed(() => emoticonStore.items);
const pageTotal = computed(() => emojiItem.value.length / pageSize.value);

// ✓
const page = ref(1);
const pageSize = ref(13);

const emojiItem = computed(() => emoticonStore.items);
const pageTotal = computed(() => emojiItem.value.length / pageSize.value);
```

### 3. 一行只做一件事

```ts
// ✗
if (!id) return; if (!name) return; const x = 1;

// ✓
if (!id) return;
if (!name) return;
```

### 4. 函数超过 ~50 行或嵌套超过 3 层，就抽出去

`onCopy` 那 85 行如果当初拆成「取消息」→「拼文案」→「写剪贴板」三步，就不会沉淀成一坨。
判断标准很朴素：**能不能用一句话说清这个函数在干什么**。说不清就拆。

### 5. 注释紧贴被注释的代码

中间隔了空行或别的语句，读者就不知道注释在说谁。删除代码时**一并删除它的注释**。

### 6. 模板里不要堆积长表达式

```vue
<!-- ✗ -->
<span v-if="a && b || c && !d || e.f === 'x' && g.length">{{ h ? i : j }}</span>

<!-- ✓ 抽成 computed，命名表达意图 -->
<span v-if="shouldShowBadge">{{ badgeText }}</span>
```

## 四、自动化程度

| 规则 | 是否已自动检查 |
|---|---|
| 未使用代码 | ✅ im 的 `typecheck`（`noUnusedLocals`/`noUnusedParameters`） |
| 字面量 `\n` | 人工评审（可 grep `\\n` 复核） |
| 一行一属性 / 空行 / 一行一事 | 人工评审 |
| 函数长度 / 嵌套深度 | 人工评审 |

> 为什么排版规则不做自动检查：项目里存量代码量大，加 ESLint 排版规则会一次产出上千条告警，
> 要么被迫关闭、要么被迫大范围格式化（冲掉 git blame）。所以**存量靠评审、新代码按本规范写**，
> 等某个端整体重构时再一次性格式化。

## 五、给其它端的落地建议

`apps/im` 已经完成清理并开启检查。其余端建议按同样顺序推进：

1. 打开 `noUnusedLocals` / `noUnusedParameters`，看错误清单规模
2. 逐文件清理（注意：`vue-tsc` 会正确识别模板里的使用，所以报出来的都是真死代码）
3. 清理完成后把开关留在配置里，防止回潮
## 六、为什么未使用代码没有全自动清理

`apps/im` 是人工逐处清理的（501 行）。后来尝试把同样的清理脚本化推广到
manager / seller / buyer，结果**三次都删坏了代码**，记录了原因，避免下次重犯：

| 尝试 | 结果 |
|---|---|
| 按名字删除声明 | `map` / `res` / `router` 这类同名不同作用域的标识符，删错了那一个 → 引用处报 `Cannot find name` |
| 按 tsconfig 的 `noUnusedLocals` 扫 `.vue` | **误报**：只在 `<template>` 里使用的变量被判为未使用（如 `addrContent`、`mapSearch`），删掉后模板报 `Property does not exist` |
| 只扫 `.ts`（避开模板误报） | 仍会误删**被 `.vue` 使用的导出**（如 `api/index.ts` 的 `getHomeNotice`、`api/order.ts` 的 `getTracesList`）—— `.ts` 检查看不到 `.vue` 的引用 |

**结论：`noUnusedLocals` 只在「整个应用一起检查」时才可靠**（含 `.vue` 与 `.ts`，
像 `apps/im` 现在的 `typecheck` 那样），但它对「只在模板里用」的变量有已知误报，
所以：

1. **可以**把 `noUnusedLocals` 当作**回归闸门**：开启后 `typecheck` 会拦住新增的死代码；
2. **不可以**把它当作**批量删除的指令**：报出来的每一条都要人工确认，
   尤其要检查两处 —— `<template>` 里是否用到、是否被 `.vue` 引用（导出符号）。

所以其它三端的清理只能逐个文件人工做，不能一把梭。
### 实测结论（三端）

按 `noUnusedLocals` 统计：manager 155、seller 70、buyer 85。逐条核对后发现
**绝大多数是误报**，真实死代码只有 7 处（4 个未使用参数 + 2 个未被读取的变量 + 1 个未使用的局部数组）。

误报的主要来源是**模板引用**：

```vue
<el-form ref="searchFormRef" />
```
```ts
const searchFormRef = ref(null); // ← vue-tsc 认为"未读取"
```

`ref="xxx"` 是字符串，不构成对变量的引用，`vue-tsc` 统计不到，于是把这类
"只被模板 ref 使用"的变量判成未使用。批量删除会直接把模板 ref 打断
（表现为 `Property 'xxx' does not exist`）。

**所以：**
- `apps/im` 的 501 行是逐条确认后删的（那里没有这种模板 ref 用法）
- 其余三端目前只修了 7 处真实问题，`noUnusedLocals` 没有开启 —— 开了也只会
  产出大量误报，反而掩盖真问题
- 将来要清理这三端，得先解决"模板 ref 计数"问题（升级 vue-tsc 或改用
  `defineTemplateRef`/`useTemplateRef` 这类显式 API），再谈自动化
## 七、长函数怎么拆：四段法

`scripts/check-fn-length.mjs`（已接入 `ci:precheck`）按花括号配对统计函数体行数，
单函数超过 **100** 行就报警；各端预算**只降不升**，当前四端均为 **0**。
（治理前最长 441 行的 `useChat`，中间曾卡在 manager 2 / seller 1。）

拆的时候不必凭直觉，按下面四段找边界，通常一次就能拆干净：

| 段 | 特征 | 拆成 |
|---|---|---|
| 前置校验 | 「不满足就提示并中止」，无副作用 | `checkXxx(): boolean` |
| 参数组装 | 从多个 ref / 表单里读值，拼成请求体 | `buildXxxPayload(): Payload` |
| 提交 | 调一个或几个 API，处理 loading | `submitXxx(payload)` |
| 后处理 | 跳转、刷新列表、关闭弹窗 | `afterXxxSuccess()` |

### 实例：`save()` 从 338 行拆起

原文自带 `// 1.` `// 2.` `// 3.` 编号 —— 写的人其实已经知道能分段。第一步只抽最安全的
那两段（纯校验，无副作用，typecheck 就能覆盖）：

```ts
/** 规格项 / 规格值查重；命中时跳转价格页并提示，返回 true 表示应中止提交 */
function checkSkuDuplicates(): boolean { … }

/** 分类下的必填商品参数是否都已填写 */
function checkRequiredParams(): boolean { … }

function save() {
  if (submitLoading.value) return;

  if (checkSkuDuplicates()) return;
  if (checkRequiredParams()) return;

  form.validate(async (valid, fields) => { … });
}
```

> 注意：抽成 `: boolean` 之后，内部的提前返回要写 `return true`（表示「中止」），
> 不能保留裸 `return;` —— 否则返回值语义和签名对不上。

### 顺序建议

先拆**纯校验**，再拆**组装**，最后才动**提交**那段。原因：
- 纯校验没有副作用，拆错会被 typecheck 或测试发现
- 提交段与十几个局部变量耦合，拆错表现为「参数漏传」「跳转顺序错」，
  typecheck 抓不到，只能靠人工核对

## 八、重复实现优先于长函数

`autoNormalizeRows()` 曾在 manager 与 seller 各有一份 104 行实现；现已抽到
`packages/shared` 的 `normalizeDecorationRows`（行列表 / 选中态 getter·setter /
`createRow` / `onModified` / 重入锁盒共 7 参），两端只留薄包装。

**发现这种重复时，先对齐再考虑抽取**：对齐成本极低，能立刻消除「改一边忘另一边」的风险；
抽取到 `packages/shared` 需要先把组件内状态改成显式参数，是独立的一次重构，不要顺手做。

> 实际抽取时用的签名（7 个参数）：`rows` 可变行列表、`getSelectedRowId` / `setSelectedRowId`、
> `getSelectedCompId`、`createRow`、`onModified`、`normalizing`（重入锁盒）。
> 选中态用 getter/setter 而不是传 ref，是为了让 shared 不依赖 vue 的响应式实现。

## 九、案例：useChat 拆分与两轮算法回归

直播间聊天组合式函数是"看起来像巨型函数、实际内部已经拆过"的典型：441 行里是 20 个小函数，
被外层括号包住才被长度检查算成一个。处理顺序值得复用：

1. **先建特征测试**（不动源码）：mock 腾讯云 IM SDK，用假实例手动触发
   `SDK_READY` / `MESSAGE_RECEIVED` / `KICKED_OUT`，把当前行为钉死，包括**疑似 bug 的行为**
   并标注「描述现状」。
2. **按职责搬迁**，一个模块一次提交，每步跑同一套测试证明行为等价。
3. **再做算法回归**：不看实现、先写期望，与现状对比后修缺陷（**历史代码不一定对**）。

### 模块职责（含二次拆分）

| 模块 | 职责 |
|---|---|
| `live-chat/connection.ts` | IM 连接门面（接线，自身 <100 行） |
| `live-chat/im-auth.ts` | 凭证解析、登录、等待 `SDK_READY` |
| `live-chat/im-events.ts` | 事件绑定与 SDK 回调 |
| `live-chat/im-history.ts` | 入群、首屏历史 |
| `live-chat/im-init.ts` | 初始化编排与清理 |
| `live-chat/im-session-ctx.ts` | 子模块共享的显式依赖包（避免巨型闭包） |
| `live-chat/message-list.ts` | 去重、按时间排序、100 条上限裁剪 |
| `live-chat/scroll.ts` | 贴底判定、滚到底、未读清零 / 会话复位 |
| `live-chat/format-message.ts` | 原始消息 → 渲染用消息；`isDisplayableMessage` |
| `live-chat/types.ts` | 类型与常量 |

同批清零闸门时：`printElement` 抽出 `print-invoice-styles.ts`；seller `createField` 改为模块级工厂表。

### 第一轮回归（F1–F6）

| 编号 | 问题 | 说明 |
|---|---|---|
| F1 | 无 `messageId` 的消息互相顶掉 | 判重是 `item.messageId === message.messageId`，两边都 `undefined` 时成立 |
| F2 | 重新初始化不清空列表 | `resetSessionState()` 不动 `messageList`，切直播后上一场消息残留 |
| F4 | 未读数从不自增 | 三处置 0、零处 `+=`，徽标永远不出现；且新消息无条件强制回底，打断上滑阅读 |
| F5 | `prepend` 分支无人调用且裁剪语义错 | 删的是"插入前数组末尾"，既不是最新也不是最早 |
| F6 | 翻页状态从未被触发 | `hasMoreHistory` / `nextReqMessageID` / `if (nextReqId)` 全是死的 |

### 第二轮回归（历史「能跑」仍不对）

| 问题 | 说明 |
|---|---|
| 校验失败先 `reset` | 缺凭证也会清空上一场消息 → 先校验再清会话 |
| 登录失败半成品实例 | 失败后仍挂事件 → 失败时 teardown |
| 具体错误被盖住 | 「登录失败」被「初始化失败」覆盖 → 保留已有 `initError` |
| `waitForSdkReady` 超时漏摘监听 | 超时也必须 `off` |
| 历史 vs 实时过滤漂移 | 拉历史不丢空文本 → 共用 `isDisplayableMessage` |
| 先删后排的裁剪 | 已满时插入更旧消息会挤掉仍该保留的次旧条 → **先 sort 再 splice** |
| 重复投递仍加未读 | `addMessageToList` 返回是否写入；未写入不加未读 |
| F2 不完整 | 重 init 只清列表，`isAtBottom` / `unreadCount` 残留 → 一并复位 |
| 列表 `:key="messageId"` | 无 id 消息 key 冲突 → `messageId \|\| anon-${idx}-${time}` |

**教训**：`unreadCount` 这类"只写不读"的状态，静态检查抓不到（它确实被读了），
只有把"用户上滑时来消息"这个场景写成测试，才会发现徽标永远不亮。
特征测试保搬迁等价；**算法回归**要故意质疑历史行为，否则 F2 半截、裁剪顺序这类问题会漏网。

### 用脚本切代码块时的三条硬规则

长函数拆分常借助脚本按行切片，但这类脚本一旦写错就是**语法静默损坏**。
今天的实际教训（三次切坏、三次回退）：

1. **先完整读一遍目标区块，再写脚本**
   不读就切，等于盲改。`buildMultiSku` 那次就是因为没数清楚 `return;` 的层级。
2. **括号配对必须明确起算点**
   ```js
   // ✗ 从 `} else {` 这行开始数：行内有 } 和 {，depth 先 -1 再 0，第一行就"闭合"
   for (let i = elseIdx; i < lines.length; i++) { … }

   // ✓ 从 else 行之后起算，并把起点的 { 计入
   let depth = 1;
   for (let i = elseIdx + 1; i < lines.length; i++) { … }
   ```
3. **`return` 的转换规则要按缩进通配，不能写死空格数**
   ```js
   // ✗ 只覆盖一种缩进，深层嵌套的 return; 会漏掉
   body.map((l) => (/^\s{4}return;$/.test(l) ? "    return null;" : l));

   // ✓ 保留原缩进
   body.map((l) => l.replace(/^(\s*)return;$/, "$1return null;"));
   ```

补充：抽成 `: boolean` 的函数后，`return;` 在 TS 里**不报错**（`undefined` 可赋值给 `boolean` 的宽松场景），
但语义变成"返回 false"，调用方会继续往下走 —— **必须人工核对每个 return 语句**。