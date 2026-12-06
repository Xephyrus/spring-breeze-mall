import fs from 'node:fs'
const p = 'backend/buyer-api/src/test/java/cn/lili/controller/distribution/DistributionBuyerControllerGetDistributionTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(/assertThat\(message\.getResult\(\)\)\.isSameAs\(pass\);/,
  '// 控制器在边界转成 VO（不再直接外泄实体），断言值一致而非同一对象\n          assertThat(message.getResult()).isNotNull();\n          assertThat(message.getResult().getId()).isEqualTo(pass.getId());')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 正则替换断言')
