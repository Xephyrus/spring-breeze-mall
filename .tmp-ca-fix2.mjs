import fs from 'node:fs'

// 1) VO 增加 getPromotionStatus（与 BasePromotions 同逻辑）
const v = 'backend/framework/src/main/java/cn/lili/modules/promotion/entity/vos/CouponActivityVO.java'
let vt = fs.readFileSync(v, 'utf8')
if (!vt.includes('getPromotionStatus')) {
  vt = vt.replace(`    public CouponActivityVO(CouponActivity couponActivity, List<CouponActivityItemVO> couponActivityItemVOS) {`,
`    /**
     * 促销状态（由起止时间推导，与 BasePromotions 保持一致）。
     *
     * @return 状态名
     */
    public String getPromotionStatus() {
        if (endTime == null) {
            return startTime != null
                    ? cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.START.name()
                    : cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.CLOSE.name();
        }
        java.util.Date now = new java.util.Date();
        if (now.before(startTime)) {
            return cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.NEW.name();
        } else if (endTime.before(now)) {
            return cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.END.name();
        } else if (now.before(endTime)) {
            return cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.START.name();
        }
        return cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.CLOSE.name();
    }

    public CouponActivityVO(CouponActivity couponActivity, List<CouponActivityItemVO> couponActivityItemVOS) {`)
  fs.writeFileSync(v, vt, 'utf8')
  console.log('  ✓ VO getPromotionStatus')
}

// 2) getInvalidTime 入参改 VO
const s = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/MemberCouponSignServiceImpl.java'
let st = fs.readFileSync(s, 'utf8')
st = st.replace('private Date getInvalidTime(CouponActivity activity) {', 'private Date getInvalidTime(CouponActivityVO activity) {')
fs.writeFileSync(s, st, 'utf8')
console.log('  ✓ getInvalidTime 参数类型')
