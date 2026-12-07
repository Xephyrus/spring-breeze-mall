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

for (const f of [
  'backend/manager-api/src/main/java/cn/lili/controller/manager/procurement/ProcurementInboundManagerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/procurement/ProcurementInboundStoreController.java',
]) {
  patch(f, [
    ['return ResultUtil.data(procurementInboundItemService.list(Wrappers.<ProcurementInboundItem>lambdaQuery()\n                .eq(ProcurementInboundItem::getInboundId, inbound.getId())));',
     'return ResultUtil.data(procurementInboundItemService\n                .list(Wrappers.<ProcurementInboundItem>lambdaQuery()\n                        .eq(ProcurementInboundItem::getInboundId, inbound.getId()))\n                .stream()\n                .map(ProcurementConvertMapper.INSTANCE::toProcurementInboundItemVO)\n                .collect(java.util.stream.Collectors.toList()));'],
  ], ['cn.lili.modules.procurement.convert.ProcurementConvertMapper'])
}

const PM = 'cn.lili.modules.promotion.convert.PromotionConvertMapper'
patch('backend/buyer-api/src/main/java/cn/lili/controller/promotion/PointsGoodsBuyerController.java', [
  ['public ResultMessage<IPage<PointsGoods>> getPointsGoodsPage(PointsGoodsSearchParams searchParams, PageVO page) {', 'public ResultMessage<IPage<PointsGoodsVO>> getPointsGoodsPage(\n              PointsGoodsSearchParams searchParams, PageVO page) {'],
  ['return ResultUtil.data(pointsGoodsByPage);', 'return ResultUtil.data(pointsGoodsByPage.convert(PromotionConvertMapper.INSTANCE::toPointsGoodsVO));'],
], [PM, 'cn.lili.modules.promotion.entity.vos.PointsGoodsVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/permission/ClerkStoreController.java', [
  ['public ResultMessage<Clerk> edit(@PathVariable String id, @Valid ClerkEditDTO clerkEditDTO) {', 'public ResultMessage<ClerkVO> edit(@PathVariable String id, @Valid ClerkEditDTO clerkEditDTO) {'],
  ['return ResultUtil.data(clerkService.updateClerk(clerkEditDTO));',
   'return ResultUtil.data(MemberConvertMapper.INSTANCE.toClerkVO(clerkService.updateClerk(clerkEditDTO)));'],
], ['cn.lili.modules.member.convert.MemberConvertMapper', 'cn.lili.modules.member.entity.vo.ClerkVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/permission/StoreDepartmentRoleController.java', [
  ['public ResultMessage<List<StoreDepartmentRole>> get(@PathVariable String departmentId) {', 'public ResultMessage<List<DepartmentRoleVO>> get(@PathVariable String departmentId) {'],
  ['return ResultUtil.data(storeDepartmentRoleService.listByDepartmentId(departmentId));',
   'return ResultUtil.data(storeDepartmentRoleService.listByDepartmentId(departmentId).stream()\n                  .map(PermissionConvertMapper.INSTANCE::toDepartmentRoleVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
], ['cn.lili.modules.permission.convert.PermissionConvertMapper', 'cn.lili.modules.permission.entity.vo.DepartmentRoleVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/stock/StockOutboundStoreController.java', [
  ['public ResultMessage<IPage<StockOutbound>> page(StockOutboundSearchParams params) {', 'public ResultMessage<IPage<StockOutboundVO>> page(StockOutboundSearchParams params) {'],
  ['return ResultUtil.data(stockOutboundService.page(params));',
   'return ResultUtil.data(stockOutboundService\n                  .page(params)\n                  .convert(StockConvertMapper.INSTANCE::toStockOutboundVO));'],
], ['cn.lili.modules.stock.convert.StockConvertMapper', 'cn.lili.modules.stock.entity.vos.StockOutboundVO'])
