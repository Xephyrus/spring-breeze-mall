import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/procurement/DamageReportManagerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(
  /return ResultUtil\.data\(\s*OperationalJudgment\.judgment\(damageReportService\.getById\(id\), o -> null, o -> o\.getStoreId\(\)\)\);/,
  'return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toDamageReportVO(\n                OperationalJudgment.judgment(damageReportService.getById(id), o -> null, o -> o.getStoreId())));',
)
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ get 包装')
