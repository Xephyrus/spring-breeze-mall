import fs from 'node:fs'

function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = []
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss.push(from.slice(0, 45)); continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss.length ? '（未匹配：' + miss.join(' | ') + '）' : ''))
}

const P = 'cn.lili.modules.procurement.convert.ProcurementConvertMapper'
const SRVO = 'cn.lili.modules.procurement.entity.vos.StockReasonVO'
const S = 'cn.lili.modules.store.convert.StoreConvertMapper'
const SFVO = 'cn.lili.modules.store.entity.vos.StoreFlowVO'
const SYS = 'cn.lili.modules.system.convert.SystemConvertMapper'
const SLVO = 'cn.lili.modules.system.entity.vo.StoreLogisticsDetailVO'
const M = 'cn.lili.modules.member.convert.MemberConvertMapper'
const SDVO = 'cn.lili.modules.member.entity.vo.StoreDepartmentVO'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/procurement/StockReasonManagerController.java', [
  ['public ResultMessage<IPage<StockReason>> page(', 'public ResultMessage<IPage<StockReasonVO>> page('],
  ['return ResultUtil.data(stockReasonService.page(reason, category, pageVO));',
   'return ResultUtil.data(stockReasonService\n                  .page(reason, category, pageVO)\n                  .convert(ProcurementConvertMapper.INSTANCE::toStockReasonVO));'],
  ['public ResultMessage<StockReason> add(@RequestBody StockReason stockReason) {', 'public ResultMessage<StockReasonVO> add(@RequestBody StockReason stockReason) {'],
  ['return ResultUtil.data(stockReason);', 'return ResultUtil.data(ProcurementConvertMapper.INSTANCE.toStockReasonVO(stockReason));'],
], [P, SRVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/store/BillManagerController.java', [
  ['public ResultMessage<IPage<StoreFlow>> getStoreFlow(@PathVariable String id, String flowType, PageVO pageVO) {', 'public ResultMessage<IPage<StoreFlowVO>> getStoreFlow(\n              @PathVariable String id, String flowType, PageVO pageVO) {'],
  ['return ResultUtil.data(storeFlowService.getStoreFlow(id, flowType, pageVO));',
   'return ResultUtil.data(storeFlowService\n                  .getStoreFlow(id, flowType, pageVO)\n                  .convert(StoreConvertMapper.INSTANCE::toStoreFlowVO));'],
], [S, SFVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/member/BillStoreController.java', [
  ['public ResultMessage<IPage<StoreFlow>> getStoreFlow(@PathVariable String id, String flowType, PageVO pageVO) {', 'public ResultMessage<IPage<StoreFlowVO>> getStoreFlow(\n              @PathVariable String id, String flowType, PageVO pageVO) {'],
  ['return ResultUtil.data(storeFlowService.getStoreFlow(id, flowType, pageVO));',
   'return ResultUtil.data(storeFlowService\n                  .getStoreFlow(id, flowType, pageVO)\n                  .convert(StoreConvertMapper.INSTANCE::toStoreFlowVO));'],
  ['public ResultMessage<IPage<StoreFlow>> getDistributionFlow(@PathVariable String id, PageVO pageVO) {', 'public ResultMessage<IPage<StoreFlowVO>> getDistributionFlow(@PathVariable String id, PageVO pageVO) {'],
  ['return ResultUtil.data(storeFlowService.getDistributionFlow(id, pageVO));',
   'return ResultUtil.data(storeFlowService\n                  .getDistributionFlow(id, pageVO)\n                  .convert(StoreConvertMapper.INSTANCE::toStoreFlowVO));'],
], [S, SFVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/other/LogisticsStoreController.java', [
  ['public ResultMessage<StoreLogistics> checked(', 'public ResultMessage<StoreLogisticsDetailVO> checked('],
  ['return ResultUtil.data(storeLogisticsService.add(logisticsId, storeId, storeLogisticsCustomerDTO));',
   'return ResultUtil.data(SystemConvertMapper.INSTANCE.toStoreLogisticsDetailVO(\n                  storeLogisticsService.add(logisticsId, storeId, storeLogisticsCustomerDTO)));'],
  ['public ResultMessage<StoreLogistics> updateStoreLogistics(', 'public ResultMessage<StoreLogisticsDetailVO> updateStoreLogistics('],
  ['return ResultUtil.data(storeLogisticsService.update(logisticsId, storeId, storeLogisticsCustomerDTO));',
   'return ResultUtil.data(SystemConvertMapper.INSTANCE.toStoreLogisticsDetailVO(\n                  storeLogisticsService.update(logisticsId, storeId, storeLogisticsCustomerDTO)));'],
  ['public ResultMessage<StoreLogistics> getStoreLogistics(@PathVariable String logisticsId) {', 'public ResultMessage<StoreLogisticsDetailVO> getStoreLogistics(@PathVariable String logisticsId) {'],
  ['return ResultUtil.data(storeLogisticsService.getStoreLogisticsInfo(logisticsId));',
   'return ResultUtil.data(SystemConvertMapper.INSTANCE.toStoreLogisticsDetailVO(\n                  storeLogisticsService.getStoreLogisticsInfo(logisticsId)));'],
], [SYS, SLVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/permission/StoreDepartmentController.java', [
  ['public ResultMessage<StoreDepartment> get(@PathVariable String id) {', 'public ResultMessage<StoreDepartmentVO> get(@PathVariable String id) {'],
  ['public ResultMessage<StoreDepartment> save(@Validated StoreDepartment storeDepartment) {', 'public ResultMessage<StoreDepartmentVO> save(@Validated StoreDepartment storeDepartment) {'],
  ['public ResultMessage<StoreDepartment> update(@PathVariable String id, StoreDepartment storeDepartment) {', 'public ResultMessage<StoreDepartmentVO> update(@PathVariable String id, StoreDepartment storeDepartment) {'],
  ['return ResultUtil.data(storeDepartment);', 'return ResultUtil.data(MemberConvertMapper.INSTANCE.toStoreDepartmentVO(storeDepartment));'],
], [M, SDVO])
