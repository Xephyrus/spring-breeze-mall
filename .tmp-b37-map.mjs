import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/distribution/convert/DistributionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
const methods = [
  ['DistributionBankCardVO', 'DistributionBankCard', '银行卡'],
  ['DistributionGradeVO', 'DistributionGrade', '等级'],
  ['DistributionImportBatchVO', 'DistributionImportBatch', '导入批次'],
  ['DistributionImportItemVO', 'DistributionImportItem', '导入明细'],
  ['DistributionRecruitApplicationVO', 'DistributionRecruitApplication', '招募申请'],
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
    const imp = 'cn.lili.modules.distribution.entity.dos.' + entity
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper 方法补全')
}
