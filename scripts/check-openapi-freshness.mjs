/**
 * 校验 OpenAPI 快照是否跟上了源码（不需要数据库，可在 CI 跑）。
 *
 * 原理：把「决定契约的源码」算成指纹存进 docs/openapi/contract.sha256。
 * 源码变了但快照没重新生成 → 指纹对不上 → 报错并提示跑 `pnpm openapi:snapshot`。
 *
 * 为什么不用「git diff 里有没有 docs/openapi」判断：接口改动能不改变契约
 * （比如只加 `@Validated`），那种情况下重新生成也不会产生 diff，按文件变更判断会误报。
 *
 * 用法：node scripts/check-openapi-freshness.mjs [--write] [--quiet]
 */

import fs from "node:fs";
import path from "node:path";
import { FINGERPRINT_FILE, computeFingerprint } from "./openapi-fingerprint.mjs";

const args = process.argv.slice(2);
const write = args.includes("--write");
const quiet = args.includes("--quiet");

const expected = computeFingerprint();

if (write) {
  fs.writeFileSync(FINGERPRINT_FILE, expected, "utf8");
  if (!quiet) console.log(`  ✓ 已写入契约指纹（${expected.trim().split("\n").length} 个文件）`);
  process.exit(0);
}

if (!fs.existsSync(FINGERPRINT_FILE)) {
  console.error("  ✗ 缺少 docs/openapi/contract.sha256，请先执行 pnpm openapi:snapshot");
  process.exit(1);
}

const actual = fs.readFileSync(FINGERPRINT_FILE, "utf8");
if (actual === expected) {
  if (!quiet) console.log("  ✓ OpenAPI 快照与源码一致（契约指纹匹配）");
  process.exit(0);
}

function toMap(text) {
  const map = new Map();
  for (const line of text.split("\n").filter(Boolean)) {
    const split = line.indexOf("  ");
    map.set(line.slice(split + 2), line.slice(0, split));
  }
  return map;
}

const next = toMap(expected);
const prev = toMap(actual);
const added = [...next.keys()].filter((file) => !prev.has(file));
const removed = [...prev.keys()].filter((file) => !next.has(file));
const modified = [...next.keys()].filter(
  (file) => prev.has(file) && prev.get(file) !== next.get(file),
);

console.error("  ✗ OpenAPI 快照已过期：契约相关源码变了，但快照没重新生成");
if (modified.length) {
  console.error(`    修改 ${modified.length} 个（最多列 10 个）：`);
  for (const file of modified.slice(0, 10)) console.error(`      ${file}`);
}
if (added.length) {
  console.error(`    新增 ${added.length} 个（最多列 10 个）：`);
  for (const file of added.slice(0, 10)) console.error(`      ${file}`);
}
if (removed.length) {
  console.error(`    删除 ${removed.length} 个（最多列 10 个）：`);
  for (const file of removed.slice(0, 10)) console.error(`      ${file}`);
}
console.error("    → 在有 MySQL/Redis 的环境执行：pnpm openapi:snapshot");
process.exit(1);
