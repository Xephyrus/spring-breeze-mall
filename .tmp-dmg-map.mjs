import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/procurement/convert/ProcurementConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toDamageReportVO')) {
  const add = `
    /**
     * 报损单实体 → 视图。
     *
     * @param entity 报损单
     * @return 报损单视图
     */
    DamageReportVO toDamageReportVO(DamageReport entity);

    /**
     * 报损单明细实体 → 视图。
     *
     * @param entity 明细
     * @return 明细视图
     */
    DamageReportItemVO toDamageReportItemVO(DamageReportItem entity);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.procurement.entity.vos.DamageReportVO', 'cn.lili.modules.procurement.entity.vos.DamageReportItemVO']) {
    if (!mt.includes('import ' + imp + ';')) mt = mt.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}
