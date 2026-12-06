import fs from 'node:fs'

function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = []
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss.push(from.slice(0, 45)); continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss.length ? '（未匹配：' + miss.join(' | ') + '）' : ''))
}

const M = 'cn.lili.modules.member.convert.MemberConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/member/MemberBenefitManagerController.java', [], [])
patch('backend/manager-api/src/main/java/cn/lili/controller/manager/member/MemberGroupManagerController.java', [], [])
