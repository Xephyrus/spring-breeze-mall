package cn.breeze.modules.goods.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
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
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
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
 * 部分取卡失败时整单失败，触发 voidOnSystemFailure，无部分交付。
 *
 * <p>分配逻辑已从 {@code CardKeyServiceImpl} 抽到 {@link CardKeyAllocationSupport}（构造器注入 mapper），
 * 测试直接构造该组件。</p>
 *
 * @author Mike
 * @date 2026-07-31
 */
@SuppressWarnings("unchecked")
class CardKeyServiceImplAllocateByOrderTest {

    private CardKeyAllocationSupport allocationSupport;
    private CardKeyMapper cards;
    private OrderMapper orders;
    private OrderItemMapper items;
    private GoodsSkuMapper skus;
    private CardKeyPoolSupport pool;

    /**
     * 初始化当前测试使用的MyBatis-Plus实体元数据。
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
     * 验证购买数量为三时向订单分配并绑定三张卡密。
     */
    @Test
    void allocateByOrderBindsThreeCardsForQuantityThree() {
        stubPurchaseOrderContext(3, List.of(unusedCard("ck-1"), unusedCard("ck-2"), unusedCard("ck-3")));
        when(cards.selectCount(any(Wrapper.class))).thenReturn(0L);

        allocationSupport.allocateByOrder("O001");

        verify(cards, times(3)).updateById(any(CardKey.class));
        verify(pool).syncSkuStock("sku-1");
    }

    /**
     * 验证订单已分配卡密时不重复分配。
     */
    @Test
    void allocateByOrderSkipsWhenAlreadyAllocated() {
        when(orders.selectForUpdateBySn("O001")).thenReturn(purchaseOrder());
        when(cards.selectCount(any(Wrapper.class))).thenReturn(1L);

        allocationSupport.allocateByOrder("O001");

        verify(cards, never()).selectForAllocate(anyString(), any(Integer.class));
    }

    /**
     * 验证卡池不足时拒绝分配并调用系统失败作废处理。
     */
    @Test
    void allocateByOrderRejectsInsufficientPoolAndInvokesVoidOnSystemFailure() {
        stubPurchaseOrderContext(2, List.of(unusedCard("ck-1")));
        when(cards.selectCount(any(Wrapper.class))).thenReturn(0L);

        ServiceException ex = assertThrows(ServiceException.class, () -> allocationSupport.allocateByOrder("O001"));

        assertThat(ex.getResultCode()).isEqualTo(ResultCode.CARD_KEY_POOL_INSUFFICIENT);
        // 失败后走 voidOnSystemFailure：查询已分配卡密（默认空列表）→ 无更新、无库存同步
        verify(cards).selectList(any(Wrapper.class));
        verify(cards, never()).updateById(any(CardKey.class));
        verify(pool, never()).syncSkuStock(anyString());
    }

    /**
     * 验证分配中途更新失败时作废已处理的卡密。
     */
    @Test
    void allocateByOrderVoidsPartialProgressWhenUpdateFailsMidAllocation() {
        stubPurchaseOrderContext(2, List.of(unusedCard("ck-1"), unusedCard("ck-2")));
        when(cards.selectCount(any(Wrapper.class))).thenReturn(0L);
        doThrow(new RuntimeException("update failed"))
                .when(cards)
                .updateById(argThat((CardKey card) -> "ck-2".equals(card.getId())));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> allocationSupport.allocateByOrder("O001"));

        assertThat(ex.getMessage()).isEqualTo("update failed");
        verify(cards).selectList(any(Wrapper.class));
        verify(cards, times(2)).updateById(any(CardKey.class));
        verify(pool, never()).syncSkuStock(anyString());
    }

    /**
     * 模拟购买订单及订单项查询结果。
     *
     * @param num       增量或数量
     * @param poolCards 卡池记录
     */
    private void stubPurchaseOrderContext(int num, List<CardKey> poolCards) {
        when(orders.selectForUpdateBySn("O001")).thenReturn(purchaseOrder());
        when(items.selectList(any(Wrapper.class))).thenReturn(List.of(eCouponOrderItem(num)));
        when(skus.selectById("sku-1")).thenReturn(eCouponSku());
        when(cards.selectForAllocate(eq("sku-1"), eq(num))).thenReturn(poolCards);
    }

    /**
     * 构造购买类型的卡密订单。
     *
     * @return 购买类型的卡密订单
     */
    private Order purchaseOrder() {
        Order order = new Order();
        order.setSn("O001");
        order.setMemberId("member-1");
        order.setOrderType(OrderTypeEnum.E_COUPON.name());
        order.setOrderPromotionType(OrderPromotionTypeEnum.NORMAL.name());
        order.setParentOrderSn("");
        return order;
    }

    /**
     * 构造卡密订单项测试数据。
     *
     * @param num 增量或数量
     * @return 卡密订单项测试数据
     */
    private OrderItem eCouponOrderItem(int num) {
        OrderItem orderItem = new OrderItem();
        orderItem.setSn("OI001");
        orderItem.setSkuId("sku-1");
        orderItem.setNum(num);
        return orderItem;
    }

    /**
     * 构造卡密商品SKU测试数据。
     *
     * @return 卡密商品SKU测试数据
     */
    private GoodsSku eCouponSku() {
        GoodsSku goodsSku = new GoodsSku();
        goodsSku.setId("sku-1");
        goodsSku.setGoodsType(GoodsTypeEnum.E_COUPON.name());
        return goodsSku;
    }

    /**
     * 构造未使用状态的卡密记录。
     *
     * @param id 测试数据ID
     * @return 未使用状态的卡密记录
     */
    private CardKey unusedCard(String id) {
        CardKey cardKey = new CardKey();
        cardKey.setId(id);
        cardKey.setSkuId("sku-1");
        cardKey.setStatus(CardKeyStatusEnum.UNUSED.name());
        cardKey.setDeleteFlag(false);
        return cardKey;
    }
}
