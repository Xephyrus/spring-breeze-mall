/**
 * 从 OpenAPI 快照生成前端 TypeScript 类型（packages/shared/src/contracts）。
 *
 * 生成物是 `.d.ts`（纯类型，编译期消失），消费方按路径别名引用：
 *   import type { components, operations } from "@spring-breeze/shared/contracts/manager";
 *
 * 为什么从快照生成而不是启动应用：快照已经入库并被 CI 的契约指纹守住，
 * 生成只需要读 JSON、不需要 MySQL/Redis，因此「生成」本身可以进 CI 做新鲜度校验。
 *
 * 用法：
 *   node scripts/gen-api-contracts.mjs           # 生成/覆盖
 *   node scripts/gen-api-contracts.mjs --check   # 只校验生成物是否最新（CI 用），不一致退出 1
 */

import { execFileSync } from "node:child_process";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const specDir = path.join(repoRoot, "docs", "openapi");
const outDir = path.join(repoRoot, "packages", "shared", "src", "contracts");
// 直接用 node 跑包的 CLI 入口：Windows 的 .bin/*.cmd 不能由 execFileSync 直接 spawn（EINVAL）
const cli = path.join(repoRoot, "node_modules", "openapi-typescript", "bin", "cli.js");

const SPECS = [
  { spec: "manager.json", out: "manager.d.ts" },
  { spec: "manager-store.json", out: "manager-store.d.ts" },
  { spec: "buyer.json", out: "buyer.d.ts" },
  { spec: "im.json", out: "im.d.ts" },
];

const check = process.argv.includes("--check");
const tmpDir = path.join(process.env.TEMP ?? "/tmp", `api-contracts-${process.pid}`);

const HEADER = [
  "/**",
  " * 本文件由 scripts/gen-api-contracts.mjs 从 docs/openapi/*.json 生成，不要手改。",
  " *",
  " * 重新生成：pnpm api:types",
  " * 校验最新：pnpm api:types:check（CI 会跑）",
  " */",
  "",
].join("\n");

function ensureBin() {
  if (!fs.existsSync(cli)) {
    console.error("  ✗ 找不到 openapi-typescript，请先 pnpm install");
    process.exit(2);
  }
}

function generate(spec, target) {
  execFileSync(process.execPath, [cli, path.join(specDir, spec), "-o", target], {
    stdio: "pipe",
    cwd: repoRoot,
  });
  const generated = fs.readFileSync(target, "utf8");
  const body = generated.replace(/^\/\*\*[\s\S]*?\*\/\n/, "");
  fs.writeFileSync(target, HEADER + body, "utf8");
  return target;
}

function main() {
  ensureBin();
  for (const { spec } of SPECS) {
    if (!fs.existsSync(path.join(specDir, spec))) {
      console.error(`  ✗ 缺少快照 docs/openapi/${spec}，先执行 pnpm openapi:snapshot`);
      return 2;
    }
  }

  if (check) {
    fs.mkdirSync(tmpDir, { recursive: true });
    let stale = 0;
    for (const item of SPECS) {
      const target = path.join(tmpDir, item.out);
      generate(item.spec, target);
      const committed = path.join(outDir, item.out);
      const current = fs.existsSync(committed) ? fs.readFileSync(committed, "utf8") : "";
      if (current !== fs.readFileSync(target, "utf8")) {
        console.error(`  ✗ ${item.out} 与快照不一致（生成物过期）`);
        stale++;
      }
    }
    fs.rmSync(tmpDir, { recursive: true, force: true });
    if (stale > 0) {
      console.error("  · 执行 pnpm api:types 重新生成后提交");
      return 1;
    }
    console.log(`  ✓ ${SPECS.length} 份契约类型均为最新`);
    return 0;
  }

  fs.mkdirSync(outDir, { recursive: true });
  let total = 0;
  for (const item of SPECS) {
    const target = generate(item.spec, path.join(outDir, item.out));
    const size = fs.statSync(target).size;
    total += size;
    console.log(`  ✓ ${item.out}  ${Math.round(size / 1024)}KB`);
  }
  console.log(`\n  契约类型已写入 packages/shared/src/contracts（合计 ${Math.round(total / 1024)}KB）`);
  return 0;
}

process.exit(main());
