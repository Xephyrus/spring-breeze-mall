package cn.breeze.modules.goods.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.exception.ServiceException;
import cn.breeze.modules.goods.entity.dos.CardKey;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.enums.CardKeyStatusEnum;
import cn.breeze.modules.goods.entity.enums.GoodsTypeEnum;
import cn.breeze.modules.goods.mapper.CardKeyMapper;
import cn.breeze.modules.goods.mapper.GoodsSkuMapper;
import cn.breeze.modules.goods.support.CardKeyAllocationSupport;
import cn.breeze.modules.goods.support.CardKeyPoolSupport;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.OrderPromotionTypeEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.mapper.OrderItemMapper;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 拼团 E_COUPON RESERVED 生命周期单元测试。
 *
 * <p>预占 / 确认 / 释放逻辑位于 {@link CardKeyAllocationSupport}（构造器注入 mapper），
 * 测试直接构造该组件；订单完成动作已上移到 {@code ECouponFulfillmentService}，
 * 本组件只负责卡密状态与库存同步。</p>
 */
// Mockito/MyBatis-Plus 的泛型在运行时擦除，这里 any(Wrapper.class) 的 unchecked 告警无法在不改变语义前提下消除。
@SuppressWarnings("unchecked")
class CardKeyServiceImplReserveTest {

    private CardKeyAllocationSupport allocationSupport;
    private CardKeyMapper cards;
    private OrderMapper orders;
    private OrderItemMapper items;
    private GoodsSkuMapper skus;
    private CardKeyPoolSupport pool;

    /**
     * 初始化当前测试使用的MyBatis-Plus实体元数据（LambdaUpdateWrapper 需要 lambda 缓存）。
     */
    @BeforeAll
    static void initMybatisPlusEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, CardKey.class);
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    /**
     * 初始化当前用例的模拟依赖及测试数据。
     */
    @BeforeEach
    void setUp() {
        cards = mock(CardKeyMapper.class);
        orders = mock(OrderMapper.class);
        items = mock(OrderItemMapper.class);
        skus = mock(GoodsSkuMapper.class);
        pool = mock(CardKeyPoolSupport.class);
        allocationSupport = new CardKeyAllocationSupport(
                cards,
                orders,
                items,
                skus,
                pool,
                new cn.breeze.modules.goods.repository.CardKeyRepository(cards),
                new cn.breeze.modules.order.order.repository.OrderItemRepository(items));
    }

    /**
     * 验证订单预占卡密后将卡密标记为已预占。
     */
    @Test
    void reserveByOrderMarksCardsReserved() {
        Order order = groupBuyOrder("PT-001");
        OrderItem orderItem = orderItem("PT-001", "item-1", "sku-1", 1);
        CardKey cardKey = unusedCard("card-1", "sku-1");
        GoodsSku sku = eCouponSku("sku-1");

        when(orders.selectForUpdateBySn("PT-001")).thenReturn(order);
        when(cards.selectCount(any(Wrapper.class))).thenReturn(0L);
        when(items.selectList(any(Wrapper.class))).thenReturn(List.of(orderItem));
        when(skus.selectById("sku-1")).thenReturn(sku);
        when(cards.selectForAllocate("sku-1", 1)).thenReturn(List.of(cardKey));

        allocationSupport.reserveByOrder("PT-001");

        assertThat(cardKey.getStatus()).isEqualTo(CardKeyStatusEnum.RESERVED.name());
        assertThat(cardKey.getOrderSn()).isEqualTo("PT-001");
        verify(pool).syncSkuStock("sku-1");
    }

    /**
     * 验证确认预占后卡密转为已分配，且本组件不负责完成订单。
     */
    @Test
    void confirmReservationMarksAllocatedWithoutCompletingOrder() {
        Order order = groupBuyOrder("PT-002");
        CardKey reserved = reservedCard("card-2", "sku-1", "PT-002");

        when(orders.selectForUpdateBySn("PT-002")).thenReturn(order);
        when(cards.selectReservedByOrder("PT-002")).thenReturn(List.of(reserved));

        boolean confirmed = allocationSupport.confirmReservation("PT-002");

        assertTrue(confirmed);
        assertThat(reserved.getStatus()).isEqualTo(CardKeyStatusEnum.ALLOCATED.name());
        verify(cards).updateById(reserved);
        verify(pool).syncSkuStock("sku-1");
    }

    /**
     * 验证没有预占卡密时确认返回是否已分配（未分配则 false）。
     */
    @Test
    void confirmReservationReturnsFalseWhenNothingToConfirm() {
        when(orders.selectForUpdateBySn("PT-003")).thenReturn(groupBuyOrder("PT-003"));
        when(cards.selectReservedByOrder("PT-003")).thenReturn(List.of());
        when(cards.selectCount(any(Wrapper.class))).thenReturn(0L);

        assertFalse(allocationSupport.confirmReservation("PT-003"));
    }

    /**
     * 验证释放预占后卡密恢复未使用状态。
     */
    @Test
    void releaseReservationReturnsCardsToUnused() {
        CardKey reserved = reservedCard("card-3", "sku-1", "PT-004");
        when(orders.selectForUpdateBySn("PT-004")).thenReturn(groupBuyOrder("PT-004"));
        when(cards.selectReservedByOrder("PT-004")).thenReturn(List.of(reserved));

        allocationSupport.releaseReservation("PT-004");

        verify(cards).update(any(), any());
        verify(pool).syncSkuStock("sku-1");
        verify(cards, never()).updateById(any(CardKey.class));
    }

    /**
     * 验证卡池数量不足时预占失败。
     */
    @Test
    void reserveByOrderFailsWhenPoolInsufficient() {
        Order order = groupBuyOrder("PT-005");
        OrderItem orderItem = orderItem("PT-005", "item-1", "sku-1", 2);
        GoodsSku sku = eCouponSku("sku-1");

        when(orders.selectForUpdateBySn("PT-005")).thenReturn(order);
        when(cards.selectCount(any(Wrapper.class))).thenReturn(0L);
        when(items.selectList(any(Wrapper.class))).thenReturn(List.of(orderItem));
        when(skus.selectById("sku-1")).thenReturn(sku);
        when(cards.selectForAllocate("sku-1", 2)).thenReturn(List.of(unusedCard("c1", "sku-1")));

        assertThrows(ServiceException.class, () -> allocationSupport.reserveByOrder("PT-005"));
        verify(pool, never()).syncSkuStock(anyString());
    }

    /**
     * 构造卡密拼团订单测试数据。
     *
     * @param sn 订单编号
     * @return 卡密拼团订单测试数据
     */
    private Order groupBuyOrder(String sn) {
        Order order = new Order();
        order.setSn(sn);
        order.setOrderType(OrderTypeEnum.E_COUPON.name());
        order.setOrderPromotionType(OrderPromotionTypeEnum.GROUP_BUY.name());
        order.setOrderStatus(OrderStatusEnum.PAID.name());
        order.setPayStatus(PayStatusEnum.PAID.name());
        order.setMemberId("member-1");
        return order;
    }

    /**
     * 构造订单项测试数据。
     *
     * @param orderSn 订单编号
     * @param itemSn  订单项编号
     * @param skuId   SKU ID
     * @param num     增量或数量
     * @return 订单项测试数据
     */
    private OrderItem orderItem(String orderSn, String itemSn, String skuId, int num) {
        OrderItem item = new OrderItem();
        item.setOrderSn(orderSn);
        item.setSn(itemSn);
        item.setSkuId(skuId);
        item.setNum(num);
        return item;
    }

    /**
     * 构造卡密商品SKU测试数据。
     *
     * @param skuId SKU ID
     * @return 卡密商品SKU测试数据
     */
    private GoodsSku eCouponSku(String skuId) {
        GoodsSku sku = new GoodsSku();
        sku.setId(skuId);
        sku.setGoodsType(GoodsTypeEnum.E_COUPON.name());
        return sku;
    }

    /**
     * 构造未使用状态的卡密记录。
     *
     * @param id    测试数据ID
     * @param skuId SKU ID
     * @return 未使用状态的卡密记录
     */
    private CardKey unusedCard(String id, String skuId) {
        CardKey cardKey = new CardKey();
        cardKey.setId(id);
        cardKey.setSkuId(skuId);
        cardKey.setStatus(CardKeyStatusEnum.UNUSED.name());
        return cardKey;
    }

    /**
     * 构造已预占状态的卡密记录。
     *
     * @param id      测试数据ID
     * @param skuId   SKU ID
     * @param orderSn 订单编号
     * @return 已预占状态的卡密记录
     */
    private CardKey reservedCard(String id, String skuId, String orderSn) {
        CardKey cardKey = unusedCard(id, skuId);
        cardKey.setStatus(CardKeyStatusEnum.RESERVED.name());
        cardKey.setOrderSn(orderSn);
        return cardKey;
    }
}
