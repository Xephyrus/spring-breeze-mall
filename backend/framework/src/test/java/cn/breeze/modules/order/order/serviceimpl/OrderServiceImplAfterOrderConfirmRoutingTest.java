package cn.breeze.modules.order.order.serviceimpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.enums.OrderPromotionTypeEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * afterOrderConfirm 路由：E_COUPON 仅进入专用入口，NORMAL/VIRTUAL 不进入卡券履约。
 *
 * <p>卡密履约能力现在由 {@link ECouponFulfillmentService} 承担（原来的 CardKeyService 已拆开），
 * 履约门禁是静态判断 {@code CardKeyTradeSupport.isECouponFulfillmentEligible(order)}，
 * 所以「门禁不满足」的用例改成构造真实不合规订单（已取消）。</p>
 *
 * @author Mike
 * @date 2026-08-03
 */
class OrderServiceImplAfterOrderConfirmRoutingTest {

    private OrderServiceImpl orderService;
    private ECouponFulfillmentService eCouponFulfillmentService;

    /**
     * 初始化订单实体的MyBatis-Plus元数据。
     */
    @BeforeAll
    static void initOrderEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    /**
     * 初始化当前用例的模拟依赖及测试数据。
     */
    @BeforeEach
    void setUp() {
        orderService = spy(new OrderServiceImpl(
                null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null));
        ReflectionTestUtils.setField(
                orderService,
                "pickupCardOrderService",
                mock(cn.breeze.modules.promotion.service.PickupCardOrderService.class));
        eCouponFulfillmentService = mock(ECouponFulfillmentService.class);
        ReflectionTestUtils.setField(orderService, "eCouponFulfillmentService", eCouponFulfillmentService);
    }

    /** 购买型 E_COUPON 进入 fulfillAfterPayment。 */
    @Test
    void afterOrderConfirmRoutesPurchaseECouponToFulfillAfterPayment() {
        Order order = eCouponOrder("O-ECOUPON", OrderPromotionTypeEnum.NORMAL);
        doReturn(order).when(orderService).getBySn("O-ECOUPON");

        orderService.afterOrderConfirm("O-ECOUPON");

        verify(eCouponFulfillmentService).fulfillAfterPayment("O-ECOUPON");
        verify(eCouponFulfillmentService, never()).reserveByOrder(any());
        verify(orderService, never()).normalOrderConfirm(any());
        verify(orderService, never()).virtualOrderConfirm(any());
    }

    /** 拼团 E_COUPON 进入 reserveByOrder + checkGroupBuyOrder。 */
    @Test
    void afterOrderConfirmRoutesGroupBuyECouponToReserveAndCheckGroupBuy() {
        Order order = eCouponOrder("PT-001", OrderPromotionTypeEnum.GROUP_BUY);
        order.setPromotionId("act-1");
        doReturn(order).when(orderService).getBySn("PT-001");
        doNothing().when(orderService).checkGroupBuyOrder(eq("act-1"), eq("PT-001"));

        orderService.afterOrderConfirm("PT-001");

        verify(eCouponFulfillmentService).reserveByOrder("PT-001");
        verify(eCouponFulfillmentService, never()).fulfillAfterPayment(any());
        verify(orderService).checkGroupBuyOrder("act-1", "PT-001");
    }

    /** 履约门禁不满足（订单已取消）时跳过卡券履约。 */
    @Test
    void afterOrderConfirmSkipsECouponWhenStateGuardFails() {
        Order order = eCouponOrder("O-BAD", OrderPromotionTypeEnum.NORMAL);
        order.setOrderStatus(OrderStatusEnum.CANCELLED.name());
        doReturn(order).when(orderService).getBySn("O-BAD");

        orderService.afterOrderConfirm("O-BAD");

        verify(eCouponFulfillmentService, never()).fulfillAfterPayment(any());
        verify(eCouponFulfillmentService, never()).reserveByOrder(any());
    }

    /** NORMAL 订单走 normalOrderConfirm，不进入卡券履约。 */
    @Test
    void afterOrderConfirmRoutesNormalWithoutECouponFulfillment() {
        Order order = new Order();
        order.setSn("O-NORMAL");
        order.setOrderType(OrderTypeEnum.NORMAL.name());
        order.setOrderPromotionType(OrderPromotionTypeEnum.NORMAL.name());
        order.setOrderStatus(OrderStatusEnum.PAID.name());
        doReturn(order).when(orderService).getBySn("O-NORMAL");
        doNothing().when(orderService).normalOrderConfirm("O-NORMAL");

        orderService.afterOrderConfirm("O-NORMAL");

        verify(orderService).normalOrderConfirm("O-NORMAL");
        verify(eCouponFulfillmentService, never()).fulfillAfterPayment(any());
    }

    /**
     * 构造卡密订单测试数据。
     *
     * @param sn            订单编号
     * @param promotionType 促销活动类型
     * @return 卡密订单测试数据
     */
    private Order eCouponOrder(String sn, OrderPromotionTypeEnum promotionType) {
        Order order = new Order();
        order.setSn(sn);
        order.setOrderType(OrderTypeEnum.E_COUPON.name());
        order.setOrderPromotionType(promotionType.name());
        order.setOrderStatus(OrderStatusEnum.PAID.name());
        order.setPayStatus(PayStatusEnum.PAID.name());
        return order;
    }
}
