import fs from "fs";
import path from "path";

const root = "apps/seller/src/views/shop/wap";

function toKebab(name) {
  return name
    .replace(/([a-z0-9])([A-Z])/g, "$1-$2")
    .replace(/([A-Z]+)([A-Z][a-z])/g, "$1-$2")
    .toLowerCase();
}

function walk(dir, acc = []) {
  for (const ent of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, ent.name);
    if (ent.isDirectory()) walk(p, acc);
    else acc.push(p);
  }
  return acc;
}

// 1) Remove broken kebab duplicates when PascalCase restored exists
for (const dir of ["config-panel", "controls"]) {
  const abs = path.join(root, dir);
  const names = fs.readdirSync(abs);
  for (const name of names) {
    if (!name.endsWith(".vue")) continue;
    const base = name.slice(0, -4);
    if (!/[A-Z]/.test(base)) continue; // Pascal/camel restored
    const kebab = toKebab(base) + ".vue";
    if (kebab !== name && names.includes(kebab)) {
      fs.unlinkSync(path.join(abs, kebab));
      console.log("removed dup", path.join(dir, kebab));
    }
  }
}

// Remove restored index.js if index.ts exists
const idxJs = path.join(root, "config-panel/index.js");
const idxTs = path.join(root, "config-panel/index.ts");
if (fs.existsSync(idxJs) && fs.existsSync(idxTs)) {
  fs.unlinkSync(idxJs);
  console.log("removed config-panel/index.js");
}

// 2) Rename PascalCase vue -> kebab (Windows two-step)
const vueFiles = walk(root).filter((f) => f.endsWith(".vue"));
for (const f of vueFiles) {
  const base = path.basename(f, ".vue");
  if (!/[A-Z]/.test(base)) continue;
  const kebab = toKebab(base);
  if (kebab === base) continue;
  const dest = path.join(path.dirname(f), kebab + ".vue");
  if (fs.existsSync(dest)) {
    console.log("dest exists skip", dest);
    continue;
  }
  const tmp = f + ".__tmp__";
  fs.renameSync(f, tmp);
  fs.renameSync(tmp, dest);
  console.log("renamed", path.basename(f), "->", path.basename(dest));
}

// 3) Rewrite imports in seller src for these renames + .js -> bare
function rewriteSpecifier(spec) {
  let next = spec;
  next = next.replace(/\/([A-Z][^/"']*)\.vue$/, (_, n) => `/${toKebab(n)}.vue`);
  next = next.replace(/^([A-Z][^/"']*)\.vue$/, (_, n) => `${toKebab(n)}.vue`);
  if (next.endsWith(".js") && (next.startsWith(".") || next.startsWith("@/"))) {
    next = next.slice(0, -3);
  }
  return next;
}

let fixes = 0;
for (const file of walk("apps/seller/src").filter((f) => /\.(vue|ts|js)$/.test(f))) {
  let text = fs.readFileSync(file, "utf8");
  const orig = text;
  text = text.replace(/(from\s+|import\s*\()\s*(['"])([^'"]+)\2/g, (full, pref, q, spec) => {
    if (!spec.startsWith(".") && !spec.startsWith("@/")) return full;
    const next = rewriteSpecifier(spec);
    if (next !== spec) {
      fixes++;
      return pref + q + next + q;
    }
    return full;
  });
  // Ensure <script> becomes <script lang="ts"> for Options API; <script setup> gets lang=ts
  text = text.replace(/<script>/g, '<script lang="ts">');
  text = text.replace(/<script setup>/g, '<script setup lang="ts">');
  if (text !== orig) fs.writeFileSync(file, text, "utf8");
}
console.log("import/script fixes touches approx", fixes);

// 4) Strip // @ts-nocheck from all .vue (lint ban-ts-comment + max-warnings 0)
let stripped = 0;
for (const file of walk("apps/seller/src").filter((f) => f.endsWith(".vue"))) {
  let text = fs.readFileSync(file, "utf8");
  const next = text.replace(/(^|\n)\/\/ @ts-nocheck\r?\n/g, "$1");
  if (next !== text) {
    fs.writeFileSync(file, next, "utf8");
    stripped++;
  }
}
console.log("stripped nocheck from vue files", stripped);
