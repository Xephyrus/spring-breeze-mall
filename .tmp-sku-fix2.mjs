import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/goods/GoodsStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(
  /IPage<GoodsSku> goodsSkuPage = goodsSkuService\.getGoodsSkuByPage\(goodsSearchParams\);\s*\n\s*return ResultUtil\.data\(goodsSkuPage\);/,
  'IPage<GoodsSku> goodsSkuPage = goodsSkuService.getGoodsSkuByPage(goodsSearchParams);\n          return ResultUtil.data(goodsSkuPage.convert(GoodsConvertMapper.INSTANCE::toGoodsSkuVO));',
)
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 告警库存分页转换')
