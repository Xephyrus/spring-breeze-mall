#!/usr/bin/env node
/**
 * 闸门：`@Transactional` 必须显式声明 `rollbackFor`。
 *
 * 为什么要有这道闸：Spring 的 `@Transactional` 默认**只对 RuntimeException 回滚**。
 * 方法里抛受检异常（或第三方 API 抛的 checked exception）时事务照常提交，
 * 典型后果是「主表写了、明细没写」这类半提交，而且不会报错、很难被发现。
 *
 * 只检查「独占一行的裸 `@Transactional`」，以下刻意跳过：
 *   - `@TransactionalEventListener(...)`：监听器，不是事务边界；
 *   - `@Transactional(propagation = Propagation.NOT_SUPPORTED)`：本来就不开事务；
 *   - 注释里的说明文字。
 */
import { execSync } from "node:child_process";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");

/** 收集所有 java 源码里的 @Transactional 行。 */
function collect() {
  const raw = execSync(
    'git grep -n "@Transactional" -- "backend/framework/src/main/java" "backend/manager-api/src/main/java" "backend/buyer-api/src/main/java" "backend/im-api/src/main/java"',
    {
      cwd: repoRoot,
      encoding: "utf8",
      shell: process.platform === "win32" ? "cmd.exe" : "/bin/sh",
    },
  );
  return raw.split(/\r?\n/).filter(Boolean);
}

const violations = [];
for (const line of collect()) {
  const [file, lineNo, ...rest] = line.split(":");
  const code = rest.join(":").trim();
  if (code.startsWith("*") || code.startsWith("//")) continue; // 注释
  if (code.startsWith("@TransactionalEventListener")) continue; // 监听器
  if (!/^@Transactional\s*$/.test(code)) continue; // 已带参数
  violations.push(`${file}:${lineNo}`);
}

if (violations.length > 0) {
  console.error("✗ 以下 @Transactional 未声明 rollbackFor（受检异常不会回滚）：");
  for (const v of violations) console.error(`    ${v}`);
  console.error("");
  console.error("修法：@Transactional(rollbackFor = Exception.class)");
  process.exit(1);
}

console.log("✓ 所有 @Transactional 都声明了 rollbackFor");
