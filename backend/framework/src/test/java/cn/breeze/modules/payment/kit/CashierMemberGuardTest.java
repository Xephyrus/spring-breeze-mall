package cn.breeze.modules.payment.kit;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/**
 * 收银台归属校验：匿名 / 越权 SN 必须拒绝，本人可过。
 */
class CashierMemberGuardTest {

    @Test
    void anonymousRejected() {
        try (MockedStatic<UserContext> ctx = mockStatic(UserContext.class)) {
            ctx.when(UserContext::getCurrentUser).thenReturn(null);
            ServiceException ex = assertThrows(
                    ServiceException.class, () -> CashierMemberGuard.requireOwnedByCurrentMember("buyer-1"));
            assertEquals(ResultCode.USER_NOT_LOGIN.code(), ex.getResultCode().code());
        }
    }

    @Test
    void otherMemberRejected() {
        AuthUser user = AuthUser.builder()
                .id("buyer-1")
                .role(UserEnums.MEMBER)
                .username("a")
                .build();
        try (MockedStatic<UserContext> ctx = mockStatic(UserContext.class)) {
            ctx.when(UserContext::getCurrentUser).thenReturn(user);
            ServiceException ex = assertThrows(
                    ServiceException.class, () -> CashierMemberGuard.requireOwnedByCurrentMember("buyer-2"));
            assertEquals(
                    ResultCode.USER_AUTHORITY_ERROR.code(), ex.getResultCode().code());
        }
    }

    @Test
    void ownerAllowed() {
        AuthUser user = AuthUser.builder()
                .id("buyer-1")
                .role(UserEnums.MEMBER)
                .username("a")
                .build();
        try (MockedStatic<UserContext> ctx = mockStatic(UserContext.class)) {
            ctx.when(UserContext::getCurrentUser).thenReturn(user);
            assertThatCode(() -> CashierMemberGuard.requireOwnedByCurrentMember("buyer-1"))
                    .doesNotThrowAnyException();
        }
    }

    @Test
    void blankMemberIdRejected() {
        AuthUser user = AuthUser.builder()
                .id("buyer-1")
                .role(UserEnums.MEMBER)
                .username("a")
                .build();
        try (MockedStatic<UserContext> ctx = mockStatic(UserContext.class)) {
            ctx.when(UserContext::getCurrentUser).thenReturn(user);
            ServiceException ex =
                    assertThrows(ServiceException.class, () -> CashierMemberGuard.requireOwnedByCurrentMember(""));
            assertEquals(
                    ResultCode.USER_AUTHORITY_ERROR.code(), ex.getResultCode().code());
        }
    }
}
