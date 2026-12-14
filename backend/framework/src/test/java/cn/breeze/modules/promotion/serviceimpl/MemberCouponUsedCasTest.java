package cn.breeze.modules.promotion.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.modules.promotion.entity.dos.MemberCoupon;
import cn.breeze.modules.promotion.entity.enums.MemberCouponStatusEnum;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * 优惠券核销的归属校验与并发保护。
 *
 * <p>原来的 `used` 是「先查状态、再 updateBatchById」：并发下同一张券能被两个订单同时核销；
 * 而且完全不校验券属于谁，拿别人的券 id 也能核销。现在改成归属校验 + 逐张 CAS。
 *
 * @author Bulishi
 */
class MemberCouponUsedCasTest {

    @BeforeAll
    static void initMybatisEntityCache() {
        com.baomidou.mybatisplus.core.metadata.TableInfoHelper.initTableInfo(
                new org.apache.ibatis.builder.MapperBuilderAssistant(
                        new com.baomidou.mybatisplus.core.MybatisConfiguration(), ""),
                MemberCoupon.class);
    }

    private final cn.breeze.modules.promotion.mapper.MemberCouponMapper memberCouponMapper =
            Mockito.mock(cn.breeze.modules.promotion.mapper.MemberCouponMapper.class);

    /**
     * 构造被测服务，并把 CAS 落到 mock 的 mapper 上。
     *
     * <p>核销的条件更新现在走 Repository，桩必须打在被包装的 mapper 上——
     * 打在 service.update 上会永远不被调用。
     */
    private MemberCouponServiceImpl service() {
        return Mockito.spy(new MemberCouponServiceImpl(
                null,
                null,
                null,
                new cn.breeze.modules.promotion.repository.MemberCouponRepository(memberCouponMapper)));
    }

    private MemberCoupon coupon(String id, String memberId, String status) {
        MemberCoupon memberCoupon = new MemberCoupon();
        memberCoupon.setId(id);
        memberCoupon.setMemberId(memberId);
        memberCoupon.setMemberCouponStatus(status);
        return memberCoupon;
    }

    @Test
    @DisplayName("核销别人名下的券被拒绝")
    void rejectsCouponOwnedByAnotherMember() {
        MemberCouponServiceImpl service = service();
        doReturn(List.of(coupon("C-1", "M-OTHER", MemberCouponStatusEnum.NEW.name())))
                .when(memberCouponMapper)
                .selectByIds(any());

        ServiceException exception = assertThrows(ServiceException.class, () -> service.used("M-1", List.of("C-1")));

        assertEquals(ResultCode.USER_AUTHORITY_ERROR, exception.getResultCode());
        verify(memberCouponMapper, never()).update(any(), any());
    }

    @Test
    @DisplayName("并发核销：CAS 更新不到任何行时抛券已失效")
    void rejectsWhenCasUpdateLosesRace() {
        MemberCouponServiceImpl service = service();
        doReturn(List.of(coupon("C-1", "M-1", MemberCouponStatusEnum.NEW.name())))
                .when(memberCouponMapper)
                .selectByIds(any());
        when(memberCouponMapper.update(any(), any())).thenReturn(0);

        ServiceException exception = assertThrows(ServiceException.class, () -> service.used("M-1", List.of("C-1")));

        assertEquals(ResultCode.COUPON_EXPIRED, exception.getResultCode());
    }

    @Test
    @DisplayName("正常核销：每张券都走一次带状态条件的更新")
    void marksCouponsUsedOneByOne() {
        MemberCouponServiceImpl service = service();
        doReturn(List.of(
                        coupon("C-1", "M-1", MemberCouponStatusEnum.NEW.name()),
                        coupon("C-2", "M-1", MemberCouponStatusEnum.NEW.name())))
                .when(memberCouponMapper)
                .selectByIds(any());
        when(memberCouponMapper.update(any(), any())).thenReturn(1);

        service.used("M-1", List.of("C-1", "C-2"));

        verify(memberCouponMapper, times(2)).update(any(), any());
    }

    @Test
    @DisplayName("已使用/已过期的券直接被拒绝")
    void rejectsAlreadyUsedCoupon() {
        MemberCouponServiceImpl service = service();
        doReturn(List.of(coupon("C-1", "M-1", MemberCouponStatusEnum.USED.name())))
                .when(memberCouponMapper)
                .selectByIds(any());

        ServiceException exception = assertThrows(ServiceException.class, () -> service.used("M-1", List.of("C-1")));

        assertEquals(ResultCode.COUPON_EXPIRED, exception.getResultCode());
    }

    @Test
    @DisplayName("ids 为空时直接返回，不做任何查询")
    void emptyIdsIsNoop() {
        MemberCouponServiceImpl service = service();

        service.used("M-1", List.of());

        verify(memberCouponMapper, never()).selectByIds(any());
    }
}
