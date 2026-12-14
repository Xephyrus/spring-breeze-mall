package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.Coupon;
import cn.breeze.modules.promotion.mapper.CouponMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * 优惠券数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
public class CouponRepository extends PromotionRepository<Coupon> {

    private final CouponMapper couponMapper;

    /**
     * 构造器。
     *
     * @param couponMapper 优惠券 Mapper
     */
    public CouponRepository(CouponMapper couponMapper) {
        super(couponMapper);
        this.couponMapper = couponMapper;
    }

    /**
     * 累加优惠券的已使用张数。
     *
     * @param couponId 优惠券主键
     * @param usedNum  累加后的已用张数
     * @return 影响行数
     */
    public int updateUsedNum(String couponId, Integer usedNum) {
        return couponMapper.update(
                null,
                new LambdaUpdateWrapper<Coupon>().eq(Coupon::getId, couponId).set(Coupon::getUsedNum, usedNum));
    }

    /**
     * 从候选券里挑出属于该店铺的券（越权校验：不能拿别家店的券下单）。
     *
     * @param couponIds 优惠券主键集合
     * @param storeId   店铺主键
     * @return 该店铺的券列表
     */
    public List<Coupon> listByIdsAndStoreId(Collection<String> couponIds, String storeId) {
        return couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>().in(Coupon::getId, couponIds).eq(Coupon::getStoreId, storeId));
    }

    /**
     * 按主键集合 + 有效期计算方式查券（关闭券时只处理动态有效期的那批）。
     *
     * @param ids         优惠券主键集合
     * @param rangeDayType 有效期计算方式
     * @return 券列表
     */
    public List<Coupon> listByIdsAndRangeDayType(Collection<String> ids, String rangeDayType) {
        return couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>().in(Coupon::getId, ids).eq(Coupon::getRangeDayType, rangeDayType));
    }

    /**
     * 把指定券的有效天数清零（动态有效期券关闭后不再可领）。
     *
     * @param ids 优惠券主键集合
     * @return 影响行数
     */
    public int resetEffectiveDays(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return couponMapper.update(
                null, new LambdaUpdateWrapper<Coupon>().in(Coupon::getId, ids).set(Coupon::getEffectiveDays, 0));
    }
}
