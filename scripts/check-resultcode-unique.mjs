#!/usr/bin/env node
/**
 * 闸门：ResultCode 的码值必须唯一。
 *
 * 同一个数字对应两个语义时，前端无法按 code 分支，只能匹配 message——
 * 而 message 是给人看的文案，随时会改。本项目实际踩过：
 * BRAND_NOT_EXIST 与 USER_AUTH_EXPIRED 都是 20004，前端把 20004 当「登录失效」，
 * 于是「品牌不存在」会触发强制重新登录。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const file = path.join(repoRoot, "backend/framework/src/main/java/cn/breeze/common/enums/ResultCode.java");
const text = fs.readFileSync(file, "utf8");

const entries = [];
for (const line of text.split(/\r?\n/)) {
  const m = line.match(/^\s{4}([A-Z0-9_]+)\((\d+),/);
  if (m) entries.push({ name: m[1], code: m[2] });
}

const byCode = new Map();
for (const e of entries) {
  if (!byCode.has(e.code)) byCode.set(e.code, []);
  byCode.get(e.code).push(e.name);
}

const dups = [...byCode.entries()].filter(([, names]) => names.length > 1);
if (dups.length > 0) {
  console.error("✗ ResultCode 存在重复码值（前端只能靠文案区分，改文案就会错）：");
  for (const [code, names] of dups) console.error(`    ${code}: ${names.join(", ")}`);
  process.exit(1);
}
console.log(`✓ ResultCode 码值唯一（${entries.length} 个常量）`);
