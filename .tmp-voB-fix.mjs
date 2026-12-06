import fs from 'node:fs'
// mapper: VO -> entity
const M = 'backend/framework/src/main/java/cn/lili/modules/order/convert/OrderConvertMapper.java'
let m = fs.readFileSync(M, 'utf8')
if (!m.includes('toComplaintCommunication')) {
  const add = `
    /**
     * 投诉沟通视图 → 投诉沟通实体。
     *
     * @param vo 投诉沟通视图
     * @return 投诉沟通实体
     */
    OrderComplaintCommunication toComplaintCommunication(OrderComplaintCommunicationVO vo);
`
  const lines = m.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  m = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  if (!m.includes('import cn.lili.modules.order.order.entity.vo.OrderComplaintCommunicationVO;')) {
    m = m.replace(/^import /m, 'import cn.lili.modules.order.order.entity.vo.OrderComplaintCommunicationVO;\nimport ')
  }
  fs.writeFileSync(M, m, 'utf8')
  console.log('  ✓ mapper')
}
const s = 'backend/framework/src/main/java/cn/lili/modules/order/order/serviceimpl/OrderComplaintCommunicationServiceImpl.java'
let t = fs.readFileSync(s, 'utf8')
t = t.replace('return this.save(communicationVO);', 'return this.save(OrderConvertMapper.INSTANCE.toComplaintCommunication(communicationVO));')
if (!t.includes('import cn.lili.modules.order.convert.OrderConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.order.convert.OrderConvertMapper;\nimport ')
}
fs.writeFileSync(s, t, 'utf8')
console.log('  ✓ service')
