package cn.breeze.modules.order.order.serviceimpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.enums.OrderPromotionTypeEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.support.ECouponOrderLifecycleSupport;
import cn.breeze.modules.order.order.support.OrderGroupBuySupport;
import cn.breeze.modules.order.order.support.OrderStatusSupport;
import cn.breeze.modules.promotion.entity.dos.GroupBuy;
import cn.breeze.modules.promotion.mapper.GroupBuyMapper;
import cn.breeze.trigger.interfaces.TimeTrigger;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 拼团 E_COUPON 成团/失败编排（TS-41 / TS-42）。
 *
 * @author Mike
 * @date 2026-08-02
 */
// Mockito/MyBatis-Plus 的泛型在运行时擦除，这里的 unchecked 告警无法在不改变语义前提下消除。
@SuppressWarnings("unchecked")
class OrderServiceImplGroupBuyECouponTest {

    private OrderServiceImpl orderService;
    private ECouponFulfillmentService eCouponFulfillmentService;
    private ECouponOrderLifecycleSupport eCouponOrderLifecycleSupport;
    private GroupBuyMapper groupBuyMapper;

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
                org.mockito.Mockito.mock(cn.breeze.modules.promotion.service.PickupCardOrderService.class));
        eCouponFulfillmentService = mock(ECouponFulfillmentService.class);
        eCouponOrderLifecycleSupport = mock(ECouponOrderLifecycleSupport.class);
        groupBuyMapper = mock(GroupBuyMapper.class);
        ReflectionTestUtils.setField(
                orderService,
                "orderGroupBuySupport",
                new OrderGroupBuySupport(
                        groupBuyMapper,
                        mock(TimeTrigger.class),
                        mock(RocketmqCustomProperties.class),
                        eCouponFulfillmentService,
                        eCouponOrderLifecycleSupport,
                        mock(OrderStatusSupport.class),
                        mock(org.redisson.api.RedissonClient.class),
                        new cn.breeze.modules.order.order.repository.OrderRepository(
                                org.mockito.Mockito.mock(cn.breeze.modules.order.order.mapper.OrderMapper.class))));
    }

    /**
     * 验证卡密拼团成功后确认预占并完成履约。
     */
    @Test
    void groupBuyOrderSuccessConfirmsReservationForECoupon() {
        Order order = new Order();
        order.setSn("PT-E001");
        order.setOrderType(OrderTypeEnum.E_COUPON.name());

        orderService.groupBuyOrderSuccess(List.of(order));

        verify(eCouponFulfillmentService).confirmReservationAndComplete("PT-E001");
    }

    /**
     * 验证卡密拼团失败后释放预占并退款。
     */
    @Test
    void agglomerateGroupBuyOrderFailedReleasesReservationAndRefundsECoupon() {
        GroupBuy groupBuy = new GroupBuy();
        groupBuy.setFictitious(false);
        groupBuy.setRequiredNum(2);
        when(groupBuyMapper.selectById("p1")).thenReturn(groupBuy);

        Order order = groupBuyECouponOrder("PT-F001", "PT-PARENT");
        doReturn(List.of(order)).when(orderService).list(any(LambdaQueryWrapper.class));
        doReturn(true).when(eCouponOrderLifecycleSupport).cancel(eq("PT-F001"), eq("拼团人数不足，拼团失败！"), eq(true));

        orderService.agglomerateGroupBuyOrder("p1", "PT-PARENT");

        verify(eCouponFulfillmentService).releaseReservation("PT-F001");
        verify(eCouponOrderLifecycleSupport).cancel("PT-F001", "拼团人数不足，拼团失败！", true);
    }

    /**
     * 构造关联拼团主订单的卡密订单。
     *
     * @param sn            订单编号
     * @param parentOrderSn 主订单编号
     * @return 关联拼团主订单的卡密订单
     */
    private Order groupBuyECouponOrder(String sn, String parentOrderSn) {
        Order order = new Order();
        order.setSn(sn);
        order.setParentOrderSn(parentOrderSn);
        order.setOrderType(OrderTypeEnum.E_COUPON.name());
        order.setOrderPromotionType(OrderPromotionTypeEnum.GROUP_BUY.name());
        return order;
    }
}
