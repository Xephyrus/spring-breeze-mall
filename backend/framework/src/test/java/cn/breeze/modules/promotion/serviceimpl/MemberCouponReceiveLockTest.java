package cn.breeze.modules.promotion.serviceimpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.breeze.modules.promotion.entity.dos.Coupon;
import cn.breeze.modules.promotion.entity.dos.MemberCoupon;
import cn.breeze.modules.promotion.repository.MemberCouponRepository;
import cn.breeze.modules.promotion.support.CouponReceiveSupport;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

class MemberCouponReceiveLockTest {

    @Test
    void locksCouponBeforeCheckingMemberLimitAndInsertingCoupon() {
        CouponReceiveSupport couponReceive = mock(CouponReceiveSupport.class);
        MemberCouponRepository repository = mock(MemberCouponRepository.class);
        Coupon coupon = new Coupon();
        coupon.setId("C-LOCK");
        coupon.setPublishNum(0);
        coupon.setCouponLimitNum(1);
        coupon.setReceivedNum(0);
        coupon.setRangeDayType("FIXEDTIME");
        coupon.setStartTime(new Date(System.currentTimeMillis() - 86_400_000L));
        coupon.setEndTime(new Date(System.currentTimeMillis() + 86_400_000L));
        when(couponReceive.getById("C-LOCK")).thenReturn(coupon);
        when(repository.countByCouponIdAndMemberId("C-LOCK", "M-LOCK")).thenReturn(0L);

        MemberCouponServiceImpl service = new MemberCouponServiceImpl(couponReceive, null, null, repository);
        service.receiveCoupon("C-LOCK", "M-LOCK", "Member");

        InOrder order = inOrder(couponReceive, repository);
        order.verify(couponReceive).lockCoupon("C-LOCK");
        order.verify(repository).countByCouponIdAndMemberId("C-LOCK", "M-LOCK");
        order.verify(couponReceive).receiveCoupon("C-LOCK", 1);
        order.verify(repository).insert(any(MemberCoupon.class));
    }
}
