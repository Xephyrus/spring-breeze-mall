package cn.breeze.controller.wallet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.sms.SmsUtil;
import cn.breeze.modules.system.service.SettingService;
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
 * 设置支付密码的两条路径。
 *
 * <p>首次设置与「找回」不是一回事：
 *
 * <ul>
 *   <li>**首次设置**：没有既有密码可绕过，拼图验证即可；
 *   <li>**已有密码再设置**：等于重置，必须验证**已绑定手机**——否则只要登录态有效 +
 *       过个拼图，就能把别人的支付密码换掉，支付密码这道防线等于形同虚设。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MemberWalletSetPasswordResetTest {

    private static final String MEMBER_ID = "M1";
    private static final String MOBILE = "13800138000";
    private static final String UUID = "uuid-1";
    /** 测试用支付密码：故意不用 32 位 hex（真实密钥的形状会被 check-secrets 拦下） */
    private static final String NEW_PASSWORD = "test-wallet-password";

    @Mock
    private MemberService memberService;

    @Mock
    private MemberWalletService memberWalletService;

    @Mock
    private SmsUtil smsUtil;

    @Mock
    private VerificationService verificationService;

    @Mock
    private SettingService settingService;

    private MemberWalletBuyerController controller;

    @BeforeEach
    void setUp() {
        controller = new MemberWalletBuyerController(
                memberService, memberWalletService, smsUtil, verificationService, settingService);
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

    private MemberWallet walletWithPassword() {
        MemberWallet wallet = new MemberWallet();
        wallet.setId("W1");
        wallet.setMemberId(MEMBER_ID);
        wallet.setWalletPassword("$2a$10$existing");
        return wallet;
    }

    private MemberWallet walletWithoutPassword() {
        MemberWallet wallet = new MemberWallet();
        wallet.setId("W1");
        wallet.setMemberId(MEMBER_ID);
        return wallet;
    }

    @DisplayName("首次设置：拼图验证通过即可，不需要短信码")
    @Test
    void firstTimeSetNeedsOnlyPiecedVerification() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(MOBILE));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(walletWithoutPassword());
        when(verificationService.check(UUID, VerificationEnums.WALLET_PASSWORD)).thenReturn(true);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());
            ResultMessage<Object> result = controller.setPassword(NEW_PASSWORD, null, UUID);

            assertThat(result.getResult()).isEqualTo("设置成功");
        }

        verify(memberWalletService).setMemberWalletPassword(any(Member.class), eq(NEW_PASSWORD));
        verify(smsUtil, never()).verifyCode(anyString(), any(), anyString(), anyString());
    }

    @DisplayName("首次设置：拼图验证未通过则拒绝")
    @Test
    void firstTimeSetRejectsWithoutPiecedVerification() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(MOBILE));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(walletWithoutPassword());
        when(verificationService.check(UUID, VerificationEnums.WALLET_PASSWORD)).thenReturn(false);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThatThrownBy(() -> controller.setPassword(NEW_PASSWORD, null, UUID))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.VERIFICATION_ERROR);
        }

        verify(memberWalletService, never()).setMemberWalletPassword(any(), anyString());
    }

    @DisplayName("已有密码（找回）：没传短信码直接拒绝，且不改密码")
    @Test
    void resetWithoutSmsCodeIsRejected() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(MOBILE));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(walletWithPassword());

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThatThrownBy(() -> controller.setPassword(NEW_PASSWORD, null, UUID))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.VERIFICATION_ERROR);
        }

        verify(memberWalletService, never()).setMemberWalletPassword(any(), anyString());
    }

    @DisplayName("已有密码（找回）：短信码错误也拒绝")
    @Test
    void resetWithWrongSmsCodeIsRejected() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(MOBILE));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(walletWithPassword());
        when(smsUtil.verifyCode(MOBILE, VerificationEnums.FIND_USER, UUID, "000000"))
                .thenReturn(false);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThatThrownBy(() -> controller.setPassword(NEW_PASSWORD, "000000", UUID))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.VERIFICATION_ERROR);
        }

        verify(memberWalletService, never()).setMemberWalletPassword(any(), anyString());
    }

    @DisplayName("已有密码（找回）：短信码正确才放行，且不再依赖拼图验证")
    @Test
    void resetWithCorrectSmsCodeSucceeds() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(MOBILE));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(walletWithPassword());
        when(smsUtil.verifyCode(MOBILE, VerificationEnums.FIND_USER, UUID, "123456"))
                .thenReturn(true);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThat(controller.setPassword(NEW_PASSWORD, "123456", UUID).getResult())
                    .isEqualTo("设置成功");
        }

        verify(smsUtil).verifyCode(MOBILE, VerificationEnums.FIND_USER, UUID, "123456");
        verify(memberWalletService).setMemberWalletPassword(any(Member.class), eq(NEW_PASSWORD));
        verify(verificationService, never()).check(anyString(), any());
    }

    @DisplayName("已有密码（找回）：没绑手机号时给出明确错误")
    @Test
    void resetWithoutBoundMobileIsRejected() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(null));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(walletWithPassword());

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThatThrownBy(() -> controller.setPassword(NEW_PASSWORD, "123456", UUID))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("未绑定手机号");
        }

        verify(memberWalletService, never()).setMemberWalletPassword(any(), anyString());
    }

    @DisplayName("钱包不存在：按首次设置处理（有密码才需要找回验证）")
    @Test
    void missingWalletFallsBackToFirstTimePath() {
        when(memberService.getById(MEMBER_ID)).thenReturn(member(MOBILE));
        when(memberWalletService.getMemberWalletDO(MEMBER_ID)).thenReturn(null);
        when(verificationService.check(UUID, VerificationEnums.WALLET_PASSWORD)).thenReturn(true);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThat(controller.setPassword(NEW_PASSWORD, null, UUID).getResult())
                    .isEqualTo("设置成功");
        }
    }
}
