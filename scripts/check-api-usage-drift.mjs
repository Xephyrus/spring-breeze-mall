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
// --verbose：把「未归属」全部列出（默认只给 5 个样例）
const VERBOSE = process.argv.includes("--verbose");

/**
 * 要扫描的前端目录。
 *
 * <p>不写死应用名：历史上有 `apps/manager-store` 这类目录后来改成了 `seller`，
 * 写死会静默漏扫（本脚本首版就漏了 seller 的 src 与 uniapp 的 api/）。
 * 任何 `apps/<name>/{src,api}` 都存在即纳入。
 */
function discoverAppDirs() {
  const appsRoot = path.join(repoRoot, "apps");
  if (!fs.existsSync(appsRoot)) return [];
  const dirs = [];
  for (const entry of fs.readdirSync(appsRoot, { withFileTypes: true })) {
    if (!entry.isDirectory()) continue;
    for (const sub of ["src", "api"]) {
      const dir = path.join(appsRoot, entry.name, sub);
      if (fs.existsSync(dir)) dirs.push(dir);
    }
  }
  return dirs;
}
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

/**
 * 按后缀在所有快照里找：形状段必须是某条快照路径的**尾部**。
 *
 * <p>uniapp 的请求 baseURL 已包含 `/buyer`，代码里写的是 `/store/store/apply/first`、
 * `/member/address` 这种「去掉公共前缀」的路径。不做后缀匹配会把它们全部误报成不存在。
 *
 * @param {Record<string, Map<string, string[]>>} specs 全部快照
 * @param {string} shape 前端形状
 * @returns {string[]|null} 允许的方法；找不到返回 null
 */
function findOpsBySuffix(specs, shape) {
  const front = shape.split("/").filter(Boolean);
  // 只有一段（如 /detail）时后缀匹配几乎没有约束力，直接放弃，避免把错路径判成对
  if (front.length < 2) return null;
  for (const spec of Object.values(specs)) {
    for (const [specShape, methods] of spec) {
      const specSegs = specShape.split("/").filter(Boolean);
      if (specSegs.length < front.length) continue;
      const tail = specSegs.slice(specSegs.length - front.length);
      if (segmentsMatch(front, tail)) return methods;
    }
  }
  return null;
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

/**
 * 各前端应用请求的 baseURL 前缀与对应快照。
 *
 * <p>这是**确定性**信息（来自各自的 axios 配置），比"按后缀猜"可靠得多：
 *   - manager: `BASE.PREFIX = "/manager"`
 *   - seller:  `BASE.PREFIX = "/store"`
 *   - uniapp:  `api.buyer = buyerHost + "/buyer"`
 *   - buyer:   baseURL 只有域名，路径里自带 `/buyer`
 */
const APP_PREFIX = {
  buyer: { prefix: "", spec: "buyer" },
  uniapp: { prefix: "/buyer", spec: "buyer" },
  manager: { prefix: "/manager", spec: "manager" },
  seller: { prefix: "/store", spec: "manager-store" },
};

/**
 * 从文件路径判断属于哪个应用。
 *
 * @param {string} relFile 仓库相对路径（正斜杠）
 * @returns {{prefix: string, spec: string}|null}
 */
function appOf(relFile) {
  const m = relFile.match(/^apps\/([^/]+)\//);
  if (!m) return null;
  return APP_PREFIX[m[1]] ?? null;
}

function specOf(shape) {
  const first = shape.split("/").filter(Boolean)[0];
  if (first === "manager") return "manager";
  if (first === "buyer") return "buyer";
  if (first === "im") return "im";
  if (first === "store") return "manager-store";
  // seller 应用叫 apps/seller，但后端上下文路径与快照名仍是 store / manager-store
  if (first === "seller") return "manager-store";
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
/**
 * 把注释替换成等长空格（保持索引不变），供正则提取使用。
 *
 * <p>直接剔除注释会让后续 index 与原文错位；而**不剔除**会把注释掉的调用
 * 当成真实调用——本仓库里就有整段被注释的 api 函数，首版因此虚报了十几条。
 *
 * @param {string} text 源码
 * @returns {string} 与原文等长、注释为空格的文本
 */
function blankComments(text) {
  const blank = (m) => m.replace(/[^\n]/g, " ");
  return text
    .replace(/\/\*[\s\S]*?\*\//g, blank)
    .replace(/(^|[^:])\/\/[^\n]*/g, (m, p1) => p1 + blank(m.slice(p1.length)));
}

function stripComments(text) {
  return text.replace(/\/\*[\s\S]*?\*\//g, " ").replace(/(^|[^:])\/\/[^\n]*/g, "$1 ");
}

/**
 * 从路径（绝对或相对，正/反斜杠都可能）取出应用名。
 *
 * @param {string} p 路径
 * @returns {string} 应用名，取不到时为空串
 */
function appNameOf(p) {
  const m = String(p ?? "")
    .replace(/\\/g, "/")
    .match(/apps\/([^/]+)\//);
  return m ? m[1] : "";
}

function callerInfo(text, urlIdx, allEntries, moduleFile) {
  const before = text.slice(0, urlIdx);
  // 两种导出写法都要认：`export function foo(` 与 `export const foo = (`
  const fns = [...before.matchAll(/export\s+(?:async\s+)?function\s+(\w+)/g)];
  const consts = [...before.matchAll(/export\s+const\s+(\w+)\s*=/g)];
  const m = [...fns, ...consts].sort((a, b) => a.index - b.index).pop();
  const fn = m ? m[1] : null;
  if (!fn) return { fn: null, refs: 0 };
  // 判定「在用」= 有别的文件 import 了它。
  // 不用「函数名出现次数」：页面里常有同名本地函数，会把废弃的 api 误判成在用。
  const base = path.basename(moduleFile, path.extname(moduleFile));
  // 只在**同一个应用**内统计引用：manager 与 seller 都有 api/logistics.ts，
  // 只按文件名匹配会把 manager 页面的调用算到 seller 的定义上（本批踩过）。
  // moduleFile 是绝对路径（Windows 下是反斜杠），先归一化再取应用名，
  const definingApp = appNameOf(moduleFile);
  const importRe = new RegExp(
    `import\\s*(?:type\\s*)?\\{[^}]*\\b${fn}\\b[^}]*\\}\\s*from\\s*["'][^"']*${base}["']`,
    "g",
  );
  // 还要认「命名空间/默认导入 + 属性调用」：
  //   import * as API_Message from "@/api/message";  API_Message.getLogisticsMessages(...)
  // 只看 import { fn } 会把这种用法漏掉，把仍在用的接口判成死代码
  //（清 uniapp 死代码时因此误删了一个，被 typecheck 拦下）。
  const nsImportRe = new RegExp(
    `import\\s+(?:\\*\\s+as\\s+|(?![{]))([A-Za-z_$][\\w$]*)\\s+from\\s*["'][^"']*${base}["']`,
    "g",
  );
  let refs = 0;
  for (const entry of allEntries) {
    // 只统计同一应用内的引用（manager 与 seller 都有 api/logistics.ts）
    const entryApp = appNameOf(entry.file);
    if (definingApp && entryApp && entryApp !== definingApp) continue;
    const clean = stripComments(entry.text);
    refs += (clean.match(importRe) ?? []).length;
    for (const m of clean.matchAll(nsImportRe)) {
      const alias = m[1];
      refs += (clean.match(new RegExp(`\\b${alias}\\.${fn}\\b`, "g")) ?? []).length;
    }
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
  const files = discoverAppDirs().flatMap((dir) => walk(dir));
  if (files.length === 0) {
    console.log("  ✓ 未发现前端应用源码，跳过");
    return;
  }
  const texts = files.map((f) => fs.readFileSync(f, "utf8"));
  const entries = files.map((f, i) => ({
    file: path.relative(repoRoot, f).replace(/\\\\/g, "/"),
    text: texts[i],
  }));

  let skipped = 0;
  let suffixMatched = 0;
  let unresolvable = 0;
  let waivedCount = 0;
  const usedAllowlist = new Set();
  const seenRows = new Set();
  const rows = [];
  const urlRe = /url:\s*[`'"]([^`'"]+)[`'"]/g;
  files.forEach((file, i) => {
    const text = blankComments(texts[i]);
    let m;
    while ((m = urlRe.exec(text))) {
      const after = text.slice(m.index, m.index + 300);
      const mm = after.match(/method:\s*Method\.([A-Z]+)/);
      const raw = m[1];
      // 只认 `request({ ... })` 里的 url：.vue 里的路由配置也写 `url:`，
      // 不加这层会把 566 处路由当成接口调用（首版就是这样，报告完全失真）。
      const ctx = text.slice(Math.max(0, m.index - 400), m.index);
      const lastReq = ctx.lastIndexOf("request(");
      if (lastReq < 0 || ctx.slice(lastReq).includes(";")) continue;
      // 拼接符在字面量之外（`.../session_login/` + token），捕获不到，需看尾随字符
      const tail = text.slice(m.index + m[0].length, m.index + m[0].length + 16).trimStart();
      // 以 `${base}` 开头的模板（base 是变量）无法静态还原，剥掉前缀只会得到
      // 一个残缺的 /chances 之类，误报成"不存在"。这类单独计数，不算问题。
      if (raw.startsWith("${")) {
        unresolvable++;
        continue;
      }
      const baseShape = shapeOf(raw);
      const concatInPath = tail.startsWith("+") && !raw.includes("?");
      const shape = stripLeadingWildcards(concatInPath ? baseShape + "/*" : baseShape);
      const { fn, refs, moduleImported } = callerInfo(text, m.index, entries, file);
      rows.push({
        file: path.relative(repoRoot, file).replace(/\\/g, "/"),
        raw,
        shape,
        method: mm ? mm[1] : null,
        fn,
        refs,
        moduleImported,
      });
      seenRows.add(`${path.relative(repoRoot, file).replace(/\\/g, "/")}|${shape}`);
    }
  });

  // 第二种写法：辅助函数 `getRequest("/path", params)` / postRequest / putRequest / deleteRequest
  // （manager / seller 大量使用；只认 `request({ url })` 会整体漏掉这类调用）
  const helperRe = /(get|post|put|delete)Request(?:<[^>]*>)?\(\s*[`'"]([^`'"]+)[`'"]/g;
  files.forEach((file, i) => {
    const text = blankComments(texts[i]);
    let m;
    while ((m = helperRe.exec(text))) {
      const raw = m[2];
      if (raw.startsWith("${")) {
        unresolvable++;
        continue;
      }
      const tail = text.slice(m.index + m[0].length - 1, m.index + m[0].length + 15).trimStart();
      const baseShape = shapeOf(raw);
      const concatInPath = tail.startsWith("+") && !raw.includes("?");
      const shape = stripLeadingWildcards(concatInPath ? baseShape + "/*" : baseShape);
      const { fn, refs, moduleImported } = callerInfo(text, m.index, entries, file);
      rows.push({
        file: path.relative(repoRoot, file).replace(/\\/g, "/"),
        raw,
        shape,
        method: m[1].toUpperCase(),
        fn,
        refs,
        moduleImported,
      });
    }
  });

  const issues = [];
  let okCount = 0;
  const skippedSamples = [];
  for (const r of rows) {
    const app = appOf(r.file);
    let ops = null;
    let specName = null;
    if (app && specs[app.spec]) {
      specName = app.spec;
      // 优先：应用前缀 + 形状（确定性）；前缀已包含在路径里时不重复拼
      const withPrefix =
        app.prefix && !r.shape.startsWith(app.prefix + "/") ? app.prefix + r.shape : r.shape;
      ops = findOps(specs[specName], withPrefix) ?? findOps(specs[specName], r.shape);
    }
    if (!ops) {
      const bySpec = specOf(r.shape);
      specName = specName ?? bySpec;
      if (bySpec && specs[bySpec]) ops = findOps(specs[bySpec], r.shape);
    }
    const knownPrefix = Boolean(specName && specs[specName]);
    if (!ops) {
      // 先试「后缀匹配」：uniapp 的 baseURL 已含 /buyer，代码里只写 /member/address；
      // seller 应用里也有 /store/... 这类前缀与快照名不一致的情况。
      const bySuffix = findOpsBySuffix(specs, r.shape);
      if (bySuffix) {
        suffixMatched++;
        okCount++;
        continue;
      }
      if (knownPrefix) {
        // 前缀明确属于某份快照，但快照里没有这条路径 → 这是真问题，不能静默跳过
        issues.push({ ...r, kind: "path_missing", detail: `${specName} 快照中无此路径` });
      } else {
        skipped++;
        skippedSamples.push(r);
      }
      continue;
    }
    if (!ops) {
      const bySuffix = findOpsBySuffix(specs, r.shape);
      if (bySuffix) {
        suffixMatched++;
        ops = bySuffix;
      }
    }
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

  const inUse = issues.filter((x) => x.refs > 0);
  const waived = inUse.filter(allowed);
  for (const w of waived) {
    const hit = allowlist.find((a) => a.file === w.file && a.shape === w.shape);
    if (hit) usedAllowlist.add(hit);
  }
  waivedCount = waived.length;
  const blocking = inUse.filter((x) => !allowed(x));
  // 豁免 = 「已核查、待处置」，两个报告桶都不再重复报，避免噪音
  const unused = issues.filter((x) => x.refs === 0 && !x.moduleImported && !allowed(x));
  const maybeUnused = issues.filter((x) => x.refs === 0 && x.moduleImported && !allowed(x));
  for (const x of issues) {
    if (x.refs === 0 && allowed(x)) {
      const hit = allowlist.find((a) => a.file === x.file && a.shape === x.shape);
      if (hit) usedAllowlist.add(hit);
    }
  }

  console.log(`  扫描 ${files.length} 个前端文件，提取 ${rows.length} 处接口调用`);
  console.log(`  ✓ 与快照可映射 ${okCount} 处（其中按后缀匹配 ${suffixMatched} 处）`);
  if (skipped) {
    console.log(`  · 未归属到快照（前缀不是 buyer/manager/store/im）${skipped} 处`);
    for (const r of VERBOSE ? skippedSamples : skippedSamples.slice(0, 5)) {
      console.log(`      ${r.shape}  ${r.file}  ${r.fn ?? ""}`);
    }
  }
  if (unresolvable) console.log(`  · 以变量为前缀的模板无法静态判定 ${unresolvable} 处`);
  if (waivedCount) console.log(`  · 已在 allowlist 中豁免 ${waivedCount} 处`);
  if (VERBOSE) {
    for (const w of waived) console.log(`      [waived ${w.method ?? "?"}] ${w.shape}  ${w.file}`);
  }
  // 失效的豁免：形状已经不存在了（接口被修好/删除，或 refs 归零）。
  // 豁免清单只应减不应增，留着失效条目会让门禁越来越松。
  // 「失效」= 这门调用在代码里已经不存在了（不是「不再阻断」）。
  // 只看阻断会把「仍在代码里、只是暂时不阻断」的条目误判成失效，然后被人删掉。
  const staleAllow = allowlist.filter(
    (a) => !seenRows.has(`${a.file}|${a.shape}`) && !usedAllowlist.has(a),
  );
  if (staleAllow.length > 0) {
    console.log(
      `\n  · allowlist 里有 ${staleAllow.length} 条已失效（对应调用已不存在或已不再阻断），建议删除：`,
    );
    for (const a of staleAllow.slice(0, 20)) console.log(`      ${a.shape}  ${a.file}`);
    if (staleAllow.length > 20) console.log(`      …还有 ${staleAllow.length - 20} 条`);
  }

  const print = (list, title) => {
    if (!list.length) return;
    console.log(`\n${title}`);
    for (const x of list) {
      console.log(`  [${x.method ?? "?"}] ${x.raw}`);
      console.log(`      ${x.file}:${x.fn ? ` ${x.fn}()` : ""}  ${x.detail}`);
    }
  };

  print(blocking, `✗ 在用的调用与快照不一致（${blocking.length} 处，必须修）`);
  print(unused, `· 只定义、且模块同应用内无人 import（${unused.length} 处，可清理）`);
  print(
    maybeUnused,
    `· 疑似死代码：模块被 import 过但没点到这个函数（${maybeUnused.length} 处，需人工确认）`,
  );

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
