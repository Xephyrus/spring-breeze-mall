package cn.lili.modules.wallet.serviceimpl;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.properties.RocketmqCustomProperties;
import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.message.LiliMessageTemplate;
import cn.lili.modules.member.service.MemberService;
import cn.lili.modules.payment.kit.PaymentTransferSupport;
import cn.lili.modules.system.service.SettingService;
import cn.lili.modules.wallet.entity.dos.MemberWallet;
import cn.lili.modules.wallet.mapper.MemberWithdrawApplyMapper;
import cn.lili.modules.wallet.repository.WalletRepository;
import cn.lili.modules.wallet.service.WalletLogService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 支付密码校验（资金流出前的二次确认）。
 *
 * <p>背景：钱包接口原先只提供「设置/修改密码」，**余额支付与提现都不校验密码**——
 * 用户以为设了密码有保护，实际上只要登录态就能把余额付出去或提走。
 *
 * <p>这里固化三种必须区分开的结果：
 * <ul>
 *   <li>钱包存在但**没设过密码** → {@code WALLET_PASSWORD_NOT_SET}（前端引导去设置）；
 *   <li>密码**不匹配**（含未传）→ {@code WALLET_PASSWORD_ERROR}；
 *   <li>钱包不存在 → {@code WALLET_NOT_EXIT_ERROR}。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MemberWalletVerifyPasswordTest {

    private static final String MEMBER_ID = "M1";

    @Mock
    private LiliMessageTemplate liliMessageTemplate;

    @Mock
    private RocketmqCustomProperties rocketmqCustomProperties;

    @Mock
    private WalletLogService walletLogService;

    @Mock
    private SettingService settingService;

    @Mock
    private MemberService memberService;

    @Mock
    private MemberWithdrawApplyMapper withdrawApplyMapper;

    @Mock
    private PaymentTransferSupport paymentTransfers;

    @Mock
    private WalletRepository walletRepository;

    private MemberWalletServiceImpl service;

    @BeforeEach
    void setUp() {
        service = spy(new MemberWalletServiceImpl(
                liliMessageTemplate,
                rocketmqCustomProperties,
                walletLogService,
                settingService,
                memberService,
                withdrawApplyMapper,
                paymentTransfers,
                walletRepository));
    }

    private AuthUser authUser() {
        AuthUser user = new AuthUser();
        user.setId(MEMBER_ID);
        return user;
    }

    private MemberWallet walletWithPassword(String rawPassword) {
        MemberWallet wallet = new MemberWallet();
        wallet.setId("W1");
        wallet.setMemberId(MEMBER_ID);
        if (rawPassword != null) {
            wallet.setWalletPassword(new BCryptPasswordEncoder().encode(rawPassword));
        }
        return wallet;
    }

    @DisplayName("密码正确：不抛异常")
    @Test
    void correctPasswordPasses() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(walletWithPassword("abc123")));
        try (MockedStatic<UserContext> ignored = mockStatic(UserContext.class)) {
            ((MockedStatic<UserContext>) ignored)
                    .when(UserContext::getCurrentUser)
                    .thenReturn(authUser());

            assertThatCode(() -> service.verifyWalletPassword("abc123")).doesNotThrowAnyException();
        }
    }

    @DisplayName("密码错误：给支付密码错误，而不是放行")
    @Test
    void wrongPasswordIsRejected() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(walletWithPassword("abc123")));
        try (MockedStatic<UserContext> ignored = mockStatic(UserContext.class)) {
            ((MockedStatic<UserContext>) ignored)
                    .when(UserContext::getCurrentUser)
                    .thenReturn(authUser());

            assertThatThrownBy(() -> service.verifyWalletPassword("wrong"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.WALLET_PASSWORD_ERROR);
        }
    }

    @DisplayName("未传密码：同样按密码错误处理（不能当成跳过校验）")
    @Test
    void blankPasswordIsRejected() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(walletWithPassword("abc123")));
        try (MockedStatic<UserContext> ignored = mockStatic(UserContext.class)) {
            ((MockedStatic<UserContext>) ignored)
                    .when(UserContext::getCurrentUser)
                    .thenReturn(authUser());

            assertThatThrownBy(() -> service.verifyWalletPassword(null))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.WALLET_PASSWORD_ERROR);
        }
    }

    @DisplayName("从未设置过密码：给「请先设置支付密码」，与密码错误区分")
    @Test
    void unsetPasswordIsReportedSeparately() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(walletWithPassword(null)));
        try (MockedStatic<UserContext> ignored = mockStatic(UserContext.class)) {
            ((MockedStatic<UserContext>) ignored)
                    .when(UserContext::getCurrentUser)
                    .thenReturn(authUser());

            assertThatThrownBy(() -> service.verifyWalletPassword("abc123"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.WALLET_PASSWORD_NOT_SET);
        }
    }

    @DisplayName("钱包不存在：给钱包不存在的错误")
    @Test
    void missingWalletIsRejected() {
        when(walletRepository.findWalletByMemberId(anyString())).thenReturn(Optional.empty());
        try (MockedStatic<UserContext> ignored = mockStatic(UserContext.class)) {
            ((MockedStatic<UserContext>) ignored)
                    .when(UserContext::getCurrentUser)
                    .thenReturn(authUser());

            assertThatThrownBy(() -> service.verifyWalletPassword("abc123"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.WALLET_NOT_EXIT_ERROR);
        }
    }

    @DisplayName("未登录：拒绝（避免拿不到会员时静默通过）")
    @Test
    void notLoggedInIsRejected() {
        try (MockedStatic<UserContext> ignored = mockStatic(UserContext.class)) {
            ((MockedStatic<UserContext>) ignored)
                    .when(UserContext::getCurrentUser)
                    .thenReturn(null);

            assertThatThrownBy(() -> service.verifyWalletPassword("abc123"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.USER_NOT_LOGIN);
        }
    }

    /** 让编译器确认 mock 类型被使用（避免 IDE 误报未使用字段） */
    @SuppressWarnings("unused")
    private final Object unusedMarker = mock(Object.class);
}
