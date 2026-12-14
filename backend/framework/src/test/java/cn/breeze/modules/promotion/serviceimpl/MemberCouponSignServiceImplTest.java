package cn.breeze.modules.promotion.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.modules.promotion.entity.dos.MemberCouponSign;
import cn.breeze.modules.promotion.entity.enums.CouponActivityTypeEnum;
import cn.breeze.modules.promotion.entity.enums.CouponFrequencyEnum;
import cn.breeze.modules.promotion.entity.vos.CouponActivityVO;
import cn.breeze.modules.promotion.mapper.MemberCouponSignMapper;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

/**
 * 自动发券的加锁、去重与失效时间断言。
 *
 * <p>「自动发券」是**没有用户操作也会触发**的流程（注册事件、登录事件、MQ 重投），
 * 所以三件事必须守住，否则就是白送礼：
 *
 * <ul>
 *   <li>**按会员加锁**：领取标记是「先查后写」，并发触发会让同一个人把同一批券领两次；
 *       锁也必须在 finally 里释放，否则异常一次就永久卡住这个会员；
 *   <li>**已有标记的活动跳过**：靠 `MemberCouponSign` 去重，漏了就是重复发放；
 *   <li>**失效时间决定"多久能再领"**：按天/周/月分别是当天末、下周周末、下月月初前一刻；
 *       精准发券则用活动结束时间。写错会让券的领取频率失真。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class MemberCouponSignServiceImplTest {

    private static final String MEMBER_ID = "M-1";

    private MemberCouponSignMapper mapper;
    private RedissonClient redisson;
    private RLock lock;
    private MemberCouponSignServiceImpl service;

    private cn.breeze.modules.promotion.repository.MemberCouponSignRepository memberCouponSignRepository;

    @BeforeEach
    void setUp() {
        redisson = mock(RedissonClient.class);
        lock = mock(RLock.class);
        when(redisson.getLock(anyString())).thenReturn(lock);
        mapper = mock(MemberCouponSignMapper.class);
        memberCouponSignRepository = mock(cn.breeze.modules.promotion.repository.MemberCouponSignRepository.class);
        service = spy(new MemberCouponSignServiceImpl(redisson, memberCouponSignRepository));
    }

    @DisplayName("按会员加锁：锁 key 带会员 ID，正常路径结束后释放")
    @Test
    void receiveCouponLocksPerMemberAndUnlocks() {
        doReturn(new ArrayList<>()).when(memberCouponSignRepository).listByMemberId(any());
        doReturn(true).when(memberCouponSignRepository).saveBatch(anyList());

        MockedStatic<UserContext> users = member();
        try (users) {
            service.receiveCoupon(List.of(activity("A-1", CouponFrequencyEnum.DAY)));
        }

        verify(redisson).getLock("coupon:auto:" + MEMBER_ID);
        verify(lock).lock();
        verify(lock).unlock();
    }

    @DisplayName("发放过程抛异常时仍要释放锁（否则该会员被永久卡住）")
    @Test
    void receiveCouponUnlocksOnFailure() {
        doReturn(new ArrayList<>()).when(memberCouponSignRepository).listByMemberId(any());
        // 未知频率 + 非精准发券 → getInvalidTime 抛异常
        CouponActivityVO bad = activity("A-1", null);
        bad.setCouponActivityType(CouponActivityTypeEnum.AUTO_COUPON.name());

        MockedStatic<UserContext> users = member();
        try (users) {
            assertThatThrownBy(() -> service.receiveCoupon(List.of(bad))).isInstanceOf(ServiceException.class);
        }

        verify(lock).unlock();
        verify(memberCouponSignRepository, never()).saveBatch(anyList());
    }

    @DisplayName("已领过的活动跳过，不重复发放")
    @Test
    void receivedActivityIsSkipped() {
        MemberCouponSign signed = new MemberCouponSign();
        signed.setCouponActivityId("A-1");
        doReturn(new ArrayList<>(List.of(signed)))
                .when(memberCouponSignRepository)
                .listByMemberId(any());
        doReturn(true).when(memberCouponSignRepository).saveBatch(anyList());

        MockedStatic<UserContext> users = member();
        try (users) {
            List<CouponActivityVO> received = service.receiveCoupon(List.of(activity("A-1", CouponFrequencyEnum.DAY)));

            assertThat(received).isEmpty();
        }
    }

    @DisplayName("未领过的活动：生成标记并落库（会员、活动、失效时间三个字段都要对）")
    @Test
    void newActivityCreatesSign() {
        doReturn(new ArrayList<>()).when(memberCouponSignRepository).listByMemberId(any());
        doReturn(true).when(memberCouponSignRepository).saveBatch(anyList());
        CouponActivityVO activity = activity("A-2", CouponFrequencyEnum.DAY);

        MockedStatic<UserContext> users = member();
        try (users) {
            List<CouponActivityVO> received = service.receiveCoupon(List.of(activity));
            assertThat(received).hasSize(1);
            assertThat(received.get(0).getId()).isEqualTo("A-2");
        }

        ArgumentCaptor<List<MemberCouponSign>> captor = signCaptor();
        verify(memberCouponSignRepository).saveBatch(captor.capture());
        MemberCouponSign sign = captor.getValue().get(0);
        assertThat(sign.getMemberId()).isEqualTo(MEMBER_ID);
        assertThat(sign.getCouponActivityId()).isEqualTo("A-2");
        assertThat(sign.getInvalidTime()).isEqualTo(DateUtil.getCurrentDayEndTime());
    }

    @DisplayName("按天：失效时间是当天结束")
    @Test
    void dayFrequencyExpiresAtDayEnd() {
        doReturn(new ArrayList<>()).when(memberCouponSignRepository).listByMemberId(any());
        doReturn(true).when(memberCouponSignRepository).saveBatch(anyList());

        MockedStatic<UserContext> users = member();
        try (users) {
            service.receiveCoupon(List.of(activity("A-1", CouponFrequencyEnum.DAY)));
        }

        assertThat(capturedInvalidTime()).isEqualTo(DateUtil.getCurrentDayEndTime());
    }

    @DisplayName("按周：失效时间落在未来一周内（下周结束前一刻）")
    @Test
    void weekFrequencyExpiresWithinNextWeek() {
        doReturn(new ArrayList<>()).when(memberCouponSignRepository).listByMemberId(any());
        doReturn(true).when(memberCouponSignRepository).saveBatch(anyList());

        MockedStatic<UserContext> users = member();
        try (users) {
            service.receiveCoupon(List.of(activity("A-1", CouponFrequencyEnum.WEEK)));
        }

        Date invalid = capturedInvalidTime();
        Date now = new Date();
        assertThat(invalid).isAfter(now);
        // 最多跨到下周结束（7 天 + 当天余量），不能是更远
        assertThat(invalid.getTime() - now.getTime()).isLessThan(8L * 24 * 3600 * 1000);
    }

    @DisplayName("按月：失效时间落在未来一个月内（下月月初前一刻）")
    @Test
    void monthFrequencyExpiresWithinNextMonth() {
        doReturn(new ArrayList<>()).when(memberCouponSignRepository).listByMemberId(any());
        doReturn(true).when(memberCouponSignRepository).saveBatch(anyList());

        MockedStatic<UserContext> users = member();
        try (users) {
            service.receiveCoupon(List.of(activity("A-1", CouponFrequencyEnum.MONTH)));
        }

        Date invalid = capturedInvalidTime();
        Date now = new Date();
        assertThat(invalid).isAfter(now);
        assertThat(invalid.getTime() - now.getTime()).isLessThan(32L * 24 * 3600 * 1000);
    }

    @DisplayName("精准发券：失效时间取活动结束时间（同一活动整个周期只能领一次）")
    @Test
    void specifyActivityExpiresAtActivityEnd() {
        doReturn(new ArrayList<>()).when(memberCouponSignRepository).listByMemberId(any());
        doReturn(true).when(memberCouponSignRepository).saveBatch(anyList());
        CouponActivityVO activity = activity("A-1", null);
        activity.setCouponActivityType(CouponActivityTypeEnum.SPECIFY.name());
        Date endTime = new Date(System.currentTimeMillis() + 3L * 24 * 3600 * 1000);
        activity.setEndTime(endTime);

        MockedStatic<UserContext> users = member();
        try (users) {
            service.receiveCoupon(List.of(activity));
        }

        assertThat(capturedInvalidTime()).isEqualTo(endTime);
    }

    @DisplayName("频率与类型都不认识：拒绝生成标记")
    @Test
    void unknownFrequencyAndTypeIsRejected() {
        doReturn(new ArrayList<>()).when(memberCouponSignRepository).listByMemberId(any());
        CouponActivityVO activity = activity("A-1", null);
        activity.setCouponActivityType(CouponActivityTypeEnum.AUTO_COUPON.name());

        MockedStatic<UserContext> users = member();
        try (users) {
            assertThatThrownBy(() -> service.receiveCoupon(List.of(activity))).isInstanceOf(ServiceException.class);
        }

        verify(memberCouponSignRepository, never()).saveBatch(anyList());
    }

    @DisplayName("清理过期标记：按失效时间早于今天零点删除")
    @Test
    void cleanDeletesExpiredSigns() {
        service.clean();

        verify(memberCouponSignRepository).deleteExpired(any());
    }

    private CouponActivityVO activity(String id, CouponFrequencyEnum frequency) {
        CouponActivityVO activity = new CouponActivityVO();
        activity.setId(id);
        activity.setCouponFrequencyEnum(frequency == null ? null : frequency.name());
        activity.setCouponActivityType(CouponActivityTypeEnum.AUTO_COUPON.name());
        activity.setEndTime(new Date(System.currentTimeMillis() + 24L * 3600 * 1000));
        return activity;
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<List<MemberCouponSign>> signCaptor() {
        return (ArgumentCaptor<List<MemberCouponSign>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(List.class);
    }

    /** 取最近一次 saveBatch 里第一条标记的失效时间 */
    private Date capturedInvalidTime() {
        ArgumentCaptor<List<MemberCouponSign>> captor = signCaptor();
        verify(memberCouponSignRepository).saveBatch(captor.capture());
        return captor.getValue().get(0).getInvalidTime();
    }

    /**
     * 把 mock mapper 塞进 ServiceImpl 的 baseMapper 字段。
     *
     * @param target 目标对象
     * @param mapper mock mapper
     */
    private void injectBaseMapper(Object target, Object mapper) {
        Class<?> c = target.getClass();
        while (c != null) {
            for (Field field : c.getDeclaredFields()) {
                if ("baseMapper".equals(field.getName())) {
                    field.setAccessible(true);
                    try {
                        field.set(target, mapper);
                    } catch (IllegalAccessException e) {
                        throw new IllegalStateException(e);
                    }
                    return;
                }
            }
            c = c.getSuperclass();
        }
        throw new IllegalStateException("未找到 baseMapper 字段");
    }

    private MockedStatic<UserContext> member() {
        MockedStatic<UserContext> users = mockStatic(UserContext.class);
        users.when(UserContext::getCurrentUser)
                .thenReturn(
                        AuthUser.builder().id(MEMBER_ID).role(UserEnums.MEMBER).build());
        return users;
    }
}
