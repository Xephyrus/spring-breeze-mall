package cn.breeze.modules.promotion.entity.vos;

import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.MemberCoupon;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员优惠券视图（含券名称与不可用原因）。
 *
 * <p>**不继承实体**：字段显式列出，实体新增字段不会自动进入接口响应。
 *
 * @author Bulishi
 */
@Data
@NoArgsConstructor
public class MemberCouponVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "优惠券ID")
    private String couponId;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "券面额")
    private Double price;

    @Schema(description = "折扣")
    private Double discount;

    @Schema(description = "消费门槛")
    private Double consumeThreshold;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "范围类型")
    private String scopeType;

    @Schema(description = "券类型")
    private String couponType;

    @Schema(description = "范围ID")
    private String scopeId;

    @Schema(description = "开始时间")
    private Date startTime;

    @Schema(description = "结束时间")
    private Date endTime;

    @Schema(description = "获取方式")
    private String getType;

    @Schema(description = "是否平台券")
    private Boolean platformFlag;

    @Schema(description = "店铺承担比例")
    private Double storeCommission;

    @Schema(description = "使用时间")
    private Date consumptionTime;

    @Schema(description = "会员券状态")
    private String memberCouponStatus;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    @Schema(description = "直播间名称")
    private String liveRoomName;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "不可用原因")
    private String reason;

    public MemberCouponVO(MemberCoupon memberCoupon, String reason) {
        PromotionConvertMapper.INSTANCE.copyMemberCoupon(memberCoupon, this);
        this.reason = reason;
    }
}
