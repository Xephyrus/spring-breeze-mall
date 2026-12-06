import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
let add = ''
if (!t.includes('toBargainActivityGoodsDTO(')) {
  add += `
    /**
     * 砍价商品实体 → DTO。
     *
     * @param goods 砍价商品
     * @return DTO
     */
    BargainActivityGoodsDTO toBargainActivityGoodsDTO(BargainActivityGoods goods);
`
}
if (!t.includes('toCouponActivityVO(')) {
  add += `
    /**
     * 优惠券活动实体 → 视图。
     *
     * @param activity 活动实体
     * @return 视图
     */
    CouponActivityVO toCouponActivityVO(CouponActivity activity);
`
}
if (!t.includes('toBargainActivityVO(')) {
  add += `
    /**
     * 砍价活动实体 → 视图。
     *
     * @param activity 活动实体
     * @return 视图
     */
    cn.lili.modules.promotion.entity.vos.bargain.BargainActivityVO toBargainActivityVO(BargainActivity activity);
`
}
if (add) {
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.promotion.entity.dos.BargainActivity', 'cn.lili.modules.promotion.entity.dos.BargainActivityGoods', 'cn.lili.modules.promotion.entity.dos.CouponActivity']) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper 方法补全')
}
