import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toMemberPointsHistoryVO(')) {
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last),
    '    /**',
    '     * 积分历史实体 → 视图。',
    '     *',
    '     * @param entity 积分历史',
    '     * @return 视图',
    '     */',
    '    MemberPointsHistoryVO toMemberPointsHistoryVO(MemberPointsHistory entity);',
    ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.member.entity.dos.MemberPointsHistory', 'cn.lili.modules.member.entity.vo.MemberPointsHistoryVO']) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ toMemberPointsHistoryVO')
}
