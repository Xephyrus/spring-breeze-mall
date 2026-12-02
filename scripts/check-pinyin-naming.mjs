#!/usr/bin/env node
/**
 * 检查：拼音命名不得回潮。
 *
 * 术语表（docs/naming-convention.md）：
 *   拼团 pintuan / PinTuan / PINTUAN  → groupBuy / GroupBuy / GROUP_BUY（表 group_buy）
 *   砍价 kanjia / kanJia / KANJIA     → bargain / Bargain / BARGAIN（表 bargain）
 *
 * 为什么要用**子串**匹配而不是整词：
 *   `\bPINTUAN\b` 抓不到 `CART_PINTUAN_NOT_EXIST_ERROR`（前面是下划线，不构成词边界），
 *   上一轮就是这么漏掉 78 处的。所以这里直接匹配子串。
 *
 * 白名单只有一类：`db/migration` 历史迁移文件 —— 它们记录的是改造当时的状态，
 * 改了会让 Flyway 校验和与已部署环境不一致。新代码不允许再出现拼音。
 *
 * 用法：
 *   node scripts/check-pinyin-naming.mjs            # 按基线校验
 *   node scripts/check-pinyin-naming.mjs --report   # 打印明细
 */
import fs from "node:fs";
import path from "node:path";

const PATTERN = /(pintuan|PinTuan|PINTUAN|kanjia|Kanjia|KanJia|KANJIA)/;

/** 各端上限：全部为 0（已完成清零） */
const BUDGETS = {
  "apps/manager/src": 0,
  "apps/seller/src": 0,
  "apps/buyer/src": 0,
  "apps/im/src": 0,
  "apps/uniapp": 0,
  "backend": 0,
};

const SKIP_DIRS = new Set([
  "node_modules",
  "dist",
  "unpackage",
  "uni_modules",
  "js_sdk",
  "public",
  "hybrid",
  "CustomStartPage",
  "CustomStoryboard",
  "patches",
  "scripts",
  "static",
  "target",
  "coverage",
]);

const STYLE_EXT = /\.(ts|tsx|js|jsx|vue|java|xml|yml|yaml|scss|css)$/;

/** 历史迁移文件：记录改造当时的状态，不参与检查 */
function isMigrationHistory(file) {
  return /[\\/]db[\\/]migration[\\/]V\d+__[^\\/]*\.sql$/.test(file);
}

function walk(dir, out = []) {
  if (!fs.existsSync(dir)) return out;
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    if (e.isDirectory()) {
      if (SKIP_DIRS.has(e.name)) continue;
      walk(path.join(dir, e.name), out);
    } else if (STYLE_EXT.test(e.name)) {
      out.push(path.join(dir, e.name));
    }
  }
  return out;
}

function scan(root) {
  const hits = [];
  for (const file of walk(root)) {
    const normalized = file.split(path.sep).join("/");
    if (isMigrationHistory(normalized)) continue;
    const lines = fs.readFileSync(file, "utf8").split(/\r?\n/);
    lines.forEach((line, i) => {
      const m = line.match(PATTERN);
      if (m) hits.push({ file: normalized, line: i + 1, token: m[1], text: line.trim() });
    });
  }
  return hits;
}

const report = process.argv.includes("--report");
let failed = false;

for (const [root, baseline] of Object.entries(BUDGETS)) {
  const hits = scan(root);
  if (hits.length > baseline) {
    failed = true;
    console.error(
      `✗ ${root}: ${hits.length} 处拼音命名，上限 ${baseline}。\n` +
        "  拼团用 groupBuy / GroupBuy / GROUP_BUY，砍价用 bargain / Bargain / BARGAIN；\n" +
        "  术语表见 docs/naming-convention.md。\n",
    );
    for (const h of hits.slice(0, 30)) {
      console.error(`  ${h.file}:${h.line}  [${h.token}]  ${h.text}`);
    }
    if (hits.length > 30) console.error(`  … 另有 ${hits.length - 30} 处`);
  } else if (report) {
    console.log(`· ${root}: ${hits.length} 处`);
  } else {
    console.log(`✓ ${root}: ${hits.length} 处（上限 ${baseline}）`);
  }
}

if (failed) process.exit(1);
