package cn.breeze.modules.procurement.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.procurement.entity.dos.InventoryCount;
import cn.breeze.modules.procurement.entity.dos.ProcurementInbound;
import cn.breeze.modules.procurement.entity.dos.StockReason;
import cn.breeze.modules.procurement.mapper.InventoryCountItemMapper;
import cn.breeze.modules.procurement.mapper.InventoryCountMapper;
import cn.breeze.modules.procurement.mapper.ProcurementInboundMapper;
import cn.breeze.modules.procurement.mapper.StockReasonMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 采购域分页查询的条件断言。
 *
 * <p>重点是**店铺隔离**：平台端（storeId 为空）看全部，店铺端只看自己。
 * 如果条件写成「storeId 非空才拼」，看似正确；真正的风险是**传了 null 却仍然拼上去**
 * 或**传了值却没拼**——前者查不到数据，后者是越权看到别家数据。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class ProcurementRepositoryTest {

    private final InventoryCountMapper countMapper = mock(InventoryCountMapper.class);
    private final InventoryCountItemMapper itemMapper = mock(InventoryCountItemMapper.class);
    private final StockReasonMapper reasonMapper = mock(StockReasonMapper.class);
    private final ProcurementInboundMapper inboundMapper = mock(ProcurementInboundMapper.class);

    private final InventoryCountRepository countRepository = new InventoryCountRepository(countMapper, itemMapper);
    private final StockReasonRepository reasonRepository = new StockReasonRepository(reasonMapper);
    private final ProcurementInboundRepository inboundRepository = new ProcurementInboundRepository(inboundMapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, InventoryCount.class);
        TableInfoHelper.initTableInfo(assistant, StockReason.class);
        TableInfoHelper.initTableInfo(assistant, ProcurementInbound.class);
    }

    /** 店铺端必须拼 store_id，且按创建时间倒序。 */
    @Test
    void inventoryCountPageScopesToStore() {
        when(countMapper.selectPage(any(), any())).thenReturn(null);

        countRepository.pageByStore(new Page<>(1, 10), "S1");

        AbstractWrapper<InventoryCount, ?, ?> wrapper = capturedPage(countMapper);
        assertThat(wrapper.getSqlSegment()).contains("store_id");
        assertThat(wrapper.getCustomSqlSegment()).contains("ORDER BY");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1");
    }

    /** 平台端（storeId 为空）不得拼 store_id，否则什么都查不到。 */
    @Test
    void inventoryCountPageSkipsStoreFilterForPlatform() {
        when(countMapper.selectPage(any(), any())).thenReturn(null);

        countRepository.pageByStore(new Page<>(1, 10), null);

        AbstractWrapper<InventoryCount, ?, ?> wrapper = capturedPage(countMapper);
        assertThat(wrapper.getSqlSegment()).doesNotContain("store_id");
    }

    /** 原因字典的两个条件都是可选的：为空即不过滤。 */
    @Test
    void stockReasonFiltersAreOptional() {
        when(reasonMapper.selectPage(any(), any())).thenReturn(null);

        reasonRepository.pageByCondition(new Page<>(1, 10), null, null);
        assertThat(capturedPage(reasonMapper).getSqlSegment())
                .doesNotContain("reason")
                .doesNotContain("category");

        reasonRepository.pageByCondition(new Page<>(1, 10), "过期", "DAMAGE");
        AbstractWrapper<StockReason, ?, ?> wrapper = capturedPage(reasonMapper);
        assertThat(wrapper.getSqlSegment())
                .contains("reason")
                .contains("category")
                .contains("LIKE");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("%过期%", "DAMAGE");
    }

    /** 入库单的三个条件都可空；为空时不生成对应条件。 */
    @Test
    void inboundFiltersAreOptional() {
        when(inboundMapper.selectPage(any(), any())).thenReturn(null);

        inboundRepository.pageByCondition(new Page<>(1, 10), "S1", null, null);
        AbstractWrapper<ProcurementInbound, ?, ?> scoped = capturedPage(inboundMapper);
        assertThat(scoped.getSqlSegment()).contains("store_id");
        assertThat(scoped.getSqlSegment()).doesNotContain("inbound_sn");

        inboundRepository.pageByCondition(new Page<>(1, 10), null, "IN1", "PO1");
        AbstractWrapper<ProcurementInbound, ?, ?> full = capturedPage(inboundMapper);
        assertThat(full.getSqlSegment()).contains("inbound_sn").contains("procurement_order_id");
        assertThat(full.getSqlSegment()).doesNotContain("store_id");
        assertThat(full.getParamNameValuePairs().values()).contains("IN1", "PO1");
    }

    @SuppressWarnings("unchecked")
    private <T> AbstractWrapper<T, ?, ?> capturedPage(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper) {
        ArgumentCaptor<Wrapper<T>> captor =
                (ArgumentCaptor<Wrapper<T>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        // 同一测试里可能多次调用，取最后一次捕获的 Wrapper
        verify(mapper, org.mockito.Mockito.atLeastOnce()).selectPage(any(), captor.capture());
        java.util.List<Wrapper<T>> values = captor.getAllValues();
        return (AbstractWrapper<T, ?, ?>) values.get(values.size() - 1);
    }
}
