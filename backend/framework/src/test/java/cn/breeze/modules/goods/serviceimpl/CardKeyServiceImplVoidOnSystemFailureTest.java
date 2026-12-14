package cn.breeze.modules.goods.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.goods.entity.dos.CardKey;
import cn.breeze.modules.goods.entity.enums.CardKeyStatusEnum;
import cn.breeze.modules.goods.mapper.CardKeyMapper;
import cn.breeze.modules.goods.mapper.GoodsSkuMapper;
import cn.breeze.modules.goods.support.CardKeyAllocationSupport;
import cn.breeze.modules.goods.support.CardKeyPoolSupport;
import cn.breeze.modules.order.order.mapper.OrderItemMapper;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 发卡失败系统退款后，已写 ALLOCATED 的卡须 VOIDED（不回收到 UNUSED）。
 *
 * <p>逻辑已从 {@code CardKeyServiceImpl} 抽到 {@link CardKeyAllocationSupport}（构造器注入 mapper），
 * 因此测试直接构造该组件，不再给 Service 塞私有字段。</p>
 *
 * @author Mike
 * @date 2026-07-31
 */
@SuppressWarnings("unchecked")
class CardKeyServiceImplVoidOnSystemFailureTest {

    private CardKeyAllocationSupport allocationSupport;
    private CardKeyMapper cards;
    private CardKeyPoolSupport pool;

    /**
     * 初始化当前测试使用的MyBatis-Plus实体元数据。
     */
    @BeforeAll
    static void initMybatisPlusEntityCache() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), CardKey.class);
    }

    /**
     * 初始化当前用例的模拟依赖及测试数据。
     */
    @BeforeEach
    void setUp() {
        cards = mock(CardKeyMapper.class);
        pool = mock(CardKeyPoolSupport.class);
        allocationSupport = new CardKeyAllocationSupport(
                cards,
                mock(OrderMapper.class),
                mock(OrderItemMapper.class),
                mock(GoodsSkuMapper.class),
                pool,
                new cn.breeze.modules.goods.repository.CardKeyRepository(cards),
                new cn.breeze.modules.order.order.repository.OrderItemRepository(mock(OrderItemMapper.class)));
    }

    /**
     * 验证系统失败时作废已分配卡密并清除订单绑定。
     */
    @Test
    void voidOnSystemFailureVoidsAllocatedCardsAndClearsOrderBinding() {
        CardKey card1 = allocatedCard("ck-1", "sku-1", "O001", "OI001");
        CardKey card2 = allocatedCard("ck-2", "sku-1", "O001", "OI001");
        when(cards.selectList(any(Wrapper.class))).thenReturn(List.of(card1, card2));

        allocationSupport.voidOnSystemFailure("O001");

        ArgumentCaptor<LambdaUpdateWrapper<CardKey>> captor = ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
        verify(cards, times(2)).update(any(), captor.capture());
        verify(pool).syncSkuStock("sku-1");

        for (LambdaUpdateWrapper<CardKey> wrapper : captor.getAllValues()) {
            String sqlSet = wrapper.getSqlSet();
            assertThat(sqlSet)
                    .contains("status=")
                    .contains("order_sn=")
                    .contains("order_item_sn=")
                    .contains("member_id=")
                    .contains("allocated_time=");
        }
    }

    /**
     * 验证系统失败清理后按不同SKU分别同步库存。
     */
    @Test
    void voidOnSystemFailureSyncsStockForEachDistinctSku() {
        CardKey card1 = allocatedCard("ck-1", "sku-a", "O002", "OI001");
        CardKey card2 = allocatedCard("ck-2", "sku-b", "O002", "OI002");
        when(cards.selectList(any(Wrapper.class))).thenReturn(List.of(card1, card2));

        allocationSupport.voidOnSystemFailure("O002");

        verify(pool).syncSkuStock("sku-a");
        verify(pool).syncSkuStock("sku-b");
    }

    /**
     * 验证没有已分配卡密时系统失败清理不执行更新。
     */
    @Test
    void voidOnSystemFailureNoOpWhenNoAllocatedCards() {
        when(cards.selectList(any(Wrapper.class))).thenReturn(List.of());

        allocationSupport.voidOnSystemFailure("O003");

        verify(cards, never()).update(any(), any());
        verify(pool, never()).syncSkuStock(anyString());
    }

    /**
     * 验证系统失败清理不影响其他订单的卡密。
     */
    @Test
    void voidOnSystemFailureDoesNotTouchUnrelatedOrders() {
        CardKey allocated = allocatedCard("ck-1", "sku-1", "O004", "OI001");
        when(cards.selectList(any(Wrapper.class))).thenReturn(List.of(allocated));

        allocationSupport.voidOnSystemFailure("O004");

        verify(cards, times(1)).update(any(), any());
        verify(pool, never()).syncSkuStock("sku-other");
    }

    /**
     * 构造已分配并绑定订单的卡密记录。
     *
     * @param id          测试数据ID
     * @param skuId       SKU ID
     * @param orderSn     订单编号
     * @param orderItemSn 订单项编号
     * @return 已分配并绑定订单的卡密记录
     */
    private CardKey allocatedCard(String id, String skuId, String orderSn, String orderItemSn) {
        CardKey cardKey = new CardKey();
        cardKey.setId(id);
        cardKey.setSkuId(skuId);
        cardKey.setGoodsId("goods-1");
        cardKey.setStoreId("store-1");
        cardKey.setCardNo("CARD-" + id);
        cardKey.setCardSecret("cipher");
        cardKey.setStatus(CardKeyStatusEnum.ALLOCATED.name());
        cardKey.setOrderSn(orderSn);
        cardKey.setOrderItemSn(orderItemSn);
        cardKey.setMemberId("member-1");
        cardKey.setAllocatedTime(new Date());
        cardKey.setDeleteFlag(false);
        return cardKey;
    }
}
