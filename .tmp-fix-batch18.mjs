import fs from 'node:fs'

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

const W = 'cn.lili.modules.wechat.convert.WechatConvertMapper'
const WVO = 'cn.lili.modules.wechat.entity.vo.WechatMPMessageVO'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/wechat/WechatMPMessageManagerController.java', [
  ['public ResultMessage<WechatMPMessage> get(', 'public ResultMessage<WechatMPMessageVO> get('],
  ['public ResultMessage<IPage<WechatMPMessage>> getByPage(WechatMPMessage wechatMPMessage,\n                                                         SearchVO searchVO, PageVO page) {',
   'public ResultMessage<IPage<WechatMPMessageVO>> getByPage(WechatMPMessage wechatMPMessage,\n                                                             SearchVO searchVO, PageVO page) {'],
  ['public ResultMessage<WechatMPMessage> save(', 'public ResultMessage<WechatMPMessageVO> save('],
  ['public ResultMessage<WechatMPMessage> update(', 'public ResultMessage<WechatMPMessageVO> update('],
  ['return ResultUtil.data(wechatMPMessage);', 'return ResultUtil.data(WechatConvertMapper.INSTANCE.toWechatMPMessageVO(wechatMPMessage));'],
], [W, WVO])

const V = 'cn.lili.modules.verification.convert.VerificationConvertMapper'
const VVO = 'cn.lili.modules.verification.entity.vo.VerificationSourceVO'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/other/VerificationSourceController.java', [
  ['public ResultMessage<VerificationSource> get(', 'public ResultMessage<VerificationSourceVO> get('],
  ['public ResultMessage<IPage<VerificationSource>> getByPage(VerificationSource verificationSource,\n                                                            SearchVO searchVO, PageVO page) {',
   'public ResultMessage<IPage<VerificationSourceVO>> getByPage(VerificationSource verificationSource,\n                                                                SearchVO searchVO, PageVO page) {'],
  ['public ResultMessage<VerificationSource> save(', 'public ResultMessage<VerificationSourceVO> save('],
  ['public ResultMessage<VerificationSource> update(', 'public ResultMessage<VerificationSourceVO> update('],
], [V, VVO])

const D = 'cn.lili.modules.distribution.convert.DistributionConvertMapper'
const DVO = 'cn.lili.modules.distribution.entity.vos.DistributionCashVO'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/distribution/DistributionCashManagerController.java', [
  ['public ResultMessage<DistributionCash> get(', 'public ResultMessage<DistributionCashVO> get('],
  ['return ResultUtil.data(distributorCashService.getById(id));',
   'return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionCashVO(\n                  distributorCashService.getById(id)));'],
  ['public ResultMessage<IPage<DistributionCash>> getByPage(DistributionCashSearchParams distributionCashSearchParams) {', 'public ResultMessage<IPage<DistributionCashVO>> getByPage(DistributionCashSearchParams distributionCashSearchParams) {'],
  ['return ResultUtil.data(distributorCashService.getDistributionCash(distributionCashSearchParams));',
   'return ResultUtil.data(distributorCashService\n                  .getDistributionCash(distributionCashSearchParams)\n                  .convert(DistributionConvertMapper.INSTANCE::toDistributionCashVO));'],
  ['public ResultMessage<DistributionCash> audit(', 'public ResultMessage<DistributionCashVO> audit('],
  ['return ResultUtil.data(distributorCashService.audit(id, result));',
   'return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionCashVO(\n                  distributorCashService.audit(id, result)));'],
], [D, DVO])

patch('backend/buyer-api/src/main/java/cn/lili/controller/distribution/DistributionCashBuyerController.java', [
  ['public ResultMessage<IPage<DistributionCash>> casHistory(PageVO page) {', 'public ResultMessage<IPage<DistributionCashVO>> casHistory(PageVO page) {'],
  ['return ResultUtil.data(distributorCashService.getDistributionCash(page));',
   'return ResultUtil.data(distributorCashService\n                  .getDistributionCash(page)\n                  .convert(DistributionConvertMapper.INSTANCE::toDistributionCashVO));'],
], [D, DVO])
