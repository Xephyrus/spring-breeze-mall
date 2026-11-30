#!/usr/bin/env node
/**
 * Cross-platform wrapper for backend/mvnw(.cmd).
 *
 * Always invoke from the Maven reactor root (`backend/`) so `${revision}`
 * and multi-module deps resolve. Prefer package.json scripts over clicking
 * `manager-api → spring-boot → run` in the IDE Maven view.
 */
import { spawn } from "node:child_process";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const backendDir = path.join(repoRoot, "backend");
const isWin = process.platform === "win32";
const mvnw = path.join(backendDir, isWin ? "mvnw.cmd" : "mvnw");
const args = process.argv.slice(2);

if (args.length === 0) {
  console.error("usage: node scripts/backend-mvnw.mjs <maven-args...>");
  process.exit(2);
}

/** Quote one token for cmd.exe when using `/s /c`. */
function quoteForCmd(arg) {
  const s = String(arg);
  if (!/[\s"&<>|^()%!]/u.test(s)) return s;
  return `"${s.replace(/"/g, '""')}"`;
}

const child = isWin
  ? spawn(
      process.env.ComSpec || "cmd.exe",
      ["/d", "/s", "/c", [mvnw, ...args].map(quoteForCmd).join(" ")],
      {
        cwd: backendDir,
        stdio: "inherit",
        windowsVerbatimArguments: true,
        env: process.env,
      },
    )
  : spawn(mvnw, args, {
      cwd: backendDir,
      stdio: "inherit",
      env: process.env,
    });

child.on("exit", (code, signal) => {
  if (signal) {
    process.kill(process.pid, signal);
    return;
  }
  process.exit(code ?? 1);
});
