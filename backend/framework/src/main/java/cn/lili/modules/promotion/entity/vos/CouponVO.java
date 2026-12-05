package cn.lili.modules.promotion.entity.vos;

import cn.lili.modules.promotion.convert.PromotionConvertMapper;
import cn.lili.modules.promotion.entity.dos.Coupon;
import cn.lili.modules.promotion.entity.dos.PromotionGoods;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 优惠券视图对象
 *
 * @author Chopper
 * @since 2020/8/14
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "优惠券")
@ToString(callSuper = true)
@NoArgsConstructor
public class CouponVO extends Coupon {

    private static final long serialVersionUID = 8372420376262437018L;

    /**
     * 促销关联的商品
     */
    @Schema(description = "优惠券关联商品集合")
    private List<PromotionGoods> promotionGoodsList;

    public CouponVO(Coupon coupon) {
        if (coupon == null) {
            return;
        }
        PromotionConvertMapper.INSTANCE.copyCoupon(coupon, this);
    }
}
