package cn.breeze.modules.order.order.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.order.service.ReceiptService;
import cn.breeze.modules.order.trade.service.OrderLogService;
import cn.breeze.modules.promotion.service.PickupCardOrderService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

/**
 * 订单取消的并发保护测试。
 *
 * <p>背景：`cancel` 原来是「读订单 → 校验状态 → updateById」，
 * 两次并发取消（或取消撞上支付回调）会双双通过检查，导致重复退款与重复还库存。
 * 现在改成带状态条件的 CAS 更新，更新不到就抛 `ORDER_CAN_NOT_CANCEL`。
 *
 * @author Bulishi
 */
@ExtendWith(MockitoExtension.class)
class OrderCancelCasTest {

    @InjectMocks
    private OrderStatusSupport support;

    @Mock
    private OrderService orderService;

    @Mock
    private OrderItemService orderItemService;

    @Mock
    private OrderLogService orderLogService;

    @Mock
    private PickupCardOrderService pickupCardOrderService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private ReceiptService receiptService;

    @Mock
    private OrderPaymentSupport orderPaymentSupport;

    @Mock
    private cn.breeze.modules.order.order.mapper.OrderMapper orderMapper;

    @Mock
    private cn.breeze.modules.order.order.repository.OrderItemRepository orderItemRepository;

    /**
     * MyBatis-Plus 的 LambdaUpdateWrapper 需要实体元数据缓存，单测里手动初始化一次。
     */
    @BeforeAll
    static void initMybatisEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, cn.breeze.modules.order.order.entity.dos.OrderItem.class);
    }

    @BeforeEach
    void injectRepository() {
        org.springframework.test.util.ReflectionTestUtils.setField(
                support, "orderRepository", new cn.breeze.modules.order.order.repository.OrderRepository(orderMapper));
    }

    private Order order(String orderStatus, String payStatus) {
        Order order = new Order();
        order.setSn("O-1");
        order.setOrderStatus(orderStatus);
        order.setPayStatus(payStatus);
        order.setMemberId("M-1");
        order.setStoreId("S-1");
        return order;
    }

    private AuthUser manager() {
        return AuthUser.builder()
                .id("admin-1")
                .role(UserEnums.MANAGER)
                .username("admin")
                .build();
    }

    @Test
    @DisplayName("并发取消：状态条件更新失败时不再退款/发事件")
    void cancelLosesRaceThrowsAndSkipsSideEffects() {
        when(orderService.getBySn("O-1")).thenReturn(order(OrderStatusEnum.UNPAID.name(), PayStatusEnum.UNPAID.name()));
        when(orderMapper.update(any(), any())).thenReturn(0);

        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(manager());

            ServiceException exception =
                    assertThrows(ServiceException.class, () -> support.cancel("O-1", "用户取消", orderService));
            assertEquals(ResultCode.ORDER_CAN_NOT_CANCEL, exception.getResultCode());
        }

        verify(orderPaymentSupport, never()).refundCanceledOrderBySplit(any(), anyString());
        verify(applicationEventPublisher, never()).publishEvent(any());
        verify(orderItemService, never()).getBySn(any());
    }

    @Test
    @DisplayName("正常取消：CAS 成功后标记订单项并走退款/事件流程")
    void cancelSucceedsWhenCasMatches() {
        Order order = order(OrderStatusEnum.PAID.name(), PayStatusEnum.PAID.name());
        when(orderService.getBySn("O-1")).thenReturn(order);
        when(orderMapper.update(any(), any())).thenReturn(1);
        when(pickupCardOrderService.isPickupOrder("O-1")).thenReturn(false);

        Order result;
        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(manager());
            result = support.cancel("O-1", "用户取消", orderService);
        }

        assertEquals(OrderStatusEnum.CANCELLED.name(), result.getOrderStatus());
        verify(orderPaymentSupport).refundCanceledOrderBySplit(any(), anyString());
        verify(applicationEventPublisher).publishEvent(any());
    }
}
