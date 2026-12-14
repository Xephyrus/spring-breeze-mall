package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.MemberCouponSign;
import cn.breeze.modules.promotion.mapper.MemberCouponSignMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 券礼包领取签到数据访问。
 *
 * <p>**领取幂等只看「未失效的签到」**：过期记录不算已领，否则活动结束后重开时所有人都领不了。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class MemberCouponSignRepository {

    private final MemberCouponSignMapper memberCouponSignMapper;

    /**
     * 该会员在该券活动下是否还有效的领取记录。
     *
     * @param couponActivityId 券活动主键
     * @param memberId         会员主键
     * @param now              当前时间（判断 invalid_time）
     * @return 是否已领取
     */
    public boolean existsEffectiveSign(String couponActivityId, String memberId, Date now) {
        return memberCouponSignMapper.selectCount(new LambdaQueryWrapper<MemberCouponSign>()
                        .eq(MemberCouponSign::getCouponActivityId, couponActivityId)
                        .eq(MemberCouponSign::getMemberId, memberId)
                        .gt(MemberCouponSign::getInvalidTime, now))
                > 0;
    }

    /**
     * 新增领取标记。
     *
     * @param sign 标记
     * @return 是否成功
     */
    public boolean insert(MemberCouponSign sign) {
        return memberCouponSignMapper.insert(sign) > 0;
    }

    /**
     * 清理已过期（失效时间早于指定时间点）的领取标记。
     *
     * @param before 时间点
     * @return 删除行数
     */
    public int deleteExpired(java.util.Date before) {
        return memberCouponSignMapper.delete(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<MemberCouponSign>lambdaQuery()
                        .lt(MemberCouponSign::getInvalidTime, before));
    }

    /**
     * 查某会员的全部领取标记。
     *
     * @param memberId 会员 ID
     * @return 领取标记列表
     */
    public java.util.List<MemberCouponSign> listByMemberId(String memberId) {
        return memberCouponSignMapper.selectList(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<MemberCouponSign>lambdaQuery()
                        .eq(MemberCouponSign::getMemberId, memberId));
    }

    /**
     * 批量写入领取标记。
     *
     * @param signs 标记列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<MemberCouponSign> signs) {
        if (signs == null || signs.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (MemberCouponSign sign : signs) {
            inserted += memberCouponSignMapper.insert(sign);
        }
        return inserted == signs.size();
    }
}
