#!/usr/bin/env node
/**
 * 并行启动三个后端 API 模块（manager / buyer / im）。
 *
 * 两段式：
 *   1) 先用**一个** Maven 进程把三个模块 + 共享 framework 构建并 install 到本地仓库
 *      （`-pl ...,... -am install`）
 *   2) 再并行起三个 `spring-boot:run`，各自 `-pl X`（**不带 -am**），互不碰对方的 target
 *
 * 为什么现在可以这样：backend/pom.xml 接了 flatten-maven-plugin（resolveCiFriendliesOnly），
 * install 到本地仓库的 pom 里 `${revision}` 已被替换成真实版本，所以不带 -am 的模块
 * 能正常从仓库解析 framework。以前不带 -am 会报
 * `Could not find artifact cn.breeze:breeze-shop-parent:pom:${revision}`。
 *
 * 以前的做法是三个模块串行启动（每个都带 -am 各自编译 framework），
 * 慢且容易并发写坏 target；现在只有第 1 段会写 target，且是单进程。
 *
 * 用法：
 *   pnpm dev:api                     启动三个模块（并行，Ctrl+C 一起停）
 *   pnpm dev:api --only buyer-api    只启动指定模块（逗号分隔）
 *   pnpm dev:api --stop              停掉占用 8887/8888/8885 的进程
 *
 * 关于退出：正常用 Ctrl+C（本脚本会 taskkill 整棵进程树）。
 * 父进程被强杀（关窗口 / 任务管理器 / kill -9）时子 java 会留下来占端口，
 * 这时用 `pnpm dev:api --stop` 清理——它按端口找 pid，不依赖父进程还活着。
 */
import { execSync, spawn } from "node:child_process";
import net from "node:net";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const backendDir = path.join(repoRoot, "backend");
const isWin = process.platform === "win32";
const mvnw = path.join(backendDir, isWin ? "mvnw.cmd" : "mvnw");

/** 三个模块与各自的端口（端口来自各模块 application.yml） */
const APPS = [
  { module: "manager-api", port: 8887 },
  { module: "buyer-api", port: 8888 },
  { module: "im-api", port: 8885 },
];

/** 单个模块启动的超时：构建段结束后通常 20~40 秒 */
const START_TIMEOUT_MS = 3 * 60 * 1000;

/** 启动成功标志（Spring Boot 打印之一即可） */
const READY_PATTERNS = [
  /Started \w+ in [\d.]+ seconds/,
  /Tomcat started on port/,
  /Netty started on port/,
];

const children = [];
let shuttingDown = false;

/** 在 backend/ 下跑 mvnw */
function runMaven(args, stdio) {
  return spawn(
    isWin ? process.env.ComSpec || "cmd.exe" : mvnw,
    isWin ? ["/d", "/s", "/c", [mvnw, ...args].join(" ")] : args,
    { cwd: backendDir, stdio, windowsVerbatimArguments: isWin, env: process.env },
  );
}

function killTree(child) {
  if (child.exitCode !== null || child.killed) return;
  if (isWin) spawn("taskkill", ["/pid", String(child.pid), "/T", "/F"], { stdio: "ignore" });
  else child.kill("SIGTERM");
}

function shutdown(code = 0) {
  if (shuttingDown) return;
  shuttingDown = true;
  for (const child of children) killTree(child);
  process.exit(code);
}

process.on("SIGINT", () => shutdown(0));
process.on("SIGTERM", () => shutdown(0));

/** 给每行输出加模块前缀，否则三个进程的日志混在一起认不出是谁 */
function forward(stream, label, colorCode, onLine) {
  let rest = "";
  stream.setEncoding("utf8");
  stream.on("data", (chunk) => {
    const lines = (rest + chunk).split(/\r?\n/);
    rest = lines.pop() ?? "";
    for (const line of lines) {
      if (!line.trim()) continue;
      process.stdout.write(`\x1b[${colorCode}m[${label}]\x1b[0m ${line}\n`);
      onLine?.(line);
    }
  });
}

/** 端口是否已被占用（已被别的 dev 进程占着时，没必要先花时间构建再报错） */
function isPortBusy(port) {
  return new Promise((resolve) => {
    const server = net.createServer();
    server.once("error", () => resolve(true));
    server.once("listening", () => server.close(() => resolve(false)));
    server.listen(port, "127.0.0.1");
  });
}

/** 本机端口是否真的可连接（用于启动前检查 MySQL / Redis，而不是只检查端口占用） */
function canConnect(port) {
  return new Promise((resolve) => {
    const socket = net.connect({ host: "127.0.0.1", port });
    let settled = false;
    const finish = (ok) => {
      if (settled) return;
      settled = true;
      socket.destroy();
      resolve(ok);
    };
    socket.setTimeout(1500);
    socket.once("connect", () => finish(true));
    socket.once("timeout", () => finish(false));
    socket.once("error", () => finish(false));
  });
}

/** 列出某个端口上的监听进程 pid（Windows 用 netstat，其它平台用 lsof） */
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

/** `--stop`：按端口停掉三端（覆盖强杀导致的残留） */
function stopAll() {
  let stopped = 0;
  for (const app of APPS) {
    for (const pid of listenPids(app.port)) {
      try {
        if (isWin) execSync(`taskkill /pid ${pid} /T /F`, { stdio: "ignore" });
        else process.kill(Number(pid), "SIGTERM");
        console.log(`✓ 已停止 ${app.module}（pid=${pid}，端口 ${app.port}）`);
        stopped += 1;
      } catch {
        console.error(`✗ 停止 pid=${pid} 失败（可能已退出或权限不足）`);
      }
    }
  }
  if (stopped === 0) console.log("没有在跑的 api 进程（三个端口都空闲）");
}

/** `--only manager-api,buyer-api` 只启动指定模块 */
function pickApps() {
  const index = process.argv.indexOf("--only");
  if (index < 0) return APPS;
  const wanted = (process.argv[index + 1] ?? "")
    .split(",")
    .map((item) => item.trim())
    .filter(Boolean);
  const picked = APPS.filter((app) => wanted.includes(app.module));
  if (picked.length === 0) {
    console.error(`✗ --only 没有匹配到模块，可选：${APPS.map((app) => app.module).join(", ")}`);
    process.exit(2);
  }
  return picked;
}

/** 启动一个模块，等它就绪；进程提前退出则 reject */
function startApp(app, colorCode) {
  return new Promise((resolve, reject) => {
    const args = ["-pl", app.module, "spring-boot:run"];
    const child = runMaven(args, ["ignore", "pipe", "pipe"]);
    children.push(child);

    let ready = false;
    const timer = setTimeout(() => {
      if (!ready) reject(new Error(`${app.module} 在 ${START_TIMEOUT_MS / 1000}s 内没有就绪`));
    }, START_TIMEOUT_MS);

    const check = (line) => {
      if (ready || !READY_PATTERNS.some((pattern) => pattern.test(line))) return;
      ready = true;
      clearTimeout(timer);
      console.log(`✓ ${app.module} 已就绪 → http://127.0.0.1:${app.port}`);
      resolve(child);
    };

    forward(child.stdout, app.module, colorCode, check);
    forward(child.stderr, app.module, colorCode, check);

    child.on("exit", (code) => {
      if (shuttingDown) return;
      if (!ready) {
        clearTimeout(timer);
        reject(new Error(`${app.module} 启动失败（exit=${code}）`));
        return;
      }
      console.error(`✗ ${app.module} 退出（code=${code}），停掉其它模块`);
      shutdown(code ?? 1);
    });
  });
}

if (process.argv.includes("--stop")) {
  stopAll();
  process.exit(0);
}

const selected = pickApps();
const colors = { "manager-api": 36, "buyer-api": 33, "im-api": 35 };

const middleware = { mysql: await canConnect(3306), redis: await canConnect(6379) };
if (!middleware.mysql || !middleware.redis) {
  if (!middleware.mysql) console.error("✗ 本地 MySQL 不可连接：127.0.0.1:3306");
  if (!middleware.redis) {
    console.error(
      "✗ 本地 Redis 不可连接：127.0.0.1:6379（im-api 的 snowflakeInitiator 初始化依赖 Redis，缺少 Redis 会在约 17s 后失败）",
    );
  }
  console.error("  请先启动本机 MySQL 与 Redis，再重新执行 pnpm dev:api。");
  process.exit(1);
}

const busy = [];
for (const app of selected) {
  if (await isPortBusy(app.port)) busy.push(app);
}
if (busy.length > 0) {
  for (const app of busy) {
    console.error(`✗ 端口 ${app.port} 已被占用（${app.module}）：先 pnpm dev:api --stop 或换端口`);
  }
  console.error("  未做任何构建，直接退出。");
  process.exit(1);
}

// 第 1 段：单个 Maven 进程完成构建 + install（同一时刻只有一个进程写 target）
const modules = selected.map((app) => app.module).join(",");
console.log(`▶ 构建 + install：${modules}（含 framework，单进程串行，不会并发写 target）`);
const install = runMaven(["-B", "-DskipTests", "-pl", modules, "-am", "install"], "inherit");
children.push(install);

const installCode = await new Promise((resolve) => install.on("exit", resolve));
children.splice(children.indexOf(install), 1);
if (shuttingDown) process.exit(0);
if (installCode !== 0) {
  console.error("✗ 构建失败，未启动任何模块。先修编译错误再重试。");
  process.exit(installCode ?? 1);
}

// 第 2 段：并行启动，各自只碰自己的 target
console.log(`▶ 构建完成，并行启动 ${selected.length} 个模块`);
try {
  await Promise.all(selected.map((app) => startApp(app, colors[app.module] ?? 36)));
} catch (error) {
  console.error(`✗ ${error instanceof Error ? error.message : String(error)}`);
  shutdown(1);
}

console.log("\n✓ 全部启动完成：");
for (const app of selected) console.log(`  · ${app.module}  →  http://127.0.0.1:${app.port}`);
console.log("按 Ctrl+C 一起停止。\n");
