#!/usr/bin/env node
/**
 * 检查：`@ts-nocheck` 的数量不能增长。
 *
 * 背景：seller 有 200 个历史页面用 `@ts-nocheck` 关掉了类型检查（迁移遗留，
 * 去掉后会立刻冒出 4000+ 错误，只能分批还债）。这些文件已在 eslint 里要求写理由，
 * 这里再加一道「数量只减不增」的 ratchet：
 * - 新增 `@ts-nocheck` → 失败，提示先把该文件类型补好，或走 README 里登记的迁移批次；
 * - 减少 → 顺手把下面的 BASELINE 调小，把成果锁住。
 *
 * 用法：node scripts/check-ts-nocheck-budget.mjs
 */
import fs from 'node:fs'
import path from 'node:path'

/** 允许存在的 @ts-nocheck 上限（只减不增） */
const BASELINE = 162
const ROOT = 'apps/seller/src'

const files = []
const walk = (dir) => {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, e.name)
    if (e.isDirectory()) {
      if (['node_modules', 'dist'].includes(e.name)) continue
      walk(full)
    } else if (/\.(vue|ts)$/.test(e.name)) {
      files.push(full)
    }
  }
}
walk(ROOT)

const offenders = []
for (const file of files) {
  const text = fs.readFileSync(file, 'utf8')
  if (text.includes('@ts-nocheck')) {
    offenders.push(file.replace(/\\/g, '/'))
  }
}

const count = offenders.length
if (count <= BASELINE) {
  console.log(`OK：@ts-nocheck ${count} 处（上限 ${BASELINE}，只减不增）`)
  process.exit(0)
}

console.error(`@ts-nocheck 从 ${BASELINE} 涨到 ${count}，新增了 ${count - BASELINE} 处：`)
// 找不出「新增的是哪个」，只能列出全部，方便对比
for (const file of offenders) console.error(`  ${file}`)
console.error('')
console.error('改法：先给该文件补类型再删 @ts-nocheck；确实要加时，在 commit message 里说明原因并同步调大 BASELINE。')
process.exit(1)
