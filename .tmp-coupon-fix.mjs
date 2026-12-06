import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toMemberCouponVO(')) {
  const add = `
    /**
     * 会员优惠券实体 → 视图。
     *
     * @param memberCoupon 会员优惠券
     * @return 会员优惠券视图
     */
    MemberCouponVO toMemberCouponVO(MemberCoupon memberCoupon);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  if (!mt.includes('import cn.lili.modules.promotion.entity.vos.MemberCouponVO;')) mt = mt.replace(/^import /m, 'import cn.lili.modules.promotion.entity.vos.MemberCouponVO;\nimport ')
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

const p = 'backend/buyer-api/src/main/java/cn/lili/controller/promotion/CouponBuyerController.java'
let t = fs.readFileSync(p, 'utf8')
const mapList = (expr) => 'data(' + expr + '.stream().map(PromotionConvertMapper.INSTANCE::toMemberCouponVO).collect(java.util.stream.Collectors.toList()))'

t = t.replace('public ResultMessage<List<MemberCoupon>> activity() {', 'public ResultMessage<List<MemberCouponVO>> activity() {')
t = t.replace('return ResultUtil.data(memberCouponList);', 'return ResultUtil.' + mapList('memberCouponList') + ';')

t = t.replace('public ResultMessage<IPage<MemberCoupon>> getCoupons(MemberCouponSearchParams param, PageVO pageVo) {', 'public ResultMessage<IPage<MemberCouponVO>> getCoupons(MemberCouponSearchParams param, PageVO pageVo) {')
t = t.replace('return ResultUtil.data(memberCouponService.getMemberCoupons(param, pageVo));',
  'return ResultUtil.data(memberCouponService\n                  .getMemberCoupons(param, pageVo)\n                  .convert(PromotionConvertMapper.INSTANCE::toMemberCouponVO));')

t = t.replace('public ResultMessage<IPage<MemberCoupon>> getCouponsByCanUse(', 'public ResultMessage<IPage<MemberCouponVO>> getCouponsByCanUse(')
t = t.replace('return ResultUtil.data(memberCouponService.getMemberCouponsByCanUse(param, totalPrice, pageVo));',
  'return ResultUtil.data(memberCouponService\n                  .getMemberCouponsByCanUse(param, totalPrice, pageVo)\n                  .convert(PromotionConvertMapper.INSTANCE::toMemberCouponVO));')

t = t.replace('public ResultMessage<MemberCoupon> receiveLiveCoupon(', 'public ResultMessage<MemberCouponVO> receiveLiveCoupon(')
t = t.replace('return ResultUtil.data(memberCoupon);', 'return ResultUtil.data(PromotionConvertMapper.INSTANCE.toMemberCouponVO(memberCoupon));')

t = t.replace('public ResultMessage<MemberCoupon> get(@NotNull(message = "优惠券ID不能为空") @PathVariable("id") String id) {', 'public ResultMessage<MemberCouponVO> get(@NotNull(message = "优惠券ID不能为空") @PathVariable("id") String id) {')
t = t.replace('return ResultUtil.data(memberCoupon);', 'return ResultUtil.data(PromotionConvertMapper.INSTANCE.toMemberCouponVO(memberCoupon));')

t = t.replace('public ResultMessage<List<MemberCoupon>> receiveCouponPackage(', 'public ResultMessage<List<MemberCouponVO>> receiveCouponPackage(')
t = t.replace('return ResultUtil.data(couponActivityService.receiveCouponPackage(id));',
  'return ResultUtil.' + mapList('couponActivityService.receiveCouponPackage(id)') + ';')

if (!t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) t = t.replace('import cn.lili.modules.promotion.entity.dos.MemberCoupon;', 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport cn.lili.modules.promotion.entity.dos.MemberCoupon;')
if (!t.includes('import cn.lili.modules.promotion.entity.vos.MemberCouponVO;')) t = t.replace('import cn.lili.modules.promotion.entity.vos.CouponVO;', 'import cn.lili.modules.promotion.entity.vos.CouponVO;\nimport cn.lili.modules.promotion.entity.vos.MemberCouponVO;')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ CouponBuyerController')
