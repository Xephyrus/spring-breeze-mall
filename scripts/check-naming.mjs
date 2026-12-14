#!/usr/bin/env node
/**
 * 检查：代码层的命名不能用下划线（snake_case），统一小驼峰（camelCase）。
 *
 * 历史背景：这套前端最早从 breeze-shop 的 IM 前端迁过来，`TalkItem` / `TalkRecord`
 * 里留下了 `index_name`、`msg_text`、`is_top`、`talk_type` 这类字段，
 * 而同一批接口从后端拿到的却是驼峰（`top`、`unread`、`lastTalkTime`）。
 * 结果一个接口里两套写法并存，看代码的人要不断切换 —— 这就是这条闸门要防的。
 *
 * 判定口径（详见 docs/naming-convention.md）：
 * - 变量 / 函数 / 参数 / 对象字段 / 类型成员 / props / emits → camelCase
 * - 真常量与枚举字典的 key（`WAIT_REFUND` 这类全大写）→ 保留，不算违规
 * - **会被序列化进数据库的 JSON 契约**（装修页楼层 JSON、表单设计器 schema）
 *   → 保留原键名，进白名单（改键要数据迁移）
 * - **第三方协议字段**（微信模板消息、支付宝参数）→ 保留，属外部契约
 *
 * 用法：
 *   node scripts/check-naming.mjs            # 按基线校验，只降不升
 *   node scripts/check-naming.mjs --report   # 只打印统计与最多的违规，便于降基线
 */
import fs from "node:fs";
import path from "node:path";

/**
 * 命中的判定：下划线标识符出现在「对象键 / 类型成员 / 赋值」的位置。
 *
 * 用前置字符限定，避免把属性访问（`foo.bar_baz`）和字符串值算进来；
 * `=(?!=)` 排除 `==` 与 `===`。
 */
const SNAKE_RE =
  /(?:^|[{,;\s()[\]|&])([a-z][a-zA-Z0-9]*_[a-z][a-zA-Z0-9_]*)\s*(?:[?:]|=(?!=))/;

/**
 * 各端上限（只减不增）。数字是 2026-12 治理启动时的实测值（已扣除白名单按键）。
 * 每完成一个阶段就调低；目标见 docs/naming-convention.md 的路线图。
 */
const BUDGETS = {
  "apps/manager/src": 0,
  "apps/seller/src": 0,
  "apps/buyer/src": 0,
  "apps/im/src": 0,
  "apps/uniapp": 0,
};

/**
 * 目录级排除：构建产物与第三方代码，不是我们的命名。
 */
const SKIP_DIRS = new Set([
  "node_modules",
  "dist",
  "unpackage",
  "uni_modules",
  "js_sdk",
  "public",
  "coverage",
]);

/**
 * 文件级排除：自动生成的类型、以及「按契约保留」的数据 schema。
 * 后者在阶段 2/3 会抽成 `as const` 模块并改成按键白名单。
 */
const SKIP_FILES = new Set([
  "apps/manager/src/components.d.ts",
  "apps/seller/src/components.d.ts",
  "apps/buyer/src/components.d.ts",
  "apps/im/src/components.d.ts",
]);

/**
 * 按键白名单：`{ 路径前缀: 允许的键名集合 }`。
 *
 * 只收三类「改了就要跟着改外部东西」的键，且必须逐键登记：
 * 1. TinyMCE 配置项 —— 直接传给 `tinymce.init()` 的第三方选项名
 * 2. 表单设计器 schema —— 存在数据库里的表单定义（`system-form.ts`）
 * 3. 装修页楼层 JSON —— 存在数据库里的页面 JSON（`page-decoration` / `shop/wap`）
 *
 * 新增白名单键时，必须在 docs/naming-convention.md 登记原因。
 */
const TINYMCE_KEYS = new Set([
  "advlist_bullet_styles",
  "base_url",
  "browser_spellcheck",
  "content_style",
  "convert_urls",
  "end_container_on_empty_block",
  "init_instance_callback",
  "insertdatetime_dateformat",
  "insertdatetime_formats",
  "insertdatetime_timeformat",
  "object_resizing",
  "paste_data_images",
  "powerpaste_word_import",
  "toolbar_mode",
]);

/** 表单设计器 schema：字段定义会被原样存进商品/预约表单 */
const FORM_SCHEMA_KEYS = new Set([
  "city_level",
  "content_type",
  "default_date",
  "default_date_end",
  "default_date_mode",
  "default_date_start",
  "default_option_index",
  "default_time",
  "default_time_end",
  "default_time_mode",
  "default_time_start",
  "default_value",
  "default_visibility",
  "field_key",
  "field_label",
  "field_type",
  "hint_text",
  "max_upload_count",
  "rich_text_content",
  "sort_order",
  "spec_values",
]);

/**
 * MinIO 设置键：后端 `OssSetting` 的 Java 字段名就是 `m_endpoint` 这一套，
 * 会原样落到系统设置表里。改名要同时改 Java 字段 + 迁移存量设置，属数据迁移范畴。
 */
const MINIO_SETTING_KEYS = new Set([
  "m_accessKey",
  "m_bucketName",
  "m_endpoint",
  "m_frontUrl",
  "m_secretKey",
]);

/** 装修页楼层 JSON：画布上的楼层配置会被原样存进页面 JSON */
const DECORATION_KEYS = new Set(["ad_drawer", "bk_color", "bg_img", "tpl_activity_list", "tpl_ad_list", "city_level"]);

/** prettier 会把 'bk_color': 1 的引号去掉，比较前先归一化 */
const stripQuote = (s) => s.replace(/^['"]|['"]$/g, '');

const CONTRACT_KEYS = [
  {
    prefix: "apps/manager/src/components/editor/",
    keys: TINYMCE_KEYS,
  },
  {
    prefix: "apps/seller/src/constants/editor/",
    keys: TINYMCE_KEYS,
  },
  {
    prefix: "apps/seller/src/views/breeze-components/editor/",
    keys: TINYMCE_KEYS,
  },
  {
    prefix: "apps/seller/src/constants/system-form",
    keys: FORM_SCHEMA_KEYS,
  },
  {
    prefix: "apps/seller/src/views/goods/goods-seller/",
    keys: FORM_SCHEMA_KEYS,
  },
  {
    prefix: "apps/manager/src/views/page-decoration/",
    keys: DECORATION_KEYS,
  },
  {
    prefix: "apps/seller/src/views/shop/wap/",
    keys: DECORATION_KEYS,
  },
  {
    prefix: "apps/seller/src/constants/decorate-wap.ts",
    keys: DECORATION_KEYS,
  },
  {
    prefix: "apps/manager/src/views/sys/setting-manage/setting/oss-setting.vue",
    keys: MINIO_SETTING_KEYS,
  },
];

const EXTRA_FILE_RE = /\.(ts|vue|js)$/;

function walk(dir, out = []) {
  if (!fs.existsSync(dir)) return out;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    if (entry.isDirectory()) {
      if (SKIP_DIRS.has(entry.name)) continue;
      walk(path.join(dir, entry.name), out);
    } else if (EXTRA_FILE_RE.test(entry.name)) {
      out.push(path.join(dir, entry.name));
    }
  }
  return out;
}

/** 去掉 <style> 块（CSS 里下划线是常见写法，不是本规则的目标） */
function stripStyleBlocks(source) {
  return source.replace(/<style[\s\S]*?<\/style>/gi, "");
}

/** 去掉行注释与块注释，避免说明文字被统计 */
function stripComments(source) {
  return source.replace(/\/\*[\s\S]*?\*\//g, "").replace(/(^|[^:])\/\/.*$/gm, "$1");
}

function isContractKey(file, key) {
  return CONTRACT_KEYS.some((rule) => file.startsWith(rule.prefix) && rule.keys.has(stripQuote(key)));
}

function scan() {
  const result = {};
  for (const root of Object.keys(BUDGETS)) {
    const hits = [];
    for (const file of walk(root)) {
      const normalized = file.split(path.sep).join("/");
      if (SKIP_FILES.has(normalized)) continue;
      const raw = fs.readFileSync(file, "utf8");
      const code = stripComments(stripStyleBlocks(raw));
      code.split(/\r?\n/).forEach((line, index) => {
        const match = line.match(SNAKE_RE);
        if (!match) return;
        const key = match[1];
        if (isContractKey(normalized, key)) return;
        hits.push({ file: normalized, line: index + 1, key, text: line.trim() });
      });
    }
    result[root] = hits;
  }
  return result;
}

const report = process.argv.includes("--report");
const hits = scan();

if (report) {
  for (const [root, list] of Object.entries(hits)) {
    console.log(`\n${root}: ${list.length} 处`);
    const byKey = new Map();
    for (const hit of list) byKey.set(hit.key, (byKey.get(hit.key) || 0) + 1);
    [...byKey.entries()]
      .sort((a, b) => b[1] - a[1])
      .slice(0, 15)
      .forEach(([key, count]) => console.log(`  ${String(count).padStart(4)}  ${key}`));
    const byFile = new Map();
    for (const hit of list) byFile.set(hit.file, (byFile.get(hit.file) || 0) + 1);
    console.log("  最多的文件：");
    [...byFile.entries()]
      .sort((a, b) => b[1] - a[1])
      .slice(0, 8)
      .forEach(([file, count]) => console.log(`  ${String(count).padStart(4)}  ${file}`));
  }
  process.exit(0);
}

let failed = false;
for (const [root, baseline] of Object.entries(BUDGETS)) {
  const list = hits[root] ?? [];
  if (list.length > baseline) {
    failed = true;
    console.error(
      `✗ ${root}: ${list.length} 处下划线命名，上限 ${baseline}。\n` +
        "  代码层的字段/参数请用 camelCase；\n" +
        "  若这是「会落库的 JSON 契约」或第三方协议字段，请在 docs/naming-convention.md 登记后加入 CONTRACT_KEYS。\n",
    );
    for (const hit of list.slice(0, 40)) {
      console.error(`  ${hit.file}:${hit.line}  [${hit.key}]  ${hit.text}`);
    }
    if (list.length > 40) console.error(`  … 另有 ${list.length - 40} 处`);
  } else if (list.length < baseline) {
    failed = true;
    console.error(
      `✗ ${root}: 实际 ${list.length} 处，比基线 ${baseline} 少 —— ` +
        `请把 BUDGETS["${root}"] 调成 ${list.length}。`,
    );
  } else {
    console.log(`✓ ${root}: ${list.length} 处（上限 ${baseline}）`);
  }
}

if (failed) process.exit(1);
