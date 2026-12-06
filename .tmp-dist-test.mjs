import fs from 'node:fs'
const p = 'backend/buyer-api/src/test/java/cn/lili/controller/distribution/DistributionBuyerControllerGetDistributionTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.split('ResultMessage<Distribution> message = controller.getDistribution();')
  .join('ResultMessage<cn.lili.modules.distribution.entity.vos.DistributionVO> message =\n                controller.getDistribution();')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 测试类型修正')
