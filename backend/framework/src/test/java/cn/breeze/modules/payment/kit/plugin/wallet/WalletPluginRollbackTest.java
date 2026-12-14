package cn.breeze.modules.payment.kit.plugin.wallet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.payment.kit.dto.PayParam;
import cn.breeze.modules.payment.kit.dto.PaymentSuccessParams;
import cn.breeze.modules.payment.kit.params.dto.CashierParam;
import cn.breeze.modules.payment.service.PaymentService;
import cn.breeze.modules.wallet.entity.dto.MemberWalletUpdateDTO;
import cn.breeze.modules.wallet.service.MemberWalletService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 余额支付的扣款回滚覆盖度。
 *
 * <p>原来只捕获 `ServiceException`：如果 `paymentService.success` 抛的是数据库异常之类的
 * `RuntimeException`，余额已经扣了却不会退回，用户直接丢钱。
 *
 * @author Bulishi
 */
class WalletPluginRollbackTest {

    private WalletPlugin plugin;
    private MemberWalletService walletService;
    private PaymentService paymentService;
    private MockedStatic<UserContext> userContext;

    @BeforeEach
    void setUp() {
        plugin = new WalletPlugin(null, null, null, null, null, null);
        walletService = mock(MemberWalletService.class);
        paymentService = mock(PaymentService.class);
        ReflectionTestUtils.setField(plugin, "memberWalletService", walletService);
        ReflectionTestUtils.setField(plugin, "paymentService", paymentService);

        userContext = mockStatic(UserContext.class);
        userContext
                .when(UserContext::getCurrentUser)
                .thenReturn(AuthUser.builder()
                        .id("M-1")
                        .role(UserEnums.MEMBER)
                        .username("buyer")
                        .build());
    }

    @AfterEach
    void tearDown() {
        userContext.close();
    }

    private CashierParam cashierParam() {
        CashierParam param = new CashierParam();
        param.setPrice(12.30);
        param.setOrderSns("ORDER-1");
        return param;
    }

    @Test
    @DisplayName("余额不足时不发起支付、不写退款日志")
    void insufficientBalanceStops() {
        when(walletService.reduce(any())).thenReturn(false);

        ServiceException exception =
                assertThrows(ServiceException.class, () -> plugin.callBack(new PayParam(), cashierParam()));

        assertEquals(ResultCode.WALLET_INSUFFICIENT, exception.getResultCode());
        verify(paymentService, never()).success(any());
        verify(walletService, never()).increase(any());
    }

    @Test
    @DisplayName("支付成功：不触发回滚")
    void successDoesNotRollback() {
        when(walletService.reduce(any())).thenReturn(true);

        plugin.callBack(new PayParam(), cashierParam());

        verify(paymentService).success(any(PaymentSuccessParams.class));
        verify(walletService, never()).increase(any());
    }

    @Test
    @DisplayName("业务异常：退回余额并原样抛出")
    void serviceExceptionRollsBack() {
        when(walletService.reduce(any())).thenReturn(true);
        ServiceException failed = new ServiceException(ResultCode.PAY_DOUBLE_ERROR);
        org.mockito.Mockito.doThrow(failed).when(paymentService).success(any());

        ServiceException thrown =
                assertThrows(ServiceException.class, () -> plugin.callBack(new PayParam(), cashierParam()));

        assertSame(failed, thrown);
        verify(walletService, times(1)).increase(any(MemberWalletUpdateDTO.class));
    }

    @Test
    @DisplayName("非业务异常（如数据库异常）也必须退回余额")
    void unexpectedExceptionRollsBack() {
        when(walletService.reduce(any())).thenReturn(true);
        org.mockito.Mockito.doThrow(new IllegalStateException("db down"))
                .when(paymentService)
                .success(any());

        ServiceException thrown =
                assertThrows(ServiceException.class, () -> plugin.callBack(new PayParam(), cashierParam()));

        assertEquals(ResultCode.PAY_ERROR, thrown.getResultCode());
        verify(walletService, times(1)).increase(any(MemberWalletUpdateDTO.class));
    }

    @Test
    @DisplayName("回滚本身失败时仍抛出原始错误，不掩盖")
    void rollbackFailureStillThrowsOriginal() {
        when(walletService.reduce(any())).thenReturn(true);
        org.mockito.Mockito.doThrow(new IllegalStateException("db down"))
                .when(paymentService)
                .success(any());
        org.mockito.Mockito.doThrow(new IllegalStateException("rollback down"))
                .when(walletService)
                .increase(any());

        ServiceException thrown =
                assertThrows(ServiceException.class, () -> plugin.callBack(new PayParam(), cashierParam()));

        assertEquals(ResultCode.PAY_ERROR, thrown.getResultCode());
        verify(walletService, times(1)).increase(any(MemberWalletUpdateDTO.class));
    }
}
