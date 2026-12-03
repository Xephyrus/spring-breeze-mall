#!/usr/bin/env node
/**
 * 菜单 → 视图 一致性检查。
 *
 * 背景：菜单由后端下发（`li_menu` / `li_store_menu` 的 `front_route`），前端按它解析
 * `views/<front_route>.vue`。页面改名、目录调整、菜单数据只改一半时，表现是
 * **菜单点开空白或 404**，而 build / typecheck 全都发现不了。
 *
 * 做法：把 SQL 里两张菜单表的 INSERT 与后续 UPDATE 依次应用，得到每行最终的
 * `front_route`，再逐个到对应端的 `src/views/` 下找文件（含 `index.vue` 兜底），
 * 并认各端 lazy-loading 里的别名表。
 *
 * 用法：
 *   node scripts/check-menu-views.mjs            # 校验，有对不上的就失败
 *   node scripts/check-menu-views.mjs --report   # 只打印明细
 */
import fs from "node:fs";
import path from "node:path";

const ROOTS = [
  { name: "manager", table: "li_menu", dir: "apps/manager" },
  { name: "seller", table: "li_store_menu", dir: "apps/seller" },
];

const SQL_DIRS = ["backend/framework/src/main/resources/db/migration", "backend/DB", "backend"];

/** 扫描 SQL 文本里 `INSERT INTO ... VALUES (...), (...);` 的每个元组 */
function scanInserts(text, table) {
  const marker = `INSERT INTO \`${table}\` VALUES`;
  const tuples = [];
  let from = 0;
  for (;;) {
    const at = text.indexOf(marker, from);
    if (at < 0) break;
    from = at + marker.length;

    let depth = 0;
    let inStr = false;
    let cur = "";
    let started = false;
    for (let i = from; i < text.length; i++) {
      const ch = text[i];
      if (inStr) {
        if (ch === "\\") {
          cur += text[++i] ?? "";
          continue;
        }
        if (ch === "'") inStr = false;
        cur += ch;
        continue;
      }
      if (ch === "'") {
        inStr = true;
        cur += ch;
        continue;
      }
      if (ch === "(") {
        depth++;
        started = true;
        if (depth === 1) {
          cur = "";
          continue;
        }
      }
      if (ch === ")") {
        depth--;
        if (depth === 0) {
          tuples.push(cur);
          cur = "";
          continue;
        }
      }
      if (depth >= 1) cur += ch;
      if (!started) continue;
      if (depth === 0 && ch === ";") break;
    }
  }
  return tuples;
}

/** 把元组字符串按顶层逗号拆成值，去掉外围引号 */
function splitValues(tuple) {
  const out = [];
  let cur = "";
  let inStr = false;
  for (let i = 0; i < tuple.length; i++) {
    const ch = tuple[i];
    if (inStr) {
      if (ch === "\\") {
        cur += tuple[++i] ?? "";
        continue;
      }
      if (ch === "'") inStr = false;
      cur += ch;
      continue;
    }
    if (ch === "'") {
      inStr = true;
      cur += ch;
      continue;
    }
    if (ch === ",") {
      out.push(cur.trim());
      cur = "";
      continue;
    }
    cur += ch;
  }
  if (cur.trim()) out.push(cur.trim());
  return out.map((v) => v.replace(/^'(.*)'$/s, "$1").replace(/''/g, "'"));
}

function collectSqlFiles() {
  const files = new Set();
  for (const dir of SQL_DIRS) {
    if (!fs.existsSync(dir)) continue;
    const walk = (d) => {
      for (const e of fs.readdirSync(d, { withFileTypes: true })) {
        const p = path.join(d, e.name).split(path.sep).join("/");
        if (e.isDirectory()) {
          if (["target", "node_modules"].includes(e.name)) continue;
          walk(p);
        } else if (e.name.endsWith(".sql")) files.add(p);
      }
    };
    walk(dir);
  }
  return [...files].sort((a, b) => {
    const va = (a.match(/V(\d+)__/) || [])[1];
    const vb = (b.match(/V(\d+)__/) || [])[1];
    if (va && vb) return Number(va) - Number(vb);
    if (va) return -1;
    if (vb) return 1;
    return a.localeCompare(b);
  });
}

/** 应用所有 INSERT / UPDATE，得到每张表最终的 id → front_route */
function loadRoutes() {
  const routes = new Map();
  for (const f of collectSqlFiles()) {
    const text = fs.readFileSync(f, "utf8");
    for (const root of ROOTS) {
      for (const tuple of scanInserts(text, root.table)) {
        const values = splitValues(tuple);
        const id = values[0];
        if (!id || !/^\d+$/.test(id)) continue;
        const frontRoute = values[7] ?? "";
        routes.set(`${root.table}:${id}`, { table: root.table, id, route: frontRoute });
      }
    }
    // a) SET front_route = 'x' WHERE ...
    const updateRe = /UPDATE\s+`?(li_menu|li_store_menu)`?\s+SET\s+front_route\s*=\s*'([^']*)'\s+WHERE\s+([^;]+);/g;
    for (const m of text.matchAll(updateRe)) {
      const [, table, next, where] = m;
      const byId = where.match(/id\s*=\s*(\d+)/);
      if (byId) {
        const key = `${table}:${byId[1]}`;
        const row = routes.get(key);
        if (row) row.route = next;
        else routes.set(key, { table, id: byId[1], route: next });
        continue;
      }
      const byRoute = where.match(/front_route\s*=\s*'([^']*)'/);
      if (byRoute) {
        for (const row of routes.values()) {
          if (row.table === table && row.route === byRoute[1]) row.route = next;
        }
      }
    }

    // b) SET front_route = REPLACE(front_route, 'a', 'b') WHERE ... LIKE '%...%'
    //    迁移里大量用 REPLACE 批量改名，这里按「包含即替换」近似应用
    const replaceRe =
      /UPDATE\s+`?(li_menu|li_store_menu)`?\s+SET\s+front_route\s*=\s*REPLACE\(\s*front_route\s*,\s*'([^']*)'\s*,\s*'([^']*)'\s*\)[^;]*;/g;
    for (const m of text.matchAll(replaceRe)) {
      const [, table, from, to] = m;
      for (const row of routes.values()) {
        if (row.table === table && row.route.includes(from)) {
          row.route = row.route.split(from).join(to);
        }
      }
    }
  }
  return routes;
}

/** 解析 lazy-loading.ts 的别名：key 视为可直接解析；另外记录 key → 视图路径 */
function loadAliases(file) {
  const keys = new Set();
  const aliases = new Map();
  if (!fs.existsSync(file)) return { keys, aliases };
  const text = fs.readFileSync(file, "utf8");
  for (const m of text.matchAll(/"?([\w/-]+)"?\s*:\s*\(\)\s*=>\s*import\(/g)) keys.add(m[1]);
  for (const m of text.matchAll(/"?([\w/-]+)"?\s*:\s*"([\w/-]+)"/g)) aliases.set(m[1], m[2]);
  return { keys, aliases };
}

function viewExists(dir, route) {
  const candidates = [route, `${route}/index`, route.toLowerCase(), `${route.toLowerCase()}/index`];
  return candidates.some((c) => fs.existsSync(path.join(dir, "src/views", `${c}.vue`)));
}

/**
 * 已知例外：这些 front_route 目前**确实没有对应页面**，属于产品侧待处理，
 * 不算脚本失败。新增例外必须在这里写清原因，避免闸门形同虚设。
 */
const KNOWN_MISSING = new Map([
  ["member/list/member-recycle", "会员回收站页面已下线，菜单数据待清理"],
  ["goods/goods-manage/spec", "商品规格页已并入商品管理，菜单数据待清理"],
]);

/** 非视图型 front_route（权限叶子、占位值），不参与检查 */
function isViewRoute(route) {
  return /^[a-z0-9-]+(\/[a-z0-9-]+)*$/.test(route) && !/^\d+$/.test(route);
}

const report = process.argv.includes("--report");
const all = loadRoutes();
let failed = false;

for (const root of ROOTS) {
  const { keys, aliases } = loadAliases(path.join(root.dir, "src/libs/lazy-loading.ts"));
  const rows = [...all.values()].filter((r) => r.table === root.table);
  const withRoute = rows.filter((r) => r.route && !/^null$/i.test(r.route) && isViewRoute(r.route));
  const missing = withRoute.filter((r) => {
    if (keys.has(r.route)) return false;
    if (KNOWN_MISSING.has(r.route)) return false;
    return !viewExists(root.dir, aliases.get(r.route) ?? r.route);
  });

  if (report) {
    console.log(`· ${root.name}（${root.table}）：${withRoute.length} 条菜单，对不上 ${missing.length} 条`);
    for (const r of missing) console.log(`    id=${r.id}  ${r.route}`);
    continue;
  }
  if (missing.length) {
    failed = true;
    console.error(`✗ ${root.name}：${missing.length} 条菜单指向的视图不存在（共 ${withRoute.length} 条）`);
    for (const r of missing.slice(0, 15)) console.error(`    id=${r.id}  ${r.route}`);
    if (missing.length > 15) console.error(`    … 另有 ${missing.length - 15} 条`);
  } else {
    console.log(`✓ ${root.name}：${withRoute.length} 条菜单全部能解析到视图`);
  }
}

if (failed && !report) process.exit(1);
