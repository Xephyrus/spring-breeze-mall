import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/event/impl/StockUpdateExecute.java'
let t = fs.readFileSync(p, 'utf8')
const before = t
t = t.split('pointsGoodsService.updateById(pointsGoodsVO);').join('pointsGoodsService.updateById(PromotionConvertMapper.INSTANCE.toPointsGoods(pointsGoodsVO));')
if (before !== t && !t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ StockUpdateExecute')
