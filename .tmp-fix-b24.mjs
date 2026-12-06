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
const DVO = 'cn.lili.modules.distribution.entity.vos.DistributionVO'
const DOVO = 'cn.lili.modules.distribution.entity.vos.DistributionOrderVO'
const DGVO = 'cn.lili.modules.distribution.entity.vos.DistributionGoodsVO'
const P = 'cn.lili.modules.promotion.convert.PromotionConvertMapper'
const SVO = 'cn.lili.modules.promotion.entity.vos.SeckillVO'

patch('backend/buyer-api/src/main/java/cn/lili/controller/distribution/DistributionBuyerController.java', [
  ['public ResultMessage<Distribution> getDistribution() {', 'public ResultMessage<DistributionVO> getDistribution() {'],
  ['return ResultUtil.data(DistributionBuyerViewSupport.forBuyerResponse(distributionService.getDistribution()));',
   'return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionVO(\n                  DistributionBuyerViewSupport.forBuyerResponse(distributionService.getDistribution())));'],
], [D, DVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/distribution/DistributionManagerController.java', [
  ['public ResultMessage<IPage<Distribution>> getByPage(', 'public ResultMessage<IPage<DistributionVO>> getByPage('],
  ['return ResultUtil.data(distributionService.distributionPage(distributionSearchParams, page));',
   'return ResultUtil.data(distributionService\n                  .distributionPage(distributionSearchParams, page)\n                  .convert(DistributionConvertMapper.INSTANCE::toDistributionVO));'],
  ['public ResultMessage<Distribution> update(', 'public ResultMessage<DistributionVO> update('],
  ['return ResultUtil.data(distribution);', 'return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionVO(distribution));'],
], [D, DVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/distribution/DistributionOrderManagerController.java', [
  ['public ResultMessage<DistributionOrder> get(', 'public ResultMessage<DistributionOrderVO> get('],
  ['return ResultUtil.data(distributionOrderService.getById(id));',
   'return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionOrderVO(\n                  distributionOrderService.getById(id)));'],
  ['public ResultMessage<IPage<DistributionOrder>> getByPage(', 'public ResultMessage<IPage<DistributionOrderVO>> getByPage('],
  ['return ResultUtil.data(distributionOrderService.getDistributionOrderPage(distributionOrderSearchParams));',
   'return ResultUtil.data(distributionOrderService\n                  .getDistributionOrderPage(distributionOrderSearchParams)\n                  .convert(DistributionConvertMapper.INSTANCE::toDistributionOrderVO));'],
], [D, DOVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/distribution/DistributionGoodsStoreController.java', [
  ['public ResultMessage<DistributionGoods> distributionCheckGoods(', 'public ResultMessage<DistributionGoodsVO> distributionCheckGoods('],
  ['return ResultUtil.data(distributionGoodsService.checked(skuId, commission, storeId));',
   'return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionGoodsVO(\n                  distributionGoodsService.checked(skuId, commission, storeId)));'],
  ['public ResultMessage<List<DistributionGoods>> distributionBatchCheckGoods(', 'public ResultMessage<List<DistributionGoodsVO>> distributionBatchCheckGoods('],
  ['return ResultUtil.data(distributionGoodsService.batchChecked(batchDTO, storeId));',
   'return ResultUtil.data(distributionGoodsService.batchChecked(batchDTO, storeId).stream()\n                  .map(DistributionConvertMapper.INSTANCE::toDistributionGoodsVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<DistributionGoods> updateCommission(', 'public ResultMessage<DistributionGoodsVO> updateCommission('],
  ['return ResultUtil.data(distributionGoodsService.updateCommission(distributionGoods, commission));',
   'return ResultUtil.data(DistributionConvertMapper.INSTANCE.toDistributionGoodsVO(\n                  distributionGoodsService.updateCommission(distributionGoods, commission)));'],
], [D, DGVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/distribution/DistributionOrderStoreController.java', [
  ['public ResultMessage<IPage<DistributionOrder>> distributionOrder(', 'public ResultMessage<IPage<DistributionOrderVO>> distributionOrder('],
], [D, DOVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/SeckillStoreController.java', [
  ['public ResultMessage<IPage<Seckill>> getSeckillPage(SeckillSearchParams queryParam, PageVO pageVo) {', 'public ResultMessage<IPage<SeckillVO>> getSeckillPage(SeckillSearchParams queryParam, PageVO pageVo) {'],
  ['public ResultMessage<Seckill> getSeckill(@PathVariable String seckillId) {', 'public ResultMessage<SeckillVO> getSeckill(@PathVariable String seckillId) {'],
  ['return ResultUtil.data(seckillService.getById(seckillId));',
   'return ResultUtil.data(PromotionConvertMapper.INSTANCE.toSeckillVO(seckillService.getById(seckillId)));'],
], [P, SVO])
