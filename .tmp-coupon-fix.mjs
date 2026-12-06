import fs from 'node:fs'

// mapper: 新增 CouponVO → Coupon
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toCoupon(CouponVO')) {
  t = t.replace('    void copyCoupon(Coupon coupon, @MappingTarget CouponVO target);',
`    void copyCoupon(Coupon coupon, @MappingTarget CouponVO target);

    /**
     * 优惠券视图 → 实体（入参场景，含促销商品 payload）。
     *
     * @param vo 优惠券视图
     * @return 优惠券实体
     */
    Coupon toCoupon(CouponVO vo);`)
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper.toCoupon')
}

// service: instanceof → 字段判断
const s = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/CouponServiceImpl.java'
let st = fs.readFileSync(s, 'utf8')
st = st.replace(`                  && promotions instanceof CouponVO) {
              CouponVO couponVO = (CouponVO) promotions;
              this.promotionGoodsService.deletePromotionGoods(Collections.singletonList(promotions.getId()));
              List<PromotionGoods> promotionGoodsList = PromotionTools.promotionGoodsInit(
                      couponVO.getPromotionGoodsList(), couponVO, this.getPromotionType());`,
`                  && promotions.getPromotionGoodsList() != null) {
              this.promotionGoodsService.deletePromotionGoods(Collections.singletonList(promotions.getId()));
              List<PromotionGoods> promotionGoodsList = PromotionTools.promotionGoodsInit(
                      promotions.getPromotionGoodsList(), promotions, this.getPromotionType());`)
fs.writeFileSync(s, st, 'utf8')
console.log('  ✓ CouponServiceImpl')
