package cn.breeze.modules.promotion.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 优惠券活动的优惠券VO
 *
 * @author Bulbasaur
 * @since 2021/6/18 11:00 上午
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class CouponActivityItemVO implements Serializable {

    private String activityId;
    private String couponId;
    private Integer num;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "面额")
    private Double price;

    /**
     * POINT("打折"), PRICE("减免现金");
     *
     * @see cn.breeze.modules.promotion.entity.enums.CouponTypeEnum
     */
    @Schema(description = "优惠券类型")
    private String couponType;

    @Schema(description = "消费门槛，0表示无门槛")
    private Double consumeThreshold;

    @Schema(description = "折扣")
    private Double couponDiscount;
}
