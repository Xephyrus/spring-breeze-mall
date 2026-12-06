import fs from 'node:fs'
const p = 'backend/buyer-api/src/test/java/cn/lili/controller/distribution/DistributionBuyerControllerGetDistributionTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(`          assertThat(message.getResult()).isSameAs(pass);
          assertThat(message.getResult().getCanRebate()).isEqualTo(88.5D);`,
`          // 控制器在边界转成 VO（不再直接外泄实体），因此断言"值一致"而非"同一对象"
          assertThat(message.getResult()).isNotNull();
          assertThat(message.getResult().getId()).isEqualTo(pass.getId());
          assertThat(message.getResult().getCanRebate()).isEqualTo(88.5D);`)
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 断言改为值比较')
