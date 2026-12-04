#!/usr/bin/env node
/**
 * 检查：各前端应用的模板里，`v-html` 是否都过了白名单清洗。
 *
 * 为什么需要：`v-html` 直接渲染后台富文本，等于把「后台内容」当 HTML 执行。
 * 约定分两种：
 * - 四个 web 应用（manager/seller/im/buyer）：`v-html="$sanitizeHtml(expr)"`
 *   （packages/shared 的 DOMPurify 封装）；
 * - uniapp：`v-html="sanitizeHtml(expr)"`（从 `@/utils/sanitize-html` 引入，
 *   内部是不依赖 DOM 的 `sanitizeHtmlStrict`，因为小程序/App 没有 window）。
 * 一旦有人新写一个裸 `v-html="x"`，XSS 面就重新打开了，所以在 precheck 里拦住。
 *
 * 退出码：发现未清洗的 v-html 返回 1，否则 0。
 */
import fs from 'node:fs'
import path from 'node:path'

/** 每个应用允许的清洗函数名（web 用全局 $sanitizeHtml，uniapp 用模块内导入的函数） */
const APPS = [
  { name: 'manager', srcDir: 'src', accept: ['$sanitizeHtml('] },
  { name: 'seller', srcDir: 'src', accept: ['$sanitizeHtml('] },
  { name: 'im', srcDir: 'src', accept: ['$sanitizeHtml('] },
  { name: 'buyer', srcDir: 'src', accept: ['$sanitizeHtml('] },
  { name: 'uniapp', srcDir: '.', accept: ['sanitizeHtml(', '$sanitizeHtml('] },
]

const SKIP_DIRS = new Set(['node_modules', 'dist', 'unpackage', 'uni_modules', 'js_sdk'])

function walk(dir, out = []) {
  if (!fs.existsSync(dir)) return out
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) {
      if (SKIP_DIRS.has(entry.name)) continue
      walk(full, out)
    } else if (entry.name.endsWith('.vue')) {
      out.push(full)
    }
  }
  return out
}

const violations = []
for (const app of APPS) {
  for (const file of walk(path.join('apps', app.name, app.srcDir))) {
    const lines = fs.readFileSync(file, 'utf8').split(/\r?\n/)
    lines.forEach((line, index) => {
      const matches = [...line.matchAll(/v-html="([^"]*)"/g)]
      for (const match of matches) {
        if (!app.accept.some((fn) => match[1].includes(fn))) {
          violations.push({
            file: file.split(path.sep).join('/'),
            line: index + 1,
            expr: match[1].trim(),
          })
        }
      }
    })
  }
}

if (violations.length === 0) {
  console.log('OK：所有应用的 v-html 都经过白名单清洗（web 用 $sanitizeHtml，uniapp 用 sanitizeHtml）')
  process.exit(0)
}

console.error(`发现 ${violations.length} 处未经清洗的 v-html：`)
for (const v of violations) {
  console.error(`  ${v.file}:${v.line}  v-html="${v.expr}"`)
}
console.error(
  '\n改法：web 用 v-html="$sanitizeHtml(表达式)"；uniapp 用 v-html="sanitizeHtml(表达式)"，' +
    '清洗函数在 packages/shared/src/sanitize.ts'
)
process.exit(1)
