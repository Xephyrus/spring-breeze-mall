#!/usr/bin/env node
/**
 * 禁止提交临时文件 / 一次性脚本。
 *
 * 背景：仓库里曾散落 16 个调试输出（probe-all.txt、typecheck-strict3.txt 之类）
 * 和若干 tmp-* 脚本，都是排查问题时随手重定向出来的，没有长期价值。
 *
 * 检查对象是 **git 索引里的文件**（不是工作区），所以只在准备提交/CI 时生效，
 * 不会妨碍本地随手写临时文件。
 *
 * 用法：
 *   node scripts/check-no-temp-files.mjs            # 按规则校验
 *   node scripts/check-no-temp-files.mjs --report   # 只列出可疑文件
 */
import { execFileSync } from "node:child_process";

/** 白名单：名字像临时文件、但确实是长期工具 */
const ALLOW = new Set([
  // 用于导出 pages.json 路由清单的排查工具，package.json 与 SMOKE-UNIAPP.md 都有引用
  "apps/uniapp/scripts/probe-h5-pages.mjs",
]);

const RULES = [
  { name: "根目录的调试输出", test: (p) => /^(probe|typecheck|lint)[\w-]*\.txt$/i.test(p) },
  { name: "临时脚本前缀", test: (p) => /(^|\/)(tmp|temp|scratch|debug)[-_.]/i.test(p) },
  { name: "临时后缀", test: (p) => /\.(tmp|bak|orig|rej|swp)$/i.test(p) },
  { name: "提交信息草稿", test: (p) => /(^|\/)\.git-msg/i.test(p) },
];

function tracked() {
  const out = execFileSync("git", ["ls-files"], { encoding: "utf8" });
  return out.split(/\r?\n/).filter(Boolean);
}

const files = tracked();
const hits = [];
for (const file of files) {
  if (ALLOW.has(file)) continue;
  for (const rule of RULES) {
    if (rule.test(file)) {
      hits.push({ file, rule: rule.name });
      break;
    }
  }
}

if (process.argv.includes("--report")) {
  if (!hits.length) console.log("✓ 没有临时文件被跟踪");
  for (const h of hits) console.log(`· [${h.rule}] ${h.file}`);
  process.exit(0);
}

if (hits.length) {
  console.error(`✗ 有 ${hits.length} 个临时文件被 git 跟踪：\n`);
  for (const h of hits) console.error(`  [${h.rule}] ${h.file}`);
  console.error(
    "\n处理方式：git rm --cached <file> 并从磁盘删除；" +
      "确属长期工具的，加进 scripts/check-no-temp-files.mjs 的 ALLOW 白名单。\n",
  );
  process.exit(1);
}

console.log(`✓ 临时文件：0 个（已跟踪 ${files.length} 个文件）`);
