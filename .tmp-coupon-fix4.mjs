import fs from 'node:fs'
// manager: 返回 VO（去掉中间 Coupon 变量）
let p1 = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/CouponManagerController.java'
let t1 = fs.readFileSync(p1, 'utf8')
t1 = t1.replace(`          this.setStoreInfo(couponVO);
          Coupon coupon = couponService.getById(couponVO.getId());
          couponService.updatePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO));
          return ResultUtil.data(coupon);`,
`          this.setStoreInfo(couponVO);
          couponService.updatePromotions(PromotionConvertMapper.INSTANCE.toCoupon(couponVO));
          return ResultUtil.data(couponVO);`)
fs.writeFileSync(p1, t1, 'utf8')
console.log('  ✓ manager updateCoupon')

// store: getCouponList 返回类型改 VO
let p2 = 'backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/CouponStoreController.java'
let t2 = fs.readFileSync(p2, 'utf8')
t2 = t2.replace('public ResultMessage<Coupon> getCouponList(@PathVariable String couponId) {', 'public ResultMessage<CouponVO> getCouponList(@PathVariable String couponId) {')
fs.writeFileSync(p2, t2, 'utf8')
console.log('  ✓ store getCouponList')
