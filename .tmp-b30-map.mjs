import fs from 'node:fs'

// IM mapper
const im = 'backend/framework/src/main/java/cn/lili/modules/im/convert/ImConvertMapper.java'
let it = fs.readFileSync(im, 'utf8')
if (!it.includes('toImTalkVO')) {
  const lines = it.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  it = [...lines.slice(0, last),
    '    /**',
    '     * IM 会话 → 视图。',
    '     *',
    '     * @param talk 会话',
    '     * @return 会话视图',
    '     */',
    '    ImTalkVO toImTalkVO(ImTalk talk);',
    ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.im.entity.dos.ImTalk', 'cn.lili.modules.im.entity.vo.ImTalkVO']) {
    if (!it.includes('import ' + imp + ';')) it = it.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(im, it, 'utf8')
  console.log('  ✓ ImConvertMapper')
}

// Live mapper
const lv = 'backend/framework/src/main/java/cn/lili/modules/live/convert/LiveConvertMapper.java'
let lt = fs.readFileSync(lv, 'utf8')
let add = ''
for (const [vo, entity, desc] of [['LiveCouponVO', 'LiveCoupon', '直播优惠券'], ['LiveUserVO', 'LiveUser', '直播用户'], ['LiveBlockVO', 'LiveBlock', '拉黑用户']]) {
  if (!lt.includes(`to${vo}(`)) {
    add += `
    /**
     * ${desc} → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    ${vo} to${vo}(${entity} entity);
`
  }
}
if (add) {
  const lines = lt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  lt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const entity of ['LiveCoupon', 'LiveUser', 'LiveBlock']) {
    const imp = 'cn.lili.modules.live.entity.dos.' + entity
    if (!lt.includes('import ' + imp + ';')) lt = lt.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(lv, lt, 'utf8')
  console.log('  ✓ LiveConvertMapper')
}
