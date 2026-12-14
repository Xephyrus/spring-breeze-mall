package cn.breeze.modules.promotion.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.promotion.entity.dos.BargainActivity;
import cn.breeze.modules.promotion.entity.dos.BargainActivityGoods;
import cn.breeze.modules.promotion.entity.dos.BargainActivityLog;
import cn.breeze.modules.promotion.entity.dto.BargainActivityDTO;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.mapper.BargainActivityMapper;
import cn.breeze.modules.promotion.service.BargainActivityGoodsService;
import cn.breeze.modules.promotion.service.BargainActivityLogService;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 砍价活动帮砍防重及并发防护单元测试。
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
// Mockito/MyBatis-Plus 的泛型在运行时擦除，这里的 unchecked 告警无法在不改变语义前提下消除。
class BargainActivityServiceImplHelpTest {

    private BargainActivityServiceImpl bargainActivityService;
    private BargainActivityGoodsService bargainActivityGoodsService;
    private BargainActivityLogService bargainActivityLogService;
    private MemberService memberService;
    private RedissonClient redissonClient;
    private RLock rLock;
    private BargainActivityMapper bargainActivityMapper;

    private cn.breeze.modules.promotion.repository.BargainActivityRepository bargainActivityRepository;

    @BeforeEach
    void setUp() throws InterruptedException {
        bargainActivityRepository = mock(cn.breeze.modules.promotion.repository.BargainActivityRepository.class);
        bargainActivityService =
                spy(new BargainActivityServiceImpl(null, null, null, null, null, null, bargainActivityRepository));
        bargainActivityGoodsService = mock(BargainActivityGoodsService.class);
        bargainActivityLogService = mock(BargainActivityLogService.class);
        memberService = mock(MemberService.class);
        redissonClient = mock(RedissonClient.class);
        rLock = mock(RLock.class);
        bargainActivityMapper = mock(BargainActivityMapper.class);

        ReflectionTestUtils.setField(
                bargainActivityService, "bargainActivityGoodsService", bargainActivityGoodsService);
        ReflectionTestUtils.setField(bargainActivityService, "bargainActivityLogService", bargainActivityLogService);
        ReflectionTestUtils.setField(bargainActivityService, "memberService", memberService);
        ReflectionTestUtils.setField(bargainActivityService, "redissonClient", redissonClient);

        when(redissonClient.getLock(anyString())).thenReturn(rLock);
        when(rLock.tryLock(anyLong(), anyLong(), any(TimeUnit.class))).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(true);
    }

    private AuthUser mockUser() {
        return new AuthUser("testUser", "10001", "testNick", "http://avatar.jpg", UserEnums.MEMBER);
    }

    private Member mockMember() {
        Member member = new Member();
        member.setId("10001");
        member.setUsername("testUser");
        member.setFace("http://avatar.jpg");
        return member;
    }

    private BargainActivity mockActivity() {
        BargainActivity activity = new BargainActivity();
        activity.setId("act_1");
        activity.setBargainActivityGoodsId("goods_1");
        activity.setStatus(PromotionsStatusEnum.START.name());
        activity.setSurplusPrice(100.0);
        return activity;
    }

    private BargainActivityGoods mockGoods() {
        BargainActivityGoods goods = new BargainActivityGoods();
        goods.setId("goods_1");
        goods.setLowestPrice(10.0);
        goods.setHighestPrice(10.0);
        return goods;
    }

    @Test
    @DisplayName("正常帮砍成功：记录帮砍日志并更新活动剩余金额")
    void helpBargain_success() {
        try (MockedStatic<UserContext> userContextMock = mockStatic(UserContext.class)) {
            userContextMock.when(UserContext::getCurrentUser).thenReturn(mockUser());

            doReturn(java.util.Optional.of(mockActivity()))
                    .when(bargainActivityRepository)
                    .findById("act_1");
            doReturn(true).when(bargainActivityRepository).updateById(any(BargainActivity.class));
            when(memberService.getById("10001")).thenReturn(mockMember());
            when(bargainActivityGoodsService.getById("goods_1")).thenReturn(mockGoods());
            when(bargainActivityLogService.getByActivityAndMember(any(), any())).thenReturn(null);

            BargainActivityLog createdLog = new BargainActivityLog();
            createdLog.setId("1");
            createdLog.setSurplusPrice(90.0);
            when(bargainActivityLogService.addBargainActivityLog(any(BargainActivityDTO.class)))
                    .thenReturn(createdLog);

            BargainActivityLog result = bargainActivityService.helpBargain("act_1");

            assertThat(result).isNotNull();
            assertThat(result.getSurplusPrice()).isEqualTo(90.0);
            verify(rLock).unlock();
        }
    }

    @Test
    @DisplayName("并发重复点击：获取锁失败时抛出 PROMOTION_LOG_EXIST 异常")
    void helpBargain_lockFailed_throwsException() throws InterruptedException {
        try (MockedStatic<UserContext> userContextMock = mockStatic(UserContext.class)) {
            userContextMock.when(UserContext::getCurrentUser).thenReturn(mockUser());
            when(rLock.tryLock(anyLong(), anyLong(), any(TimeUnit.class))).thenReturn(false);

            assertThatThrownBy(() -> bargainActivityService.helpBargain("act_1"))
                    .isInstanceOf(ServiceException.class)
                    .extracting("resultCode")
                    .isEqualTo(ResultCode.PROMOTION_LOG_EXIST);
        }
    }

    @Test
    @DisplayName("已参与帮砍：再次帮砍时检查 count > 0 抛出 PROMOTION_LOG_EXIST 异常")
    void helpBargain_alreadyHelped_throwsException() {
        try (MockedStatic<UserContext> userContextMock = mockStatic(UserContext.class)) {
            userContextMock.when(UserContext::getCurrentUser).thenReturn(mockUser());

            doReturn(java.util.Optional.of(mockActivity()))
                    .when(bargainActivityRepository)
                    .findById("act_1");
            when(memberService.getById("10001")).thenReturn(mockMember());
            when(bargainActivityGoodsService.getById("goods_1")).thenReturn(mockGoods());
            when(bargainActivityLogService.getByActivityAndMember(any(), any())).thenReturn(new BargainActivityLog());

            assertThatThrownBy(() -> bargainActivityService.helpBargain("act_1"))
                    .isInstanceOf(ServiceException.class)
                    .extracting("resultCode")
                    .isEqualTo(ResultCode.PROMOTION_LOG_EXIST);

            verify(rLock).unlock();
        }
    }

    @Test
    @DisplayName("数据库唯一索引兜底：触发 DuplicateKeyException 转换为 PROMOTION_LOG_EXIST 异常")
    void helpBargain_duplicateKeyException_convertsToFriendlyException() {
        try (MockedStatic<UserContext> userContextMock = mockStatic(UserContext.class)) {
            userContextMock.when(UserContext::getCurrentUser).thenReturn(mockUser());

            doReturn(java.util.Optional.of(mockActivity()))
                    .when(bargainActivityRepository)
                    .findById("act_1");
            when(memberService.getById("10001")).thenReturn(mockMember());
            when(bargainActivityGoodsService.getById("goods_1")).thenReturn(mockGoods());
            when(bargainActivityLogService.getByActivityAndMember(any(), any())).thenReturn(null);
            when(bargainActivityLogService.addBargainActivityLog(any(BargainActivityDTO.class)))
                    .thenThrow(new DuplicateKeyException("Duplicate entry"));

            assertThatThrownBy(() -> bargainActivityService.helpBargain("act_1"))
                    .isInstanceOf(ServiceException.class)
                    .extracting("resultCode")
                    .isEqualTo(ResultCode.PROMOTION_LOG_EXIST);

            verify(rLock).unlock();
        }
    }
}
