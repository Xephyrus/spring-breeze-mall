#!/usr/bin/env node
/**
 * 检查：`LooseValue` / `LooseArray`（= `any` 的别名）只减不增。
 *
 * seller 已清零（基线 0）；buyer 仍在过渡期，用可递减基线锁住，禁止回潮。
 * 不要新增同类的 `type XxxValue = any` 包装。
 *
 * 用法：node scripts/check-loose-value-budget.mjs
 */
import fs from "node:fs";
import path from "node:path";

/** 各端允许的上限（只减不增） */
const BUDGETS = {
  "apps/seller/src": 0,
  "apps/buyer/src": 339,
};

const GENERATED = new Set([
  "apps/seller/src/components.d.ts",
  "apps/buyer/src/components.d.ts",
]);

function walk(dir, out = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (["node_modules", "dist", "public"].includes(entry.name)) continue;
      walk(full, out);
    } else if (/\.(ts|d\.ts|vue)$/.test(entry.name)) {
      out.push(full);
    }
  }
  return out;
}

function countHits(root) {
  if (!fs.existsSync(root)) return [];
  const hits = [];
  for (const file of walk(root)) {
    const normalized = file.split(path.sep).join("/");
    if (GENERATED.has(normalized)) continue;
    const lines = fs.readFileSync(file, "utf8").split(/\r?\n/);
    lines.forEach((line, index) => {
      const code = line.replace(/\/\/.*$/, "").replace(/\/\*.*?\*\//g, "");
      if (/\bLoose(Value|Array)\b/.test(code)) {
        hits.push({ file: normalized, line: index + 1, text: line.trim() });
      }
    });
  }
  return hits;
}

let failed = false;
for (const [root, baseline] of Object.entries(BUDGETS)) {
  const hits = countHits(root);
  const label = root;
  if (hits.length > baseline) {
    failed = true;
    console.error(
      `✗ ${label}: LooseValue/LooseArray ${hits.length} 处，上限 ${baseline}。\n` +
        "  别名就是 any。请给真实类型；边界用 unknown 并在使用处收窄。\n",
    );
    for (const hit of hits.slice(0, 40)) {
      console.error(`  ${hit.file}:${hit.line}  ${hit.text}`);
    }
    if (hits.length > 40) console.error(`  … 另有 ${hits.length - 40} 处`);
  } else if (hits.length < baseline) {
    failed = true;
    console.error(
      `✗ ${label}: 实际 ${hits.length} 处，比基线 ${baseline} 少 —— 请把 BUDGETS['${root}'] 调成 ${hits.length}。`,
    );
  } else {
    console.log(`✓ ${label}: LooseValue/LooseArray ${hits.length} 处（上限 ${baseline}）`);
  }
}

if (failed) process.exit(1);
