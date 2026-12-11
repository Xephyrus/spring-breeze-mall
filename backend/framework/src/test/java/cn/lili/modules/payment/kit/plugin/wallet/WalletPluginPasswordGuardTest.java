package cn.lili.modules.payment.kit.plugin.wallet;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.modules.payment.entity.enums.CashierEnum;
import cn.lili.modules.payment.kit.CashierSupport;
import cn.lili.modules.payment.kit.dto.PayParam;
import cn.lili.modules.payment.kit.params.dto.CashierParam;
import cn.lili.modules.payment.repository.RefundLogRepository;
import cn.lili.modules.payment.service.PaymentService;
import cn.lili.modules.payment.service.RefundLogService;
import cn.lili.modules.wallet.service.MemberWalletService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

/**
 * 余额支付必须先过支付密码。
 *
 * <p>余额支付是**资金流出**：原先 `WalletPlugin` 拿到请求就直接进 `callBack` 扣款，
 * 支付密码形同摆设（用户设了密码也不校验）。正确顺序是：加锁 → **校验密码** → 取收银参数 → 扣款。
 *
 * <p>这里断言两件事：密码错时**不取收银参数、不扣款**；密码正确时校验发生在扣款之前。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WalletPluginPasswordGuardTest {

    /** 测试用支付密码：故意不用 32 位 hex（那是真实密钥的形状，会被 check-secrets 拦下） */
    private static final String WALLET_PASSWORD = "test-wallet-password";

    @Mock
    private PaymentService paymentService;

    @Mock
    private RefundLogService refundLogService;

    @Mock
    private MemberWalletService memberWalletService;

    @Mock
    private CashierSupport cashierSupport;

    @Mock
    private RedissonClient redisson;

    @Mock
    private RefundLogRepository refundLogRepository;

    @Mock
    private RLock lock;

    private WalletPlugin walletPlugin;

    @BeforeEach
    void setUp() {
        walletPlugin = new WalletPlugin(
                paymentService, refundLogService, memberWalletService, cashierSupport, redisson, refundLogRepository);
        when(redisson.getLock(anyString())).thenReturn(lock);
    }

    private PayParam payParam(String walletPassword) {
        PayParam param = new PayParam();
        param.setOrderType(CashierEnum.ORDER.name());
        param.setSn("ORDER-1");
        param.setClientType("H5");
        param.setWalletPassword(walletPassword);
        return param;
    }

    private AuthUser authUser() {
        AuthUser user = new AuthUser();
        user.setId("M1");
        return user;
    }

    @DisplayName("密码错误：拒绝支付，且不取收银参数、不扣款")
    @Test
    void wrongPasswordBlocksPaymentBeforeCashier() {
        org.mockito.Mockito.doThrow(new ServiceException(ResultCode.WALLET_PASSWORD_ERROR))
                .when(memberWalletService)
                .verifyWalletPassword(WALLET_PASSWORD);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThatThrownBy(() -> walletPlugin.nativePay(null, payParam(WALLET_PASSWORD)))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.WALLET_PASSWORD_ERROR);
        }

        verify(cashierSupport, never()).cashierParam(any(PayParam.class));
        verify(memberWalletService, never()).reduce(any());
        verify(lock, times(1)).unlock();
    }

    @DisplayName("密码正确：校验发生在取收银参数之前")
    @Test
    void passwordIsVerifiedBeforeCashier() {
        // 用「取收银参数就抛哨兵异常」把流程截断在此处：既不需要构造余额，
        // 又能证明密码校验确实排在取收银参数（以及后续扣款）之前。
        when(cashierSupport.cashierParam(any(PayParam.class)))
                .thenThrow(new ServiceException(ResultCode.PAY_NOT_SUPPORT));

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThatThrownBy(() -> walletPlugin.nativePay(null, payParam(WALLET_PASSWORD)))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.PAY_NOT_SUPPORT);
        }

        InOrder order = inOrder(memberWalletService, cashierSupport);
        order.verify(memberWalletService).verifyWalletPassword(WALLET_PASSWORD);
        order.verify(cashierSupport).cashierParam(any(PayParam.class));
    }

    @DisplayName("收银台未开启余额支付：仍然拒绝（原有校验不回退）")
    @Test
    void walletNotSupportedStillRejected() {
        CashierParam cashierParam = new CashierParam();
        cashierParam.setSupport(List.of("WECHAT"));
        when(cashierSupport.cashierParam(any(PayParam.class))).thenReturn(cashierParam);

        try (MockedStatic<UserContext> context = mockStatic(UserContext.class)) {
            context.when(UserContext::getCurrentUser).thenReturn(authUser());

            assertThatThrownBy(() -> walletPlugin.nativePay(null, payParam(WALLET_PASSWORD)))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getResultCode())
                    .isEqualTo(ResultCode.PAY_NOT_SUPPORT);
        }
        verify(memberWalletService).verifyWalletPassword(WALLET_PASSWORD);
    }

    /** 占位：避免 IDE 对未使用 mock 的提示 */
    @SuppressWarnings("unused")
    private final Object unusedMarker = mock(Object.class);
}
