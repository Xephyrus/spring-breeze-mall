import fs from 'node:fs'
const p = 'backend/buyer-api/src/test/java/cn/lili/controller/distribution/DistributionBuyerControllerGetDistributionTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('Distribution view = message.getResult();', 'cn.lili.modules.distribution.entity.vos.DistributionVO view = message.getResult();')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ view 类型修正')
