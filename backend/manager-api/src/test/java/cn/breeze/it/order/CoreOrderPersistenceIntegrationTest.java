package cn.breeze.it.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.DeliverStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderComplaintStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderItemAfterSaleStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.entity.enums.RefundStatusEnum;
import cn.breeze.modules.order.order.mapper.OrderItemMapper;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.repository.OrderItemRepository;
import cn.breeze.modules.order.order.repository.OrderRepository;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 订单资金相关持久化集成测试：真实 MySQL + Flyway + MyBatis，不依赖旧演示数据。
 *
 * <p>默认跳过；CI 在 MySQL/Redis service 就绪后设置 BREEZE_TEST_CORE_IT=true，
 * 并让本测试以 spring.flyway.enabled=true 从空库完成迁移。
 * 本地运行时使用 BREEZE_TEST_DB_URL / BREEZE_TEST_DB_USER / BREEZE_TEST_DB_PASSWORD
 * 指向一个空测试库（例如 breeze_core_it），并保持本机 Redis 6379 可用。
 */
@EnabledIfEnvironmentVariable(named = "BREEZE_TEST_CORE_IT", matches = "(?i)true")
@SpringBootTest(
        properties = {
            "spring.flyway.enabled=true",
            "spring.flyway.placeholder-replacement=false",
            "breeze.live.mqtt.enabled=false",
        })
class CoreOrderPersistenceIntegrationTest {

    private static final String TEST_USER = "it-core-order";
    private static final AtomicLong IDS =
            new AtomicLong(8_000_000_000_000_000_000L + (System.currentTimeMillis() % 1_000_000_000L) * 100L);

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Test
    @Timeout(60)
    void cancelWithReasonIsConditionalAndPersistsReason() {
        String orderId = nextId();
        String orderSn = nextSn("ITC");
        orderMapper.insert(newOrder(orderId, orderSn));
        try {
            assertEquals(
                    0,
                    orderRepository.cancelWithReason(
                            orderSn, List.of(OrderStatusEnum.PAID.name()), "wrong-state-cancel"),
                    "只允许从调用方给出的旧状态取消");
            assertEquals(
                    OrderStatusEnum.UNPAID.name(),
                    orderMapper.selectById(orderId).getOrderStatus());

            assertEquals(
                    1,
                    orderRepository.cancelWithReason(
                            orderSn, List.of(OrderStatusEnum.UNPAID.name()), "integration-cancel"));
            Order cancelled = orderMapper.selectById(orderId);
            assertNotNull(cancelled);
            assertEquals(OrderStatusEnum.CANCELLED.name(), cancelled.getOrderStatus());
            assertEquals("integration-cancel", cancelled.getCancelReason());

            assertEquals(
                    0,
                    orderRepository.cancelWithReason(orderSn, List.of(OrderStatusEnum.UNPAID.name()), "second-cancel"),
                    "CAS 不匹配后不应重复取消");
            assertEquals("integration-cancel", orderMapper.selectById(orderId).getCancelReason());
        } finally {
            orderMapper.deleteById(orderId);
        }
    }

    @Test
    @Timeout(60)
    void duplicateOrderSnIsRejectedByDatabaseConstraint() {
        String orderId = nextId();
        String duplicateId = nextId();
        String orderSn = nextSn("ITU");
        orderMapper.insert(newOrder(orderId, orderSn));
        try {
            assertThrows(
                    RuntimeException.class,
                    () -> orderMapper.insert(newOrder(duplicateId, orderSn)),
                    "V13 的 uk_order_sn 唯一键必须拦住重复订单号");
            assertEquals(
                    1L,
                    orderMapper.selectCount(
                            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order>()
                                    .eq(Order::getSn, orderSn)));
        } finally {
            orderMapper.deleteById(duplicateId);
            orderMapper.deleteById(orderId);
        }
    }

    @Test
    @Timeout(60)
    void cancelItemCloseMarksRefundAndTerminalFlags() {
        String orderId = nextId();
        String itemId = nextId();
        String orderSn = nextSn("ITI");
        orderMapper.insert(newOrder(orderId, orderSn));
        OrderItem item = newItem(itemId, orderSn);
        orderItemMapper.insert(item);
        try {
            int updated = orderItemRepository.closeItemsOnCancel(
                    orderSn,
                    true,
                    RefundStatusEnum.ALL_REFUND.name(),
                    OrderItemAfterSaleStatusEnum.EXPIRED.name(),
                    OrderComplaintStatusEnum.EXPIRED.name());
            assertEquals(1, updated, "应只更新本订单的明细");

            OrderItem closed = orderItemMapper.selectById(itemId);
            assertNotNull(closed);
            assertEquals(RefundStatusEnum.ALL_REFUND.name(), closed.getIsRefund());
            assertEquals(25.0, closed.getRefundPrice(), "已支付取消时 refund_price 置为 flow_price");
            assertEquals(OrderItemAfterSaleStatusEnum.EXPIRED.name(), closed.getAfterSaleStatus());
            assertEquals(OrderComplaintStatusEnum.EXPIRED.name(), closed.getComplainStatus());
        } finally {
            orderItemMapper.deleteById(itemId);
            orderMapper.deleteById(orderId);
        }
    }

    private static Order newOrder(String id, String sn) {
        Order order = new Order();
        order.setId(id);
        order.setCreateBy(TEST_USER);
        order.setSn(sn);
        order.setStoreId("it-store");
        order.setMemberId("it-member");
        order.setOrderStatus(OrderStatusEnum.UNPAID.name());
        order.setPayStatus(PayStatusEnum.UNPAID.name());
        order.setDeliverStatus(DeliverStatusEnum.UNDELIVERED.name());
        order.setOrderType(OrderTypeEnum.NORMAL.name());
        order.setFlowPrice(100.0);
        order.setDeleteFlag(false);
        return order;
    }

    private static OrderItem newItem(String id, String orderSn) {
        OrderItem item = new OrderItem();
        item.setId(id);
        item.setCreateBy(TEST_USER);
        item.setOrderSn(orderSn);
        item.setSn("ITEM-" + orderSn);
        item.setFlowPrice(25.0);
        item.setRefundPrice(1.0);
        item.setIsRefund(RefundStatusEnum.NO_REFUND.name());
        item.setAfterSaleStatus(OrderItemAfterSaleStatusEnum.NOT_APPLIED.name());
        item.setComplainStatus(OrderComplaintStatusEnum.NO_APPLY.name());
        return item;
    }

    private static String nextId() {
        return Long.toString(IDS.incrementAndGet());
    }

    private static String nextSn(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }
}
