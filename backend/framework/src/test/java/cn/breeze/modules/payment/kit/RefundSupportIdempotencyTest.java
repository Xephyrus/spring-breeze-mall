package cn.breeze.modules.payment.kit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.order.service.StoreFlowService;
import cn.breeze.modules.payment.service.RefundLogService;
import cn.breeze.modules.promotion.service.GiftCardCashService;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 售后退款的重复退款兜底。
 *
 * <p>售后状态流转已经加了行锁，但退款方法可能被不同入口调用（审核、补偿任务、人工重试）。
 * 成功退款流水存在时应当直接跳过，不能再调一次支付渠道。
 *
 * @author Bulishi
 */
class RefundSupportIdempotencyTest {

    private RefundSupport refundSupport;
    private RefundLogService refundLogService;
    private cn.breeze.modules.payment.mapper.RefundLogMapper refundLogMapper;
    private OrderService orderService;
    private GiftCardCashService giftCardCashService;
    private StoreFlowService storeFlowService;

    @BeforeEach
    void setUp() {
        refundSupport = new RefundSupport(null, null, null, null, null);
        refundLogService = mock(RefundLogService.class);
        refundLogMapper = mock(cn.breeze.modules.payment.mapper.RefundLogMapper.class);
        orderService = mock(OrderService.class);
        giftCardCashService = mock(GiftCardCashService.class);
        storeFlowService = mock(StoreFlowService.class);
        ReflectionTestUtils.setField(refundSupport, "refundLogService", refundLogService);
        ReflectionTestUtils.setField(
                refundSupport,
                "refundLogRepository",
                new cn.breeze.modules.payment.repository.RefundLogRepository(refundLogMapper));
        ReflectionTestUtils.setField(refundSupport, "orderService", orderService);
        ReflectionTestUtils.setField(refundSupport, "giftCardCashService", giftCardCashService);
        ReflectionTestUtils.setField(refundSupport, "storeFlowService", storeFlowService);
    }

    private AfterSale afterSale() {
        AfterSale afterSale = new AfterSale();
        afterSale.setSn("A-1");
        afterSale.setOrderSn("O-1");
        afterSale.setMemberId("M-1");
        return afterSale;
    }

    @Test
    @DisplayName("已存在成功退款流水时直接跳过，不再读订单也不再走渠道/流水")
    void skipsWhenAlreadyRefunded() {
        when(refundLogMapper.selectCount(any())).thenReturn(1L);

        refundSupport.refund(afterSale());

        verify(orderService, never()).getBySn(any());
        verify(giftCardCashService, never()).resolveChannelRefundAfterGiftCardForAfterSale(any());
        verify(storeFlowService, never()).refundOrder(any());
    }

    @Test
    @DisplayName("没有成功退款流水时正常走退款流程")
    void proceedsWhenNoSuccessfulRefund() {
        when(refundLogMapper.selectCount(any())).thenReturn(0L);
        when(giftCardCashService.resolveChannelRefundAfterGiftCardForAfterSale(any()))
                .thenReturn(BigDecimal.ZERO);

        refundSupport.refund(afterSale());

        verify(orderService).getBySn("O-1");
        // 通道退款金额为 0（全额回卡）：只记录店铺流水，不调用第三方通道
        verify(storeFlowService).refundOrder(any());
    }
}
