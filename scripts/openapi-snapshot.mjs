/**
 * 生成 OpenAPI 快照（docs/openapi/*.json）。
 *
 * 为什么需要快照：后端契约此前只有 Swagger UI 可供人眼查看，接口改了也没人看得出
 * “哪个字段没了、哪个参数变成必填”。快照入库后，check-openapi-diff.mjs 可以在 CI 里
 * 拦住破坏性变更。
 *
 * 为什么要起服务：springdoc 的文档是运行时按已注册的 HandlerMethod 生成的，
 * 没有运行中的应用就拿不到准确的 path / 参数 / schema。CI 没有 MySQL 与 Redis，
 * 所以**生成放在本地或回归环境**（本脚本），CI 只做“快照有没有跟着改 + 有没有破坏性 diff”。
 *
 * 用法：
 *   node scripts/openapi-snapshot.mjs             # 端口没起就自己起，生成完关掉
 *   node scripts/openapi-snapshot.mjs --keep      # 生成后保留服务
 *   node scripts/openapi-snapshot.mjs --no-start  # 复用已经在跑的服务
 */

import { execSync, spawn } from "node:child_process";
import fs from "node:fs";
import net from "node:net";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { FINGERPRINT_FILE, computeFingerprint } from "./openapi-fingerprint.mjs";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const backendDir = path.join(repoRoot, "backend");
const outDir = path.join(repoRoot, "docs", "openapi");
const isWin = process.platform === "win32";
const mvnw = path.join(backendDir, isWin ? "mvnw.cmd" : "mvnw");

const START_TIMEOUT_MS = 4 * 60 * 1000;
const HTTP_TIMEOUT_MS = 30 * 1000;

const APPS = [
  {
    module: "manager-api",
    port: 8887,
    specs: [
      { file: "manager.json", path: "/v3/api-docs/manager" },
      { file: "manager-store.json", path: "/v3/api-docs/store" },
    ],
  },
  { module: "buyer-api", port: 8888, specs: [{ file: "buyer.json", path: "/v3/api-docs" }] },
  { module: "im-api", port: 8885, specs: [{ file: "im.json", path: "/v3/api-docs" }] },
];

const KEEP_RUNNING = process.argv.includes("--keep");
const NO_START = process.argv.includes("--no-start");
const children = [];

function killTree(child) {
  if (!child || child.killed) return;
  try {
    if (isWin) execSync(`taskkill /pid ${child.pid} /T /F`, { stdio: "ignore" });
    else process.kill(-child.pid, "SIGTERM");
  } catch {
    // 进程可能已自行退出
  }
}

function stopByPort(port) {
  try {
    if (isWin) {
      const out = execSync("netstat -ano -p TCP", { encoding: "utf8" });
      const pids = [
        ...new Set(
          out
            .split(/\r?\n/)
            .filter((line) => line.includes(`:${port}`) && /LISTENING/i.test(line))
            .map((line) => line.trim().split(/\s+/).pop()),
        ),
      ].filter(Boolean);
      for (const pid of pids) execSync(`taskkill /pid ${pid} /T /F`, { stdio: "ignore" });
    } else {
      const out = execSync(`lsof -nP -iTCP:${port} -sTCP:LISTEN -t`, { encoding: "utf8" });
      for (const pid of out.split(/\s+/).filter(Boolean)) {
        execSync(`kill -9 ${pid}`, { stdio: "ignore" });
      }
    }
  } catch {
    // 端口本来就空着
  }
}

function portOpen(port, host = "127.0.0.1") {
  return new Promise((resolve) => {
    const socket = new net.Socket();
    const done = (value) => {
      socket.destroy();
      resolve(value);
    };
    socket.setTimeout(1500);
    socket.once("connect", () => done(true));
    socket.once("timeout", () => done(false));
    socket.once("error", () => done(false));
    socket.connect(port, host);
  });
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function runMaven(args, stdio) {
  return spawn(
    isWin ? process.env.ComSpec || "cmd.exe" : mvnw,
    isWin ? ["/d", "/s", "/c", [mvnw, ...args].join(" ")] : args,
    { cwd: backendDir, stdio, windowsVerbatimArguments: isWin, env: process.env },
  );
}

async function request(url, options = {}) {
  try {
    const response = await fetch(url, {
      redirect: "manual",
      signal: AbortSignal.timeout(HTTP_TIMEOUT_MS),
      ...options,
    });
    const text = await response.text();
    let json = null;
    try {
      json = JSON.parse(text);
    } catch {
      // 非 JSON（错误页）留 null
    }
    return { status: response.status, json, text };
  } catch (error) {
    return { status: 0, json: null, text: String(error?.message ?? error) };
  }
}

async function waitReady(app) {
  const deadline = Date.now() + START_TIMEOUT_MS;
  const url = `http://127.0.0.1:${app.port}/actuator/health`;
  while (Date.now() < deadline) {
    const result = await request(url);
    if (result.status === 200) return;
    await sleep(2000);
  }
  throw new Error(`${app.module} 在 ${START_TIMEOUT_MS / 1000}s 内没有就绪（${url}）`);
}

/**
 * 递归排序 object key，并把语义上无序的数组排序，
 * 保证同一份文档每次序列化结果一致（否则 diff 全是噪声）。
 */
function normalize(value, keyHint = "") {
  if (Array.isArray(value)) {
    const items = value.map((item) => normalize(item));
    if (keyHint === "required" || keyHint === "tags") {
      return items.slice().sort((a, b) => String(a).localeCompare(String(b)));
    }
    if (keyHint === "parameters") {
      return items
        .slice()
        .sort(
          (a, b) =>
            String(a?.in ?? "").localeCompare(String(b?.in ?? "")) ||
            String(a?.name ?? "").localeCompare(String(b?.name ?? "")),
        );
    }
    return items;
  }
  if (value && typeof value === "object") {
    const out = {};
    for (const key of Object.keys(value).sort()) out[key] = normalize(value[key], key);
    return out;
  }
  return value;
}

/**
 * 快照里只保留「契约结构」，去掉人类可读的描述。
 *
 * 判断标准：**删掉这句描述，调用方对接口的理解会不会变**。
 * - 会（路径、方法、参数名、required、类型、枚举、schema 字段）→ 保留
 * - 不会（description / summary / title / example）→ 删除
 *
 * 保留 operationId（SDK 生成的锚点）与 tags（按模块分组）：两者都不是散文。
 */
const PROSE_KEYS = new Set([
  "description",
  "summary",
  "title",
  "example",
  "examples",
  "externalDocs",
  "servers",
]);

function slim(value, parentKey = "") {
  if (Array.isArray(value)) return value.map((item) => slim(item, parentKey));
  if (value && typeof value === "object") {
    const out = {};
    // properties 是一张「字段名 → schema」的映射：这里的 key 就是业务字段名，
    // 不能按散文名删——确实有 DTO 的字段就叫 description / title。
    const keysAreFieldNames = parentKey === "properties";
    for (const [key, inner] of Object.entries(value)) {
      if (!keysAreFieldNames && (PROSE_KEYS.has(key) || key.startsWith("x-"))) continue;
      out[key] = slim(inner, key);
    }
    return out;
  }
  return value;
}

/** 去掉环境相关字段与散文；info 只留标题与版本（标题用来区分四份快照） */
function slimSpec(spec) {
  const info = { title: spec.info?.title, version: spec.info?.version };
  const result = slim(spec);
  result.info = info;
  return result;
}

function operationCount(spec) {
  let count = 0;
  for (const item of Object.values(spec.paths ?? {})) {
    for (const method of ["get", "post", "put", "delete", "patch", "head", "options", "trace"]) {
      if (item && item[method]) count += 1;
    }
  }
  return count;
}

async function main() {
  fs.mkdirSync(outDir, { recursive: true });

  for (const app of APPS) {
    const running = await portOpen(app.port);
    if (!running) {
      if (NO_START) throw new Error(`${app.module} 端口 ${app.port} 未监听，且指定了 --no-start`);
      console.log(`  · 启动 ${app.module}（端口 ${app.port}）…`);
      const child = runMaven(["-pl", app.module, "-am", "spring-boot:run"], "ignore");
      children.push(child);
    }
    await waitReady(app);
    console.log(`  ✓ ${app.module} 就绪`);

    for (const spec of app.specs) {
      const url = `http://127.0.0.1:${app.port}${spec.path}`;
      const response = await request(url);
      if (response.status !== 200 || !response.json) {
        throw new Error(`拉取 ${url} 失败：HTTP ${response.status}`);
      }
      const normalized = normalize(slimSpec(response.json));
      // 单行压缩：JSON 缩进本身占了这份快照近一半体积，而结构 diff 由
      // check-openapi-diff.mjs 负责，不依赖文本行；所以这里不追求人眼可读。
      fs.writeFileSync(path.join(outDir, spec.file), `${JSON.stringify(normalized)}\n`, "utf8");
      console.log(`    ✓ ${spec.file}：${operationCount(normalized)} 个操作`);
    }
  }

  // 契约指纹：CI 用它判断快照是否跟上了源码（CI 起不了服务，只能比源码哈希）
  const fingerprint = computeFingerprint();
  fs.writeFileSync(FINGERPRINT_FILE, fingerprint, "utf8");
  console.log(`  ✓ 契约指纹：${fingerprint.trim().split("\n").length} 个源文件`);
}

function shutdown() {
  if (KEEP_RUNNING) return;
  for (const child of children) killTree(child);
  for (const app of APPS) stopByPort(app.port);
}

try {
  await main();
  shutdown();
  console.log("\n  OpenAPI 快照已更新到 docs/openapi/");
  process.exit(0);
} catch (error) {
  console.error(`\n  ✗ ${error.message}`);
  shutdown();
  process.exit(1);
}
