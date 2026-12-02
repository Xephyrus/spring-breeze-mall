#!/usr/bin/env node
/**
 * 函数长度闸门：单个函数超过 100 行就报警。
 *
 * 为什么定 100：`docs/code-style.md` 写的是「超过 ~50 行或嵌套超过 3 层就拆」，
 * 但存量里已经有一批 100+ 行的函数（最长 441 行）。直接按 50 行做闸门会一次报出上千处，
 * 没人会看。所以这里用**棘轮**：先守住「不再长出 100+ 行的新函数」，
 * 存量逐个重构后再把基线调低，最终目标是 50 行。
 *
 * 计数方式：按花括号配对量函数体行数，只统计
 *   - `function name(...) { ... }`
 *   - `const name = (...) => { ... }`
 *
 * 用法：
 *   node scripts/check-fn-length.mjs            # 按基线校验
 *   node scripts/check-fn-length.mjs --report   # 打印全部超限函数
 */
import fs from "node:fs";
import path from "node:path";

const LIMIT = 100;
/** 各端允许的 100+ 行函数数量（棘轮，只降不升） */
const BUDGETS = { manager: 3, seller: 3, buyer: 0, im: 0 };

function measure(lines, startLine) {
  let depth = 0;
  let started = false;
  for (let i = startLine; i < lines.length; i++) {
    for (const ch of lines[i]) {
      if (ch === "{") {
        depth++;
        started = true;
      } else if (ch === "}") {
        depth--;
      }
    }
    if (started && depth <= 0) return i;
  }
  return -1;
}

function scan(app) {
  const root = path.resolve("apps", app, "src");
  const files = [];
  const walk = (d) => {
    for (const e of fs.readdirSync(d, { withFileTypes: true })) {
      const p = path.join(d, e.name);
      if (e.isDirectory()) walk(p);
      else if (/\.(ts|vue)$/.test(e.name)) files.push(p);
    }
  };
  if (!fs.existsSync(root)) return [];
  walk(root);

  const rows = [];
  for (const file of files) {
    const lines = fs.readFileSync(file, "utf8").split("\n");
    for (let i = 0; i < lines.length; i++) {
      const m =
        lines[i].match(/^\s*(?:export\s+)?(?:async\s+)?function\s+([A-Za-z_$][\w$]*)\s*\(/) ||
        lines[i].match(/^\s*(?:export\s+)?const\s+([A-Za-z_$][\w$]*)\s*=\s*(?:async\s*)?\([^)]*\)\s*=>\s*\{/);
      if (!m) continue;
      const end = measure(lines, i);
      if (end < 0) continue;
      const len = end - i + 1;
      if (len > LIMIT) {
        rows.push({ app, file: path.relative(root, file).split(path.sep).join("/"), name: m[1], len });
      }
    }
  }
  return rows;
}

const report = process.argv.includes("--report");
let failed = false;
const all = [];

for (const [app, budget] of Object.entries(BUDGETS)) {
  const rows = scan(app);
  all.push(...rows);
  if (rows.length > budget) {
    failed = true;
    console.error(`✗ apps/${app}: ${rows.length} 个函数超过 ${LIMIT} 行（上限 ${budget}）`);
    for (const r of rows.sort((a, b) => b.len - a.len).slice(0, 10)) {
      console.error(`    ${r.len} 行  ${r.file}  ${r.name}()`);
    }
  } else if (report) {
    console.log(`· apps/${app}: ${rows.length} 个`);
  } else {
    console.log(`✓ apps/${app}: ${rows.length} 个（上限 ${budget}）`);
  }
}

if (report) {
  console.log(`\n合计 ${all.length} 个：`);
  for (const r of all.sort((a, b) => b.len - a.len)) {
    console.log(`  ${String(r.len).padStart(4)} 行  apps/${r.app}/${r.file}  ${r.name}()`);
  }
  process.exit(0);
}
if (failed) process.exit(1);
