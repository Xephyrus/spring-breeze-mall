import fs from 'node:fs'
const p = 'backend/im-api/src/test/java/cn/lili/controller/im/ImMessageSecurityTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.split('ResultMessage<ImMessage> result = imMessageController.get("msg-101");')
  .join('ResultMessage<ImMessageVO> result = imMessageController.get("msg-101");')
if (!t.includes('import cn.lili.modules.im.entity.vo.ImMessageVO;')) t = t.replace(/^import /m, 'import cn.lili.modules.im.entity.vo.ImMessageVO;\nimport ')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 测试类型修正')
