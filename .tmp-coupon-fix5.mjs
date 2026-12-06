import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/CouponManagerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(/          Coupon coupon = couponService\.getById\(couponVO\.getId\(\)\);\s*\n          couponService\.updatePromotions\(PromotionConvertMapper\.INSTANCE\.toCoupon\(couponVO\)\);\s*\n          return ResultUtil\.data\(coupon\);/,
  '          couponService.updatePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO));\n          return ResultUtil.data(couponVO);')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 正则替换')
