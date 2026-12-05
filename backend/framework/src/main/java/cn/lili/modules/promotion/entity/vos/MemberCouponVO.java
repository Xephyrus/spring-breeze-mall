package cn.lili.modules.promotion.entity.vos;

import cn.lili.modules.promotion.convert.PromotionConvertMapper;
import cn.lili.modules.promotion.entity.dos.MemberCoupon;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * MemberCouponVO
 *
 * @author Chopper
 * @version v1.0
 * 2021-08-24 14:30
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class MemberCouponVO extends MemberCoupon {

    private static final long serialVersionUID = -5533168813075444962L;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "无法使用原因")
    private String reason;

    public MemberCouponVO(MemberCoupon memberCoupon, String reason) {
        PromotionConvertMapper.INSTANCE.copyMemberCoupon(memberCoupon, this);
        this.reason = reason;
    }
}
