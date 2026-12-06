import fs from 'node:fs'
const p = 'backend/framework/src/test/java/cn/lili/modules/promotion/serviceimpl/CouponServiceImplBenefitTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('private CouponVO coupon(String type, double threshold) {', 'private Coupon coupon(String type, double threshold) {')
t = t.replace('        CouponVO coupon = new CouponVO();', '        Coupon coupon = new Coupon();')
t = t.replace('CouponVO direct = coupon(', 'Coupon direct = coupon(')
t = t.replace('CouponVO full = coupon(', 'Coupon full = coupon(')
t = t.replace('CouponVO discount = coupon(', 'Coupon discount = coupon(')
t = t.replace('CouponVO coupon = coupon(', 'Coupon coupon = coupon(')
if (!t.includes('import cn.lili.modules.promotion.entity.dos.Coupon;')) {
  t = t.replace('import cn.lili.modules.promotion.entity.vos.CouponVO;', 'import cn.lili.modules.promotion.entity.dos.Coupon;')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 测试改用实体')
