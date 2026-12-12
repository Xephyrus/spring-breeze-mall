#!/usr/bin/env node
/**
 * 闸门：`extends ServiceImpl` 的数量只允许下降。
 *
 * 背景：`ServiceImpl` 把 list/save/updateById 等通用 CRUD 直接漏给业务层，
 * 业务代码可以绕过 Repository 的约束（例如无店铺隔离的 updateById）。
 * 收口是渐进式的（163 个类），但**不能让新代码再往里加**，
 * 否则一边迁移一边新增，数字永远下不去。
 *
 * 用法：
 *   node scripts/check-serviceimpl-budget.mjs           # 校验
 *   node scripts/check-serviceimpl-budget.mjs --update  # 迁移后下调基线
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const baselineFile = path.join(repoRoot, "scripts", "serviceimpl-baseline.json");
const baseline = JSON.parse(fs.readFileSync(baselineFile, "utf8")).baseline;

function walk(dir, out = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (entry.name === "target") continue;
      walk(p, out);
    } else if (entry.name.endsWith(".java")) {
      out.push(p);
    }
  }
  return out;
}

const files = [];
for (const root of ["backend/framework/src/main/java", "backend/manager-api/src/main/java", "backend/buyer-api/src/main/java", "backend/im-api/src/main/java"]) {
  files.push(...walk(path.join(repoRoot, root)));
}
const hits = files.filter((f) => /extends ServiceImpl</.test(fs.readFileSync(f, "utf8")));

if (process.argv.includes("--update")) {
  fs.writeFileSync(baselineFile, JSON.stringify({ baseline: hits.length, note: "只允许下降：迁移一个就 --update 一次" }, null, 2) + "\n", "utf8");
  console.log(`✓ 已更新 ServiceImpl 基线：${baseline} → ${hits.length}`);
  process.exit(0);
}

if (hits.length > baseline) {
  console.error(`✗ extends ServiceImpl 增加了：基线 ${baseline}，当前 ${hits.length}`);
  console.error("  新代码请用 Repository + @RequiredArgsConstructor，不要继承 ServiceImpl。");
  for (const f of hits.slice(0, 15)) console.error("    " + path.relative(repoRoot, f).replace(/\\/g, "/"));
  process.exit(1);
}
console.log(`✓ extends ServiceImpl：${hits.length}（基线 ${baseline}，只允许下降）`);
