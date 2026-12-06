import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/FullDiscountServiceImpl.java'
const lines = fs.readFileSync(p, 'utf8').split(/\r?\n/)
for (const start of [150, 172, 283, 406, 419]) {
  console.log('--- L' + start + ' ---')
  for (let i = start - 1; i < Math.min(lines.length, start + 9); i++) console.log(JSON.stringify(lines[i]))
}
