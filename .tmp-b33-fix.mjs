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

const GM = 'cn.lili.modules.goods.convert.GoodsConvertMapper'
const M = 'cn.lili.modules.member.convert.MemberConvertMapper'
const PG = 'cn.lili.modules.procurement.convert.ProcurementConvertMapper'
const S = 'cn.lili.modules.stock.convert.StockConvertMapper'
const SE = 'cn.lili.modules.search.convert.SearchConvertMapper'
const PM = 'cn.lili.modules.promotion.convert.PromotionConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/goods/BrandManagerController.java', [
  ['public List<Brand> getAll() {', 'public List<BrandVO> getAll() {'],
  ['return brandService.listNotDeleted();',
   'return brandService.listNotDeleted().stream()\n                .map(GoodsConvertMapper.INSTANCE::toBrandVO)\n                .collect(java.util.stream.Collectors.toList());'],
], [GM])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/member/MemberPointsHistoryManagerController.java', [
  ['public ResultMessage<IPage<MemberPointsHistory>> getByPage(PageVO page, String memberId, String memberName) {', 'public ResultMessage<IPage<MemberPointsHistoryVO>> getByPage(\n              PageVO page, String memberId, String memberName) {'],
  ['return ResultUtil.data(memberPointsHistoryService.MemberPointsHistoryList(page, memberId, memberName));',
   'return ResultUtil.data(memberPointsHistoryService\n                  .MemberPointsHistoryList(page, memberId, memberName)\n                  .convert(MemberConvertMapper.INSTANCE::toMemberPointsHistoryVO));'],
], [M, 'cn.lili.modules.member.entity.vo.MemberPointsHistoryVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/other/CustomWordsController.java', [
  ['public ResultMessage<IPage<CustomWords>> getCustomWords(', 'public ResultMessage<IPage<CustomWordsVO>> getCustomWords('],
  ['return ResultUtil.data(customWordsService.getCustomWordsByPage(words, pageVo));',
   'return ResultUtil.data(customWordsService\n                  .getCustomWordsByPage(words, pageVo)\n                  .convert(SearchConvertMapper.INSTANCE::toCustomWordsVO));'],
], [SE, 'cn.lili.modules.search.entity.vo.CustomWordsVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/other/VerificationSourceController.java', [
  ['public ResultMessage<IPage<VerificationSource>> getByPage(', 'public ResultMessage<IPage<VerificationSourceVO>> getByPage('],
  ['return ResultUtil.data(data);', 'return ResultUtil.data(data.convert(VerificationConvertMapper.INSTANCE::toVerificationSourceVO));'],
], ['cn.lili.modules.verification.convert.VerificationConvertMapper'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/wechat/WechatMPMessageManagerController.java', [
  ['public ResultMessage<IPage<WechatMPMessage>> getByPage(WechatMPMessage entity, SearchVO searchVo, PageVO page) {', 'public ResultMessage<IPage<WechatMPMessageVO>> getByPage(\n              WechatMPMessage entity, SearchVO searchVo, PageVO page) {'],
  ['return new ResultUtil<IPage<WechatMPMessage>>().setData(data);',
   'return new ResultUtil<IPage<WechatMPMessageVO>>()\n                  .setData(data.convert(WechatConvertMapper.INSTANCE::toWechatMPMessageVO));'],
], ['cn.lili.modules.wechat.convert.WechatConvertMapper'])

for (const f of [
  'backend/manager-api/src/main/java/cn/lili/controller/manager/procurement/ProcurementInboundManagerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/procurement/ProcurementInboundStoreController.java',
]) {
  patch(f, [
    ['public ResultMessage<List<ProcurementInboundItem>> items(@PathVariable String id) {', 'public ResultMessage<List<ProcurementInboundItemVO>> items(@PathVariable String id) {'],
    ['return ResultUtil.data(procurementInboundItemService.list(Wrappers.<ProcurementInboundItem>lambdaQuery()\n                  .eq(ProcurementInboundItem::getInboundId, inbound.getId())));',
     'return ResultUtil.data(procurementInboundItemService\n                  .list(Wrappers.<ProcurementInboundItem>lambdaQuery()\n                          .eq(ProcurementInboundItem::getInboundId, inbound.getId()))\n                  .stream()\n                  .map(ProcurementConvertMapper.INSTANCE::toProcurementInboundItemVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ], [PG, 'cn.lili.modules.procurement.entity.vos.ProcurementInboundItemVO'])
}

for (const f of [
  'backend/manager-api/src/main/java/cn/lili/controller/manager/procurement/ProcurementOrderManagerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/procurement/ProcurementOrderStoreController.java',
]) {
  patch(f, [
    ['public ResultMessage<IPage<ProcurementOrder>> page(ProcurementOrderSearchParams params) {', 'public ResultMessage<IPage<ProcurementOrderVO>> page(ProcurementOrderSearchParams params) {'],
    ['return ResultUtil.data(procurementOrderService.page(params));',
     'return ResultUtil.data(procurementOrderService\n                  .page(params)\n                  .convert(ProcurementConvertMapper.INSTANCE::toProcurementOrderVO));'],
  ], [PG, 'cn.lili.modules.procurement.entity.vos.ProcurementOrderVO'])
}

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/procurement/StockReasonStoreController.java', [
  ['public ResultMessage<IPage<StockReason>> page(String reason, String category, PageVO pageVO) {', 'public ResultMessage<IPage<StockReasonVO>> page(String reason, String category, PageVO pageVO) {'],
  ['return ResultUtil.data(stockReasonService.page(reason, category, page));',
   'return ResultUtil.data(stockReasonService\n                  .page(reason, category, page)\n                  .convert(ProcurementConvertMapper.INSTANCE::toStockReasonVO));'],
], [PG, 'cn.lili.modules.procurement.entity.vos.StockReasonVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/PointsGoodsManagerController.java', [
  ['public ResultMessage<IPage<PointsGoods>> getPointsGoodsPage(PointsGoodsSearchParams searchParams, PageVO page) {', 'public ResultMessage<IPage<PointsGoodsVO>> getPointsGoodsPage(\n              PointsGoodsSearchParams searchParams, PageVO page) {'],
  ['return ResultUtil.data(pointsGoodsByPage);', 'return ResultUtil.data(pointsGoodsByPage.convert(PromotionConvertMapper.INSTANCE::toPointsGoodsVO));'],
], [PM, 'cn.lili.modules.promotion.entity.vos.PointsGoodsVO'])

patch('backend/seller-api/src/main/java/cn/lili/controller/seller/goods/PointsGoodsStoreController.java', [], [])
patch('backend/buyer-api/src/main/java/cn/lili/controller/promotion/PointsGoodsBuyerController.java', [
  ['public ResultMessage<IPage<PointsGoods>> getPointsGoodsPage(PointsGoodsSearchParams searchParams, PageVO page) {', 'public ResultMessage<IPage<PointsGoodsVO>> getPointsGoodsPage(\n              PointsGoodsSearchParams searchParams, PageVO page) {'],
  ['return ResultUtil.data(pointsGoodsByPage);', 'return ResultUtil.data(pointsGoodsByPage.convert(PromotionConvertMapper.INSTANCE::toPointsGoodsVO));'],
], [PM, 'cn.lili.modules.promotion.entity.vos.PointsGoodsVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/permission/ClerkStoreController.java', [
  ['public ResultMessage<Clerk> edit(@PathVariable String id, @Valid ClerkEditDTO clerkEditDTO) {', 'public ResultMessage<ClerkVO> edit(@PathVariable String id, @Valid ClerkEditDTO clerkEditDTO) {'],
  ['return ResultUtil.data(clerkService.updateClerk(clerkEditDTO));',
   'return ResultUtil.data(MemberConvertMapper.INSTANCE.toClerkVO(clerkService.updateClerk(clerkEditDTO)));'],
], [M, 'cn.lili.modules.member.entity.vo.ClerkVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/permission/StoreDepartmentRoleController.java', [
  ['public ResultMessage<List<StoreDepartmentRole>> get(@PathVariable String departmentId) {', 'public ResultMessage<List<DepartmentRoleVO>> get(@PathVariable String departmentId) {'],
  ['return ResultUtil.data(storeDepartmentRoleService.listByDepartmentId(departmentId));',
   'return ResultUtil.data(storeDepartmentRoleService.listByDepartmentId(departmentId).stream()\n                  .map(PermissionConvertMapper.INSTANCE::toDepartmentRoleVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
], ['cn.lili.modules.permission.convert.PermissionConvertMapper', 'cn.lili.modules.permission.entity.vo.DepartmentRoleVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/stock/StockOutboundStoreController.java', [
  ['public ResultMessage<IPage<StockOutbound>> page(StockOutboundSearchParams params) {', 'public ResultMessage<IPage<StockOutboundVO>> page(StockOutboundSearchParams params) {'],
  ['return ResultUtil.data(stockOutboundService.page(params));',
   'return ResultUtil.data(stockOutboundService\n                  .page(params)\n                  .convert(StockConvertMapper.INSTANCE::toStockOutboundVO));'],
], [S, 'cn.lili.modules.stock.entity.vos.StockOutboundVO'])
