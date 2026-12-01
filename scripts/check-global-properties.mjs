#!/usr/bin/env node
/**
 * 检查：seller 的 globalProperties 是否又增加了。
 *
 * manager README 的约定是「页面级逻辑优先 composable，少挂 globalProperties」。
 * seller 已经从 19 处降到 6 处（请求方法与 store 方法改为显式 import），
 * 这里用白名单把剩余项钉住：新增全局属性必须在名单里，否则改代码，不要改名单。
 *
 * 用法：node scripts/check-global-properties.mjs
 * 退出码：发现白名单外的 globalProperties 返回 1
 */
import fs from 'node:fs'
import path from 'node:path'

const MAIN = 'apps/seller/src/main.ts'

/** 允许保留的全局属性（附理由） */
const ALLOWED = new Map([
  ['$sanitizeHtml', 'v-html 统一入口，模板里高频使用'],
  ['$mainColor', '主题色，历史页面在模板里直接取'],
  ['md5', '登录/改密页的密码摘要，模板外也在用'],
  ['$filters', 'unitPrice 等格式化函数，模板里 60+ 处（迁移中）'],
  ['linkTo', '打开 PC 商品详情，历史页面用得多'],
  ['wapLinkTo', '生成 WAP 商品链接，历史页面用得多'],
])

const text = fs.readFileSync(MAIN, 'utf8')
const registrations = [...text.matchAll(/globalProperties\.([\w$]+)\s*=/g)].map((m) => m[1])
const unique = [...new Set(registrations)]

const unexpected = unique.filter((name) => !ALLOWED.has(name))

if (unexpected.length === 0) {
  console.log(`OK：globalProperties 只有白名单里的 ${unique.length} 项（请求 / store 方法已改为显式 import）`)
  process.exit(0)
}

console.error(`发现 ${unexpected.length} 个白名单外的 globalProperties：`)
for (const name of unexpected) {
  console.error(`  ${MAIN}: globalProperties.${name}`)
}
console.error('')
console.error('改法：优先 import 具体函数，或抽成 composable；确需全局时在脚本的 ALLOWED 里补充理由。')
process.exit(1)
