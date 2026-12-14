# 前端命名规范

这份文档回答一个问题：**一个标识符该用哪种写法。**
配套闸门是 `scripts/check-naming.mjs`（已接入 `ci:precheck`，只降不升）。

> 一句话结论：**代码层一律 camelCase；只有「会落库的 JSON 契约」与「第三方协议字段」保留原样，
> 且必须逐键登记。**

---

## 一、为什么要有这条规则

项目起源是 breeze-shop，IM 前端那部分沿用了老代码的字段名。结果出现这种情况：

```ts
export interface TalkRecord {
  messageType: string | number;   // 后端 camesCase
  talk_type: string;              // 老代码 snake
  receiver_id: string | number;   // 老代码 snake
  msg_text?: string;              // 前端自己造的
  ...
}
```

**同一个接口里两套写法并存**，读代码的人要不断切换；更要命的是它掩盖了
「哪些字段来自后端、哪些是前端自己拼的」这个关键信息
（`index_name` 其实是前端用 `${talk_type}_${receiver_id}` 算出来的，不是后端字段）。

## 二、规则

| 对象 | 写法 | 例子 |
|---|---|---|
| 变量 / 参数 / 局部常量 | camelCase | `talkId`、`receiverId` |
| 对象字段 / 类型成员 / 接口属性 | camelCase | `interface TalkItem { indexName: string }` |
| 组件 props / emits / 插槽名 | camelCase | `defineProps<{ talkId: string }>()` |
| 函数 / 方法 | camelCase | `formatTalkItem()` |
| 类型 / 接口 / 枚举 | PascalCase | `TalkRecord`、`MessageType` |
| 真常量、枚举字典的 key | SCREAMING_SNAKE_CASE | `WAIT_REFUND`、`DEFAULT_ROW_STYLE` |
| 文件 / 目录 | kebab-case | `talk-panel.vue`、`use-chat-session.ts` |
| **后端 Java 字段与 JSON** | camelCase | `private String talkId;` |

**判据只有一句**：这个标识符是**我们自己的代码**，还是**别人的契约**？

## 三、四类「可以保留下划线」的例外

例外不是「懒得改」，是「改了会破坏别的东西」。每条都必须能回答「破坏了什么」。

### 1. 会落库的 JSON 契约

装修页的楼层 JSON、表单设计器的字段定义，都会被原样存进数据库。
改键名等于改数据格式，必须配数据迁移。

| 位置 | 键 | 存在哪 |
|---|---|---|
| `apps/manager/src/views/page-decoration/**` | `bk_color`、`ad_drawer`、`tpl_ad_list`… | 页面装修 JSON |
| `apps/seller/src/views/shop/wap/**` | 同上（`bk_color`…） | 店铺装修 JSON |
| `apps/seller/src/constants/system-form.ts` | `field_key`、`field_type`、`field_label`、`hint_text`、`sort_order`… | 商品/预约的表单定义 |
| `apps/manager/src/views/sys/setting-manage/setting/oss-setting.vue` | `m_endpoint`、`m_accessKey`、`m_secretKey`、`m_bucketName`、`m_frontUrl` | MinIO 设置（后端 `OssSetting` 字段名 → 系统设置表） |

> 决策记录：这几处**本次不改**，保留原键名并在此登记。
> 将来若要统一，需单独的迁移脚本 + 兼容读取，不能顺手改。
>
> 其中 MinIO 那组属于**后端命名债**：`OssSetting.java` 的字段名本身就是
> `m_endpoint` 这种写法，改它要同时动 Java 字段与存量设置行，成本高于收益。

### 2. 第三方库的配置项

TinyMCE 的选项名会直接传给 `tinymce.init()`，例如：

```ts
tinymce.init({
  base_url: localCDN,          // ← 改了就失效
  object_resizing: false,
  paste_data_images: false,
  init_instance_callback: ...,
});
```

登记位置：`apps/manager/src/components/editor/`、`apps/seller/src/constants/editor/`。

> **这条例外容易被误用**：该对象里只能放 TinyMCE 自己的选项，不能夹带业务字段。
> 曾经有过 `maxSize`、`accept` 两个驼峰键（看着像命名不统一，实际是历史遗留的**死字段**：
> TinyMCE 不认识、全仓也没人读），以及 `powerpaste_word_import`（依赖付费插件 powerpaste，
> 未随包提供）。三者都已被静默忽略，现已删除。
>
> 判定办法：在 `public/tinymce/**/*.js` 里搜这个键名，搜不到就说明 TinyMCE 不认它。

### 3. 第三方协议字段

后端往微信模板消息、支付宝、微信支付塞的参数（`order_sn`、`total_fee`、`trade_no`…），
是对方的接口规范。**这类字段在后端 Java 里，不在前端**，但同理：不要改。

### 4. 数据来源结构

从后端返回的 JSON 里，若某个键确实是下划线（历史遗留），也应该在**api 边界映射成 camelCase**，
而不是把下划线一路带到 store 和组件里。`formatTalkItem()` 就是这条边界的落点。

## 四、路线图与当前基线

`node scripts/check-naming.mjs` 的输出（基线只降不升）：

| 端 | 治理前 | 现在 | 主要成分（治理前） | 阶段 |
|---|---:|---:|---|---|
| **im** | 269 | **0** | `talk_type` / `receiver_id` / `index_name` / `record_id` 等（老代码 + 前端自造字段） | 阶段 1 |
| **manager** | 28 | **0** | `auth_flag`、api 层形参 `category_id`、`_examine` 死代码 | 阶段 2 |
| **seller** | 13 | **0** | api 层形参、`spec_id`、`params_panel` | 阶段 3 |
| **buyer** | 1 | **0** | `plugins/md5.ts` 的 `hex_tab` | 阶段 4 |
| **uniapp** | 22 | **0** | IM 协议键 `talk_id`/`message_type`、`order_sn` 等 | 阶段 5 |

**五端基线已全部归零**，白名单外的下划线标识符为 0。

### 治理期间顺带发现的问题（记录，不在命名批次修）

| 问题 | 位置 | 说明 |
|---|---|---|
| `/passport/login/save/biology` 无后端路由 | uniapp 人脸/指纹登录 | 保存生物识别凭据的请求打不到后端 |
| `members/member-nocice-logs/number` 无后端路由 | uniapp 消息未读数 | 所以 `system_num` 从未被任何响应匹配过 |
| `/im/talk/message/*` 等 13 个端点无后端路由 | im 聊天 | 转发 / 撤回 / 投票 / 文件 / 收藏等功能后端未实现 |
| `proxy.$contacts` 从未注册 | im 多选转发 | 调用即 TypeError（已在代码里显式判空并提示） |
| `_examine()` 死函数 | manager 商品审核 | 已删；它还是 `authFlag: string` 冗余字段的唯一写入者 |


## 五、怎么改（操作约定）

1. **一次改完再提交**：改名靠编译器兜底，半成品提交会让 `typecheck` 红。
2. **先改类型，再改用法**：`stores/types.ts` → api 层 → 组件。
3. **边界映射显式化**：不要用 `Object.assign` 把后端对象和自己的字段混在一个对象上，
   写显式映射函数（参考 `formatTalkItem`）。
4. **出站请求同步改**：如果某个键会发给后端，先确认后端能不能接受新键名
   （本项目 `MessageOperation` 用 `@JsonAlias` 同时支持两种写法，可以先后端兼容再改前端）。
5. **改完跑闸门**：`node scripts/check-naming.mjs`，数字降了就把基线调低一起提交。

## 六、验证

```bash
# 统计（不校验，用来降基线）
node scripts/check-naming.mjs --report

# 按基线校验
node scripts/check-naming.mjs

# 全量门禁（含本规范）
corepack pnpm ci:precheck
```

## 七、相关文档

- [`docs/project-layout.md`](project-layout.md)：**文件与目录**命名、样式文件放哪里
  （本篇管标识符，如 `talkType`；那篇管文件和目录，如 `talk-panel.vue`）
- [`docs/type-governance.md`](type-governance.md)：类型严格度治理（万能类型、边界判定）
- `scripts/check-naming.mjs`：本规范的执行者
- `scripts/check-file-naming.mjs`：文件/目录命名与样式归置的执行者
- `scripts/check-loose-value-budget.mjs`：类型严格度的执行者（同构的 ratchet 模式）
## 八、术语表（中英对照）

拼音命名已全量清除（后端 1046 处 + 前端 394 处），由 `scripts/check-pinyin-naming.mjs` 守住。
新增涉及这些业务的功能时，按此表命名：

| 中文 | 允许的英文（各层） | 禁止 |
|---|---|---|
| 拼团 | `groupBuy` / `GroupBuy` / `GROUP_BUY`；URL 与文件名 `group-buy`；表 `breeze_group_buy` | `pintuan` / `PinTuan` / `PINTUAN` |
| 砍价 | `bargain` / `Bargain` / `BARGAIN`；URL 与文件名 `bargain`；表 `breeze_bargain_activity` | `kanjia` / `kanJia` / `KANJIA` |

> 为什么用 `group buy` / `bargain`：它们是跨境电商（AliExpress、Pinduoduo 英文版）的既有术语，
> 与项目里 `seckill` / `coupon` / `full-discount` 是同一套词汇。
>
> 匹配用**子串**而不是整词：`\bPINTUAN\b` 抓不到 `CART_PINTUAN_NOT_EXIST_ERROR`。