import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/PointsGoodsManagerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('pointsGoodsService.updatePromotions(pointsGoods);', 'pointsGoodsService.updatePromotions(PromotionConvertMapper.INSTANCE.toPointsGoods(pointsGoods));')
if (!t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ controller 转换')
