/**
 * 前端 API 调用 与 OpenAPI 快照 的漂移检查。
 *
 * 已有的两层保护不覆盖这里：
 *   1. `check-openapi-freshness.mjs` 保证「快照 = 后端源码」；
 *   2. `gen-api-contracts.mjs --check` 保证「生成的 TS 类型 = 快照」。
 * 但**前端自己写的 `url:` 字符串**从来不校验——后端改了路由前缀、换了 HTTP 方法、删了接口，
 * 前端照样编译通过、类型也对，只有点到那个按钮才会 404/405。
 *
 * 本脚本做的事：把前端 `request({ url, method })` 里的 (方法, 路径形状) 与快照比对。
 *
 * 关键设计：
 *   - 路径形状归一化：`${id}` / 拼接 / 快照里的 `{param}` 都压成 `*`；
 *   - **快照的静态段可以匹配前端的动态段**（前端常把常量写进模板字符串，如 `add/GOODS/${id}`）；
 *   - 判级别分「在用」与「只定义」：只有前者能让 CI 失败。
 *     前端有大量历史上不再使用的 api 函数，把它们全部当错误会让门禁立刻红、然后被关掉。
 *
 * 用法：
 *   node scripts/check-api-usage-drift.mjs           # 报告（不在用的问题不退出非零）
 *   node scripts/check-api-usage-drift.mjs --strict  # 连「只定义」的问题也失败
 */

import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const specDir = path.join(repoRoot, "docs", "openapi");
const allowlistFile = path.join(repoRoot, "scripts", "api-usage-allowlist.json");
const STRICT = process.argv.includes("--strict");

/** 前端应用与其快照的对应关系（按路径首段判断，见 specOf） */
const APPS = ["apps/buyer", "apps/manager", "apps/manager-store", "apps/im"];
const SPECS = ["manager", "manager-store", "buyer", "im"];

function walk(dir, out = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (entry.name === "node_modules" || entry.name === "dist") continue;
      walk(p, out);
    } else if (/\.(ts|js|vue)$/.test(entry.name)) {
      out.push(p);
    }
  }
  return out;
}

/**
 * 把路径压成形状：动态段 → `*`，去掉 query 与拼接尾巴。
 *
 * @param {string} url 原始路径
 * @returns {string} 形如 `/buyer/member/collection/add/<id>/<id>`
 */
function shapeOf(url) {
  let s = String(url).trim();
  // 拼接式：`/a/b/` + id → 前缀 + 一个动态段（拼接进来的那一段）
  const plus = s.indexOf("+");
  if (plus > 0) {
    const prefix = s.slice(0, plus);
    s = prefix.endsWith("/") ? prefix + "*" : prefix;
  }
  s = s.replace(/\$\{[^}]*\}/g, "*");
  s = s.split("?")[0];
  const parts = s.split("/").filter((x) => x.length > 0);
  return (
    "/" +
    parts.map((p) => (p.includes("*") || p.startsWith("{") || p.endsWith("}") ? "*" : p)).join("/")
  );
}

/**
 * 去掉形状开头连续的通配段（前端常用 `${baseUrl}/buyer/...`）。
 *
 * @param {string} shape 路径形状
 * @returns {string} 从左到右第一个静态段开始的部分
 */
function stripLeadingWildcards(shape) {
  const parts = shape.split("/").filter(Boolean);
  const idx = parts.findIndex((p) => p !== "*");
  if (idx < 0) return shape;
  return "/" + parts.slice(idx).join("/");
}

/**
 * 判断前端形状是否被快照路径覆盖。
 *
 * @param {string[]} front 前端形状段
 * @param {string[]} spec  快照路径段
 * @returns {boolean} 是否匹配
 */
function segmentsMatch(front, spec) {
  if (front.length !== spec.length) return false;
  for (let i = 0; i < front.length; i++) {
    if (front[i] === "*") continue;
    if (spec[i] === "*") continue;
    if (front[i] !== spec[i]) return false;
  }
  return true;
}

function loadSpecs() {
  const specs = {};
  for (const name of SPECS) {
    const file = path.join(specDir, `${name}.json`);
    if (!fs.existsSync(file)) continue;
    const json = JSON.parse(fs.readFileSync(file, "utf8"));
    const entries = new Map();
    for (const [p, ops] of Object.entries(json.paths ?? {})) {
      const shape = stripLeadingWildcards(shapeOf(p));
      const methods = Object.keys(ops)
        .map((m) => m.toUpperCase())
        .filter((m) => m !== "PARAMETERS");
      const prev = entries.get(shape) ?? [];
      entries.set(shape, [...new Set([...prev, ...methods])]);
    }
    specs[name] = entries;
  }
  return specs;
}

function specOf(shape) {
  const first = shape.split("/").filter(Boolean)[0];
  if (first === "manager") return "manager";
  if (first === "buyer") return "buyer";
  if (first === "im") return "im";
  if (first === "store") return "manager-store";
  return null;
}

/**
 * 在快照里找匹配项，返回方法列表；找不到返回 null。
 *
 * @param {Map<string, string[]>} spec 某份快照的路径表
 * @param {string} shape 前端形状
 */
function findOps(spec, shape) {
  const direct = spec.get(shape);
  if (direct) return direct;
  const front = shape.split("/").filter(Boolean);
  for (const [specShape, methods] of spec) {
    if (segmentsMatch(front, specShape.split("/").filter(Boolean))) return methods;
  }
  return null;
}

/**
 * 提取「调用方函数名」与「该函数被引用次数」。
 *
 * @param {string} text    文件内容
 * @param {number} urlIdx  `url:` 出现位置
 * @param {string[]} allTexts 全部前端文件内容（用于统计引用）
 * @returns {{fn: string|null, refs: number}}
 */
function stripComments(text) {
  return text.replace(/\/\*[\s\S]*?\*\//g, " ").replace(/(^|[^:])\/\/[^\n]*/g, "$1 ");
}

function callerInfo(text, urlIdx, allTexts, moduleFile) {
  const before = text.slice(0, urlIdx);
  const m = [...before.matchAll(/export\s+(?:async\s+)?function\s+(\w+)/g)].pop();
  const fn = m ? m[1] : null;
  if (!fn) return { fn: null, refs: 0 };
  // 判定「在用」= 有别的文件 import 了它。
  // 不用「函数名出现次数」：页面里常有同名本地函数，会把废弃的 api 误判成在用。
  const base = path.basename(moduleFile, path.extname(moduleFile));
  const importRe = new RegExp(
    `import\\s*(?:type\\s*)?\\{[^}]*\\b${fn}\\b[^}]*\\}\\s*from\\s*["'][^"']*${base}["']`,
    "g",
  );
  let refs = 0;
  for (const raw of allTexts) {
    refs += (stripComments(raw).match(importRe) ?? []).length;
  }
  return { fn, refs };
}

function loadAllowlist() {
  if (!fs.existsSync(allowlistFile)) return [];
  try {
    const list = JSON.parse(fs.readFileSync(allowlistFile, "utf8"));
    return Array.isArray(list) ? list : [];
  } catch {
    console.error(`  ✗ ${path.relative(repoRoot, allowlistFile)} 不是合法 JSON`);
    process.exit(2);
  }
}

function main() {
  const specs = loadSpecs();
  const allowlist = loadAllowlist();
  const files = APPS.filter((a) => fs.existsSync(path.join(repoRoot, a, "src"))).flatMap((a) =>
    walk(path.join(repoRoot, a, "src")),
  );
  if (files.length === 0) {
    console.log("  ✓ 未发现前端应用源码，跳过");
    return;
  }
  const texts = files.map((f) => fs.readFileSync(f, "utf8"));

  const rows = [];
  const urlRe = /url:\s*[`'"]([^`'"]+)[`'"]/g;
  files.forEach((file, i) => {
    const text = texts[i];
    let m;
    while ((m = urlRe.exec(text))) {
      const after = text.slice(m.index, m.index + 300);
      const mm = after.match(/method:\s*Method\.([A-Z]+)/);
      const raw = m[1];
      // 拼接符在字面量之外（`.../session_login/` + token），捕获不到，需看尾随字符
      const tail = text.slice(m.index + m[0].length, m.index + m[0].length + 16).trimStart();
      const baseShape = shapeOf(raw);
      const shape = stripLeadingWildcards(tail.startsWith("+") ? baseShape + "/*" : baseShape);
      const { fn, refs } = callerInfo(text, m.index, texts, file);
      rows.push({
        file: path.relative(repoRoot, file).replace(/\\/g, "/"),
        raw,
        shape,
        method: mm ? mm[1] : null,
        fn,
        refs,
      });
    }
  });

  const issues = [];
  let okCount = 0;
  for (const r of rows) {
    const specName = specOf(r.shape);
    if (!specName || !specs[specName]) continue;
    const ops = findOps(specs[specName], r.shape);
    if (!ops) {
      issues.push({ ...r, kind: "path_missing", detail: `${specName} 快照中无此路径` });
      continue;
    }
    if (r.method && !ops.includes(r.method)) {
      issues.push({
        ...r,
        kind: "method_mismatch",
        detail: `快照只允许 ${ops.join("/")}，前端用了 ${r.method}`,
      });
      continue;
    }
    okCount++;
  }

  const allowed = (issue) =>
    allowlist.some((a) => a.file === issue.file && a.shape === issue.shape);

  const blocking = issues.filter((x) => x.refs > 0 && !allowed(x));
  const unused = issues.filter((x) => x.refs === 0 && !allowed(x));
  const waived = issues.filter((x) => allowed(x));

  console.log(`  扫描 ${files.length} 个前端文件，提取 ${rows.length} 处接口调用`);
  console.log(`  ✓ 与快照一致 ${okCount} 处`);
  if (waived.length) console.log(`  · 已在 allowlist 中豁免 ${waived.length} 处`);

  const print = (list, title) => {
    if (!list.length) return;
    console.log(`\n${title}`);
    for (const x of list) {
      console.log(`  [${x.method ?? "?"}] ${x.raw}`);
      console.log(`      ${x.file}:${x.fn ? ` ${x.fn}()` : ""}  ${x.detail}`);
    }
  };

  print(blocking, `✗ 在用的调用与快照不一致（${blocking.length} 处，必须修）`);
  print(unused, `· 只定义、未被引用的调用与快照不一致（${unused.length} 处，可清理）`);

  if (blocking.length > 0) {
    console.log(
      "\n  修法：后端改了路由/方法就同步前端；确认是废弃函数就删掉。" +
        "\n  确需保留的写进 scripts/api-usage-allowlist.json（带 reason）。",
    );
    process.exit(1);
  }
  if (STRICT && unused.length > 0) {
    console.log("\n  --strict：未被引用但也与快照不一致的调用同样视为失败");
    process.exit(1);
  }
  console.log("\n  ✓ 前端调用均可映射到快照中的接口");
}

main();
