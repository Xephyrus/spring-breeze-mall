# 前端目录结构与文件命名

这份文档回答两个问题：**新文件放哪、叫什么。**
配套闸门是 `scripts/check-file-naming.mjs`（已接入 `ci:precheck`，只降不升）。

> 一句话结论：**文件名与目录名一律 kebab-case；全局样式在 `src/styles/`，
> 私有样式与组件同名同目录，目录级共享叫 `shared.scss`。**

> 配套文档：[`type-governance.md`](type-governance.md)（类型严格度）、
> [`naming-convention.md`](naming-convention.md)（**标识符**命名，如 `talkType` 而非 `talk_type`）。
> 本篇管的是**文件和目录**，别混。

---

## 一、为什么要有这条规则

同一件东西在不同端有不同的叫法和位置，是"看起来都能跑、接手就想骂"的典型：

| 现象（治理前） | 问题 |
|---|---|
| `manager/src/styles/`、`buyer/src/assets/styles/`、`im/src/assets/css/` | 全局样式三个位置，新人得先猜 |
| `style.scss` 出现在 4 个不同目录（29 处引用） | 搜"style.scss"出来一堆，分不清是哪个页面的 |
| `shopDetail.scss` / `ossManage.scss` / `memberDetail.scss` | 组件是 kebab（`shop-detail.vue`），样式是驼峰 |
| buyer 组件里 `@import '../../assets/styles/coupon.scss'` | 组件反向爬三层目录去引用全局样式 |
| seller `tpl_banner.vue` 等 32 个文件 | 同一目录下 `tpl-*.vue`（manager）与 `tpl_*.vue`（seller）两套写法 |

## 二、文件与目录命名：kebab-case

```text
✅ views/shop/wap/template/tpl-banner.vue
✅ composables/use-chat-session.ts
✅ styles/global-layout.scss
❌ views/shop/wap/template/tpl_banner.vue     （下划线）
❌ utils/buyerLogin.ts                          （驼峰）
❌ views/page-decoration/modelList/             （目录驼峰）
```

**组件名与文件名解耦**：文件叫 `talk-panel.vue`，组件仍是
`defineOptions({ name: "TalkPanel" })` —— Vue 官方推荐做法，不要为了对齐而改组件名。

### 例外清单（每条都能说出理由）

| 例外 | 位置/例子 | 理由 |
|---|---|---|
| `App.vue` | 各端根组件 | Vue 骨架固定名 |
| 纯数字页 | `views/error-page/403.vue`、`404.vue`、`500.vue` | 以 HTTP 状态码命名，纯数字 |
| 后缀约定 | `*.spec.ts`、`*.d.ts` | 测试与类型声明 |
| 语言代码 | `locale/lang/en-US.ts`、`zh-CN.ts` | BCP 47 语言标签，不能小写 |
| 压缩第三方脚本 | `views/live/utils/lib-generate-test-usersig-es.min.js` | 上游生成，改名破坏来源对应 |
| 自动生成 | `components.d.ts`、`env.d.ts` | 工具/框架约定 |
| 图标字体 | `assets/iconfont/iconfont.css` | iconfont 工具产物 |
| **uniapp 全部** | 见 §五 | 本轮冻结，页面路径写在 `pages.json` |

## 三、样式放哪里（三条规则）

| 类型 | 位置 | 例子 |
|---|---|---|
| **全局样式**（入口引入 / reset / variables / theme / element 覆盖） | `src/styles/` | `styles/common.scss`、`styles/variables.scss`、`styles/element.scss` |
| **目录级共享 partial**（同目录多个组件 import） | 该目录下 `shared.scss`（同目录唯一） | `page-decoration/wap/shared.scss` |
| **页面/组件私有** | 与组件**同名同目录** | `home.vue` + `home.scss`；`index.vue` + `index.scss` |

**明确禁止**

- 跨目录相对路径引用样式（`@import '../../assets/styles/coupon.scss'`）→ 用 `@/styles/...`
- 通用名 `style.scss` / `panel-common.scss` → 要么升为 `shared.scss`，要么改成组件同名
- 把页面样式放进 `assets/`

### 为什么"私有样式允许同目录"

不是"随处乱放"，而是**位置可预测**：看到 `shop-detail.vue` 就知道旁边有 `shop-detail.scss`，
删组件时不会漏删样式。全部内联进 `<style scoped>` 也可以，但会让 SFC 膨胀、diff 变噪 ——
所以规则是"允许同目录同名"，不是"必须内联"。

### 列表页样式约定（manager / seller）

两端 `common.scss` 已引入共享 [`packages/shared/src/styles/list-search.scss`](../packages/shared/src/styles/list-search.scss)。
写列表筛选 / 分页时**优先用这些 class**，不要在模板里堆重复 `style=`：

| class | 用途 |
|---|---|
| `.search` / `.search-form` / `.search-btn` | 筛选区外壳、表单、主按钮间距 |
| `.search-form` 内控件 | 默认宽 **240px**（特殊宽窄再覆盖） |
| `.page-row` | 分页行右对齐（常与 `.mt_10` 组合） |
| `.padding-row` / `.mt_10` / `.ml_10` 等 | 间距工具类（见各端 `common.scss`） |
| `.thumb-cover` + `--avatar` / `--goods` / `--rounded` | 列表缩略图 |

**不要**为单页发明新的全局工具类；多页重复、证据充分后再抽进 `list-search.scss` 或各端 `common.scss`。
偶发布局留页面私有 scss 或局部 scoped。

### 多行省略与跨端共享样式（2027-01 统一）

多行文本截断统一由共享包提供，不要再在各页面复制 `display: -webkit-box` / `-webkit-line-clamp` 六件套：

| 文件 | 用途 | 使用方式 |
|---|---|---|
| `packages/shared/src/styles/text-clamp.scss` | 全局工具类 `.wes-1`～`.wes-4`、`.wes-N--pointer`；保留旧名 `.div-zoom`（4 行） | 各端全局样式入口引入一次：buyer `global.scss`、manager / seller `common.scss`、im `global.scss`、uniapp `App.vue` |
| `packages/shared/src/styles/text-clamp.mixins.scss` | `@mixin wes-n($n, $break-all: false, $important: false)` | 在需要 scoped 或页面私有的 style 块内 import 后 `@include` |

```scss
@import "@spring-breeze/shared/styles/text-clamp.mixins.scss";

.goods-title {
  @include wes-n(2);
}

// 仅迁移前本来就声明了 break-all 的规则
.goods-name {
  @include wes-n(2, $break-all: true);
}

// 仅需要保留原有 !important 优先级的规则
.clamp3 {
  @include wes-n(2, $important: true);
}
```

约定：

- **每个 Vue `<style>` 块独立编译**：使用 `@include wes-n()` 的块必须在该块内 import mixin；只写在前一个 style 块不会生效。
- 默认不输出 `word-break`，避免全局改变英文、数字、订单号的换行行为；`$break-all` 仅用于保持迁移前已有的强制断行。
- 全局工具类只由入口引入一次，scoped 规则用 mixin，不要为了用一次 clamp 把整个 `text-clamp.scss` 引入到组件。
- 新代码用 `.wes-N`；`.div-zoom` 只是兼容旧模板的 4 行别名。

## 四、目录职责（四端统一）

| 目录 | 放什么 | 不放什么 |
|---|---|---|
| `api/` | 请求函数 + 请求/响应类型 | 业务逻辑 |
| `components/` | 可复用组件（按业务域分子目录） | 路由页面 |
| `composables/` | 组合式函数 `use-*.ts` | 普通工具函数 |
| `constants/` | 常量、枚举字典 | 运行时状态 |
| `libs/` | 与业务无关的基础设施（axios / validate / util / 懒加载） | 业务语义 |
| `styles/` | **全局样式** | 页面私有样式 |
| `types/` | 全局类型声明（`*.d.ts`、共享 VO） | 组件内局部类型 |
| `utils/` | 有业务语义的工具函数 | 第三方封装（放 `libs/`） |
| `views/` / `pages/` | 路由页面（可含页面私有 ts/scss） | 跨页面复用组件 |

> 已知差异（本轮不动，记录在案）：`im` 用 `core/` 放应用初始化（directives / global-component / icons），
> `manager` / `seller` 同类内容在 `libs/` 与 `plugins/`。两者职责重叠但不冲突，
> 合并需要动 9 处 import，收益低于风险，等下次有实质改动时一并处理。

## 五、uniapp：本轮冻结

uniapp 的不一致是量级最大的，但它有**路由耦合**：页面路径写在 `pages.json`（130 条），
135 个文件里有跳转调用 —— 改名必须逐条核对 URL，且没有本地构建兜底（走 HBuilderX）。

冻结基线（闸门守住，**不允许新增**）：

| 项 | 数量 |
|---|---:|
| 非 kebab 页面文件 | 111 |
| 非 kebab 目录 | 7（`msgTips`、`securityCenter`、`afterSales`、`cardKey` 等） |
| 样式归置违规 | 23 |
| `store/`（应为 `stores/`） | 1 个目录，107 处 `@/store` 引用 |

后续立项时的清单见 `scripts/check-file-naming.mjs --report`。

## 六、治理结果与踩过的坑

### 结果（2026-12 一轮）

| 端 | 非 kebab 文件 | 非 kebab 目录 | 样式归置 | 现在 |
|---|---:|---:|---:|---|
| manager | 0 | 2 → **0** | 9 → **0** | ✅ 归零 |
| seller | 35 → **0** | 0 | 3 → **0** | ✅ 归零 |
| buyer | 11 → **0** | 0 | 0 | ✅ 归零 |
| im | 0 | 0 | 7 → **0** | ✅ 归零 |
| uniapp | 111 | 7 | 23 | ⏸ 冻结 |

### 三个真实踩过的坑（下次别再踩）

1. **Windows 下目录 rename 会被拒绝**（`EPERM`，即使有完整文件权限）。
   可行做法：新建目标目录 → 逐个 `Move-Item` 文件/子目录 → `rmdir` 空目录。
   单文件改名不受影响。
2. **构建配置里的路径最容易漏**：`vite.config.ts` 的 `css.preprocessorOptions.scss.additionalData`
   给每个 SFC 注入 `@import "@/…/variable.scss"`。它不在业务代码里，搜索 `assets/css` 时看不到，
   但 relocation 后 `build` 会直接 sass ENOENT。**buyer 和 im 各踩了一次。**
3. **批量替换相对路径必须从长到短**：`../../../assets/styles/coupon.scss` 会被
   `../../assets/...` 先命中，拼出 `../@/styles/coupon.scss`。typecheck 抓不到（scss 不参与 TS），
   只能靠 `build` 暴露。**改完务必跑 build，不能只跑 typecheck。**

## 七、改名的操作约定

1. **先改文件，再改 import**：一次改完再跑 `typecheck` **和 `build`**（scss 路径错误只有 build 会报）。
2. **Windows 大小写不敏感**：`shopDetail.scss` → `shop-detail.scss` 这类改名要"先临时名、再终名"，
   否则可能留下旧文件（`git status` 会看到两个）。
3. **不动落库数据契约**：装修 JSON 的 `type: "tpl_banner"`、`bk_color` 等字符串键一律不动 ——
   文件名与数据里的类型字符串是两件事。
4. **manager 的视图路径由后端菜单驱动**：`libs/lazy-loading.ts` 用 `import.meta.glob` 按路径查表。
   改 `views/**/*.vue` 的文件名/目录名前，先看 `VIEW_ALIASES`，必要时加别名（比改数据库安全）。
5. **改视图路径要同步菜单数据**：`breeze_menu` / `breeze_store_menu` 的 `front_route` 就是视图相对路径，
   改了文件却没加迁移，菜单点开就是空白（`check-menu-views` 会报出来）。
   新增迁移时记得用「先按 id、再按旧值」的精确匹配，可重复执行。
6. **改完跑闸门**：`node scripts/check-file-naming.mjs`，数字降了就把基线调低一起提交。

> 菜单与视图的一致性由 `scripts/check-menu-views.mjs` 守住（已接入 `ci:precheck`）：
> 它把 SQL 迁移里的 INSERT / UPDATE（含 `REPLACE(...)` 批量改名）依次应用，得到每行最终的
> `front_route`，再到 `apps/{manager,seller}/src/views/` 下找文件（含 `index.vue` 兜底 + 各端别名表）。
>
> 目前没有登记例外（`KNOWN_MISSING` 为空）。新增例外必须在脚本里写明原因，
> 并在这里同步说明，否则闸门会形同虚设。

## 八、验证

```bash
# 统计与明细（用来降基线）
node scripts/check-file-naming.mjs --report

# 按基线校验
node scripts/check-file-naming.mjs

# import 大小写一致性（Windows 通过、Linux 失败的典型原因）
node scripts/check-case-sensitivity.mjs

# 全量门禁
corepack pnpm ci:precheck
```
