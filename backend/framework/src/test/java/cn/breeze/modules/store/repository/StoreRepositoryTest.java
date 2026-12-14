package cn.breeze.modules.store.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.dos.StoreDetail;
import cn.breeze.modules.store.mapper.StoreDetailMapper;
import cn.breeze.modules.store.mapper.StoreMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Date;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 店铺与店铺详情的条件断言。
 *
 * <p>重点在两处**不能少写字段**的更新：店铺营业状态、发货/售后地址各 5 个字段。
 * 半更新（例如改了收货人没改手机）在页面上看不出来，只有实际发货时才暴露。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class StoreRepositoryTest {

    private final StoreMapper storeMapper = mock(StoreMapper.class);
    private final StoreDetailMapper detailMapper = mock(StoreDetailMapper.class);
    private final StoreRepository storeRepository = new StoreRepository(storeMapper);
    private final StoreDetailRepository detailRepository = new StoreDetailRepository(detailMapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Store.class);
        TableInfoHelper.initTableInfo(assistant, StoreDetail.class);
    }

    /**
     * 店铺重名校验按店铺名精确匹配（不是模糊）。
     *
     * <p>模糊匹配会把「小明的店铺」和「小明的店铺2」判成重复，直接挡住正常开店。
     */
    @Test
    void findByStoreNameMatchesExactly() {
        when(storeMapper.selectOne(any())).thenReturn(null);

        storeRepository.findByStoreName("小明的店铺");

        AbstractWrapper<Store, ?, ?> wrapper = capturedSelectOne(storeMapper);
        assertThat(wrapper.getSqlSegment()).contains("store_name");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("小明的店铺");
    }

    /**
     * 「营业中的店铺」必须按营业状态过滤，且重建店员那条路径还要排除已删除店铺。
     *
     * <p>把 `listOpen` 和 `listOpenNotDeleted` 合成一个的话，重建店员会把已删除店铺
     * 也重新建成店员——相当于删掉的店铺「复活」。
     */
    @Test
    void listOpenAndNotDeletedAreDistinct() {
        when(storeMapper.selectList(any())).thenReturn(java.util.List.of());

        storeRepository.listOpen("OPEN");
        AbstractWrapper<Store, ?, ?> openWrapper = capturedList(storeMapper);
        assertThat(openWrapper.getSqlSegment()).contains("store_disable");
        assertThat(openWrapper.getSqlSegment()).doesNotContain("delete_flag");

        storeRepository.listOpenNotDeleted("OPEN");
        AbstractWrapper<Store, ?, ?> notDeletedWrapper = capturedList(storeMapper);
        assertThat(notDeletedWrapper.getSqlSegment()).contains("store_disable").contains("delete_flag");
    }

    /** 关店只改营业状态，不得顺手改动别的字段（例如商品数、审核状态）。 */
    @Test
    void updateStoreDisableTouchesOnlyStatus() {
        when(storeMapper.update(any(), any())).thenReturn(1);

        storeRepository.updateStoreDisable("S1", "CLOSED");

        AbstractWrapper<Store, ?, ?> wrapper = captured(storeMapper);
        assertThat(wrapper.getSqlSegment()).contains("id");
        assertThat(wrapper.getSqlSet())
                .contains("store_disable")
                .doesNotContain("goods_num")
                .doesNotContain("store_name");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1", "CLOSED");
    }

    /**
     * 发货地址 5 个字段必须一起写。
     *
     * <p>少写 `sales_consignor_mobile` 的后果：地址改了、手机还是前任的，
     * 快递员联系不上人，订单发不出去。
     */
    @Test
    void updateSalesConsignorWritesAllFiveFields() {
        when(detailMapper.update(any(), any())).thenReturn(1);

        detailRepository.updateSalesConsignor("S1", "张三", "13800000001", "A1", "1,2,3", "一号楼");

        AbstractWrapper<StoreDetail, ?, ?> wrapper = captured(detailMapper);
        assertThat(wrapper.getSqlSegment()).contains("store_id");
        assertThat(wrapper.getSqlSet())
                .contains("sales_consignor_name")
                .contains("sales_consignor_mobile")
                .contains("sales_consignor_address_id")
                .contains("sales_consignor_address_path")
                .contains("sales_consignor_detail");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1", "张三", "13800000001", "A1", "1,2,3", "一号楼");
    }

    /** 售后地址同样是 5 个字段，不能与发货地址共用同一个方法（字段前缀不同）。 */
    @Test
    void updateSalesConsigneeWritesAllFiveFields() {
        when(detailMapper.update(any(), any())).thenReturn(1);

        detailRepository.updateSalesConsignee("S1", "李四", "13800000002", "A2", "4,5", "二号楼");

        AbstractWrapper<StoreDetail, ?, ?> wrapper = captured(detailMapper);
        assertThat(wrapper.getSqlSegment()).contains("store_id");
        assertThat(wrapper.getSqlSet())
                .contains("sales_consignee_name")
                .contains("sales_consignee_mobile")
                .contains("sales_consignee_address_id")
                .contains("sales_consignee_address_path")
                .contains("sales_consignee_detail")
                .doesNotContain("sales_consignor_name");
    }

    /** 结算日只写 `settlement_day`，不动地址与状态字段。 */
    @Test
    void markSettlementDayTouchesOnlySettlementField() {
        when(detailMapper.update(any(), any())).thenReturn(1);
        Date settleDay = new Date();

        detailRepository.markSettlementDay("S1", settleDay);

        AbstractWrapper<StoreDetail, ?, ?> wrapper = captured(detailMapper);
        assertThat(wrapper.getSqlSegment()).contains("store_id");
        assertThat(wrapper.getSqlSet()).contains("settlement_day").doesNotContain("sales_consignor");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1", settleDay);
    }

    @SuppressWarnings("unchecked")
    private <T> AbstractWrapper<T, ?, ?> captured(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper) {
        ArgumentCaptor<Wrapper<T>> captor =
                (ArgumentCaptor<Wrapper<T>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).update(any(), captor.capture());
        return (AbstractWrapper<T, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private <T> AbstractWrapper<T, ?, ?> capturedSelectOne(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper) {
        ArgumentCaptor<Wrapper<T>> captor =
                (ArgumentCaptor<Wrapper<T>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectOne(captor.capture());
        return (AbstractWrapper<T, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private <T> AbstractWrapper<T, ?, ?> capturedList(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper) {
        ArgumentCaptor<Wrapper<T>> captor =
                (ArgumentCaptor<Wrapper<T>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper, org.mockito.Mockito.atLeastOnce()).selectList(captor.capture());
        return (AbstractWrapper<T, ?, ?>) captor.getValue();
    }
}
