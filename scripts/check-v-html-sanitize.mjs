#!/usr/bin/env node
/**
 * 检查：四个 web 应用的模板里，`v-html` 是否都过了白名单清洗。
 *
 * 为什么需要：`v-html` 直接渲染后台富文本，等于把「后台内容」当 HTML 执行。
 * 统一约定是 `v-html="$sanitizeHtml(expr)"`（packages/shared 的 DOMPurify 封装）。
 * 一旦有人新写一个裸 `v-html="x"`，XSS 面就重新打开了，所以在 precheck 里拦住。
 *
 * 例外（白名单）：
 * - `apps/uniapp/**`：小程序端不支持 `v-html`（只在 H5 生效），且 uni 构建无法引用
 *   workspace 包，因此 uniapp 不参与本检查（其富文本走 rich-text 组件）。
 *
 * 退出码：发现未清洗的 v-html 返回 1，否则 0。
 */
import fs from 'node:fs'
import path from 'node:path'

const APPS = ['manager', 'seller', 'im', 'buyer']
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
  for (const file of walk(path.join('apps', app, 'src'))) {
    const lines = fs.readFileSync(file, 'utf8').split(/\r?\n/)
    lines.forEach((line, index) => {
      const matches = [...line.matchAll(/v-html="([^"]*)"/g)]
      for (const match of matches) {
        if (!match[1].includes('$sanitizeHtml(')) {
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
  console.log('OK：四个 web 应用的 v-html 全部经过 $sanitizeHtml 清洗')
  process.exit(0)
}

console.error(`发现 ${violations.length} 处未经清洗的 v-html：`)
for (const v of violations) {
  console.error(`  ${v.file}:${v.line}  v-html="${v.expr}"`)
}
console.error('\n改法：v-html="$sanitizeHtml(表达式)"（清洗函数在 packages/shared/src/sanitize.ts）')
process.exit(1)
