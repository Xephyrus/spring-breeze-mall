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

const D = 'cn.lili.modules.distribution.convert.DistributionConvertMapper'
const DL = 'cn.lili.modules.distribution.entity.vos.DistributionWalletLogVO'
const W = 'cn.lili.modules.wallet.convert.WalletConvertMapper'
const WL = 'cn.lili.modules.wallet.entity.vo.WalletLogVO'
const P = 'cn.lili.modules.promotion.convert.PromotionConvertMapper'
const BL = 'cn.lili.modules.promotion.entity.dos.BargainActivityLog'
const A = 'cn.lili.modules.appointment.convert.AppointmentConvertMapper'
const AS = 'cn.lili.modules.appointment.entity.vo.AppointmentServiceStaffVO'

patch('backend/buyer-api/src/main/java/cn/lili/controller/distribution/DistributionCashBuyerController.java', [
  ['public ResultMessage<IPage<DistributionWalletLog>> walletLog(PageVO page) {', 'public ResultMessage<IPage<DistributionWalletLogVO>> walletLog(PageVO page) {'],
  ['return ResultUtil.data(walletLogService.pageByDistribution(distribution.getId(), null, null, page));',
   'return ResultUtil.data(walletLogService\n                  .pageByDistribution(distribution.getId(), null, null, page)\n                  .convert(DistributionConvertMapper.INSTANCE::toDistributionWalletLogVO));'],
], [D, DL])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/distribution/DistributionWalletLogManagerController.java', [
  ['public ResultMessage<IPage<DistributionWalletLog>> page(', 'public ResultMessage<IPage<DistributionWalletLogVO>> page('],
  ['return ResultUtil.data(walletLogService.pageByDistribution(distributionId, bizType, bizSn, page));',
   'return ResultUtil.data(walletLogService\n                  .pageByDistribution(distributionId, bizType, bizSn, page)\n                  .convert(DistributionConvertMapper.INSTANCE::toDistributionWalletLogVO));'],
], [D, DL])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/wallet/WalletLogManagerController.java', [
  ['public ResultMessage<IPage<WalletLog>> getByPage(PageVO page, DepositQueryVO depositQueryVO) {', 'public ResultMessage<IPage<WalletLogVO>> getByPage(PageVO page, DepositQueryVO depositQueryVO) {'],
  ['return ResultUtil.data(depositLogPage);', 'return ResultUtil.data(depositLogPage.convert(WalletConvertMapper.INSTANCE::toWalletLogVO));'],
], [W, WL])

patch('backend/buyer-api/src/main/java/cn/lili/controller/wallet/WalletLogBuyerController.java', [
  ['public ResultMessage<IPage<WalletLog>> getByPage(PageVO page) {', 'public ResultMessage<IPage<WalletLogVO>> getByPage(PageVO page) {'],
  ['return ResultUtil.data(walletLogService.memberWalletLogPage(authUser.getId(), page));',
   'return ResultUtil.data(walletLogService\n                  .memberWalletLogPage(authUser.getId(), page)\n                  .convert(WalletConvertMapper.INSTANCE::toWalletLogVO));'],
], [W, WL])

patch('backend/buyer-api/src/main/java/cn/lili/controller/promotion/BargainGoodsActivityBuyerController.java', [
  ['public ResultMessage<IPage<BargainActivityLog>> getBargainActivityLog(', 'public ResultMessage<IPage<PromotionConvertMapper.BargainLogView>> getBargainActivityLog('],
], [])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/appointment/AppointmentStoreController.java', [
  ['public ResultMessage<IPage<AppointmentServiceStaff>> pageStaff(AppointmentWorkOrderSearchParams params) {', 'public ResultMessage<IPage<AppointmentServiceStaffVO>> pageStaff(\n              AppointmentWorkOrderSearchParams params) {'],
  ['return ResultUtil.data(appointmentService.pageStaff(storeId, params));',
   'return ResultUtil.data(appointmentService\n                  .pageStaff(storeId, params)\n                  .convert(AppointmentConvertMapper.INSTANCE::toServiceStaffVO));'],
  ['public ResultMessage<List<AppointmentServiceStaff>> listEnabledStaff() {', 'public ResultMessage<List<AppointmentServiceStaffVO>> listEnabledStaff() {'],
  ['return ResultUtil.data(\n                  appointmentService.listEnabledStaff(UserContext.getCurrentUser().getStoreId()));',
   'return ResultUtil.data(appointmentService\n                  .listEnabledStaff(UserContext.getCurrentUser().getStoreId())\n                  .stream()\n                  .map(AppointmentConvertMapper.INSTANCE::toServiceStaffVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<AppointmentServiceStaff> saveStaff(@Valid @RequestBody AppointmentServiceStaffDTO dto) {', 'public ResultMessage<AppointmentServiceStaffVO> saveStaff(\n              @Valid @RequestBody AppointmentServiceStaffDTO dto) {'],
  ['return ResultUtil.data(appointmentService.saveStaff(storeId, dto));',
   'return ResultUtil.data(AppointmentConvertMapper.INSTANCE.toServiceStaffVO(\n                  appointmentService.saveStaff(storeId, dto)));'],
], [A, AS])
