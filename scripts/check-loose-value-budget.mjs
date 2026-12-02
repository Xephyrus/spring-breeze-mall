#!/usr/bin/env node
/**
 * 检查：前端「等于 any」的兜底不能回潮。
 *
 * 历史背景：Cursor 曾用 `type LooseValue = any` 把 strictTemplates 报出的错误一次性抹平；
 * 后来在 buyer 又换了个名字 —— `VoRow = { [key: string]: any }` + 给 49 个领域 VO
 * 各加一条 `[key: string]: any`。名字变了，效果一样：字段随便访问、写错不报错。
 *
 * 现在 buyer 已全清零、seller 只剩 axios 测试桩里的 12 处 `: any`，
 * 这里用「每种写法各自一条只减不增的基线」把它锁住。
 *
 * 边界处确实需要「什么都能放」时，用 `unknown` 再在使用处收窄，或写真实联合类型。
 *
 * **api 边界例外**：后端返回的 JSON 形状随版本变化，逐个接口写 VO 不划算，
 * 允许统一用 `types/vo` 里的 `ApiPayload`（= `Record<string, unknown>`）标返回类型，
 * 调用方需要具体形状时用 `asVo<T>` / `asPage<T>` 收窄。
 * 这条例外**只覆盖 api 边界**；领域 VO、组件 props、store 状态仍然禁止万能类型。
 *
 * 用法：node scripts/check-loose-value-budget.mjs
 */
import fs from "node:fs";
import path from "node:path";

/** 四种兜底写法 */
const PATTERNS = {
  "LooseValue/LooseArray": /\bLoose(Value|Array)\b/,
  LooseRecord: /\bLooseRecord\b/,
  // 行类型兜底（`{ id?: Id; [key: string]: unknown }`）与它的收窄助手：同样是万能类型
  VoRow: /\bVoRow\b/,
  asDict: /\basDict\b/,
  "[key: string]: any": /\[\s*(?:key|k)\s*:\s*string\s*\]\s*:\s*any\b/,
  ": any": /:\s*any\b/,
  "as any": /\bas\s+any\b/,
};

/**
 * 各端、各写法的上限（只减不增）。
 *
 * seller 的 `: any` 留 12：11 处在 src/libs/axios.spec.ts（axios 拦截器测试桩，
 * 用 any 方便构造非法请求），1 处在 views/shop/wap/decorate.vue 的 `title?: any`。
 * 都属于收尾批次，先把基线锁在这儿，别的新增一律拒绝。
 */
const BUDGETS = {
  "apps/seller/src": {
    "LooseValue/LooseArray": 0,
    LooseRecord: 0,
    VoRow: 0,
    asDict: 0,
    "[key: string]: any": 0,
    ": any": 0,
    "as any": 0,
  },
  "apps/buyer/src": {
    "LooseValue/LooseArray": 0,
    LooseRecord: 0,
    VoRow: 59,
    asDict: 66,
    "[key: string]: any": 0,
    ": any": 0,
    "as any": 0,
  },
  /**
   * manager / im 还没清完（见各自 docs/type-debt.md）。
   * 先把当前值钉住：只允许减少，不允许新增。
   */
  "apps/manager/src": {
    "LooseValue/LooseArray": 32,
    LooseRecord: 42,
    VoRow: 59,
    asDict: 0,
    "[key: string]: any": 0,
    ": any": 12,
    "as any": 0,
  },
  "apps/im/src": {
    "LooseValue/LooseArray": 114,
    LooseRecord: 0,
    VoRow: 0,
    asDict: 0,
    "[key: string]: any": 0,
    ": any": 0,
    "as any": 0,
  },
};

const GENERATED = new Set([
  "apps/seller/src/components.d.ts",
  "apps/buyer/src/components.d.ts",
  "apps/manager/src/components.d.ts",
  "apps/im/src/components.d.ts",
  // im / manager 的 loose 别名定义本身，由基线里的使用点负责收敛
  "apps/im/src/types/loose.ts",
  "apps/manager/src/types/loose.d.ts",
]);

function walk(dir, out = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (["node_modules", "dist", "public"].includes(entry.name)) continue;
      walk(full, out);
    } else if (/\.(ts|d\.ts|vue)$/.test(entry.name)) {
      out.push(full);
    }
  }
  return out;
}

function countByPattern(root) {
  const result = Object.fromEntries(Object.keys(PATTERNS).map((k) => [k, []]));
  if (!fs.existsSync(root)) return result;
  for (const file of walk(root)) {
    const normalized = file.split(path.sep).join("/");
    if (GENERATED.has(normalized)) continue;
    const lines = fs.readFileSync(file, "utf8").split(/\r?\n/);
    lines.forEach((line, index) => {
      // 去掉行注释与块注释片段，避免说明性文字被统计
      const code = line.replace(/\/\/.*$/, "").replace(/\/\*.*?\*\//g, "");
      for (const [label, re] of Object.entries(PATTERNS)) {
        if (re.test(code)) {
          result[label].push({ file: normalized, line: index + 1, text: line.trim() });
        }
      }
    });
  }
  return result;
}

let failed = false;
for (const [root, budgets] of Object.entries(BUDGETS)) {
  const hits = countByPattern(root);
  for (const [label, baseline] of Object.entries(budgets)) {
    const list = hits[label] ?? [];
    if (list.length > baseline) {
      failed = true;
      console.error(
        `✗ ${root} [${label}]: ${list.length} 处，上限 ${baseline}。\n` +
          "  这种写法等于 any，会把字段/模板检查关掉。请给真实类型；\n" +
          "  边界搞不清时用 `unknown`，再在使用处收窄。\n",
      );
      for (const hit of list.slice(0, 40)) {
        console.error(`  ${hit.file}:${hit.line}  ${hit.text}`);
      }
      if (list.length > 40) console.error(`  … 另有 ${list.length - 40} 处`);
    } else if (list.length < baseline) {
      failed = true;
      console.error(
        `✗ ${root} [${label}]: 实际 ${list.length} 处，比基线 ${baseline} 少 —— ` +
          `请把 BUDGETS["${root}"]["${label}"] 调成 ${list.length}。`,
      );
    } else {
      console.log(`✓ ${root} [${label}]: ${list.length} 处（上限 ${baseline}）`);
    }
  }
}

if (failed) process.exit(1);
