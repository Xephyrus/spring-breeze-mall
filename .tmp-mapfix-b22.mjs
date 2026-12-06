import fs from 'node:fs'
const fixes = [
  ['backend/framework/src/main/java/cn/lili/modules/store/convert/StoreConvertMapper.java',
    'import cn.lili.modules.store.entity.dos.StoreFlow;', 'import cn.lili.modules.order.order.entity.dos.StoreFlow;'],
  ['backend/framework/src/main/java/cn/lili/modules/system/convert/SystemConvertMapper.java',
    'import cn.lili.modules.system.entity.dos.StoreLogistics;', 'import cn.lili.modules.store.entity.dos.StoreLogistics;'],
  ['backend/framework/src/main/java/cn/lili/modules/procurement/convert/ProcurementConvertMapper.java',
    'import cn.lili.modules.procurement.entity.vos.StockReasonVO;', 'import cn.lili.modules.procurement.entity.vos.StockReasonVO;\nimport cn.lili.modules.procurement.entity.dos.StockReason;'],
]
for (const [file, from, to] of fixes) {
  let t = fs.readFileSync(file, 'utf8')
  if (t.includes(from)) { t = t.replace(from, to); fs.writeFileSync(file, t, 'utf8'); console.log('  ✓ ' + file.split('/').pop()) }
  else console.log('  ! 未匹配 ' + file.split('/').pop())
}
