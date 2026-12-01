#!/usr/bin/env node
/**
 * 检查：`LooseValue` / `LooseArray`（= `any` 的别名）不能重新出现。
 *
 * 背景：Cursor 曾用 `type LooseValue = any` 把 strictTemplates 报出来的类型错误
 * 一次性「抹平」（seller 81 处、buyer 478 处）。这种别名比直接写 `any` 更危险 ——
 * 名字看起来像正经类型，实际上把模板检查整个关掉了。
 *
 * seller 已经清零并删掉了 `types/loose.ts`，这里加一道 ratchet 把成果锁住：
 * - 再出现任何 `LooseValue` / `LooseArray` → 失败；
 * - 也不要新增同类的 `type XxxValue = any` 包装。
 *
 * 用法：node scripts/check-loose-value-budget.mjs
 */
import fs from 'node:fs'
import path from 'node:path'

/** 允许出现的次数上限（只减不增；seller 已到 0） */
const BASELINE = 0

/** 参与统计的前端项目 */
const ROOTS = ['apps/seller/src']

/** 自动生成的声明文件不参与统计 */
const GENERATED = new Set(['apps/seller/src/components.d.ts'])

const files = []
const walk = (dir) => {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) {
      if (['node_modules', 'dist', 'public'].includes(entry.name)) continue
      walk(full)
    } else if (/\.(ts|d\.ts|vue)$/.test(entry.name)) {
      files.push(full)
    }
  }
}

for (const root of ROOTS) {
  if (fs.existsSync(root)) walk(root)
}

const hits = []
for (const file of files) {
  const normalized = file.split(path.sep).join('/')
  if (GENERATED.has(normalized)) continue
  const lines = fs.readFileSync(file, 'utf8').split(/\r?\n/)
  lines.forEach((line, index) => {
    // 注释里提到名字不算违规（本仓库的说明性注释会讲到这段历史）
    const code = line.replace(/\/\/.*$/, '').replace(/\/\*.*?\*\//g, '')
    if (/\bLoose(Value|Array)\b/.test(code)) {
      hits.push({ file: normalized, line: index + 1, text: line.trim() })
    }
  })
}

if (hits.length > BASELINE) {
  console.error(
    `✗ LooseValue / LooseArray 出现 ${hits.length} 处，上限 ${BASELINE} 处。\n` +
      '  这个别名就是 any，会把模板类型检查关掉。请给真实类型；\n' +
      '  确实没法收窄的边界，用 `unknown` 并在使用处收窄。\n',
  )
  for (const hit of hits) {
    console.error(`  ${hit.file}:${hit.line}  ${hit.text}`)
  }
  process.exit(1)
}

if (hits.length < BASELINE) {
  console.error(
    `✗ 实际 ${hits.length} 处，比基线 ${BASELINE} 还少 —— 请把脚本里的 BASELINE 调成 ${hits.length}。`,
  )
  process.exit(1)
}

console.log(`✓ LooseValue / LooseArray: ${hits.length} 处（上限 ${BASELINE}）`)
