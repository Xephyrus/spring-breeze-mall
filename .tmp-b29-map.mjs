import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
const methods = [
  ['MemberBenefitVO', 'MemberBenefit', '会员权益'],
  ['MemberGroupVO', 'MemberGroup', '会员分组'],
  ['MemberNoticeVO', 'MemberNotice', '会员通知'],
  ['MemberWithdrawApplyVO', 'MemberWithdrawApply', '提现申请'],
  ['MemberSignVO', 'MemberSign', '会员签到'],
  ['MemberExperienceLogVO', 'MemberExperienceLog', '经验值流水'],
  ['MemberGroupUserVO', 'MemberGroupUser', '分组成员'],
  ['MemberStatisticsDataVO', 'MemberStatisticsData', '会员统计'],
]
let add = ''
for (const [vo, entity, desc] of methods) {
  if (!t.includes(`to${vo}(`)) {
    add += `
    /**
     * ${desc}实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    ${vo} to${vo}(${entity} entity);
`
  }
}
if (add) {
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const [, entity] of methods) {
    const imp = 'cn.lili.modules.member.entity.dos.' + entity
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper 方法补全')
}
