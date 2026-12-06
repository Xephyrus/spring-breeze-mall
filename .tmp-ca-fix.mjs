import fs from 'node:fs'

// mapper: copyCouponActivity 目标仍是 VO（OK），新增 DTO→实体
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toCouponActivity(CouponActivityDTO')) {
  t = t.replace('    void copyCouponActivity(CouponActivity activity, @MappingTarget CouponActivityVO target);',
`    void copyCouponActivity(CouponActivity activity, @MappingTarget CouponActivityVO target);

    /**
     * 优惠券活动 DTO → 实体（入参场景，含会员与活动项 payload）。
     *
     * @param dto 活动 DTO
     * @return 活动实体
     */
    CouponActivity toCouponActivity(CouponActivityDTO dto);`)
  if (!t.includes('import cn.lili.modules.promotion.entity.dto.CouponActivityDTO;')) {
    t = t.replace(/^import /m, 'import cn.lili.modules.promotion.entity.dto.CouponActivityDTO;\nimport ')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper.toCouponActivity')
}

// service impl: 三处 instanceof 改为看字段
const s = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/CouponActivityServiceImpl.java'
let st = fs.readFileSync(s, 'utf8')
st = st.replace(`        if (promotions instanceof CouponActivityDTO) {
            CouponActivityDTO couponActivityDTO = (CouponActivityDTO) promotions;
            // 如果有客户，则写入客户信息
            if (couponActivityDTO.getMemberDTOS() != null
                    && !couponActivityDTO.getMemberDTOS().isEmpty()) {
                couponActivityDTO.setActivityScopeInfo(JsonUtil.toJson(couponActivityDTO.getMemberDTOS()));
            }
        }`,
`        // 指定会员由实体临时字段携带（不再依赖运行时子类类型）
        if (promotions.getMemberDTOS() != null
                && !promotions.getMemberDTOS().isEmpty()) {
            promotions.setActivityScopeInfo(JsonUtil.toJson(promotions.getMemberDTOS()));
        }`)
st = st.replace(`        if (couponActivity instanceof CouponActivityDTO) {
            CouponActivityDTO couponActivityDTO = (CouponActivityDTO) couponActivity;
            // 指定客户判定
            if (couponActivity.getActivityScope().equals(CouponActivitySendTypeEnum.DESIGNATED.name())
                    && couponActivityDTO.getMemberDTOS().isEmpty()) {
                throw new ServiceException(ResultCode.COUPON_ACTIVITY_MEMBER_ERROR);
            }
            // 检查优惠券
            this.checkCouponActivityItem(couponActivityDTO.getCouponActivityItems());
        }`,
`        // 指定客户判定 + 检查优惠券（payload 由实体临时字段携带）
        if (couponActivity.getMemberDTOS() != null) {
            if (CouponActivitySendTypeEnum.DESIGNATED.name().equals(couponActivity.getActivityScope())
                    && couponActivity.getMemberDTOS().isEmpty()) {
                throw new ServiceException(ResultCode.COUPON_ACTIVITY_MEMBER_ERROR);
            }
            if (couponActivity.getCouponActivityItems() != null) {
                this.checkCouponActivityItem(couponActivity.getCouponActivityItems());
            }
        }`)
st = st.replace(`        if (couponActivity instanceof CouponActivityDTO
                && !PromotionsStatusEnum.CLOSE.name().equals(couponActivity.getPromotionStatus())
                && PromotionsScopeTypeEnum.PORTION_GOODS.name().equals(couponActivity.getScopeType())) {
            CouponActivityDTO couponActivityDTO = (CouponActivityDTO) couponActivity;
            // 创建优惠券活动子列表
            for (CouponActivityItem couponActivityItem : couponActivityDTO.getCouponActivityItems()) {
                couponActivityItem.setActivityId(couponActivityDTO.getId());
            }
            // 更新优惠券活动项信息
            result = couponActivityItemService.saveBatch(couponActivityDTO.getCouponActivityItems());`,
`        if (couponActivity.getCouponActivityItems() != null
                && !PromotionsStatusEnum.CLOSE.name().equals(couponActivity.getPromotionStatus())
                && PromotionsScopeTypeEnum.PORTION_GOODS.name().equals(couponActivity.getScopeType())) {
            // 创建优惠券活动子列表
            for (CouponActivityItem couponActivityItem : couponActivity.getCouponActivityItems()) {
                couponActivityItem.setActivityId(couponActivity.getId());
            }
            // 更新优惠券活动项信息
            result = couponActivityItemService.saveBatch(couponActivity.getCouponActivityItems());`)
fs.writeFileSync(s, st, 'utf8')
console.log('  ✓ CouponActivityServiceImpl')
