package cn.breeze.modules.promotion.entity.dos;

import cn.breeze.modules.promotion.entity.enums.CouponActivitySendTypeEnum;
import cn.breeze.modules.promotion.entity.enums.CouponActivityTypeEnum;
import cn.breeze.modules.promotion.entity.enums.CouponFrequencyEnum;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 优惠券活动实体类
 *
 * @author Bulbasaur
 * @since 2020-03-19 10:44 上午
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("breeze_coupon_activity")
@Schema(description = "优惠券活动实体类")
public class CouponActivity extends BasePromotions {

    private static final long serialVersionUID = 4230258450334305951L;
    /**
     * @see CouponActivityTypeEnum
     */
    @NotNull(message = "优惠券活动类型不能为空")
    @Schema(description = "优惠券活动类型", allowableValues = "REGISTERED:新人赠券,INVITE_NEW：邀新赠券，AUTO_COUPON：自动赠券，SPECIFY：精确发券")
    private String couponActivityType;

    /**
     * @see CouponActivitySendTypeEnum
     */
    // 目前仅在自动赠券模式下该参数会生效，日后如果完善发送测略则调整这里即可
    @NotNull(message = "请选择活动范围")
    @Schema(description = "活动范围", allowableValues = "ALL:全部客户,DESIGNATED：指定客户")
    private String activityScope;
    /**
     * @see CouponFrequencyEnum
     */
    @NotNull(message = "领取周期")
    @Schema(description = "活动范围", allowableValues = " DAY:每天, WEEK:每周, MONTH:每月")
    private String couponFrequencyEnum;

    @Schema(description = "活动范围详情,只有精准发券使用")
    private String activityScopeInfo;

    /**
     * 请求携带的指定会员（不落库）。
     *
     * <p>替代原"传入 CouponActivityDTO 靠 instanceof 读取"的写法。
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<cn.breeze.modules.member.entity.dos.Member> memberDTOS;

    /**
     * 请求携带的优惠券活动项（不落库）。
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<CouponActivityItem> couponActivityItems;
}
