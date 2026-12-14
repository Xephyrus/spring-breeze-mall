package cn.breeze.timetask.handler.impl.coupon;

import cn.breeze.modules.promotion.service.MemberCouponService;
import cn.breeze.timetask.handler.EveryDayExecute;
import java.util.Calendar;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 优惠券状态监测
 *
 * @author Bulbasaur
 * @since 2021/5/24 10:08 上午
 */
@Component
@RequiredArgsConstructor
public class CouponExecute implements EveryDayExecute {

    /**
     * 过期常量，过期后或者使用后一定时间内，删除无效的优惠券，物理删除
     */
    static final int EXPIRATION_DAY = 3;

    private final MemberCouponService memberCouponService;

    /**
     * 检测优惠券的使用时间，超期未使用则失效
     * 此方法用于领取*天后失效优惠券使用
     */
    @Override
    public void execute() {
        // 将过期优惠券变更为过期状态（条件与赋值收进 MemberCouponRepository.expireOverdue）
        this.memberCouponService.expireOverdue(new Date());

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, calendar.get(Calendar.DAY_OF_MONTH) - EXPIRATION_DAY);
        Date removeTime = calendar.getTime();
        // 删除过期/已使用的优惠券（结束时间早于保留窗口）
        this.memberCouponService.purgeEndedBefore(removeTime);
    }
}
