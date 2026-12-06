import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toCouponActivityItem')) {
  const add = `
    /**
     * 优惠券活动项视图 → 实体。
     *
     * @param vo 活动项视图
     * @return 活动项实体
     */
    CouponActivityItem toCouponActivityItem(CouponActivityItemVO vo);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  if (!mt.includes('import cn.lili.modules.promotion.entity.vos.CouponActivityItemVO;')) {
    mt = mt.replace(/^import /m, 'import cn.lili.modules.promotion.entity.vos.CouponActivityItemVO;\nimport ')
  }
  if (!mt.includes('import cn.lili.modules.promotion.entity.dos.CouponActivityItem;')) {
    mt = mt.replace(/^import /m, 'import cn.lili.modules.promotion.entity.dos.CouponActivityItem;\nimport ')
  }
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper.toCouponActivityItem')
}
const s = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/CouponActivityServiceImpl.java'
let st = fs.readFileSync(s, 'utf8')
st = st.replace(
  'couponActivities.forEach(item -> couponActivityItemVOS.addAll(item.getCouponActivityItems()));',
  'couponActivities.forEach(item -> item.getCouponActivityItems().stream()\n                  .map(PromotionConvertMapper.INSTANCE::toCouponActivityItem)\n                  .forEach(couponActivityItemVOS::add));',
)
fs.writeFileSync(s, st, 'utf8')
console.log('  ✓ service 转换')
