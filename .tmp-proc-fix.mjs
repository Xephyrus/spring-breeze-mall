import fs from 'node:fs'

// mapper 方法
const m = 'backend/framework/src/main/java/cn/lili/modules/procurement/convert/ProcurementConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toProcurementInboundVO')) {
  const add = `
    /**
     * 采购入库单 → 视图。
     *
     * @param entity 入库单
     * @return 入库单视图
     */
    ProcurementInboundVO toProcurementInboundVO(ProcurementInbound entity);

    /**
     * 入库单明细 → 视图。
     *
     * @param entity 明细
     * @return 明细视图
     */
    ProcurementInboundItemVO toProcurementInboundItemVO(ProcurementInboundItem entity);

    /**
     * 盘点单 → 视图。
     *
     * @param entity 盘点单
     * @return 盘点单视图
     */
    InventoryCountVO toInventoryCountVO(InventoryCount entity);

    /**
     * 盘点单明细 → 视图。
     *
     * @param entity 明细
     * @return 明细视图
     */
    InventoryCountItemVO toInventoryCountItemVO(InventoryCountItem entity);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of [
    'cn.lili.modules.procurement.entity.dos.ProcurementInbound',
    'cn.lili.modules.procurement.entity.dos.ProcurementInboundItem',
    'cn.lili.modules.procurement.entity.dos.InventoryCount',
    'cn.lili.modules.procurement.entity.dos.InventoryCountItem',
    'cn.lili.modules.procurement.entity.vos.ProcurementInboundVO',
    'cn.lili.modules.procurement.entity.vos.ProcurementInboundItemVO',
    'cn.lili.modules.procurement.entity.vos.InventoryCountVO',
    'cn.lili.modules.procurement.entity.vos.InventoryCountItemVO',
  ]) {
    if (!mt.includes('import ' + imp + ';')) mt = mt.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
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

const M = 'cn.lili.modules.procurement.convert.ProcurementConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/procurement/ProcurementInboundManagerController.java', [
  ['public ResultMessage<IPage<ProcurementInbound>> page(ProcurementInboundSearchParams params) {', 'public ResultMessage<IPage<ProcurementInboundVO>> page(ProcurementInboundSearchParams params) {'],
  ['return ResultUtil.data(procurementInboundService.page(params));',
   'return ResultUtil.data(procurementInboundService.page(params).convert(ProcurementConvertMapper.INSTANCE::toProcurementInboundVO));'],
  ['public ResultMessage<ProcurementInbound> detail(@PathVariable String id) {', 'public ResultMessage<ProcurementInboundVO> detail(@PathVariable String id) {'],
  ['return ResultUtil.data(procurementInboundService.getDetail(id));',
   'return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toProcurementInboundVO(procurementInboundService.getDetail(id)));'],
], [M, 'cn.lili.modules.procurement.entity.vos.ProcurementInboundVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/procurement/ProcurementInboundStoreController.java', [
  ['public ResultMessage<ProcurementInbound> create(@RequestBody ProcurementInboundCreateDTO dto) {', 'public ResultMessage<ProcurementInboundVO> create(@RequestBody ProcurementInboundCreateDTO dto) {'],
  ['return ResultUtil.data(procurementInboundService.createInbound(dto));',
   'return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toProcurementInboundVO(\n                  procurementInboundService.createInbound(dto)));'],
  ['public ResultMessage<IPage<ProcurementInbound>> page(ProcurementInboundSearchParams params) {', 'public ResultMessage<IPage<ProcurementInboundVO>> page(ProcurementInboundSearchParams params) {'],
  ['return ResultUtil.data(procurementInboundService.page(params));',
   'return ResultUtil.data(procurementInboundService.page(params).convert(ProcurementConvertMapper.INSTANCE::toProcurementInboundVO));'],
  ['public ResultMessage<ProcurementInbound> detail(@PathVariable String id) {', 'public ResultMessage<ProcurementInboundVO> detail(@PathVariable String id) {'],
  ['return ResultUtil.data(procurementInboundService.getDetail(id));',
   'return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toProcurementInboundVO(procurementInboundService.getDetail(id)));'],
], [M, 'cn.lili.modules.procurement.entity.vos.ProcurementInboundVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/procurement/InventoryCountManagerController.java', [
  ['public ResultMessage<IPage<InventoryCount>> page(PageVO pageVO) {', 'public ResultMessage<IPage<InventoryCountVO>> page(PageVO pageVO) {'],
  ['return ResultUtil.data(inventoryCountService.page(pageVO));',
   'return ResultUtil.data(inventoryCountService.page(pageVO).convert(ProcurementConvertMapper.INSTANCE::toInventoryCountVO));'],
  ['public ResultMessage<InventoryCount> get(@PathVariable String id) {', 'public ResultMessage<InventoryCountVO> get(@PathVariable String id) {'],
], [M, 'cn.lili.modules.procurement.entity.vos.InventoryCountVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/procurement/InventoryCountStoreController.java', [
  ['public ResultMessage<InventoryCount> create() {', 'public ResultMessage<InventoryCountVO> create() {'],
  ['return ResultUtil.data(inventoryCountService.create());',
   'return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toInventoryCountVO(inventoryCountService.create()));'],
  ['public ResultMessage<IPage<InventoryCount>> page(PageVO pageVO) {', 'public ResultMessage<IPage<InventoryCountVO>> page(PageVO pageVO) {'],
  ['return ResultUtil.data(inventoryCountService.page(pageVO));',
   'return ResultUtil.data(inventoryCountService.page(pageVO).convert(ProcurementConvertMapper.INSTANCE::toInventoryCountVO));'],
  ['public ResultMessage<InventoryCount> get(@PathVariable String id) {', 'public ResultMessage<InventoryCountVO> get(@PathVariable String id) {'],
], [M, 'cn.lili.modules.procurement.entity.vos.InventoryCountVO'])
