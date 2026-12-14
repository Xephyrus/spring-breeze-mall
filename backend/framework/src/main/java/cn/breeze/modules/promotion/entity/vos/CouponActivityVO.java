package cn.breeze.modules.promotion.entity.vos;

import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.CouponActivity;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 优惠券活动视图。
 *
 * <p>不继承 {@code CouponActivity} 实体。
 *
 * @author Bulbasaur
 * @since 2021/5/21
 */
@Data
@NoArgsConstructor
public class CouponActivityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "活动名称")
    private String promotionName;

    @Schema(description = "活动开始时间")
    private Date startTime;

    @Schema(description = "活动结束时间")
    private Date endTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "活动范围")
    private String scopeType;

    @Schema(description = "活动范围ID")
    private String scopeId;

    @Schema(description = "优惠券活动类型")
    private String couponActivityType;

    @Schema(description = "会员范围")
    private String activityScope;

    @Schema(description = "领取频率")
    private String couponFrequencyEnum;

    @Schema(description = "活动范围信息")
    private String activityScopeInfo;

    @Schema(description = "优惠券活动下的优惠券列表")
    private List<CouponActivityItemVO> couponActivityItems;

    /**
     * 促销状态（由起止时间推导，与 BasePromotions 保持一致）。
     *
     * @return 状态名
     */
    public String getPromotionStatus() {
        if (endTime == null) {
            return startTime != null
                    ? cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.START.name()
                    : cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.CLOSE.name();
        }
        java.util.Date now = new java.util.Date();
        if (now.before(startTime)) {
            return cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.NEW.name();
        } else if (endTime.before(now)) {
            return cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.END.name();
        } else if (now.before(endTime)) {
            return cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.START.name();
        }
        return cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.CLOSE.name();
    }

    public CouponActivityVO(CouponActivity couponActivity, List<CouponActivityItemVO> couponActivityItemVOS) {
        PromotionConvertMapper.INSTANCE.copyCouponActivity(couponActivity, this);
        this.couponActivityItems = couponActivityItemVOS;
    }
}
