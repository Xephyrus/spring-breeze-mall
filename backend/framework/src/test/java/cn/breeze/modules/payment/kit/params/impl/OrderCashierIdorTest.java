package cn.breeze.modules.payment.kit.params.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.entity.vo.OrderDetailVO;
import cn.breeze.modules.order.order.entity.vo.OrderInfoVO;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.payment.entity.enums.CashierEnum;
import cn.breeze.modules.payment.kit.dto.PayParam;
import cn.breeze.modules.system.service.SettingService;
import java.util.Collections;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 订单收银台按 SN 查单必须绑定当前买家，防匿名 / 越权 IDOR。
 */
class OrderCashierIdorTest {

    @Test
    void getPaymentParamsRejectsAnonymous() {
        OrderCashier cashier = new OrderCashier(null, null);
        OrderService orderService = mock(OrderService.class);
        ReflectionTestUtils.setField(cashier, "orderService", orderService);
        ReflectionTestUtils.setField(cashier, "settingService", mock(SettingService.class));

        Order order = new Order();
        order.setMemberId("buyer-1");
        order.setPayStatus(PayStatusEnum.UNPAID.name());
        order.setOrderStatus(OrderStatusEnum.UNPAID.name());
        order.setFlowPrice(10.0);
        order.setCreateTime(new Date());
        OrderDetailVO detail = new OrderDetailVO(new OrderInfoVO(order, null), Collections.emptyList(), null, null);
        when(orderService.queryDetail("SN-1")).thenReturn(detail);

        PayParam param = new PayParam();
        param.setOrderType(CashierEnum.ORDER.name());
        param.setSn("SN-1");

        try (MockedStatic<UserContext> ctx = mockStatic(UserContext.class)) {
            ctx.when(UserContext::getCurrentUser).thenReturn(null);
            ServiceException ex = assertThrows(ServiceException.class, () -> cashier.getPaymentParams(param));
            assertEquals(ResultCode.USER_NOT_LOGIN.code(), ex.getResultCode().code());
        }
    }

    @Test
    void getPaymentParamsRejectsOtherMember() {
        OrderCashier cashier = new OrderCashier(null, null);
        OrderService orderService = mock(OrderService.class);
        ReflectionTestUtils.setField(cashier, "orderService", orderService);
        ReflectionTestUtils.setField(cashier, "settingService", mock(SettingService.class));

        Order order = new Order();
        order.setMemberId("buyer-owner");
        order.setPayStatus(PayStatusEnum.UNPAID.name());
        order.setOrderStatus(OrderStatusEnum.UNPAID.name());
        order.setFlowPrice(10.0);
        order.setCreateTime(new Date());
        when(orderService.queryDetail("SN-2"))
                .thenReturn(new OrderDetailVO(new OrderInfoVO(order, null), Collections.emptyList(), null, null));

        PayParam param = new PayParam();
        param.setOrderType(CashierEnum.ORDER.name());
        param.setSn("SN-2");

        AuthUser other = AuthUser.builder()
                .id("buyer-other")
                .role(UserEnums.MEMBER)
                .username("x")
                .build();
        try (MockedStatic<UserContext> ctx = mockStatic(UserContext.class)) {
            ctx.when(UserContext::getCurrentUser).thenReturn(other);
            ServiceException ex = assertThrows(ServiceException.class, () -> cashier.getPaymentParams(param));
            assertEquals(
                    ResultCode.USER_AUTHORITY_ERROR.code(), ex.getResultCode().code());
        }
    }

    @Test
    void paymentResultRejectsOtherMember() {
        OrderCashier cashier = new OrderCashier(null, null);
        OrderService orderService = mock(OrderService.class);
        ReflectionTestUtils.setField(cashier, "orderService", orderService);

        Order order = new Order();
        order.setMemberId("buyer-owner");
        order.setPayStatus(PayStatusEnum.PAID.name());
        when(orderService.getBySn("SN-3")).thenReturn(order);

        PayParam param = new PayParam();
        param.setOrderType(CashierEnum.ORDER.name());
        param.setSn("SN-3");

        AuthUser other = AuthUser.builder()
                .id("buyer-other")
                .role(UserEnums.MEMBER)
                .username("x")
                .build();
        try (MockedStatic<UserContext> ctx = mockStatic(UserContext.class)) {
            ctx.when(UserContext::getCurrentUser).thenReturn(other);
            ServiceException ex = assertThrows(ServiceException.class, () -> cashier.paymentResult(param));
            assertEquals(
                    ResultCode.USER_AUTHORITY_ERROR.code(), ex.getResultCode().code());
        }
    }
}
