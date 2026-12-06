import fs from 'node:fs'
const fixes = [
  ['backend/manager-api/src/main/java/cn/lili/controller/seller/distribution/DistributionOrderStoreController.java',
    'IPage<DistributionOrder> distributionOrderPage =',
    'IPage<DistributionOrder> distributionOrderPage ='],
]
// DistributionOrderStore: 转换分页
let p1 = 'backend/manager-api/src/main/java/cn/lili/controller/seller/distribution/DistributionOrderStoreController.java'
let t1 = fs.readFileSync(p1, 'utf8')
t1 = t1.replace(/IPage<DistributionOrder> distributionOrderPage =\s*\n\s*distributionOrderService\.getDistributionOrderPage\(distributionOrderSearchParams\);\s*\n\s*return ResultUtil\.data\(distributionOrderPage\);/,
  'IPage<DistributionOrder> distributionOrderPage =\n                  distributionOrderService.getDistributionOrderPage(distributionOrderSearchParams);\n          return ResultUtil.data(distributionOrderPage.convert(\n                  DistributionConvertMapper.INSTANCE::toDistributionOrderVO));')
fs.writeFileSync(p1, t1, 'utf8')
console.log('  ✓ DistributionOrderStore')

let p2 = 'backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/SeckillStoreController.java'
let t2 = fs.readFileSync(p2, 'utf8')
t2 = t2.replace('IPage<Seckill> seckillPage = seckillService.pageFindAll(queryParam, pageVo);\n          return ResultUtil.data(seckillPage);',
  'IPage<Seckill> seckillPage = seckillService.pageFindAll(queryParam, pageVo);\n          return ResultUtil.data(seckillPage.convert(PromotionConvertMapper.INSTANCE::toSeckillVO));')
fs.writeFileSync(p2, t2, 'utf8')
console.log('  ✓ SeckillStore')
