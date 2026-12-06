import fs from 'node:fs'
const p = 'backend/buyer-api/src/test/java/cn/lili/controller/order/SecurityAccessControlTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('ResultMessage<Receipt> result = receiptBuyerController.getDetail("receipt-1");',
  'ResultMessage<cn.lili.modules.order.order.entity.dto.OrderReceiptDTO> result =\n                  receiptBuyerController.getDetail("receipt-1");')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 测试类型修正')
