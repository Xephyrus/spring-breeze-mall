import fs from 'node:fs'

const file = 'apps/seller/src/types/vue-augment.d.ts'

// 一次移除一个「组件自己 emit 的事件」，移除后立刻由外部 typecheck 验证
const name = process.argv[2]
if (!name) {
  console.error('  用法: node tmp-b3b2.mjs <eventProp>')
  process.exit(1)
}

let text = fs.readFileSync(file, 'utf8')
const from = `    ${name}?: (...args: LooseArray) => any;\n`
if (!text.includes(from)) {
  console.error(`  ✗ 未找到 ${name}`)
  process.exit(1)
}
text = text.replace(from, '')
fs.writeFileSync(file, text, 'utf8')
console.log(`  已移除 ${name}`)
