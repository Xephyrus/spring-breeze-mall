package cn.breeze.modules.member.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.enums.PointTypeEnum;
import cn.breeze.modules.member.mapper.MemberMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 积分扣减的余额保护。
 *
 * <p>原来扣减时余额不足会「扣到 0 并返回成功」：两个并发订单各自把余额清零后
 * 都能拿到积分抵扣，等于积分超支。现在余额不足直接返回 false，由下单事务回滚。
 *
 * @author Bulishi
 */
class MemberPointDeductTest {

    private MemberServiceImpl memberService;
    private MemberMapper memberMapper;
    private ApplicationEventPublisher publisher;

    @BeforeEach
    void setUp() {
        memberService = new MemberServiceImpl(
                null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null);
        memberMapper = mock(MemberMapper.class);
        publisher = mock(ApplicationEventPublisher.class);
        ReflectionTestUtils.setField(
                memberService,
                "memberRepository",
                new cn.breeze.modules.member.repository.MemberRepository(memberMapper));
        ReflectionTestUtils.setField(memberService, "applicationEventPublisher", publisher);
        cn.breeze.common.properties.RocketmqCustomProperties rocketmq =
                mock(cn.breeze.common.properties.RocketmqCustomProperties.class);
        when(rocketmq.getMemberTopic()).thenReturn("member-topic");
        ReflectionTestUtils.setField(memberService, "rocketmqCustomProperties", rocketmq);
    }

    private Member member(long point, long totalPoint) {
        Member member = new Member();
        member.setId("M-1");
        member.setPoint(point);
        member.setTotalPoint(totalPoint);
        return member;
    }

    @Test
    @DisplayName("积分不足时扣减失败，不写库也不发消息")
    void deductFailsWhenBalanceInsufficient() {
        when(memberMapper.lockPointMember("M-1")).thenReturn(member(5L, 100L));

        Boolean result = memberService.updateMemberPoint(10L, PointTypeEnum.REDUCE.name(), "M-1", "下单扣积分", "ORDER_PAY");

        assertFalse(result);
        verify(memberMapper, never()).updateById(any(Member.class));
        verify(publisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("积分刚好够时正常扣减到 0")
    void deductToZeroWhenExactlyEnough() {
        Member stored = member(10L, 100L);
        when(memberMapper.lockPointMember("M-1")).thenReturn(stored);
        when(memberMapper.updateById(any(Member.class))).thenReturn(1);

        // 用 spy 之外的路径验证：直接调用，内部 updateById 走 baseMapper
        Boolean result = memberService.updateMemberPoint(10L, PointTypeEnum.REDUCE.name(), "M-1", "下单扣积分", "ORDER_PAY");

        assertTrue(result);
        assertEquals(0L, stored.getPoint());
        assertEquals(100L, stored.getTotalPoint());
    }

    @Test
    @DisplayName("增加积分不受余额限制，累计积分同步增加")
    void increaseAlwaysSucceeds() {
        Member stored = member(5L, 100L);
        when(memberMapper.lockPointMember("M-1")).thenReturn(stored);
        when(memberMapper.updateById(any(Member.class))).thenReturn(1);

        Boolean result = memberService.updateMemberPoint(15L, PointTypeEnum.INCREASE.name(), "M-1", "订单完成赠积分", "ORDER");

        assertTrue(result);
        assertEquals(20L, stored.getPoint());
        assertEquals(115L, stored.getTotalPoint());
    }

    @Test
    @DisplayName("会员不存在时抛 USER_NOT_EXIST")
    void throwsWhenMemberMissing() {
        when(memberMapper.lockPointMember("M-1")).thenReturn(null);

        org.junit.jupiter.api.Assertions.assertThrows(
                cn.breeze.common.exception.ServiceException.class,
                () -> memberService.updateMemberPoint(1L, PointTypeEnum.REDUCE.name(), "M-1", "x", "ORDER_PAY"));
    }
}
