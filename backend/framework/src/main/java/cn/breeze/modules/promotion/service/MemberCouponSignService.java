package cn.breeze.modules.promotion.service;

import cn.breeze.modules.promotion.entity.dos.MemberCouponSign;
import cn.breeze.modules.promotion.entity.vos.CouponActivityVO;
import java.util.List;

/**
 * 优惠券领取标记业务层
 *
 * @author liushuai(liushuai711 @ gmail.com)
 * @version v4.0
 * @Description:
 * @since 2023/1/3 18:12
 */
public interface MemberCouponSignService {

    /**
     * 新增一条领取标记。
     *
     * @param sign 标记
     * @return 是否成功
     */
    boolean save(MemberCouponSign sign);

    /**
     * 清除缓存
     * 清除失效标记
     */
    void clean();

    /**
     * 清除缓存
     * 清除失效标记
     */
    List<CouponActivityVO> receiveCoupon(List<CouponActivityVO> couponActivity);
}
