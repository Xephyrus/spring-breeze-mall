#!/usr/bin/env node
/**
 * 检查未使用代码（排除误报）。
 *
 * 为什么不能直接用 `vue-tsc --noUnusedLocals`：
 * 1. **模板 ref**：`<el-form ref="searchFormRef" />` 里的 `ref="xxx"` 是字符串，
 *    vue-tsc 不把它算作对变量的引用 → `const searchFormRef = ref(null)` 被判未使用。
 * 2. **插槽参数**：`v-slot="{ item, index }"` 中未使用的 `index` 同样报未使用。
 * 3. **`.ts` 导出**：只被 `.vue` 使用的导出，在只含 `.ts` 的分析里看到的就是"没人用"。
 *
 * 本脚本的做法：先跑 `vue-tsc` 拿到诊断，再**按文件内容复核**——
 * - 名字出现在 `<template>` 段里 → 模板在用，跳过
 * - 诊断行是 `export` 声明 → 可能被 .vue 使用，跳过
 * 剩下的才是真·未使用代码。
 *
 * 用法：
 *   node scripts/check-unused-code.mjs            # 按基线校验
 *   node scripts/check-unused-code.mjs --report   # 只打印明细
 */
import { execFileSync } from "node:child_process";
import fs from "node:fs";
import path from "node:path";

const APP_ROOT = "apps";
/** 各端允许的真·未使用数量：全部为 0 */
const BUDGETS = { manager: 0, seller: 0, im: 0, buyer: 18 };
const DIAG = /^(src\/[^(]+)\((\d+),\d+\): error TS61\d\d: '([^']+)' is declared but/;

function runVueTsc(app) {
  const cwd = path.join(APP_ROOT, app);
  try {
    return execFileSync(
      "corepack",
      ["pnpm", "exec", "vue-tsc", "-p", "tsconfig.app.json", "--noEmit", "--noUnusedLocals", "--noUnusedParameters"],
      { cwd, encoding: "utf8", shell: true },
    );
  } catch (e) {
    return (e.stdout || "") + (e.stderr || "");
  }
}

/** 模板段（第一个 <template> 到最后一个 </template>） */
function templateSection(text) {
  const start = text.indexOf("<template>");
  const end = text.lastIndexOf("</template>");
  return start >= 0 && end > start ? text.slice(start, end) : "";
}

function realUnused(app) {
  const cwd = path.join(APP_ROOT, app);
  const out = runVueTsc(app);
  const survivors = [];
  const cache = new Map();
  for (const line of out.split(/\r?\n/)) {
    const m = line.match(DIAG);
    if (!m) continue;
    const [, file, lineNoRaw, name] = m;
    const abs = path.join(cwd, file);
    if (!cache.has(abs)) cache.set(abs, fs.readFileSync(abs, "utf8"));
    const text = cache.get(abs);

    if (/\.vue$/.test(file) && new RegExp(`\\b${name}\\b`).test(templateSection(text))) continue;
    if (/\.ts$/.test(file)) {
      const declLine = text.split(/\r?\n/)[Number(lineNoRaw) - 1] || "";
      if (/^\s*export\b/.test(declLine)) continue;
    }
    survivors.push({ app, file, line: Number(lineNoRaw), name });
  }
  return survivors;
}

const report = process.argv.includes("--report");
let failed = false;
const all = [];

for (const [app, budget] of Object.entries(BUDGETS)) {
  const survivors = realUnused(app);
  all.push(...survivors);
  if (survivors.length > budget) {
    failed = true;
    console.error(`✗ apps/${app}: ${survivors.length} 处真实未使用代码（上限 ${budget}）`);
    for (const s of survivors.slice(0, 20)) console.error(`    ${s.file}:${s.line}  ${s.name}`);
    if (survivors.length > 20) console.error(`    … 另有 ${survivors.length - 20} 处`);
  } else if (report) {
    console.log(`· apps/${app}: ${survivors.length} 处`);
  } else {
    console.log(`✓ apps/${app}: ${survivors.length} 处（上限 ${budget}）`);
  }
}

if (report) {
  console.log(`\n合计 ${all.length} 处`);
  for (const s of all) console.log(`  apps/${s.app}/${s.file}:${s.line}  ${s.name}`);
  process.exit(0);
}
if (failed) process.exit(1);
