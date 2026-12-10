/**
 * 前端（各 `apps/*`）类型检查总闸门。
 *
 * 背景：buyer / manager / seller / im / uniapp 五个应用各自都有 `typecheck` 脚本
 * （`vue-tsc --noEmit`），但 **没有任何一个进过 CI**：
 * `ci:precheck` 只跑 node 检查、prettier 和契约生成，不跑类型检查。
 *
 * 后果：类型错误只有在 `pnpm build`（manager/seller 的 build 恰好在跑 vue-tsc）或
 * 人工执行时才会暴露，而 uniapp 的构建交给 HBuilderX，根本没有 tsc 环节。
 *
 * 本脚本做一件事：把「有 typecheck 脚本的应用」全部跑一遍，任何一个失败就退出非零。
 *
 * 用法：
 *   node scripts/check-ui-types.mjs            # 全部
 *   node scripts/check-ui-types.mjs buyer im   # 只跑指定应用
 */

import { execFileSync } from "node:child_process";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const appsRoot = path.join(repoRoot, "apps");
const isWin = process.platform === "win32";

/**
 * 解析命令行参数：不带参数表示全部应用。
 *
 * @returns {string[]|null} 指定应用名；null 表示全部
 */
function parseFilters() {
  const args = process.argv.slice(2).filter((a) => !a.startsWith("-"));
  return args.length > 0 ? args : null;
}

/**
 * 发现有 typecheck 脚本的应用。
 *
 * @returns {{name: string, cwd: string, script: string}[]}
 */
function discoverApps() {
  if (!fs.existsSync(appsRoot)) return [];
  const apps = [];
  for (const entry of fs.readdirSync(appsRoot, { withFileTypes: true })) {
    if (!entry.isDirectory()) continue;
    const pkgFile = path.join(appsRoot, entry.name, "package.json");
    if (!fs.existsSync(pkgFile)) continue;
    let pkg;
    try {
      pkg = JSON.parse(fs.readFileSync(pkgFile, "utf8"));
    } catch {
      continue;
    }
    const script = pkg.scripts?.typecheck;
    if (!script) continue;
    apps.push({ name: entry.name, cwd: path.join(appsRoot, entry.name), script });
  }
  return apps;
}

/**
 * 跑一个应用的 typecheck。
 *
 * 用 `pnpm run typecheck` 而不是直接调 `vue-tsc`：各应用的 tsconfig 文件名不同
 * （`tsconfig.json` / `tsconfig.app.json`），复用它们自己的脚本最不容易漂。
 *
 * @param {{name: string, cwd: string}} app 应用
 * @returns {{code: number, output: string, seconds: number}}
 */
function runTypecheck(app) {
  const started = Date.now();
  try {
    const output = isWin
      ? execFileSync("cmd", ["/d", "/s", "/c", "corepack pnpm run typecheck"], {
          cwd: app.cwd,
          encoding: "utf8",
          stdio: "pipe",
          maxBuffer: 64 * 1024 * 1024,
        })
      : execFileSync("corepack", ["pnpm", "run", "typecheck"], {
          cwd: app.cwd,
          encoding: "utf8",
          stdio: "pipe",
          maxBuffer: 64 * 1024 * 1024,
        });
    return { code: 0, output: output ?? "", seconds: (Date.now() - started) / 1000 };
  } catch (error) {
    const output = `${error.stdout ?? ""}${error.stderr ?? ""}`;
    return {
      code: typeof error.status === "number" ? error.status : 1,
      output,
      seconds: (Date.now() - started) / 1000,
    };
  }
}

function main() {
  const filters = parseFilters();
  const all = discoverApps();
  if (all.length === 0) {
    console.log("  ✓ 未发现带 typecheck 脚本的前端应用，跳过");
    return;
  }
  const apps = filters ? all.filter((a) => filters.includes(a.name)) : all;
  const unknown = filters ? filters.filter((f) => !all.some((a) => a.name === f)) : [];
  if (unknown.length > 0) {
    console.log(
      `  ✗ 未知应用：${unknown.join(", ")}（可选：${all.map((a) => a.name).join(", ")}）`,
    );
    process.exit(2);
  }

  const failed = [];
  let totalSeconds = 0;
  for (const app of apps) {
    const result = runTypecheck(app);
    totalSeconds += result.seconds;
    const errorCount = (result.output.match(/error TS/g) ?? []).length;
    if (result.code === 0) {
      console.log(`  ✓ ${app.name.padEnd(8)} 无类型错误（${result.seconds.toFixed(1)}s）`);
      continue;
    }
    failed.push({ app, result, errorCount });
    console.log(
      `  ✗ ${app.name.padEnd(8)} 失败：${errorCount} 处类型错误（${result.seconds.toFixed(1)}s）`,
    );
    for (const line of result.output
      .split(/\r?\n/)
      .filter((l) => l.includes("error TS"))
      .slice(0, 10)) {
      console.log(`      ${line.trim()}`);
    }
    if (errorCount > 10) {
      console.log(
        `      …还有 ${errorCount - 10} 处，本地执行：cd apps/${app.name} && pnpm typecheck`,
      );
    }
  }

  console.log(`  合计 ${apps.length} 个应用，用时 ${totalSeconds.toFixed(1)}s`);
  if (failed.length > 0) {
    console.log(
      "\n  修法：按报错修类型，不要用 any 或 @ts-ignore 抹平" +
        "（仓库有 check-ts-nocheck-budget.mjs 在守 @ts-nocheck 的数量）。",
    );
    process.exit(1);
  }
  console.log("\n  ✓ 所有前端应用类型检查通过");
}

main();
