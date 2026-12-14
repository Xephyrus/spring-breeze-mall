package cn.breeze.event.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.cache.Cache;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.CardKeyService;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dto.OrderMessage;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.entity.vo.OrderDetailVO;
import cn.breeze.modules.order.order.entity.vo.OrderInfoVO;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.promotion.service.PickupCardOrderService;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 订单取消（CANCELLED）库存回退的幂等与缓存预热测试。
 *
 * <p>两个真实风险：
 * <ol>
 *   <li>MQ 至少投递一次，重复的 CANCELLED 消息会把库存还两次 → 用 Redis 标记拦住；</li>
 *   <li>Lua 脚本把「库存 key 不存在」当成 0，先不预热就 +n 会把库存从 0 变成 n（虚增）→
 *       回退前必须先补齐缓存。</li>
 * </ol>
 *
 * @author Bulishi
 */
@SuppressWarnings("unchecked")
class StockUpdateExecuteCancelIdempotencyTest {

    private StockUpdateExecute execute;
    private OrderService orderService;
    private Cache<Object> cache;
    private StringRedisTemplate stringRedisTemplate;
    private ValueOperations<String, String> valueOperations;
    private GoodsSkuService goodsSkuService;
    private DefaultRedisScript<Boolean> quantityScript;
    private ApplicationEventPublisher eventPublisher;
    private PickupCardOrderService pickupCardOrderService;

    private static final String ORDER_SN = "O-1";
    private static final String SKU_ID = "SKU-1";

    @BeforeEach
    void setUp() {
        execute = new StockUpdateExecute(null, null, null, null, null, null, null, null, null, null, null, null, null);
        orderService = mock(OrderService.class);
        cache = mock(Cache.class);
        stringRedisTemplate = mock(StringRedisTemplate.class);
        valueOperations = mock(ValueOperations.class);
        goodsSkuService = mock(GoodsSkuService.class);
        quantityScript = mock(DefaultRedisScript.class);
        eventPublisher = mock(ApplicationEventPublisher.class);
        pickupCardOrderService = mock(PickupCardOrderService.class);

        ReflectionTestUtils.setField(execute, "orderService", orderService);
        ReflectionTestUtils.setField(execute, "cache", cache);
        ReflectionTestUtils.setField(execute, "stringRedisTemplate", stringRedisTemplate);
        ReflectionTestUtils.setField(execute, "goodsSkuService", goodsSkuService);
        ReflectionTestUtils.setField(execute, "quantityScript", quantityScript);
        ReflectionTestUtils.setField(execute, "applicationEventPublisher", eventPublisher);
        ReflectionTestUtils.setField(execute, "pickupCardOrderService", pickupCardOrderService);
        ReflectionTestUtils.setField(execute, "promotionGoodsService", mock(PromotionGoodsService.class));
        ReflectionTestUtils.setField(execute, "cardKeyService", mock(CardKeyService.class));

        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(pickupCardOrderService.isPickupOrder(ORDER_SN)).thenReturn(false);
        when(orderService.queryDetail(ORDER_SN)).thenReturn(paidOrderDetail());
    }

    private OrderDetailVO paidOrderDetail() {
        Order order = new Order();
        order.setSn(ORDER_SN);
        order.setPayStatus(PayStatusEnum.PAID.name());
        order.setOrderStatus(OrderStatusEnum.CANCELLED.name());
        order.setCancelReason("用户取消");
        order.setStoreId("S-1");
        order.setGoodsNum(1);

        OrderItem item = new OrderItem();
        item.setOrderSn(ORDER_SN);
        item.setSkuId(SKU_ID);
        item.setGoodsId("G-1");
        item.setNum(1);

        OrderDetailVO detail = new OrderDetailVO();
        detail.setOrder(new OrderInfoVO(order, null));
        detail.setOrderItems(List.of(item));
        return detail;
    }

    private OrderMessage cancelled() {
        OrderMessage message = new OrderMessage();
        message.setOrderSn(ORDER_SN);
        message.setNewStatus(OrderStatusEnum.CANCELLED);
        return message;
    }

    @Test
    @DisplayName("重复的取消消息不再回退库存（Redis 标记已存在时跳过）")
    void duplicateCancelDoesNotRestoreAgain() {
        when(valueOperations.setIfAbsent(eq("order:cancel:stock:" + ORDER_SN), eq("1"), any(Duration.class)))
                .thenReturn(false);

        execute.orderChange(cancelled());

        verify(stringRedisTemplate, never()).execute(any(DefaultRedisScript.class), anyList(), any());
        verify(cache, never()).multiGet(anyList());
        verify(goodsSkuService, never()).updateGoodsStock(any());
    }

    @Test
    @DisplayName("首次取消：先预热 SKU 缓存，再执行库存回退脚本")
    void firstCancelWarmsCacheBeforeLua() {
        when(valueOperations.setIfAbsent(anyString(), eq("1"), any(Duration.class)))
                .thenReturn(true);
        when(cache.hasKey(anyString())).thenReturn(false);
        when(cache.multiGet(anyList())).thenReturn(List.of("5", "5"));
        when(stringRedisTemplate.execute(any(DefaultRedisScript.class), anyList(), any()))
                .thenReturn(true);
        GoodsSku sku = new GoodsSku();
        sku.setId(SKU_ID);
        sku.setQuantity(5);
        when(goodsSkuService.getById(SKU_ID)).thenReturn(sku);

        execute.orderChange(cancelled());

        InOrder inOrder = inOrder(goodsSkuService, stringRedisTemplate);
        inOrder.verify(goodsSkuService).getStock(SKU_ID);
        inOrder.verify(stringRedisTemplate).execute(any(DefaultRedisScript.class), anyList(), any());

        verify(goodsSkuService).updateGoodsStock(any());
        verify(eventPublisher).publishEvent(any());
    }
}
