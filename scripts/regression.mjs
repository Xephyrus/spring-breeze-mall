#!/usr/bin/env node
/**
 * 一键回归：起三套后端 API → 等健康 → 冒烟断言 → 观察定时任务 → 收工。
 *
 * 为什么需要它
 *   单元测试覆盖不到「服务真的能起来」这件事。2026-12-05 的回归就是靠真正启动服务发现的：
 *   Redis 里迁移前 fastjson 写的缓存让整点统计任务报 ClassCastException，
 *   而当时 1030 个单测全绿。所以这类检查必须能一条命令重复跑。
 *
 * 做四件事
 *   1. 预检：MySQL / Redis 端口、API 端口占用（已占用则提示先 `pnpm dev:api --stop`）
 *   2. 构建一次（`-pl ... -am install`），再并行起三个 `spring-boot:run`
 *   3. 冒烟断言（见 SMOKE 定义）：匿名接口 200、受保护接口 403、
 *      白名单已移除的接口 403、匿名店铺详情里的商户字段必须为空
 *   4. 观察窗口：默认 120 秒（覆盖每分钟/每十分钟/整点任务），扫日志里的 ERROR，
 *      有任何 ERROR 视为失败
 *
 * 用法：
 *   pnpm regression                     起全部三套 + 冒烟 + 观察 120 秒
 *   pnpm regression --only buyer-api    只起 buyer
 *   pnpm regression --watch=0           不观察定时任务（只做启动+冒烟）
 *   pnpm regression --no-start          只对已在跑的服务做冒烟，不启动/不停止
 *   pnpm regression --keep              跑完保留服务（方便接着手工点页面）
 *
 * 前置：本机 MySQL 3306、Redis 6379 已启动（端口不通会直接失败，不会静默跳过）。
 */
import { execSync, spawn } from "node:child_process";
import fs from "node:fs";
import net from "node:net";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const backendDir = path.join(repoRoot, "backend");
const isWin = process.platform === "win32";
const mvnw = path.join(backendDir, isWin ? "mvnw.cmd" : "mvnw");
const logDir = path.join(repoRoot, ".regression");

/** 三个模块与各自的端口（端口来自各模块 application.yml） */
const APPS = [
  { module: "manager-api", port: 8887, health: true },
  { module: "buyer-api", port: 8888, health: true },
  { module: "im-api", port: 8885, health: true },
];

const START_TIMEOUT_MS = 4 * 60 * 1000;
const HTTP_TIMEOUT_MS = 15 * 1000;

const children = [];
const logFiles = new Map();
let shuttingDown = false;

function argValue(name, fallback) {
  const prefix = `--${name}=`;
  const hit = process.argv.find((a) => a.startsWith(prefix));
  return hit ? hit.slice(prefix.length) : fallback;
}

const WATCH_SECONDS = Number(argValue("watch", "120"));
const KEEP_RUNNING = process.argv.includes("--keep");
const NO_START = process.argv.includes("--no-start");

/** `--only manager-api,buyer-api`，默认三个都要 */
function pickApps() {
  const only = argValue("only", "");
  if (!only) return APPS;
  const wanted = only
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);
  const picked = APPS.filter((app) => wanted.includes(app.module));
  if (picked.length === 0) {
    console.error(`✗ --only 没有匹配到模块：${only}`);
    process.exit(1);
  }
  return picked;
}

const apps = pickApps();

function killTree(child) {
  if (!child || child.exitCode !== null || child.killed) return;
  try {
    // 用同步的 taskkill：异步 spawn 后立刻 process.exit 会把 taskkill 一起带走，
    // 结果 mvnw 的 java 子进程活下来继续占端口（第一次实测就踩到了）
    if (isWin) execSync(`taskkill /pid ${child.pid} /T /F`, { stdio: "ignore" });
    else child.kill("SIGTERM");
  } catch {
    // 进程可能已经退出
  }
}

/** 兜底：按端口找监听进程再杀一遍（覆盖 mvnw→cmd→java 的树没杀干净的情况） */
function stopByPort() {
  for (const app of apps) {
    for (const pid of listenPids(app.port)) {
      try {
        if (isWin) execSync(`taskkill /pid ${pid} /T /F`, { stdio: "ignore" });
        else process.kill(Number(pid), "SIGTERM");
      } catch {
        // 忽略
      }
    }
  }
}

async function shutdown(code = 0) {
  if (shuttingDown) return;
  shuttingDown = true;
  if (!KEEP_RUNNING) {
    for (const child of children) killTree(child);
    // 等端口真正释放，最多 15 秒；仍然占用就按端口补刀
    const deadline = Date.now() + 15000;
    while (Date.now() < deadline) {
      const busy = [];
      for (const app of apps) if (await portOpen(app.port)) busy.push(app.port);
      if (busy.length === 0) break;
      stopByPort();
      await sleep(1000);
    }
  }
  process.exit(code);
}

process.on("SIGINT", () => shutdown(130));
process.on("SIGTERM", () => shutdown(143));

/** 在 backend/ 下跑 mvnw */
function runMaven(args, stdio) {
  return spawn(
    isWin ? process.env.ComSpec || "cmd.exe" : mvnw,
    isWin ? ["/d", "/s", "/c", [mvnw, ...args].join(" ")] : args,
    { cwd: backendDir, stdio, windowsVerbatimArguments: isWin, env: process.env },
  );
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

function listenPids(port) {
  try {
    if (isWin) {
      const out = execSync("netstat -ano -p TCP", { encoding: "utf8" });
      return [
        ...new Set(
          out
            .split(/\r?\n/)
            .filter((line) => line.includes(`:${port}`) && /LISTENING/i.test(line))
            .map((line) => line.trim().split(/\s+/).pop()),
        ),
      ].filter(Boolean);
    }
    const out = execSync(`lsof -nP -iTCP:${port} -sTCP:LISTEN -t`, { encoding: "utf8" });
    return out.split(/\s+/).filter(Boolean);
  } catch {
    return [];
  }
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

/** 发请求，返回 { status, json, text }；连不上返回 status=0 */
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
      // 非 JSON（403 空体、静态文件）保持 null
    }
    return { status: response.status, json, text };
  } catch (error) {
    return { status: 0, json: null, text: String(error?.message ?? error) };
  }
}

/** 轮询 /actuator/health 直到 200，超时抛错 */
async function waitReady(app) {
  const deadline = Date.now() + START_TIMEOUT_MS;
  const url = `http://127.0.0.1:${app.port}/actuator/health`;
  while (Date.now() < deadline) {
    const result = await request(url);
    if (result.status === 200) return Date.now();
    await sleep(2000);
  }
  throw new Error(`${app.module} 在 ${START_TIMEOUT_MS / 1000}s 内没有就绪（端口 ${app.port}）`);
}

// ---------------------------------------------------------------------------
// 冒烟断言
// ---------------------------------------------------------------------------

const results = [];

function record(name, ok, detail = "") {
  results.push({ name, ok, detail });
  const mark = ok ? "✓" : "✗";
  console.log(`  ${mark} ${name}${detail ? ` — ${detail}` : ""}`);
}

async function expectStatus(name, url, expected, options = {}) {
  const result = await request(url, options);
  const ok = Array.isArray(expected) ? expected.includes(result.status) : result.status === expected;
  record(name, ok, ok ? `HTTP ${result.status}` : `期望 ${expected}，实际 ${result.status}`);
  return result;
}

async function smoke() {
  const byModule = new Map(apps.map((app) => [app.module, app]));
  const buyer = byModule.get("buyer-api");
  const manager = byModule.get("manager-api");
  const im = byModule.get("im-api");

  if (manager) {
    await expectStatus("manager 健康检查", `http://127.0.0.1:${manager.port}/actuator/health`, 200);
    await expectStatus(
      "manager 受保护接口（无 token 必须 403）",
      `http://127.0.0.1:${manager.port}/manager/order/order`,
      403,
    );
  }

  if (im) {
    await expectStatus("im 健康检查", `http://127.0.0.1:${im.port}/actuator/health`, 200);
    await expectStatus(
      "im 店铺坐席接口（无 token 必须 403）",
      `http://127.0.0.1:${im.port}/store/seat/setting`,
      403,
    );
  }

  if (!buyer) {
    console.log("  · 未启动 buyer-api，跳过 buyer 相关冒烟");
    return;
  }

  const base = `http://127.0.0.1:${buyer.port}`;
  await expectStatus("buyer 健康检查", `${base}/actuator/health`, 200);

  const goods = await expectStatus(
    "buyer 商品列表（匿名）",
    `${base}/buyer/goods/goods?pageNumber=1&pageSize=1`,
    200,
  );
  record(
    "buyer 商品列表返回结构正确",
    Boolean(goods.json && goods.json.code === 200 && Array.isArray(goods.json.result?.records)),
    goods.json ? `code=${goods.json.code}` : "非 JSON",
  );

  await expectStatus(
    "buyer 受保护接口（无 token 必须 403）",
    `${base}/buyer/member/point`,
    403,
  );
  await expectStatus(
    "buyer app_confirm（已移出匿名白名单，必须 403）",
    `${base}/buyer/passport/member/app_confirm`,
    403,
    { method: "POST" },
  );

  // 匿名店铺详情：拿列表第一条的 id，再校验商户字段必须已清空
  const stores = await request(`${base}/buyer/store/store?pageNumber=1&pageSize=1`);
  const storeId = stores.json?.result?.records?.[0]?.id;
  if (!storeId) {
    record("buyer 匿名店铺详情字段收敛", true, "跳过：库里没有店铺数据");
    return;
  }
  const detail = await request(`${base}/buyer/store/store/store/${storeId}`);
  const store = detail.json?.result ?? {};
  const leaked = ["memberId", "memberName", "yzfSign", "yzfMpSign", "merchantEuid", "storeAddressIdPath", "storeEndTime"]
    .filter((field) => store[field] !== null && store[field] !== undefined);
  record(
    "buyer 匿名店铺详情字段收敛",
    detail.status === 200 && leaked.length === 0,
    leaked.length === 0 ? `storeId=${storeId}，商户字段均为 null` : `泄漏字段：${leaked.join(",")}`,
  );
  record(
    "buyer 匿名店铺详情保留展示字段",
    Boolean(store.storeName),
    store.storeName ? store.storeName : "缺少 storeName",
  );
}

// ---------------------------------------------------------------------------
// 日志观察
// ---------------------------------------------------------------------------

/**
 * 已知的外部依赖噪音：本机没有对应的外部服务/网络，启动时会报连接失败。
 * 只放行「明确的第三方链路」且必须逐条写清原因，避免这里变成掩盖真实错误的垃圾桶。
 */
const BENIGN_LOG_ERRORS = [
  // 直播 MQTT 推送走公网 broker（wss://lilishop-mqtt-push.*），本地回归环境不可达时必然重连失败
  /MqttUtil.*connection lost/i,
];

function scanLogs() {
  const hits = [];
  const ignored = [];
  for (const [module, file] of logFiles) {
    if (!fs.existsSync(file)) continue;
    const lines = fs.readFileSync(file, "utf8").split(/\r?\n/);
    for (const line of lines) {
      const isError = line.includes(" ERROR ") || line.includes("APPLICATION FAILED TO START");
      if (!isError) continue;
      if (BENIGN_LOG_ERRORS.some((pattern) => pattern.test(line))) {
        ignored.push(`${module}: ${line.trim()}`);
        continue;
      }
      hits.push(`${module}: ${line.trim()}`);
    }
  }
  return { hits, ignored };
}

// ---------------------------------------------------------------------------
// 主流程
// ---------------------------------------------------------------------------

async function main() {
  console.log("=== 回归预检 ===");
  const mysql = await portOpen(3306);
  const redis = await portOpen(6379);
  record("MySQL 3306 可连接", mysql, mysql ? "" : "先启动本机 MySQL");
  record("Redis 6379 可连接", redis, redis ? "" : "先启动本机 Redis");
  if (!mysql || !redis) {
    console.error("\n✗ 依赖服务未就绪，回归终止（不会静默跳过检查）");
    process.exit(1);
  }

  const busy = [];
  if (!NO_START) {
    for (const app of apps) {
      if ((await portOpen(app.port)) || listenPids(app.port).length > 0) busy.push(app.port);
    }
  }
  if (busy.length > 0) {
    console.error(`\n✗ 端口已被占用：${busy.join(", ")}，先执行 pnpm dev:api --stop`);
    process.exit(1);
  }

  if (!NO_START) {
    fs.mkdirSync(logDir, { recursive: true });
    console.log("\n=== 构建（一次 install，避免三份并发写 target）===");
    const build = runMaven(
      ["-B", "-DskipTests", "-pl", apps.map((a) => a.module).join(","), "-am", "install"],
      "inherit",
    );
    const buildCode = await new Promise((resolve) => build.on("exit", resolve));
    if (buildCode !== 0) {
      console.error(`\n✗ 构建失败（exit ${buildCode}）`);
      process.exit(1);
    }

    console.log("\n=== 启动服务 ===");
    for (const app of apps) {
      const logFile = path.join(logDir, `${app.module}.log`);
      // 先同步打开文件拿 fd：子进程 stdio 只接受「已打开」的 fd 或 pipe，
      // 直接传 createWriteStream 会报 "The argument 'stdio' is invalid"（fd 还是 null）
      const fd = fs.openSync(logFile, "w");
      logFiles.set(app.module, logFile);
      const child = runMaven(["-B", "-pl", app.module, "spring-boot:run"], ["ignore", fd, fd]);
      // 子进程已继承句柄，父进程这份可以关掉
      fs.closeSync(fd);
      children.push(child);
      console.log(`  · ${app.module} 启动中（端口 ${app.port}，日志 ${path.relative(repoRoot, logFile)}）`);
    }

    for (const app of apps) {
      const startedAt = await waitReady(app);
      console.log(`  ✓ ${app.module} 就绪（端口 ${app.port}）`);
      void startedAt;
    }
  } else {
    for (const app of apps) logFiles.set(app.module, path.join(logDir, `${app.module}.log`));
  }

  console.log("\n=== 冒烟断言 ===");
  await smoke();

  if (WATCH_SECONDS > 0) {
    console.log(`\n=== 观察定时任务 ${WATCH_SECONDS}s（覆盖每分钟/每十分钟任务）===`);
    await sleep(WATCH_SECONDS * 1000);
  }

  console.log("\n=== 日志检查 ===");
  const { hits: errors, ignored } = scanLogs();
  record("日志无 ERROR", errors.length === 0, errors.length === 0 ? "0 条" : `${errors.length} 条`);
  for (const line of errors.slice(0, 5)) console.log(`    ${line.slice(0, 200)}`);
  if (ignored.length > 0) {
    console.log(`  · 已忽略 ${ignored.length} 条外部依赖噪音（MQTT 公网 broker 等，见 BENIGN_LOG_ERRORS）`);
  }

  const failed = results.filter((r) => !r.ok);
  console.log("\n=== 结果 ===");
  console.log(`  通过 ${results.length - failed.length} / ${results.length}`);
  if (failed.length > 0) {
    for (const item of failed) console.log(`  ✗ ${item.name} — ${item.detail}`);
  }
  if (KEEP_RUNNING) {
    console.log("  · 按 --keep 保留服务，收工前用 pnpm dev:api --stop 清理");
  } else {
    console.log("  · 正在停止服务…");
  }
  await shutdown(failed.length > 0 ? 1 : 0);
}

main().catch(async (error) => {
  console.error(`\n✗ 回归异常：${error?.message ?? error}`);
  await shutdown(1);
});
