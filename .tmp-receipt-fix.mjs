import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/order/convert/OrderConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toOrderReceiptDTO')) {
  const add = `
    /**
     * 发票实体 → 发票展示对象。
     *
     * @param receipt 发票实体
     * @return 发票展示对象
     */
    OrderReceiptDTO toOrderReceiptDTO(Receipt receipt);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.order.order.entity.dto.OrderReceiptDTO', 'cn.lili.modules.order.order.entity.dos.Receipt']) {
    if (!mt.includes('import ' + imp + ';')) mt = mt.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ OrderConvertMapper')
}

function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = 0
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss++; continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss ? '（未匹配 ' + miss + '）' : ''))
}

const OM = 'cn.lili.modules.order.convert.OrderConvertMapper'
const DTO = 'cn.lili.modules.order.order.entity.dto.OrderReceiptDTO'

patch('backend/buyer-api/src/main/java/cn/lili/controller/order/ReceiptBuyerController.java', [
  ['public ResultMessage<Receipt> getDetail(@PathVariable String id) {', 'public ResultMessage<OrderReceiptDTO> getDetail(@PathVariable String id) {'],
  ['return ResultUtil.data(receipt);', 'return ResultUtil.data(OrderConvertMapper.INSTANCE.toOrderReceiptDTO(receipt));'],
  ['public ResultMessage<Receipt> save(@Valid Receipt receipt) {', 'public ResultMessage<OrderReceiptDTO> save(@Valid Receipt receipt) {'],
  ['return ResultUtil.data(receiptService.saveReceipt(receipt));',
   'return ResultUtil.data(OrderConvertMapper.INSTANCE.toOrderReceiptDTO(receiptService.saveReceipt(receipt)));'],
], [OM, DTO])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/order/ReceiptStoreController.java', [
  ['public ResultMessage<Receipt> get(@PathVariable String id) {', 'public ResultMessage<OrderReceiptDTO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(\n                  OperationalJudgment.judgment(receiptService.getById(id), o -> o.getMemberId(), o -> o.getStoreId()));',
   'return ResultUtil.data(OrderConvertMapper.INSTANCE.toOrderReceiptDTO(\n                  OperationalJudgment.judgment(receiptService.getById(id), o -> o.getMemberId(), o -> o.getStoreId())));'],
  ['public ResultMessage<Receipt> invoicing(@PathVariable String id, @Valid ReceiptInvoicingDTO receiptInvoicingDTO) {', 'public ResultMessage<OrderReceiptDTO> invoicing(\n              @PathVariable String id, @Valid ReceiptInvoicingDTO receiptInvoicingDTO) {'],
  ['return ResultUtil.data(receiptService.invoicing(id, receiptInvoicingDTO));',
   'return ResultUtil.data(OrderConvertMapper.INSTANCE.toOrderReceiptDTO(\n                  receiptService.invoicing(id, receiptInvoicingDTO)));'],
  ['public ResultMessage<Receipt> getByOrderSn(@PathVariable String orderSn) {', 'public ResultMessage<OrderReceiptDTO> getByOrderSn(@PathVariable String orderSn) {'],
  ['return ResultUtil.data(receiptService.getByOrderSn(orderSn));',
   'return ResultUtil.data(OrderConvertMapper.INSTANCE.toOrderReceiptDTO(receiptService.getByOrderSn(orderSn)));'],
], [OM, DTO])
