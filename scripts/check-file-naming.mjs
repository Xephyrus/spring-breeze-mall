#!/usr/bin/env node
/**
 * 检查：文件/目录命名与样式文件归置。
 *
 * 三条规则（口径见 docs/project-layout.md）：
 *  A. 文件名 kebab-case（例外清单见 EXEMPT_FILES）
 *  B. 目录名 kebab-case（跳过构建产物与第三方目录）
 *  C. 样式文件只能出现在三处：
 *       - `src/styles/`（全局样式）
 *       - 与同名组件同目录（`home.vue` + `home.scss`）
 *       - 名为 `shared.scss`（目录级共享 partial）
 *
 * 与 check-loose-value-budget.mjs / check-naming.mjs 同构：每端一条只降不升的基线，
 * 实际值低于基线也会失败（强制把基线调低）。
 *
 * 用法：
 *   node scripts/check-file-naming.mjs            # 按基线校验
 *   node scripts/check-file-naming.mjs --report   # 打印统计与明细，便于降基线
 */
import fs from "node:fs";
import path from "node:path";

const APPS = [
  ["manager", "apps/manager/src"],
  ["seller", "apps/seller/src"],
  ["buyer", "apps/buyer/src"],
  ["im", "apps/im/src"],
  ["uniapp", "apps/uniapp"],
];

/**
 * 各端上限（只减不增）。
 *
 * uniapp 本轮冻结：它有 109 个驼峰页面文件 + 7 个驼峰目录，且页面路径写在 pages.json
 * 里（130 条 path），改名要逐条核对跳转 URL，单独立项处理。
 */
const BUDGETS = {
  "apps/manager/src": { files: 0, dirs: 2, styles: 9 },
  "apps/seller/src": { files: 35, dirs: 0, styles: 3 },
  "apps/buyer/src": { files: 11, dirs: 0, styles: 0 },
  "apps/im/src": { files: 0, dirs: 0, styles: 7 },
  "apps/uniapp": { files: 111, dirs: 7, styles: 23 },
};

/** 构建产物 / 第三方代码：不是我们的命名 */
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

const KEBAB = /^[a-z][a-z0-9]*(-[a-z0-9]+)*$/;

/**
 * 文件名例外。
 *
 * 每一条都要能说出理由 —— 不是「懒得改」。
 */
function isExemptFile(name) {
  // Vue 骨架固定名
  if (name === "App.vue") return true;
  // 以 HTTP 状态码命名的错误页（403/404/500）
  if (/^\d+(\.\w+)?$/.test(name)) return true;
  // 测试与类型声明是后缀约定
  if (/\.(spec|test)\.[jt]s$/.test(name)) return true;
  if (name.endsWith(".d.ts")) return true;
  // 语言代码（BCP 47）不能改小写
  if (/^(en|zh|ja|ko)-[A-Z]{2}\.ts$/.test(name)) return true;
  // 压缩后的第三方脚本由上游生成，改名会破坏来源对应关系
  if (/\.min\.[jt]s$/.test(name)) return true;
  return false;
}

/** 样式文件例外：图标字体目录由 iconfont 工具生成 */
function isExemptStyle(full) {
  return /\/assets\/iconfont\//.test(full.split(path.sep).join("/"));
}

function walk(dir, out = []) {
  if (!fs.existsSync(dir)) return out;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    if (entry.isDirectory()) {
      if (SKIP_DIRS.has(entry.name)) continue;
      const full = path.join(dir, entry.name);
      out.push({ type: "dir", name: entry.name, full });
      walk(full, out);
    } else {
      out.push({ type: "file", name: entry.name, full: path.join(dir, entry.name) });
    }
  }
  return out;
}

function scan(root) {
  const files = [];
  const dirs = [];
  const styles = [];

  for (const entry of walk(root)) {
    const normalized = entry.full.split(path.sep).join("/");

    if (entry.type === "dir") {
      if (!KEBAB.test(entry.name)) dirs.push(normalized);
      continue;
    }

    const base = path.basename(entry.name, path.extname(entry.name));
    const isCode = /\.(ts|tsx|js|jsx|vue)$/.test(entry.name);
    const isStyle = /\.(scss|css)$/.test(entry.name);

    if (isCode && !isExemptFile(entry.name) && !KEBAB.test(base)) {
      files.push(normalized);
    }

    if (isStyle) {
      if (isExemptStyle(entry.full)) continue;
      const inStyles = /\/styles\//.test(normalized);
      const isShared = base === "shared";
      const sibling = path.join(path.dirname(entry.full), `${base}.vue`);
      if (!inStyles && !isShared && !fs.existsSync(sibling)) {
        styles.push(normalized);
      }
    }
  }

  return { files, dirs, styles };
}

const report = process.argv.includes("--report");
const LABELS = { files: "非 kebab 文件", dirs: "非 kebab 目录", styles: "样式归置违规" };

let failed = false;
for (const [app, root] of APPS) {
  const budget = BUDGETS[root];
  const hits = scan(root);

  for (const key of Object.keys(LABELS)) {
    const list = hits[key];
    const limit = budget[key];
    if (list.length > limit) {
      failed = true;
      console.error(
        `✗ ${root} [${LABELS[key]}]: ${list.length} 处，上限 ${limit}。\n` +
          "  口径见 docs/project-layout.md（kebab 命名；样式只放 styles/ 或与组件同名）。\n",
      );
      for (const item of list.slice(0, 40)) console.error(`  ${item}`);
      if (list.length > 40) console.error(`  … 另有 ${list.length - 40} 处`);
    } else if (list.length < limit) {
      failed = true;
      console.error(
        `✗ ${root} [${LABELS[key]}]: 实际 ${list.length} 处，比基线 ${limit} 少 —— ` +
          `请把 BUDGETS["${root}"].${key} 调成 ${list.length}。`,
      );
    } else if (report) {
      console.log(`· ${root} [${LABELS[key]}]: ${list.length} 处`);
      for (const item of list.slice(0, 40)) console.log(`  ${item}`);
    } else {
      console.log(`✓ ${root} [${LABELS[key]}]: ${list.length} 处（上限 ${limit}）`);
    }
  }
}

if (failed) process.exit(1);
