package cn.breeze.controller.passport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.sms.SmsUtil;
import cn.breeze.modules.verification.entity.enums.VerificationEnums;
import cn.breeze.modules.verification.service.VerificationService;
import cn.breeze.modules.wallet.entity.dos.MemberWallet;
import cn.breeze.modules.wallet.service.MemberWalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * 换绑手机号必须先验证支付密码。
 *
 * <p>为什么这条比看起来重要：换绑与「找回支付密码」是一条链——
 *
 * <pre>
 * 拿到登录态 → 换绑到自己的手机 → 用短信码重置支付密码 → 花掉余额
 * </pre>
 *
 * <p>所以只要**已经有支付密码**，换绑就必须先过支付密码这道关；首次绑定没有既存防线，不额外要求。
 *
 * <p>另一个细节：护栏放在短信校验**之前**——短信码校验会消费掉验证码，
 * 如果先校验短信再要求密码，用户得重新发一次码。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MemberBindMobileWalletPasswordTest {

    private static final String MEMBER_ID = "M1";
    private static final String OLD_MOBILE = "13800138000";
    private static final String NEW_MOBILE = "13900139000";
    private static final String UUID = "uuid-1";
    private static final String CODE = "123456";
    private static final String WALLET_PASSWORD = "test-wallet-password";

    @Mock
    private MemberService memberService;

    @Mock
    private SmsUtil smsUtil;

    @Mock
    private VerificationService verificationService;

    @Mock
    private MemberWalletService memberWalletService;

    @Mock
    private cn.breeze.modules.member.service.MemberShareLogService memberShareLogService;

    @Mock
    private cn.breeze.modules.member.service.MemberShareRegisterService memberShareRegisterService;

    private MemberBuyerController controller;

    @BeforeEach
    void setUp() {
        controller = new MemberBuyerController(
                memberService,
                smsUtil,
                memberWalletService,
                verificationService,
                memberShareLogService,
                memberShareRegisterService);
    }

    private AuthUser authUser() {
        AuthUser user = new AuthUser();
        user.setId(MEMBER_ID);
        return user;
    }

    private Member member(String mobile) {
        Member member = new Member();
        member.setId(MEMBER_ID);
        member.setMobile(mobile);
        return member;
    }

    private MemberWallet wallet(boolean withPassword) {
        MemberWallet wallet = new MemberWallet();
        wallet.setId("W1");
        wallet.setMemberId(MEMBER_ID);
        if (withPassword) {
            wallet.setWalletPassword("$2a$10$existing");
        }
        return wallet;
    }

    @DisplayName("换绑 + 已有支付密码：没传支付密码直接拒绝，且不消耗短信码")
    @Test
    void changeMobileWithoutWalletPasswordIsRejectedBeforeSms() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(OLD_MOBILE));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(wallet(true));

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThatThrownBy(() -> controller.bindMobile(NEW_MOBILE, CODE, UUID, null))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.WALLET_PASSWORD_REQUIRED);
        }

        // 关键：短信码没有被消费，用户补上支付密码后还能用同一个码重试
        verify(smsUtil, never()).verifyCode(anyString(), any(), anyString(), anyString());
        verify(memberService, never()).changeMobile(anyString(), anyString());
    }

    @DisplayName("换绑 + 支付密码错误：拒绝且不改手机号")
    @Test
    void changeMobileWithWrongWalletPasswordIsRejected() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(OLD_MOBILE));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(wallet(true));
        doThrow(new ServiceException(ResultCode.WALLET_PASSWORD_ERROR))
                .when(memberWalletService)
                .verifyWalletPassword(WALLET_PASSWORD);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThatThrownBy(() -> controller.bindMobile(NEW_MOBILE, CODE, UUID, WALLET_PASSWORD))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.WALLET_PASSWORD_ERROR);
        }

        verify(memberService, never()).changeMobile(anyString(), anyString());
    }

    @DisplayName("换绑 + 支付密码正确：放行，然后再校验短信码并改号")
    @Test
    void changeMobileWithCorrectWalletPasswordSucceeds() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(OLD_MOBILE));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(wallet(true));
        when(smsUtil.verifyCode(NEW_MOBILE, VerificationEnums.BIND_MOBILE, UUID, CODE))
                .thenReturn(true);
        when(memberService.findByMobile(NEW_MOBILE)).thenReturn(null);
        when(memberService.changeMobile(MEMBER_ID, NEW_MOBILE)).thenReturn(true);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThat(controller.bindMobile(NEW_MOBILE, CODE, UUID, WALLET_PASSWORD))
                    .isNotNull();
        }

        verify(memberWalletService).verifyWalletPassword(WALLET_PASSWORD);
        verify(smsUtil).verifyCode(NEW_MOBILE, VerificationEnums.BIND_MOBILE, UUID, CODE);
        verify(memberService).changeMobile(MEMBER_ID, NEW_MOBILE);
    }

    @DisplayName("首次绑定（原无手机号）：不要求支付密码")
    @Test
    void firstTimeBindDoesNotRequireWalletPassword() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(null));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(wallet(true));
        when(smsUtil.verifyCode(NEW_MOBILE, VerificationEnums.BIND_MOBILE, UUID, CODE))
                .thenReturn(true);
        when(memberService.findByMobile(NEW_MOBILE)).thenReturn(null);
        when(memberService.changeMobile(MEMBER_ID, NEW_MOBILE)).thenReturn(true);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThat(controller.bindMobile(NEW_MOBILE, CODE, UUID, null)).isNotNull();
        }

        verify(memberWalletService, never()).verifyWalletPassword(anyString());
    }

    @DisplayName("没有支付密码：换绑不额外要求密码")
    @Test
    void changeMobileWithoutWalletPasswordSetDoesNotRequireIt() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(OLD_MOBILE));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(wallet(false));
        when(smsUtil.verifyCode(NEW_MOBILE, VerificationEnums.BIND_MOBILE, UUID, CODE))
                .thenReturn(true);
        when(memberService.findByMobile(NEW_MOBILE)).thenReturn(null);
        when(memberService.changeMobile(MEMBER_ID, NEW_MOBILE)).thenReturn(true);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThat(controller.bindMobile(NEW_MOBILE, CODE, UUID, null)).isNotNull();
        }

        verify(memberWalletService, never()).verifyWalletPassword(anyString());
    }
}
