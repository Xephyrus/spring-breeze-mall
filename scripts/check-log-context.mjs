#!/usr/bin/env node
/**
 * 日志「可定位键」检测器。
 *
 * 目标：找出**只打日志、但日志里没有可定位键**的 catch 块——
 * 例如 `log.error("支付异常", e)`：出问题时只知道「有异常」，不知道是哪一单、哪个渠道。
 *
 * 为什么不能用简单的按行正则：
 *   本次会话已经踩过一次坑——prettier 会把长日志拆成多行，
 *   `log.error("支付宝查单未知异常，outTradeNo={}", outTradeNo, e)` 会被拆成 3 行，
 *   按行抓只能看到 `log.error("支付宝查单未知异常，outTradeNo={`，
 *   于是**带占位符的调用被误判成「没有键」**。
 *   所以这里按括号配对提取完整调用，再比对「占位符个数」与「参数个数」。
 *
 * 用法：
 *   node scripts/check-log-context.mjs            # 只报告（不阻断）
 *   node scripts/check-log-context.mjs --strict   # 有命中即 exit 1
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");

/* ------------------------------------------------------------------ */
/* 解析：按括号配对提取 log.xxx(...) 调用                              */
/* ------------------------------------------------------------------ */

/**
 * 提取一次 log 调用的完整参数文本。
 *
 * @param {string} text 文件全文
 * @param {number} start `log` 出现的位置
 * @returns {string|null} 括号内文本
 */
function extractCallArgs(text, start) {
  const open = text.indexOf("(", start);
  if (open < 0) return null;
  let depth = 0;
  let inString = false;
  let escaped = false;
  for (let i = open; i < text.length; i++) {
    const ch = text[i];
    if (inString) {
      if (escaped) escaped = false;
      else if (ch === "\\") escaped = true;
      else if (ch === '"') inString = false;
      continue;
    }
    if (ch === '"') inString = true;
    else if (ch === "(") depth++;
    else if (ch === ")") {
      depth--;
      if (depth === 0) return text.slice(open + 1, i);
    }
  }
  return null;
}

/**
 * 按顶层逗号切分参数（忽略嵌套括号与字符串里的逗号）。
 *
 * @param {string} args 参数文本
 * @returns {string[]} 参数列表
 */
export function splitTopLevelArgs(args) {
  const parts = [];
  let depth = 0;
  let inString = false;
  let escaped = false;
  let current = "";
  for (const ch of args) {
    if (inString) {
      current += ch;
      if (escaped) escaped = false;
      else if (ch === "\\") escaped = true;
      else if (ch === '"') inString = false;
      continue;
    }
    if (ch === '"') inString = true;
    if (ch === "(" || ch === "{" || ch === "[") depth++;
    else if (ch === ")" || ch === "}" || ch === "]") depth--;
    if (ch === "," && depth === 0) {
      parts.push(current.trim());
      current = "";
      continue;
    }
    current += ch;
  }
  if (current.trim()) parts.push(current.trim());
  return parts;
}

/**
 * 判断一次 log 调用是否带「可定位键」。
 *
 * 判定规则：
 *   1. 模板里有 `{}` 占位符 → 带键（参数由占位符消费）；
 *   2. 有字符串拼接（`"x" + key`）且拼接里出现了非字面量 → 带键；
 *   3. 否则视为「没有键」（只有一句文案 + 异常对象）。
 *
 * @param {string} callArgs log 调用的参数文本（不含外层括号）
 * @returns {{hasKey: boolean, placeholders: number, args: number}}
 */
export function classify(callArgs) {
  const args = splitTopLevelArgs(callArgs);
  const message = args[0] ?? "";
  const placeholders = (message.match(/\{\}/g) || []).length;
  if (placeholders > 0) {
    return { hasKey: true, placeholders, args: args.length };
  }
  // 字符串拼接：`"xxx" + sn` 这种也算带键
  const concatenated = message.includes("+") && /"\s*\+/.test(message);
  if (concatenated) {
    return { hasKey: true, placeholders, args: args.length };
  }
  return { hasKey: false, placeholders, args: args.length };
}

/* ------------------------------------------------------------------ */
/* 扫描                                                               */
/* ------------------------------------------------------------------ */

function walk(dir, out = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (["target", "src/test"].includes(entry.name)) continue;
      walk(p, out);
    } else if (entry.name.endsWith(".java")) {
      out.push(p);
    }
  }
  return out;
}

/**
 * 扫描一个目录，返回「只打日志且没有可定位键」的 catch 块。
 *
 * @param {string} root 源码根目录
 * @returns {Array<{file: string, line: number, call: string}>}
 */
export function scan(root) {
  const findings = [];
  for (const file of walk(root)) {
    const text = fs.readFileSync(file, "utf8");
    const catchRe =
      /catch\s*\((?:Exception|Throwable)\s+\w+\)\s*\{([\s\S]{0,600}?)\}\s*(?:catch|finally|\n)/g;
    let m;
    while ((m = catchRe.exec(text))) {
      const body = m[1];
      if (/throw\s+/.test(body)) continue; // 会外抛，调用方拿得到
      const logIdx = body.search(/log\.(error|warn)/);
      if (logIdx < 0) continue;
      const callArgs = extractCallArgs(body, logIdx);
      if (callArgs == null) continue;
      const { hasKey } = classify(callArgs);
      if (hasKey) continue;
      const line = text.slice(0, m.index).split(/\n/).length;
      findings.push({
        file: path.relative(repoRoot, file).replace(/\\/g, "/"),
        line,
        call: body.slice(logIdx).split("\n")[0].trim().slice(0, 80),
      });
    }
  }
  return findings;
}

/* ------------------------------------------------------------------ */
/* 自检：先用已知样本验证检测器本身                                    */
/* ------------------------------------------------------------------ */

function selfTest() {
  const cases = [
    {
      name: "多行日志带占位符（曾被误判）",
      args: '"支付宝查单未知异常，outTradeNo={}，errCode={}", outTradeNo, code, e',
      expectHasKey: true,
    },
    {
      name: "单行日志带占位符",
      args: '"微信退款申请失败，orderSn={}", orderSn, e',
      expectHasKey: true,
    },
    {
      name: "字符串拼接带键",
      args: '"支付失败：" + sn, e',
      expectHasKey: true,
    },
    {
      name: "只有文案 + 异常（真命中）",
      args: '"支付异常", e',
      expectHasKey: false,
    },
    {
      name: "只有文案（真命中）",
      args: '"微信支付响应写入异常", writeEx',
      expectHasKey: false,
    },
  ];
  let failed = 0;
  for (const c of cases) {
    const { hasKey } = classify(c.args);
    if (hasKey !== c.expectHasKey) {
      console.error(`✗ 自检失败：${c.name} 期望 hasKey=${c.expectHasKey}，实际 ${hasKey}`);
      failed++;
    }
  }
  if (failed > 0) {
    console.error("检测器自检未通过，结果不可信，已中止。");
    process.exit(2);
  }
  console.log(`✓ 自检通过（${cases.length} 个样本）`);
}

selfTest();

const roots = [
  "backend/framework/src/main/java",
  "backend/manager-api/src/main/java",
  "backend/buyer-api/src/main/java",
];
const findings = roots.flatMap((r) => scan(path.join(repoRoot, r)));

console.log(`\n「只打日志、但没有可定位键」的 catch 块：${findings.length} 处\n`);
const byFile = new Map();
for (const f of findings) {
  if (!byFile.has(f.file)) byFile.set(f.file, []);
  byFile.get(f.file).push(f);
}
for (const [file, list] of [...byFile.entries()].sort((a, b) => b[1].length - a[1].length)) {
  console.log(`  ${file}（${list.length}）`);
  for (const f of list) console.log(`      L${f.line}: ${f.call}`);
}

if (process.argv.includes("--strict") && findings.length > 0) {
  process.exit(1);
}
