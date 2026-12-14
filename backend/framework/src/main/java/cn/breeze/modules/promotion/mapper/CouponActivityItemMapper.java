package cn.breeze.modules.promotion.mapper;

import cn.breeze.modules.promotion.entity.dos.CouponActivityItem;
import cn.breeze.modules.promotion.entity.vos.CouponActivityItemVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Select;

/**
 * 优惠券活动
 *
 * @author Bulbasaur
 * @since 2021/5/20 6:11 下午
 */
public interface CouponActivityItemMapper extends BaseMapper<CouponActivityItem> {

    /**
     * 获取优惠券活动关联优惠券列表VO
     *
     * @param activityId 优惠券活动ID
     * @return 优惠券活动关联优惠券列表VO
     */
    @Select(
            "SELECT cai.*,c.coupon_name,c.price,c.coupon_type,c.coupon_discount,c.consume_threshold FROM breeze_coupon_activity_item cai INNER JOIN breeze_coupon c ON cai.coupon_id = c.id WHERE cai.activity_id= #{activityId} ")
    List<CouponActivityItemVO> getCouponActivityItemListVO(String activityId);
}
