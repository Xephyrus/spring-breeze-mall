import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/order/ReceiptStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(
  /return ResultUtil\.data\(\s*OperationalJudgment\.judgment\(receiptService\.getById\(id\), o -> o\.getMemberId\(\), o -> o\.getStoreId\(\)\)\);/,
  'return ResultUtil.data(OrderConvertMapper.INSTANCE.toOrderReceiptDTO(\n                  OperationalJudgment.judgment(\n                          receiptService.getById(id), o -> o.getMemberId(), o -> o.getStoreId())));',
)
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ get 包装')
