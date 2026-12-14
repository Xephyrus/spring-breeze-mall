/**
 * 契约指纹：把「决定接口契约的源码」算成一个可比的哈希。
 *
 * 为什么需要它：CI 起不了应用（没有 MySQL/Redis），没法重新生成 OpenAPI 来验证快照是否最新。
 * 但 CI 能算源码哈希——如果控制器 / 实体 / 公共 VO 变了而快照没重新生成，指纹就对不上。
 *
 * 纳入范围（改动这些才可能影响契约）：
 *   - 三个 api 模块的 controller/**
 *   - framework 的 entity/**（dos / dto / vo / vos）
 *   - framework 的 common/vo/**
 *
 * 不纳入 service/mapper：它们改实现通常不影响接口形状，纳入只会制造噪声。
 */

import crypto from "node:crypto";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");

export const FINGERPRINT_FILE = path.join(repoRoot, "docs", "openapi", "contract.sha256");

const ROOTS = [
  "backend/manager-api/src/main/java/cn/breeze/controller",
  "backend/buyer-api/src/main/java/cn/breeze/controller",
  "backend/im-api/src/main/java/cn/breeze/controller",
  "backend/framework/src/main/java/cn/breeze/common/vo",
];

/** entity 目录不在固定位置，单独按后缀扫 */
const ENTITY_ROOT = "backend/framework/src/main/java";

function walk(dir, out = []) {
  if (!fs.existsSync(dir)) return out;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (entry.name !== "target") walk(full, out);
    } else if (entry.name.endsWith(".java")) {
      out.push(full);
    }
  }
  return out;
}

export function contractFiles() {
  const files = [];
  for (const root of ROOTS) files.push(...walk(path.join(repoRoot, root)));
  for (const file of walk(path.join(repoRoot, ENTITY_ROOT))) {
    if (file.includes(`${path.sep}entity${path.sep}`)) files.push(file);
  }
  return files;
}

/**
 * 读取文件内容并按 LF 归一化后再哈希。
 *
 * 为什么必须归一化：`.gitattributes` 里是 `* text=auto eol=lf`，CI（Linux）checkout 出来全是 LF，
 * 而开发机的 Windows 工作区可能残留 CRLF（早期 checkout 或工具写回）。直接对原始字节哈希的话，
 * 同一份代码在两边会算出完全不同的指纹 —— CI 会报「几百个文件改了」，实际一个都没改。
 */
function readNormalized(file) {
  return fs.readFileSync(file, "utf8").replace(/\r\n/g, "\n");
}

/** 返回排序后的 `sha256 相对路径` 行 */
export function computeFingerprint() {
  const lines = contractFiles()
    .map((file) => {
      const relative = path.relative(repoRoot, file).split(path.sep).join("/");
      const digest = crypto.createHash("sha256").update(readNormalized(file), "utf8").digest("hex");
      return `${digest}  ${relative}`;
    })
    .sort();
  return `${lines.join("\n")}\n`;
}

if (process.argv[1] && fileURLToPath(import.meta.url) === path.resolve(process.argv[1])) {
  const fingerprint = computeFingerprint();
  fs.writeFileSync(FINGERPRINT_FILE, fingerprint, "utf8");
  console.log(
    `  ✓ 契约指纹已写入 ${path.relative(repoRoot, FINGERPRINT_FILE)}（${fingerprint.trim().split("\n").length} 个文件）`,
  );
}
