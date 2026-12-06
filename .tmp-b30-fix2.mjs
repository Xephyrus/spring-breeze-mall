import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/im/convert/ImConvertMapper.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(`      /**
       * IM 会话 → 视图。
       *
       * @param talk 会话
       * @return 会话视图
       */
      ImTalkVO toImTalkVO(ImTalk talk);
`, '')
t = t.replace('import cn.lili.modules.im.entity.vo.ImTalkVO;\n', '')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 移除 toImTalkVO（残留）')
