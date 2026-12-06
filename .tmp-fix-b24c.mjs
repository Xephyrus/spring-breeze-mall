import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/SeckillStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(/IPage<Seckill> seckillPage = seckillService\.pageFindAll\(queryParam, pageVo\);\s*return ResultUtil\.data\(seckillPage\);/,
  'IPage<Seckill> seckillPage = seckillService.pageFindAll(queryParam, pageVo);\n          return ResultUtil.data(seckillPage.convert(PromotionConvertMapper.INSTANCE::toSeckillVO));')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 正则替换')
