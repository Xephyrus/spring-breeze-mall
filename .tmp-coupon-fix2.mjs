import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/CouponServiceImpl.java'
let t = fs.readFileSync(p, 'utf8')
// 1) cast 与两个私有方法签名改实体
t = t.replace('this.checkCouponScope((CouponVO) coupon);', 'this.checkCouponScope(coupon);')
t = t.replace('private void checkCouponScope(CouponVO coupon) {', 'private void checkCouponScope(Coupon coupon) {')
t = t.replace('private void checkCouponPortionGoods(CouponVO coupon) {', 'private void checkCouponPortionGoods(Coupon coupon) {')
// 2) instanceof 块
t = t.replace(/&& promotions instanceof CouponVO\) \{\s*\n\s*CouponVO couponVO = \(CouponVO\) promotions;\s*\n(\s*)this\.promotionGoodsService\.deletePromotionGoods\(Collections\.singletonList\(promotions\.getId\(\)\)\);\s*\n\s*List<PromotionGoods> promotionGoodsList = PromotionTools\.promotionGoodsInit\(\s*\n\s*couponVO\.getPromotionGoodsList\(\), couponVO, this\.getPromotionType\(\)\);/,
  '&& promotions.getPromotionGoodsList() != null) {\n$1this.promotionGoodsService.deletePromotionGoods(Collections.singletonList(promotions.getId()));\n$1List<PromotionGoods> promotionGoodsList = PromotionTools.promotionGoodsInit(\n$1        promotions.getPromotionGoodsList(), promotions, this.getPromotionType());')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ CouponServiceImpl 修正')
