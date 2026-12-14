package cn.breeze.modules.promotion.entity.dto;

import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.promotion.entity.dos.CouponActivityItem;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 优惠券活动入参 DTO。
 *
 * <p>不继承 {@code CouponActivity}：字段显式列出，额外携带指定会员与活动项。
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class CouponActivityDTO implements Serializable {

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

    @Schema(description = "活动范围（会员范围）")
    private String activityScope;

    @Schema(description = "领取频率")
    private String couponFrequencyEnum;

    @Schema(description = "活动范围信息")
    private String activityScopeInfo;

    @Schema(description = "指定会员")
    private List<Member> memberDTOS;

    @Schema(description = "优惠券活动项")
    private List<CouponActivityItem> couponActivityItems;
}
