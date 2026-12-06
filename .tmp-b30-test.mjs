import fs from 'node:fs'
const p = 'backend/im-api/src/test/java/cn/lili/controller/im/ImTalkSecurityTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('ResultMessage<ImTalk> result = imTalkController.get("talk-101");',
  'ResultMessage<cn.lili.modules.im.entity.vo.ImTalkVO> result = imTalkController.get("talk-101");')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 测试类型修正')
