package cn.breeze.event.impl;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.order.order.entity.dto.OrderMessage;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.system.service.SettingService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 订单完成消息不发放或登记购物积分，发放统一交给关闭售后任务。
 *
 * @author Bulbasaur
 * @since 2026-11-05
 */
class MemberPointExecuteCompletionTest {
    /**
     * 确认收货的完成事件不得查询订单或变更积分余额。
     */
    @Test
    void completionEventDoesNotAwardShoppingPoints() {
        var execute = new MemberPointExecute(null, null, null, null);
        var members = mock(MemberService.class);
        var orders = mock(OrderService.class);
        var settings = mock(SettingService.class);
        ReflectionTestUtils.setField(execute, "memberService", members);
        ReflectionTestUtils.setField(execute, "orderService", orders);
        ReflectionTestUtils.setField(execute, "settingService", settings);
        var message = new OrderMessage();
        message.setOrderSn("order");
        message.setNewStatus(OrderStatusEnum.COMPLETED);
        execute.orderChange(message);
        verifyNoInteractions(members, orders, settings);
    }
}
