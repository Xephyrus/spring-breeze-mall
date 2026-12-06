import fs from 'node:fs'
import path from 'node:path'

const roots = ['backend/framework/src/main/java', 'backend/manager-api/src/main/java', 'backend/buyer-api/src/main/java', 'backend/im-api/src/main/java']
const files = []
const walk = (d) => {
  for (const e of fs.readdirSync(d, { withFileTypes: true })) {
    const f = path.join(d, e.name)
    if (e.isDirectory()) { if (e.name !== 'target') walk(f) }
    else if (e.name.endsWith('.java')) files.push(f)
  }
}
roots.forEach(walk)

const byName = new Map()
for (const f of files) {
  const text = fs.readFileSync(f, 'utf8')
  const m = text.match(/(?:public\s+)?(?:abstract\s+)?class\s+(\w+)/)
  if (m) byName.set(m[1], { file: f, text })
}

const SENSITIVE = new Set(['password', 'cardSecret', 'yzfSign', 'yzfMpSign', 'merchantEuid'])

function collectFields(cls, seen = new Set()) {
  const entry = byName.get(cls)
  if (!entry || seen.has(cls)) return []
  seen.add(cls)
  const out = []
  for (const m of entry.text.matchAll(/private\s+(?!static)([\w.<>\[\], ?]+)\s+(\w+)\s*(?:=[^;]*)?;/g)) {
    if (SENSITIVE.has(m[2])) continue
    out.push({ type: m[1].trim(), name: m[2] })
  }
  const sup = entry.text.match(/class\s+\w+(?:<[^>]*>)?\s+extends\s+([\w.]+)/)
  if (sup) out.push(...collectFields(sup[1].split('.').pop(), seen))
  return out
}

const target = process.argv[2]
const file = files.find((f) => path.basename(f) === target)
if (!file) { console.error('未找到 ' + target); process.exit(1) }
let text = fs.readFileSync(file, 'utf8')
const clsMatch = text.match(/public\s+(?:abstract\s+)?class\s+(\w+)\s+extends\s+([\w.]+)/)
if (!clsMatch) { console.error(target + ': 没有 extends'); process.exit(1) }
const entity = clsMatch[2].split('.').pop()
const braceIdx = text.indexOf('{', text.indexOf('class '))
const body = text.slice(braceIdx + 1)
const existing = new Set([...body.matchAll(/private\s+(?!static)[\w.<>\[\], ?]+\s+(\w+)\s*(?:=[^;]*)?;/g)].map((m) => m[1]))
const fields = collectFields(entity).filter((f) => !existing.has(f.name))
const code = fields.map((f) => `    private ${f.type} ${f.name};`).join('\n')
text = text.replace(/(public\s+(?:abstract\s+)?class\s+\w+)\s+extends\s+[\w.]+/, '$1 implements Serializable')
const b2 = text.indexOf('{', text.indexOf('class '))
text = text.slice(0, b2 + 1) + '\n\n' + code + '\n' + text.slice(b2 + 1)
// 去掉 super(...) 调用（父类不再是实体）
text = text.replace(/^\s*super\([^;]*\);\r?\n/gm, '')
// super() 显式调用也去掉
text = text.replace(/^\s*super\(\);\r?\n/gm, '')
const need = ['java.io.Serializable']
for (const f of fields) {
  if (/^BigDecimal$/.test(f.type)) need.push('java.math.BigDecimal')
  if (/^Date$/.test(f.type)) need.push('java.util.Date')
  if (/^List</.test(f.type)) need.push('java.util.List')
  if (/^Map</.test(f.type)) need.push('java.util.Map')
  if (/^Set</.test(f.type)) need.push('java.util.Set')
}
for (const imp of need) {
  if (!text.includes(`import ${imp};`)) text = text.replace(/^import /m, `import ${imp};\nimport `)
}
fs.writeFileSync(file, text, 'utf8')
console.log(`  ✓ ${target}（${entity}，补 ${fields.length} 字段）`)
