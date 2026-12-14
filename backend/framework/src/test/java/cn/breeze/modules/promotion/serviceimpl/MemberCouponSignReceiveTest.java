package cn.breeze.modules.promotion.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.promotion.entity.dos.MemberCouponSign;
import cn.breeze.modules.promotion.entity.enums.CouponActivityTypeEnum;
import cn.breeze.modules.promotion.entity.vos.CouponActivityVO;
import cn.breeze.modules.promotion.mapper.MemberCouponSignMapper;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 自动发券的领取标记防重。
 *
 * <p>`receiveCoupon` 是「查领取标记 → 有则跳过 → 写标记 → 发券」，两步之间没有原子性。
 * 注册事件、登录事件、MQ 重投同时打到同一个会员时，会各发一次同一批自动券。
 * 现在按会员加锁，锁内重查标记。
 *
 * @author Bulishi
 */
class MemberCouponSignReceiveTest {

    private MemberCouponSignServiceImpl signService;

    private cn.breeze.modules.promotion.repository.MemberCouponSignRepository signRepository;
    private MemberCouponSignMapper signMapper;
    private RLock lock;
    private MockedStatic<UserContext> userContext;

    @BeforeEach
    void setUp() {
        signRepository =
                org.mockito.Mockito.mock(cn.breeze.modules.promotion.repository.MemberCouponSignRepository.class);
        signService = org.mockito.Mockito.spy(new MemberCouponSignServiceImpl(null, signRepository));
        // MP 的 saveBatch 依赖真实 sqlSession，单测里直接打桩
        org.mockito.Mockito.doReturn(true).when(signRepository).saveBatch(anyList());
        signMapper = mock(MemberCouponSignMapper.class);
        RedissonClient redisson = mock(RedissonClient.class);
        lock = mock(RLock.class);
        when(redisson.getLock(anyString())).thenReturn(lock);

        ReflectionTestUtils.setField(signService, "redisson", redisson);

        userContext = mockStatic(UserContext.class);
        userContext
                .when(UserContext::getCurrentUser)
                .thenReturn(AuthUser.builder()
                        .id("M-1")
                        .nickName("买家")
                        .role(UserEnums.MEMBER)
                        .build());
    }

    @AfterEach
    void tearDown() {
        userContext.close();
    }

    private CouponActivityVO activity(String id) {
        CouponActivityVO vo = new CouponActivityVO();
        vo.setId(id);
        // 精准发券类型：标记失效时间取活动结束时间，避免依赖「今天/本周/本月」的周期计算
        vo.setCouponActivityType(CouponActivityTypeEnum.SPECIFY.name());
        vo.setEndTime(new java.util.Date(System.currentTimeMillis() + 86_400_000L));
        return vo;
    }

    @Test
    @DisplayName("已经领过的活动直接跳过，并释放锁")
    void skipsAlreadySignedActivity() {
        when(signRepository.listByMemberId(any())).thenReturn(List.of(sign("A-1")));

        List<CouponActivityVO> result = signService.receiveCoupon(List.of(activity("A-1"), activity("A-2")));

        assertEquals(1, result.size());
        assertEquals("A-2", result.get(0).getId());
        verify(lock).lock();
        verify(lock).unlock();
    }

    @Test
    @DisplayName("首次领取：标记使用当前会员ID，并返回全部活动")
    void signsNewActivities() {
        when(signRepository.listByMemberId(any())).thenReturn(List.of());

        List<CouponActivityVO> result = signService.receiveCoupon(List.of(activity("A-1"), activity("A-2")));

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(vo -> "A-1".equals(vo.getId())));
        verify(lock).lock();
        verify(lock).unlock();
    }

    private MemberCouponSign sign(String activityId) {
        MemberCouponSign sign = new MemberCouponSign();
        sign.setMemberId("M-1");
        sign.setCouponActivityId(activityId);
        return sign;
    }
}
