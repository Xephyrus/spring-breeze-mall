import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/CouponActivityManagerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('public ResultMessage<CouponActivity> addCouponActivity(', 'public ResultMessage<CouponActivityDTO> addCouponActivity(')
t = t.replace('if (couponActivityService.savePromotions(couponActivityDTO)) {',
  'if (couponActivityService.savePromotions(PromotionConvertMapper.INSTANCE.toCouponActivity(couponActivityDTO))) {')
t = t.replace('public ResultMessage<CouponActivity> updateStatus(@PathVariable String id) {', 'public ResultMessage<Object> updateStatus(@PathVariable String id) {')
if (!t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ controller')
