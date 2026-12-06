import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/CouponManagerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('public ResultMessage<IPage<MemberCoupon>> getByPage(@PathVariable String id, PageVO page) {', 'public ResultMessage<IPage<MemberCouponVO>> getByPage(@PathVariable String id, PageVO page) {')
t = t.replace('return ResultUtil.data(memberCouponService.pageByCouponId(id, page));',
  'return ResultUtil.data(memberCouponService\n                .pageByCouponId(id, page)\n                .convert(PromotionConvertMapper.INSTANCE::toMemberCouponVO));')
if (!t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) t = t.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
if (!t.includes('import cn.lili.modules.promotion.entity.vos.MemberCouponVO;')) t = t.replace(/^import /m, 'import cn.lili.modules.promotion.entity.vos.MemberCouponVO;\nimport ')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ CouponManagerController')
