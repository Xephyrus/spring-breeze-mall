package cn.breeze.common.enums;

import cn.breeze.common.utils.StringUtils;
import java.util.Arrays;
import java.util.EnumSet;

/**
 * 促销分类枚举
 *
 * @author Chopper
 * @since 2021/2/1 19:32
 */
public enum PromotionTypeEnum {
    /**
     * 促销枚举
     */
    GROUP_BUY("拼团"),
    SECKILL("秒杀"),
    COUPON("优惠券"),
    PLATFORM_COUPON("平台优惠券"),
    FULL_DISCOUNT("满减"),
    PAID_MEMBER("平台付费会员优惠"),
    /** 已移除，仅保留历史订单价格详情反序列化兼容。 */
    @Deprecated
    MEMBER_BENEFIT("会员折扣"),
    POINTS_GOODS("积分商品"),
    BARGAIN("砍价"),
    COUPON_ACTIVITY("优惠券活动");

    /**
     * 有促销库存的活动类型
     */
    public static final PromotionTypeEnum[] haveStockPromotion =
            new PromotionTypeEnum[] {GROUP_BUY, SECKILL, BARGAIN, POINTS_GOODS};

    /**
     * 同 SKU 互斥的单品促销类型（不可时间重叠）
     */
    public static final PromotionTypeEnum[] exclusiveSkuPromotion =
            new PromotionTypeEnum[] {SECKILL, GROUP_BUY, BARGAIN};

    /**
     * 有独立促销库存的活动类型
     */
    public static final PromotionTypeEnum[] haveIndependanceStockPromotion = new PromotionTypeEnum[] {SECKILL};

    private final String description;

    PromotionTypeEnum(String description) {
        this.description = description;
    }

    /**
     * 是否拥有库存
     */
    public static boolean haveStock(String promotionType) {
        for (PromotionTypeEnum promotionTypeEnum : haveStockPromotion) {
            if (promotionTypeEnum.name().equals(promotionType)) {
                return true;
            }
        }
        return false;
    }

    public String description() {
        return description;
    }

    /**
     * 已下线的活动不再参与促销展示、库存及计价。
     */
    public static boolean isRetired(String promotionType) {
        return !isValid(promotionType) || MEMBER_BENEFIT.name().equals(promotionType);
    }

    /**
     * 判断促销类型是否有效
     * @param typeEnumValue
     * @return
     */
    public static boolean isValid(String typeEnumValue) {
        if (StringUtils.isBlank(typeEnumValue)) {
            return false;
        }
        return Arrays.stream(PromotionTypeEnum.values()).anyMatch(c -> c.name().equals(typeEnumValue));
    }

    /**
     * 判断订单类型是否可售后
     * POINTS\BARGAIN 两种促销类型的订单不可进行售后
     * @return true 可售后 false 不可售后
     */
    public static boolean isCanAfterSale(String promotionType) {
        if (!isValid(promotionType)) {
            return true;
        }
        EnumSet<PromotionTypeEnum> noAfterSale = EnumSet.of(PromotionTypeEnum.BARGAIN, PromotionTypeEnum.POINTS_GOODS);
        return !noAfterSale.contains(PromotionTypeEnum.valueOf(promotionType));
    }
}
