import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/procurement/DamageReportStoreController.java'
let t = fs.readFileSync(p, 'utf8')

const single = [
  ['create(@RequestBody DamageReportCreateDTO dto)', 'damageReportService.create(dto)'],
  ['submit(@PathVariable String id)', 'damageReportService.submit(id)'],
  ['approve(@PathVariable String id)', 'damageReportService.approve(id)'],
  ['reject(@PathVariable String id, @RequestParam String remark)', 'damageReportService.reject(id, remark)'],
  ['cancel(@PathVariable String id)', 'damageReportService.cancel(id)'],
  ['complete(@PathVariable String id)', 'damageReportService.complete(id)'],
]
for (const [sig, call] of single) {
  t = t.replace('public ResultMessage<DamageReport> ' + sig.split('(')[0] + '(' + sig.split('(').slice(1).join('(') + ' {',
    'public ResultMessage<DamageReportVO> ' + sig.split('(')[0] + '(' + sig.split('(').slice(1).join('(') + ' {')
  t = t.replace('return ResultUtil.data(' + call + ');', 'return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toDamageReportVO(' + call + '));')
}

t = t.replace('public ResultMessage<DamageReport> get(@PathVariable String id) {', 'public ResultMessage<DamageReportVO> get(@PathVariable String id) {')
t = t.replace(/return ResultUtil\.data\(\s*OperationalJudgment\.judgment\(damageReportService\.getById\(id\), o -> null, o -> o\.getStoreId\(\)\)\);/,
  'return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toDamageReportVO(\n                OperationalJudgment.judgment(damageReportService.getById(id), o -> null, o -> o.getStoreId())));')

t = t.replace('public ResultMessage<List<DamageReportItem>> items(@PathVariable String id) {', 'public ResultMessage<List<DamageReportItemVO>> items(@PathVariable String id) {')
t = t.replace('return ResultUtil.data(damageReportItemService.listByReportId(report.getId()));',
  'return ResultUtil.data(damageReportItemService.listByReportId(report.getId()).stream()\n                .map(ProcurementConvertMapper.INSTANCE::toDamageReportItemVO)\n                .collect(java.util.stream.Collectors.toList()));')

t = t.replace('public ResultMessage<IPage<DamageReport>> page(', 'public ResultMessage<IPage<DamageReportVO>> page(')
t = t.replace('return ResultUtil.data(damageReportService.pageByCondition(page, storeId, status, startDate, endDate));',
  'return ResultUtil.data(damageReportService\n                .pageByCondition(page, storeId, status, startDate, endDate)\n                .convert(ProcurementConvertMapper.INSTANCE::toDamageReportVO));')

for (const imp of ['cn.lili.modules.procurement.convert.ProcurementConvertMapper', 'cn.lili.modules.procurement.entity.vos.DamageReportVO', 'cn.lili.modules.procurement.entity.vos.DamageReportItemVO']) {
  if (!t.includes('import ' + imp + ';')) t = t.replace('import cn.lili.modules.procurement.entity.dto.DamageReportCreateDTO;', 'import cn.lili.modules.procurement.entity.dto.DamageReportCreateDTO;\nimport ' + imp + ';')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ seller controller')
