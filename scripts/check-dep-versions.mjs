// 校验：出现在 catalog 里的包，各应用必须写 `catalog:`，不能写死版本
//
// 为什么：写死版本会让同一个包装两份（踩过：buyer 的 element-plus ^2.14.1
// 与其余应用的 2.14.8 并存，白占 83.7 MB），而且升级时四处漏改。
//
// 规则：
//  1. pnpm-workspace.yaml 的 catalog 是唯一版本源；
//  2. 依赖名出现在 catalog 里 → 各应用 package.json 必须写 "catalog:"；
//  3. 同一个包在多个应用出现（非 catalog）→ 报「疑似版本漂移」，提示收进 catalog。
import fs from 'node:fs'
import path from 'node:path'

const ROOT = process.cwd()
const APPS = ['manager', 'seller', 'im', 'buyer', 'uniapp']

// ---------- 解析 catalog ----------
const yml = fs.readFileSync(path.join(ROOT, 'pnpm-workspace.yaml'), 'utf8')
const catBlock = yml.split('catalog:')[1]?.split('overrides:')[0]
if (!catBlock) {
  console.error('无法解析 pnpm-workspace.yaml 的 catalog 段')
  process.exit(1)
}
const catalog = new Map()
for (const m of catBlock.matchAll(/^\s{2}'?([@\w./-]+)'?:\s*(\S+)/gm)) {
  catalog.set(m[1], m[2])
}

// ---------- 收集各应用声明 ----------
const problems = []
const seen = new Map() // 包名 -> [{app, spec}]

for (const app of APPS) {
  const p = path.join(ROOT, 'apps', app, 'package.json')
  if (!fs.existsSync(p)) continue
  const pkg = JSON.parse(fs.readFileSync(p, 'utf8'))
  for (const field of ['dependencies', 'devDependencies']) {
    for (const [name, spec] of Object.entries(pkg[field] || {})) {
      if (!seen.has(name)) seen.set(name, [])
      seen.get(name).push({ app, spec, field })
      if (catalog.has(name) && spec !== 'catalog:') {
        problems.push(
          `${app}/${name}: 写死为 "${spec}"，应改为 "catalog:"（catalog 里是 ${catalog.get(name)}）`
        )
      }
    }
  }
}

// ---------- 多端重复但未收进 catalog ----------
for (const [name, list] of seen) {
  if (list.length < 2) continue
  if (catalog.has(name)) continue
  if (name.startsWith('@spring-breeze/')) continue
  const specs = [...new Set(list.map((x) => x.spec))]
  if (specs.length > 1) {
    problems.push(
      `${name}: 多端版本不一致（${list.map((x) => `${x.app}=${x.spec}`).join(', ')}），建议收进 catalog`
    )
  }
}

if (problems.length) {
  console.log(`依赖版本不一致 ${problems.length} 处：`)
  for (const p of problems) console.log(`  - ${p}`)
  console.log('\n修法：把版本写进 pnpm-workspace.yaml 的 catalog，各应用改成 "catalog:"，再 pnpm install')
  process.exit(1)
}
console.log(`OK：catalog 里的 ${catalog.size} 个共享包在各应用均为 catalog:，无版本漂移`)
