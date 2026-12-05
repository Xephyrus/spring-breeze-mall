package cn.lili.modules.promotion.entity.vos;

import cn.lili.modules.promotion.convert.PromotionConvertMapper;
import cn.lili.modules.promotion.entity.dos.CouponActivity;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 优惠券活动VO
 *
 * @author Bulbasaur
 * @since 2021/5/21 7:01 下午
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class CouponActivityVO extends CouponActivity {

    @Schema(description = "优惠券活动下的优惠券列表")
    private List<CouponActivityItemVO> couponActivityItems;

    public CouponActivityVO(CouponActivity couponActivity, List<CouponActivityItemVO> couponActivityItemVOS) {
        PromotionConvertMapper.INSTANCE.copyCouponActivity(couponActivity, this);
        this.couponActivityItems = couponActivityItemVOS;
    }
}
