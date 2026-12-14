package cn.breeze.event.impl;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.CartTypeEnum;
import cn.breeze.modules.order.order.entity.dto.PriceDetailDTO;
import cn.breeze.modules.order.order.service.TradeService;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 零元交易自动支付（含促销后 E_COUPON flowPrice=0）。
 *
 * @author Mike
 * @date 2026-08-02
 */
class OrderStatusHandlerExecuteTest {

    private OrderStatusHandlerExecute handler;
    private TradeService tradeService;

    /**
     * 初始化当前用例的模拟依赖及测试数据。
     */
    @BeforeEach
    void setUp() {
        handler = new OrderStatusHandlerExecute(null, null, null, null);
        tradeService = mock(TradeService.class);
        ReflectionTestUtils.setField(handler, "tradeService", tradeService);
    }

    /**
     * 验证创建订单时零实付金额订单自动支付。
     */
    @Test
    void orderCreateAutoPaysWhenFlowPriceIsZero() {
        TradeDTO tradeDTO = new TradeDTO(CartTypeEnum.BUY_NOW);
        tradeDTO.setSn("TRADE-001");
        PriceDetailDTO priceDetail = tradeDTO.getPriceDetailDTO();
        priceDetail.setFlowPrice(0D);
        priceDetail.setGiftCardPrice(0D);

        handler.orderCreate(tradeDTO);

        verify(tradeService).payTrade("TRADE-001", PaymentMethodEnum.BANK_TRANSFER.name(), "-1");
    }
}
