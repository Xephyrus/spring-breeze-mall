import fs from 'node:fs'
for (const p of [
  'backend/manager-api/src/main/java/cn/lili/controller/manager/procurement/InventoryCountManagerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/procurement/InventoryCountStoreController.java',
]) {
  let t = fs.readFileSync(p, 'utf8')
  t = t.replace(
    /return ResultUtil\.data\(\s*OperationalJudgment\.judgment\(inventoryCountService\.getById\(id\), o -> null, o -> o\.getStoreId\(\)\)\);/,
    'return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toInventoryCountVO(\n                  OperationalJudgment.judgment(\n                          inventoryCountService.getById(id), o -> null, o -> o.getStoreId())));',
  )
  fs.writeFileSync(p, t, 'utf8')
  console.log('  ✓ ' + p.split('/').pop())
}
