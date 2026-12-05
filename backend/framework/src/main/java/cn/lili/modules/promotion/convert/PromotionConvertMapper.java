package cn.lili.modules.promotion.convert;

import cn.lili.modules.promotion.entity.dos.Coupon;
import cn.lili.modules.promotion.entity.dos.CouponActivity;
import cn.lili.modules.promotion.entity.dos.GroupBuy;
import cn.lili.modules.promotion.entity.dos.MemberCoupon;
import cn.lili.modules.promotion.entity.vos.CouponActivityVO;
import cn.lili.modules.promotion.entity.vos.CouponVO;
import cn.lili.modules.promotion.entity.vos.GroupBuyVO;
import cn.lili.modules.promotion.entity.vos.MemberCouponVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 促销视图转换：实体 → VO。
 *
 * <p>与 {@code OrderConvertMapper} 同样的思路：VO 继承实体，构造器只做父类字段复制，
 * 视图自己补充的关联数据（如优惠券关联商品列表）不参与映射。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PromotionConvertMapper {

    /** 静态实例 */
    PromotionConvertMapper INSTANCE = Mappers.getMapper(PromotionConvertMapper.class);

    /**
     * 优惠券 → 优惠券视图。
     *
     * @param coupon 优惠券
     * @param target 目标视图
     */
    void copyCoupon(Coupon coupon, @MappingTarget CouponVO target);

    /**
     * 优惠券活动 → 活动视图。
     *
     * @param activity 活动
     * @param target   目标视图
     */
    void copyCouponActivity(CouponActivity activity, @MappingTarget CouponActivityVO target);

    /**
     * 拼团 → 拼团视图。
     *
     * @param groupBuy 拼团
     * @param target   目标视图
     */
    void copyGroupBuy(GroupBuy groupBuy, @MappingTarget GroupBuyVO target);

    /**
     * 会员优惠券 → 会员优惠券视图。
     *
     * @param memberCoupon 会员优惠券
     * @param target       目标视图
     */
    void copyMemberCoupon(MemberCoupon memberCoupon, @MappingTarget MemberCouponVO target);
}
