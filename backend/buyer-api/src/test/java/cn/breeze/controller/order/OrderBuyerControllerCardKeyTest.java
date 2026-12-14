package cn.breeze.controller.order;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.modules.goods.service.CardKeyService;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.vo.OrderDetailVO;
import cn.breeze.modules.order.order.entity.vo.OrderInfoVO;
import cn.breeze.modules.order.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderBuyerControllerCardKeyTest {

    @InjectMocks
    private OrderBuyerController controller;

    @Mock
    private OrderService orderService;

    @Mock
    private CardKeyService cardKeyService;

    /**
     * 验证订单归属校验通过后再补充卡密信息。
     */
    @Test
    void detailEnrichesCardKeysAfterAccessCheck() {
        String orderSn = "O-BUYER-001";
        Order order = new Order();
        OrderDetailVO detail = new OrderDetailVO();
        detail.setOrder(new OrderInfoVO(order, null));
        when(orderService.queryDetail(orderSn)).thenReturn(detail);

        try (MockedStatic<OperationalJudgment> judgment = mockStatic(OperationalJudgment.class)) {
            judgment.when(() -> OperationalJudgment.judgment(any(), any(), any()))
                    .thenReturn(order);

            controller.detail(orderSn);

            judgment.verify(() -> OperationalJudgment.judgment(any(), any(), any()));
            verify(cardKeyService).enrichOrderDetail(detail);
        }
    }

    /**
     * 验证无权查看订单时不补充卡密信息。
     */
    @Test
    void detailDoesNotEnrichCardKeysWhenAccessDenied() {
        String orderSn = "O-BUYER-002";
        Order order = new Order();
        OrderDetailVO detail = new OrderDetailVO();
        detail.setOrder(new OrderInfoVO(order, null));
        when(orderService.queryDetail(orderSn)).thenReturn(detail);

        try (MockedStatic<OperationalJudgment> judgment = mockStatic(OperationalJudgment.class)) {
            judgment.when(() -> OperationalJudgment.judgment(any(), any(), any()))
                    .thenThrow(new ServiceException("无权访问订单"));

            assertThrows(ServiceException.class, () -> controller.detail(orderSn));

            verify(cardKeyService, never()).enrichOrderDetail(any(OrderDetailVO.class));
        }
    }
}
