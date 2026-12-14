package cn.breeze.modules.order.order.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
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
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dto.PriceDetailDTO;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.order.service.TradeService;
import cn.breeze.modules.payment.kit.plugin.bank.BankTransferPlugin;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/**
 * 订单人工改价的金额守恒断言。
 *
 * <p>改价是这个系统里少数能**直接改动已成立订单金额**的入口（线下收款、议价），
 * 算错就是真金白银的差错，而且事后很难从日志还原。这里守三条不变量：
 *
 * <ul>
 *   <li>已支付订单不能改价 —— 否则等于改了已收的钱；
 *   <li>各子订单的改价分摊之和，必须**恰好等于**订单级改价（差额由最后一个子订单吸收，
 *       否则四舍五入会凭空多出或少掉几分钱）；
 *   <li>子订单的单价 = 改后流水 / 购买数量，保证明细与汇总自洽。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class OrderPriceServiceImplTest {

    private static final String ORDER_SN = "O202612110001";
    private static final String TRADE_SN = "T202612110001";

    private BankTransferPlugin bankTransferPlugin;
    private OrderItemService orderItemService;
    private TradeService tradeService;
    private OrderService orderService;
    private OrderPriceServiceImpl orderPriceService;

    @BeforeEach
    void setUp() {
        bankTransferPlugin = mock(BankTransferPlugin.class);
        orderItemService = mock(OrderItemService.class);
        tradeService = mock(TradeService.class);
        orderService = mock(OrderService.class);
        orderPriceService = new OrderPriceServiceImpl(bankTransferPlugin, orderItemService, tradeService, orderService);
    }

    @DisplayName("已支付订单不允许改价，且不产生任何写入")
    @Test
    void updatePriceRejectsPaidOrder() {
        Order order = order(PAID, 100D);
        when(orderService.getBySn(ORDER_SN)).thenReturn(order);

        MockedStatic<UserContext> users = mockManager();
        try (users) {
            assertThatThrownBy(() -> orderPriceService.updatePrice(ORDER_SN, 80D))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining(ResultCode.ORDER_UPDATE_PRICE_ERROR.message());
        }

        verify(orderService, never()).updateById(any(Order.class));
        verify(tradeService, never()).updateTradePrice(TRADE_SN);
        verify(orderItemService, never()).updateBatchById(anyList());
    }

    @DisplayName("改价：订单级差额、流水与子订单分摊三者一致")
    @Test
    void updatePriceKeepsItemAndOrderAmountsConsistent() {
        Order order = order(UNPAID, 100D);
        OrderItem first = item(60D, 1);
        OrderItem second = item(40D, 2);
        List<OrderItem> items = new ArrayList<>(List.of(first, second));
        when(orderService.getBySn(ORDER_SN)).thenReturn(order);
        when(orderItemService.getByOrderSn(ORDER_SN)).thenReturn(items);
        when(orderItemService.updateBatchById(anyList())).thenReturn(true);

        MockedStatic<UserContext> users = mockManager();
        try (users) {
            Order updated = orderPriceService.updatePrice(ORDER_SN, 80D);

            // 改价差额 = 改后价 - 原始价
            assertThat(updated.getUpdatePrice()).isEqualTo(-20D);
            // 流水 = 商品 100 + 差额 -20
            assertThat(updated.getFlowPrice()).isEqualTo(80D);

            // 60% / 40% 分摊：第一个按比例，最后一个吸收差额
            assertThat(first.getPriceDetailDTO().getUpdatePrice()).isEqualTo(-12D);
            assertThat(second.getPriceDetailDTO().getUpdatePrice()).isEqualTo(-8D);
            assertThat(first.getFlowPrice()).isEqualTo(48D);
            assertThat(second.getFlowPrice()).isEqualTo(32D);

            // 单价 = 流水 / 数量
            assertThat(first.getUnitPrice()).isEqualTo(48D);
            assertThat(second.getUnitPrice()).isEqualTo(16D);

            // 守恒：子订单流水之和 == 订单流水
            assertThat(first.getFlowPrice() + second.getFlowPrice()).isEqualTo(updated.getFlowPrice());
            // 守恒：子订单差额之和 == 订单差额
            assertThat(first.getPriceDetailDTO().getUpdatePrice()
                            + second.getPriceDetailDTO().getUpdatePrice())
                    .isEqualTo(updated.getUpdatePrice());

            verify(tradeService).updateTradePrice(TRADE_SN);
            verify(orderItemService).updateBatchById(items);
            verify(orderService).updateById(order);
        }
    }

    @DisplayName("改价分摊除不尽时，差额由最后一个子订单吸收，不产生分币误差")
    @Test
    void updatePriceAbsorbsRoundingRemainderInLastItem() {
        Order order = order(UNPAID, 100D);
        OrderItem first = item(33.33D, 1);
        OrderItem second = item(33.33D, 1);
        OrderItem third = item(33.34D, 1);
        List<OrderItem> items = new ArrayList<>(List.of(first, second, third));
        when(orderService.getBySn(ORDER_SN)).thenReturn(order);
        when(orderItemService.getByOrderSn(ORDER_SN)).thenReturn(items);
        when(orderItemService.updateBatchById(anyList())).thenReturn(true);

        MockedStatic<UserContext> users = mockManager();
        try (users) {
            Order updated = orderPriceService.updatePrice(ORDER_SN, 90D);

            double firstUpdate = first.getPriceDetailDTO().getUpdatePrice();
            double secondUpdate = second.getPriceDetailDTO().getUpdatePrice();
            double thirdUpdate = third.getPriceDetailDTO().getUpdatePrice();

            // 前两个按比例（各 33.33% → -3.33），第三个补齐剩余
            assertThat(firstUpdate).isEqualTo(-3.33D);
            assertThat(secondUpdate).isEqualTo(-3.33D);
            assertThat(thirdUpdate).isEqualTo(-3.34D);

            // 分摊之和必须精确等于订单级差额（-10），而不是 -10.00 附近的近似值
            assertThat(firstUpdate + secondUpdate + thirdUpdate).isEqualTo(updated.getUpdatePrice());
            assertThat(first.getFlowPrice() + second.getFlowPrice() + third.getFlowPrice())
                    .isEqualTo(updated.getFlowPrice());
        }
    }

    @DisplayName("线下收款：已支付订单拒绝重复收款")
    @Test
    void adminPayOrderRejectsPaidOrder() {
        Order order = order(PAID, 100D);
        when(orderService.getBySn(ORDER_SN)).thenReturn(order);

        MockedStatic<UserContext> users = mockManager();
        try (users) {
            assertThatThrownBy(() -> orderPriceService.adminPayOrder(ORDER_SN))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining(ResultCode.PAY_DOUBLE_ERROR.message());
        }

        verify(bankTransferPlugin, never()).callBack(any(Order.class));
    }

    @DisplayName("线下收款：未支付订单交给银行转账插件回调")
    @Test
    void adminPayOrderDelegatesToBankTransferPlugin() {
        Order order = order(UNPAID, 100D);
        when(orderService.getBySn(ORDER_SN)).thenReturn(order);

        MockedStatic<UserContext> users = mockManager();
        try (users) {
            orderPriceService.adminPayOrder(ORDER_SN);
        }

        verify(bankTransferPlugin).callBack(order);
    }

    /**
     * 后台管理员身份：改价与线下收款都是管理端操作。
     *
     * @return UserContext 的静态 mock
     */
    private MockedStatic<UserContext> mockManager() {
        MockedStatic<UserContext> users = mockStatic(UserContext.class);
        users.when(UserContext::getCurrentUser)
                .thenReturn(AuthUser.builder()
                        .id("manager-1")
                        .role(UserEnums.MANAGER)
                        .build());
        return users;
    }

    private static final String PAID = PayStatusEnum.PAID.name();
    private static final String UNPAID = PayStatusEnum.UNPAID.name();

    /**
     * 构造一笔订单，价格明细里只有商品金额。
     *
     * @param payStatus     支付状态
     * @param originalPrice 订单原始金额
     * @return 订单
     */
    private Order order(String payStatus, double originalPrice) {
        Order order = new Order();
        order.setSn(ORDER_SN);
        order.setTradeSn(TRADE_SN);
        order.setMemberId("member-1");
        order.setStoreId("store-1");
        order.setPayStatus(payStatus);

        PriceDetailDTO detail = new PriceDetailDTO();
        detail.setOriginalPrice(originalPrice);
        detail.setGoodsPrice(originalPrice);
        order.setPriceDetailDTO(detail);
        return order;
    }

    /**
     * 构造一个子订单，价格明细里只有商品金额。
     *
     * @param originalPrice 子订单原始金额
     * @param num           购买数量
     * @return 子订单
     */
    private OrderItem item(double originalPrice, int num) {
        OrderItem item = new OrderItem();
        item.setNum(num);

        PriceDetailDTO detail = new PriceDetailDTO();
        detail.setOriginalPrice(originalPrice);
        detail.setGoodsPrice(originalPrice);
        item.setPriceDetailDTO(detail);
        return item;
    }
}
