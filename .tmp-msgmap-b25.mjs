import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/message/convert/MessageConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toMemberMessageVO')) {
  const add = `
    /**
     * 会员站内消息 → 视图。
     *
     * @param message 消息
     * @return 消息视图
     */
    MemberMessageVO toMemberMessageVO(MemberMessage message);
`
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.message.entity.dos.MemberMessage', 'cn.lili.modules.message.entity.vo.MemberMessageVO']) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ 追加 toMemberMessageVO')
}
