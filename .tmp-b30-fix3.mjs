import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/im/convert/ImConvertMapper.java'
const lines = fs.readFileSync(p, 'utf8').split(/\r?\n/)
const out = []
for (let i = 0; i < lines.length; i++) {
  if (lines[i].includes('ImTalkVO toImTalkVO(ImTalk talk);')) continue
  if (lines[i].trim() === '@param talk 会话' || lines[i].includes('@param talk 会话')) continue
  out.push(lines[i])
}
fs.writeFileSync(p, out.join('\n'), 'utf8')
console.log('  ✓ 删除残留行')
