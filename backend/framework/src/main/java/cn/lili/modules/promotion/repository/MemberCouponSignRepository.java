package cn.lili.modules.promotion.repository;

import cn.lili.modules.promotion.entity.dos.MemberCouponSign;
import cn.lili.modules.promotion.mapper.MemberCouponSignMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 券礼包领取签到数据访问。
 *
 * <p>**领取幂等只看「未失效的签到」**：过期记录不算已领，否则活动结束后重开时所有人都领不了。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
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
}
