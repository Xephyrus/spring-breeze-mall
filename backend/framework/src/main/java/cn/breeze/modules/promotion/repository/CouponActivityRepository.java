package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.CouponActivity;
import cn.breeze.modules.promotion.entity.dos.CouponActivityItem;
import cn.breeze.modules.promotion.entity.vos.CouponActivityItemVO;
import cn.breeze.modules.promotion.mapper.CouponActivityItemMapper;
import cn.breeze.modules.promotion.mapper.CouponActivityMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * 券活动与子券的数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
public class CouponActivityRepository extends PromotionRepository<CouponActivity> {

    private final CouponActivityMapper couponActivityMapper;

    private final CouponActivityItemMapper couponActivityItemMapper;

    /**
     * 构造器。
     *
     * @param couponActivityMapper     券活动 Mapper
     * @param couponActivityItemMapper 券活动子券 Mapper
     */
    public CouponActivityRepository(
            CouponActivityMapper couponActivityMapper, CouponActivityItemMapper couponActivityItemMapper) {
        super(couponActivityMapper);
        this.couponActivityMapper = couponActivityMapper;
        this.couponActivityItemMapper = couponActivityItemMapper;
    }

    /**
     * 查仍然有效、面向全体发放的指定类型券活动（重建缓存用）。
     *
     * @param couponActivityType 活动类型
     * @param now                当前时间
     * @param activityScope      发放范围（全体，枚举名）
     * @return 活动列表
     */
    public List<CouponActivity> listValidAllScope(String couponActivityType, Date now, String activityScope) {
        return couponActivityMapper.selectList(new LambdaQueryWrapper<CouponActivity>()
                .gt(CouponActivity::getEndTime, now)
                .eq(CouponActivity::getActivityScope, activityScope)
                .eq(CouponActivity::getCouponActivityType, couponActivityType));
    }

    /**
     * 查券活动的子券（领券时按子券逐张发）。
     *
     * @param activityId 券活动主键
     * @return 子券列表
     */
    public List<CouponActivityItem> listItemsByActivityId(String activityId) {
        return couponActivityItemMapper.selectList(
                new LambdaQueryWrapper<CouponActivityItem>().eq(CouponActivityItem::getActivityId, activityId));
    }

    /**
     * 删券活动的全部子券（活动下架时）。
     *
     * @param activityIds 券活动主键集合
     * @return 影响行数
     */
    public int deleteItemsByActivityIds(java.util.Collection<String> activityIds) {
        if (activityIds == null || activityIds.isEmpty()) {
            return 0;
        }
        return couponActivityItemMapper.delete(
                new LambdaQueryWrapper<CouponActivityItem>().in(CouponActivityItem::getActivityId, activityIds));
    }

    /**
     * 按券主键集合删子券关联（券下架时）。
     *
     * @param couponIds 优惠券主键集合
     * @return 影响行数
     */
    public int deleteItemsByCouponIds(java.util.Collection<String> couponIds) {
        if (couponIds == null || couponIds.isEmpty()) {
            return 0;
        }
        return couponActivityItemMapper.delete(
                new LambdaQueryWrapper<CouponActivityItem>().in(CouponActivityItem::getCouponId, couponIds));
    }

    /**
     * 查优惠券活动下的券种视图列表。
     *
     * @param activityId 活动 ID
     * @return 券种视图列表
     */
    public List<CouponActivityItemVO> listItemVOsByActivityId(String activityId) {
        return couponActivityItemMapper.getCouponActivityItemListVO(activityId);
    }
}
