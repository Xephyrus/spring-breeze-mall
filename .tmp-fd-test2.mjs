import fs from 'node:fs'
const p = 'backend/manager-api/src/test/java/cn/lili/test/promotion/FullDiscountTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('Assertions.assertTrue(fullDiscountService.savePromotions(fullDiscountVO));',
  'Assertions.assertTrue(fullDiscountService.savePromotions(\n                  PromotionConvertMapper.INSTANCE.toFullDiscount(fullDiscountVO)));')
t = t.replace('Assertions.assertTrue(fullDiscountService.updatePromotions(fullDiscountVO));',
  'Assertions.assertTrue(fullDiscountService.updatePromotions(\n                  PromotionConvertMapper.INSTANCE.toFullDiscount(fullDiscountVO)));')
if (!t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 测试转换')
