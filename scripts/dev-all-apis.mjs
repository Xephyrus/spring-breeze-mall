#!/usr/bin/env node
/**
 * 同时启动三个后端 API 模块（manager / buyer / im）。
 *
 * 为什么不直接并行跑三个 `dev:*-api`：
 * 每个 `dev:*-api` 都是 `mvnw -pl X -am spring-boot:run`，`-am` 会把共享模块 framework
 * 一起构建；三个进程同时往 `backend/framework/target/classes` 写 class，就会得到
 * 「类文件在偏移 0 处截断」这类假编译错误（javac 读到写了一半的文件）。
 *
 * 所以这里**串行启动**：起一个，等它日志里出现 "Started ... in x seconds"（或端口就绪）
 * 再起下一个。同一时刻只有一个 Maven 在写 target，不可能互相踩。
 *
 * 为什么不用「先 install 再不带 -am 并行」：
 * 项目用 `<version>${revision}</version>`（CI-friendly 版本号），install 到本地仓库的
 * parent / framework pom 里 `${revision}` 是字面量（没接 flatten 插件），
 * 不带 -am 的模块解析依赖时会去找 `cn.lili:lili-shop-parent:pom:${revision}` 而失败。
 *
 * 用法：
 *   pnpm dev:api                        启动三个模块（串行，Ctrl+C 一起停）
 *   pnpm dev:api --only buyer-api       只启动指定模块（逗号分隔）
 *   pnpm dev:api --stop                 停掉占用 8887/8888/8885 的进程
 *
 * 关于退出：正常用 Ctrl+C（本脚本会 taskkill 整棵进程树）。
 * 但父进程被强杀（关窗口/任务管理器结束/kill -9）时子 java 会留下来占端口，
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

/** 单个模块启动的超时：首次要编译 framework，给足时间 */
const START_TIMEOUT_MS = 5 * 60 * 1000;

/** 启动成功标志（Spring Boot 打印之一即可） */
const READY_PATTERNS = [
  /Started \w+ in [\d.]+ seconds/,
  /Tomcat started on port/,
  /Netty started on port/,
];

/** 端口是否已被占用（已被别的 dev 进程占着时，没必要先花 40 秒编译再报错） */
function isPortBusy(port) {
  return new Promise((resolve) => {
    const server = net.createServer();
    server.once("error", () => resolve(true));
    server.once("listening", () => server.close(() => resolve(false)));
    server.listen(port, "127.0.0.1");
  });
}

/** `--only manager-api,buyer-api` 只启动指定模块，便于单模块联调 */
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

const children = [];
let shuttingDown = false;

function killAll() {
  for (const child of children) {
    if (child.exitCode !== null || child.killed) continue;
    if (isWin) spawn("taskkill", ["/pid", String(child.pid), "/T", "/F"], { stdio: "ignore" });
    else child.kill("SIGTERM");
  }
}

function shutdown(code = 0) {
  if (shuttingDown) return;
  shuttingDown = true;
  killAll();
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

/**
 * 启动一个模块，等它就绪后 resolve；进程提前退出或超时则 reject。
 */
function startApp(app, colorCode) {
  return new Promise((resolve, reject) => {
    const args = ["-pl", app.module, "-am", "spring-boot:run"];
    const child = spawn(
      isWin ? process.env.ComSpec || "cmd.exe" : mvnw,
      isWin ? ["/d", "/s", "/c", [mvnw, ...args].join(" ")] : args,
      {
        cwd: backendDir,
        stdio: ["ignore", "pipe", "pipe"],
        windowsVerbatimArguments: isWin,
        env: process.env,
      },
    );
    children.push(child);

    let ready = false;
    const timer = setTimeout(() => {
      if (ready) return;
      reject(new Error(`${app.module} 在 ${START_TIMEOUT_MS / 1000}s 内没有就绪`));
    }, START_TIMEOUT_MS);

    const check = (line) => {
      if (ready) return;
      if (!READY_PATTERNS.some((pattern) => pattern.test(line))) return;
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

/** 列出某个端口上的监听进程 pid（Windows 用 netstat，其它平台用 lsof） */
function listenPids(port) {
  try {
    if (isWin) {
      const out = execSync(`netstat -ano -p TCP`, { encoding: "utf8" });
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

/** `--stop`：停掉三端（含上次异常退出、父进程没了但 java 还占着端口的情况） */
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

if (process.argv.includes("--stop")) {
  stopAll();
  process.exit(0);
}

const selected = pickApps();
const colors = [36, 33, 35];

const busy = [];
for (const app of selected) {
  if (await isPortBusy(app.port)) busy.push(app);
}
if (busy.length > 0) {
  for (const app of busy) {
    console.error(
      `✗ 端口 ${app.port} 已被占用（${app.module}）：可能已有一个 dev 进程在跑，先停掉或换端口`,
    );
  }
  console.error("  未做任何构建，直接退出。");
  process.exit(1);
}

// 串行启动：同一时刻只有一个 Maven 在写 target
try {
  for (const [index, app] of selected.entries()) {
    console.log(
      `▶ 启动 ${app.module}（第 ${index + 1}/${selected.length} 个，串行以避免并发写 target）`,
    );
    await startApp(app, colors[index % colors.length]);
  }
  console.log("\n✓ 全部启动完成：");
  for (const app of selected) console.log(`  · ${app.module}  →  http://127.0.0.1:${app.port}`);
  console.log("按 Ctrl+C 一起停止。\n");
} catch (error) {
  console.error(`✗ ${error instanceof Error ? error.message : String(error)}`);
  shutdown(1);
}
