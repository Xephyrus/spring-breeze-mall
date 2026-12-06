import fs from 'node:fs'

function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = []
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss.push(from.slice(0, 50)); continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss.length ? '（未匹配：' + miss.join(' | ') + '）' : ''))
}

const PM = 'cn.lili.modules.promotion.convert.PromotionConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/CouponManagerController.java', [
  ['couponService.savePromotions(couponVO);', 'couponService.savePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO));'],
  ['public ResultMessage<Coupon> updateCoupon(@RequestBody CouponVO couponVO) {', 'public ResultMessage<CouponVO> updateCoupon(@RequestBody CouponVO couponVO) {'],
  ['couponService.updatePromotions(couponVO);', 'couponService.updatePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO));'],
], [PM])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/CouponStoreController.java', [
  ['public ResultMessage<Coupon> updateCoupon(@RequestBody CouponVO couponVO) {', 'public ResultMessage<CouponVO> updateCoupon(@RequestBody CouponVO couponVO) {'],
  ['if (couponService.savePromotions(couponVO)) {', 'if (couponService.savePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO))) {'],
  ['if (couponService.updatePromotions(couponVO)) {', 'if (couponService.updatePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO))) {'],
], [PM])
