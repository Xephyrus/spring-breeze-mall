import fs from 'node:fs'
const p = 'backend/manager-api/src/test/java/cn/lili/test/promotion/CouponTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('Assertions.assertNotNull(couponService.savePromotions(couponVO));',
  'Assertions.assertNotNull(couponService.savePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO)));')
t = t.replace('Assertions.assertTrue(couponService.updatePromotions(couponVO));',
  'Assertions.assertTrue(couponService.updatePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO)));')
if (!t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ CouponTest 转换')
