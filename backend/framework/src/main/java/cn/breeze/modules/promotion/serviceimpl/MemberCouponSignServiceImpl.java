package cn.breeze.modules.promotion.serviceimpl;

import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.modules.promotion.entity.dos.MemberCouponSign;
import cn.breeze.modules.promotion.entity.enums.CouponActivityTypeEnum;
import cn.breeze.modules.promotion.entity.enums.CouponFrequencyEnum;
import cn.breeze.modules.promotion.entity.vos.CouponActivityVO;
import cn.breeze.modules.promotion.service.MemberCouponSignService;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

/**
 * 客户优惠券领取标记
 *
 * @author liushuai(liushuai711 @ gmail.com)
 * @version v4.0
 * @Description:
 * @since 2023/1/3 18:13
 */
@Service
@RequiredArgsConstructor
public class MemberCouponSignServiceImpl implements MemberCouponSignService {

    /**
     * 自动发券按会员加锁：领取标记是「先查后写」，并发触发（注册事件 + 登录事件、MQ 重投）
     * 会让同一个会员把同一批自动券领两次。
     */
    private final RedissonClient redisson;

    private final cn.breeze.modules.promotion.repository.MemberCouponSignRepository memberCouponSignRepository;

    @Override
    public boolean save(MemberCouponSign sign) {
        return memberCouponSignRepository.insert(sign);
    }

    @Override
    public void clean() {
        memberCouponSignRepository.deleteExpired(DateUtil.getCurrentDayStartTime());
    }

    @Override
    public List<CouponActivityVO> receiveCoupon(List<CouponActivityVO> couponActivity) {
        // 按会员加锁：下面「查领取标记 → 写标记 → 发券」不是原子的，
        // 注册事件与登录事件、MQ 重投同时打到同一个人时，会各发一次同一批自动券。
        // 锁粒度用会员，避免不同用户之间互相排队。
        String memberId = UserContext.getCurrentUser().getId();
        RLock lock = redisson.getLock("coupon:auto:" + memberId);
        lock.lock();
        try {
            return doReceiveCoupon(couponActivity, memberId);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 自动发券主体，必须在「会员」锁内执行。
     *
     * @param couponActivity 进行中的活动
     * @param memberId       会员ID
     * @return 本次真正发放的活动
     */
    private List<CouponActivityVO> doReceiveCoupon(List<CouponActivityVO> couponActivity, String memberId) {
        List<MemberCouponSign> memberCouponSigns = new ArrayList<>();

        // 查询当前用户领取标记
        List<MemberCouponSign> oldMemberCouponSigns = memberCouponSignRepository.listByMemberId(memberId);

        // 定义生效的活动
        List<CouponActivityVO> assertCouponActivity = new ArrayList<>();

        // 生成标记对象
        couponActivityFor:
        for (CouponActivityVO activity : couponActivity) {
            // 如果旧的标记中包含记号，则略过
            for (MemberCouponSign oldMemberCouponSign : oldMemberCouponSigns) {
                if (oldMemberCouponSign.getCouponActivityId().equals(activity.getId())) {
                    continue couponActivityFor;
                }
            }
            assertCouponActivity.add(activity);

            MemberCouponSign memberCouponSign = new MemberCouponSign();
            memberCouponSign.setMemberId(memberId);
            memberCouponSign.setCouponActivityId(activity.getId());
            memberCouponSign.setInvalidTime(getInvalidTime(activity));
            memberCouponSigns.add(memberCouponSign);
        }

        memberCouponSignRepository.saveBatch(memberCouponSigns);
        return assertCouponActivity;
    }

    /**
     * 根据活动优惠券获取标记失效时间
     *
     * @param activity
     * @return
     */
    private Date getInvalidTime(CouponActivityVO activity) {

        // 领取周期符合预设
        if (CouponFrequencyEnum.exist(activity.getCouponFrequencyEnum())) {

            Calendar cal = DateUtil.getCleanCalendar();
            switch (CouponFrequencyEnum.valueOf(activity.getCouponFrequencyEnum())) {
                case DAY:
                    return DateUtil.getCurrentDayEndTime();
                case WEEK:
                    // 周一
                    cal.set(Calendar.DAY_OF_WEEK, 2);
                    // 去往下周：用 add 跨年时会正确推进 YEAR/WEEK_OF_YEAR，
                    // 直接 set(WEEK_OF_YEAR, +1) 在年末会把日期算回一年前。
                    cal.add(Calendar.WEEK_OF_YEAR, 1);
                    // 减1毫秒上个星期最后一刻
                    cal.set(Calendar.MILLISECOND, -1);
                    return cal.getTime();
                case MONTH:
                    // 日期 1日
                    cal.set(Calendar.DAY_OF_MONTH, 1);
                    // 下个月
                    cal.set(Calendar.MONTH, cal.get(Calendar.MONTH) + 1);
                    // 减少一毫秒去上个月最后一刻
                    cal.set(Calendar.MILLISECOND, -1);

                    return cal.getTime();
                default:
                    throw new ServiceException();
            }
        } else if (activity.getCouponActivityType().equals(CouponActivityTypeEnum.SPECIFY.name())) {
            // 精准发券 则标记失效时间为活动结束时间 防止同一个活动同一周期被多次领取
            return activity.getEndTime();
        } else {
            throw new ServiceException();
        }
    }
}
