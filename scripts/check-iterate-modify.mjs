/**
 * 禁止「遍历集合的同时修改它」。
 *
 * 背景：2026-12 连续修了两处这类缺陷（`PointsGoodsServiceImpl.removePromotions`、
 * `CouponRender` 两处），表现都是 `ConcurrentModificationException` —— 接口直接 500：
 *   - 积分商品删除：控制器传 `Arrays.asList(...)`（定长），`ids.remove(id)` 抛异常；
 *   - 优惠券渲染：`HashMap.values()` / `entrySet()` 遍历时 `remove`，购物车残留两张券就炸。
 *
 * 这类代码**看起来完全合理**，只有想到"集合里有几个元素、删的是不是最后一个"才会暴露，
 * 所以用静态检查兜住，而不是靠人 review。
 *
 * 检测范围：
 *   1. `for (T x : coll) { … coll.remove(…) }`
 *   2. `for (int i = 0; …) { … list.remove(i) }`（索引会跳过元素）
 *   3. `coll.forEach(x -> coll.remove(x))`
 *   结构性修改一律算：remove / removeAll / add / addAll / put / putAll / clear / compute / merge / sort。
 *
 * 不算问题（显式迭代器、removeIf、stream + collect）会被跳过。
 *
 * 用法：
 *   node scripts/check-iterate-modify.mjs            # 扫全仓，有问题 exit 1
 *   node scripts/check-iterate-modify.mjs --self-test # 先用已知缺陷验证检测器本身
 */

import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const backendRoot = path.join(repoRoot, "backend");

/** 结构性修改的方法名 */
const MUTATORS = [
  "remove",
  "removeAll",
  "add",
  "addAll",
  "put",
  "putAll",
  "putIfAbsent",
  "clear",
  "compute",
  "computeIfAbsent",
  "merge",
  "sort",
];

const escapeRe = (s) => s.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");

/**
 * 把注释与字符串替换为等长空格，保持索引不变。
 *
 * @param {string} text 源码
 * @returns {string} 掩码后的源码
 */
function mask(text) {
  return text
    .replace(/\/\*[\s\S]*?\*\//g, (m) => m.replace(/[^\n]/g, " "))
    .replace(/(^|[^:])\/\/[^\n]*/g, (m, p1) => p1 + m.slice(p1.length).replace(/[^\n]/g, " "))
    .replace(/"(?:\\.|[^"\\])*"/g, (m) => m.replace(/[^\n]/g, " "))
    .replace(/'(?:\\.|[^'\\])*'/g, (m) => m.replace(/[^\n]/g, " "));
}

/**
 * 从 `(` 之后找循环体范围。
 *
 * @param {string} masked 掩码源码
 * @param {number} from 起始索引
 * @returns {[number, number]|null} 循环体起止
 */
function findBody(masked, from) {
  let i = from;
  while (i < masked.length && /\s/.test(masked[i])) i++;
  if (masked[i] !== "{") {
    const semi = masked.indexOf(";", i);
    return semi < 0 ? null : [i, semi];
  }
  let depth = 0;
  for (let k = i; k < masked.length; k++) {
    if (masked[k] === "{") depth++;
    else if (masked[k] === "}") {
      depth--;
      if (depth === 0) return [i, k];
    }
  }
  return null;
}

/**
 * 找到与指定左括号配对的右括号。
 *
 * @param {string} masked 掩码源码
 * @param {number} open 左括号索引
 * @returns {number} 右括号索引（找不到返回 -1）
 */
function matchingParen(masked, open) {
  let depth = 0;
  for (let i = open; i < masked.length; i++) {
    if (masked[i] === "(") depth++;
    else if (masked[i] === ")") {
      depth--;
      if (depth === 0) return i;
    }
  }
  return -1;
}

/**
 * 判断循环体是否在修改被遍历的集合。
 *
 * @param {string} body 循环体
 * @param {string[]} candidates 被遍历集合的候选表达式（含剥离 entrySet()/values()/keySet() 后的父集合）
 * @returns {string|null} 命中时返回命中的表达式
 */
function mutatedExpression(body, candidates) {
  for (const c of candidates) {
    if (!c) continue;
    for (const mutator of MUTATORS) {
      const forms = [
        `${escapeRe(c)}\\s*\\.\\s*${mutator}\\s*\\(`,
        `${escapeRe(c)}\\s*\\.\\s*values\\s*\\(\\s*\\)\\s*\\.\\s*${mutator}\\s*\\(`,
        `${escapeRe(c)}\\s*\\.\\s*keySet\\s*\\(\\s*\\)\\s*\\.\\s*${mutator}\\s*\\(`,
      ];
      if (forms.some((p) => new RegExp(p).test(body))) return c;
    }
  }
  return null;
}

/**
 * 扫描一段源码，返回命中位置。
 *
 * @param {string} text 源码
 * @returns {{line: number, kind: string, coll: string, on: string}[]} 命中
 */
function scanText(text) {
  const masked = mask(text);
  const hits = [];

  // A) for-each
  // 不能用正则直接匹配 "for (T x : coll)"：coll 里常有 getX()，
  // 惰性匹配会在第一个 ")" 处截断成 "getX("，导致漏检（本门禁自检抓到过）。
  // 必须先按括号配对解析出 for 的头部，再在头部里找顶层冒号。
  {
    const re = /\bfor\s*\(/g;
    let m;
    while ((m = re.exec(masked))) {
      const open = masked.indexOf("(", m.index);
      const close = matchingParen(masked, open);
      if (close < 0) continue;
      const header = masked.slice(open + 1, close);
      // 顶层冒号（跳过 <> 与括号内的冒号）
      let angle = 0;
      let par = 0;
      let colon = -1;
      for (let i = 0; i < header.length; i++) {
        const c = header[i];
        if (c === "<") angle++;
        else if (c === ">") angle = Math.max(0, angle - 1);
        else if (c === "(") par++;
        else if (c === ")") par--;
        else if (c === ":" && angle === 0 && par === 0) {
          colon = i;
          break;
        }
      }
      if (colon < 0) continue; // 不是 for-each（索引 for 交给 B 段）
      const coll = header.slice(colon + 1).trim();
      const body = findBody(masked, close + 1);
      if (!body) continue;
      const code = masked.slice(body[0], body[1]);
      if (/\.\s*iterator\s*\(\s*\)/.test(code)) continue;
      const stripped = coll.replace(/\.\s*(entrySet|values|keySet)\s*\(\s*\)\s*$/, "");
      const candidates = [
        coll,
        stripped,
        stripped.includes(".") ? stripped.replace(/^.*\.(?=[A-Za-z_$])/, "") : "",
      ];
      const on = mutatedExpression(code, candidates);
      if (on) {
        hits.push({
          line: masked.slice(0, m.index).split(/\n/).length,
          kind: "for-each",
          coll,
          on,
        });
      }
    }
  }

  // B) 索引 for
  {
    const re = /\bfor\s*\(\s*(?:int|long)\s+(\w+)\s*=[^;]*;[^;]*;[^)]*\)/g;
    let m;
    while ((m = re.exec(masked))) {
      const open = masked.indexOf("(", m.index);
      const close = matchingParen(masked, open);
      if (close < 0) continue;
      const body = findBody(masked, close + 1);
      if (!body) continue;
      const code = masked.slice(body[0], body[1]);
      const rm = code.match(/([\w.]+)\s*\.\s*remove\s*\(\s*[A-Za-z_$][\w$]*\s*\)/);
      if (rm) {
        hits.push({
          line: masked.slice(0, m.index).split(/\n/).length,
          kind: "index-for",
          coll: rm[1],
          on: rm[1],
        });
      }
    }
  }

  // C) forEach lambda
  {
    const re = /([\w.]+)\s*\.\s*forEach\s*\(/g;
    let m;
    while ((m = re.exec(masked))) {
      const coll = m[1];
      const open = masked.indexOf("(", m.index);
      const close = matchingParen(masked, open);
      if (close < 0) continue;
      const code = masked.slice(open, close);
      const on = mutatedExpression(code, [coll]);
      if (on) {
        hits.push({ line: masked.slice(0, m.index).split(/\n/).length, kind: "forEach", coll, on });
      }
    }
  }

  return hits;
}

/** 递归收集 java 文件 */
function collectJava(dir, out = []) {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) {
      if (["target", "node_modules"].includes(e.name)) continue;
      collectJava(p, out);
    } else if (e.name.endsWith(".java")) {
      out.push(p);
    }
  }
  return out;
}

/**
 * 内置自检：用 2026-12 实际修掉的三处缺陷验证检测器。
 *
 * 检测器本身写错会静默放过所有问题，所以必须能证明它抓得到已知缺陷。
 *
 * @returns {boolean} 自检是否通过
 */
function selfTest() {
  const fixtures = [
    {
      name: "积分商品：边遍历边删定长列表",
      code: `void removePromotions(List<String> ids) {
    for (String id : ids) {
        if (this.getById(id) == null) {
            ids.remove(id);
        }
    }
}`,
      expect: 1,
    },
    {
      name: "优惠券：entrySet 遍历时删父 map",
      code: `void clean(TradeDTO tradeDTO) {
    for (Map.Entry<String, MemberCouponDTO> entry : tradeDTO.getStoreCoupons().entrySet()) {
        if (stale(entry)) {
            tradeDTO.getStoreCoupons().remove(entry.getKey());
        }
    }
}`,
      expect: 1,
    },
    {
      name: "优惠券：values 遍历时删自己",
      code: `void render(Map<String, MemberCouponDTO> map) {
    for (MemberCouponDTO dto : map.values()) {
        map.values().remove(dto);
    }
}`,
      expect: 1,
    },
    {
      name: "合法写法：显式迭代器 / removeIf / stream",
      code: `void ok(List<String> list, Iterator<String> itr) {
    while (itr.hasNext()) { if (bad(itr.next())) itr.remove(); }
    for (String s : list) { use(s); }
    list.removeIf(this::bad);
    List<String> kept = list.stream().filter(s -> !bad(s)).toList();
}`,
      expect: 0,
    },
  ];

  let ok = true;
  for (const f of fixtures) {
    const hits = scanText(f.code);
    const pass = hits.length === f.expect;
    if (!pass) ok = false;
    console.log(`  ${pass ? "✓" : "✗"} 自检「${f.name}」：检出 ${hits.length}，期望 ${f.expect}`);
  }
  return ok;
}

function main() {
  if (process.argv.includes("--self-test")) {
    const ok = selfTest();
    process.exit(ok ? 0 : 1);
  }

  // 每次都先自检：检测器自己写坏会静默放过所有问题，比不检查更危险
  if (!selfTest()) {
    console.log("\n  ✗ 检测器自检未通过，先修 scripts/check-iterate-modify.mjs 本身");
    process.exit(1);
  }

  if (!fs.existsSync(backendRoot)) {
    console.log("  ✓ 未发现 backend 目录，跳过");
    return;
  }
  const files = collectJava(backendRoot);
  const findings = [];
  for (const f of files) {
    const rel = path.relative(repoRoot, f).replace(/\\/g, "/");
    for (const h of scanText(fs.readFileSync(f, "utf8"))) findings.push({ file: rel, ...h });
  }

  console.log(`  扫描 ${files.length} 个 java 文件`);
  if (findings.length === 0) {
    console.log("  ✓ 未发现「遍历中修改同一集合」");
    return;
  }
  console.log(`  ✗ 发现 ${findings.length} 处「遍历中修改同一集合」：`);
  for (const x of findings) {
    console.log(`      ${x.file}:${x.line}  [${x.kind}] 遍历[${x.coll}] 修改于[${x.on}]`);
  }
  console.log("\n  修法：先把要改的元素/键收集到临时集合，循环结束后统一处理；");
  console.log("       或用 iterator.remove() / removeIf()。");
  process.exit(1);
}

main();
