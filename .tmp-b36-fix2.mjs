import fs from 'node:fs'
for (const f of [
  'backend/manager-api/src/main/java/cn/lili/controller/manager/order/OrderComplaintManagerController.java',
  'backend/buyer-api/src/main/java/cn/lili/controller/order/OrderComplaintBuyerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/order/OrderComplaintStoreController.java',
]) {
  let t = fs.readFileSync(f, 'utf8')
  const before = t
  t = t.replace(/return ResultUtil\.data\(orderComplaintService\.getOrderComplainByPage\(searchParams, pageVO\)\);/,
    'return ResultUtil.data(orderComplaintService\n                .getOrderComplainByPage(searchParams, pageVO)\n                .convert(OrderComplaintVO::new));')
  if (before !== t) { fs.writeFileSync(f, t, 'utf8'); console.log('  ✓ ' + f.split('/').pop()) } else { console.log('  ! ' + f.split('/').pop()) }
}
