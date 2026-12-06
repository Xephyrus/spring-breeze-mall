import fs from 'node:fs'
const M = 'backend/framework/src/main/java/cn/lili/modules/order/convert/OrderConvertMapper.java'
let m = fs.readFileSync(M, 'utf8')
for (const imp of ['cn.lili.modules.order.order.entity.dos.OrderComplaintCommunication', 'cn.lili.modules.order.order.entity.vo.OrderComplaintCommunicationVO']) {
  if (!m.includes('import ' + imp + ';')) m = m.replace(/^import /m, 'import ' + imp + ';\nimport ')
}
fs.writeFileSync(M, m, 'utf8')
console.log('  ✓ imports')
