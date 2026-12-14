package cn.breeze.modules.order.aftersale.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.aftersale.mapper.AfterSaleMapper;
import cn.breeze.modules.order.trade.entity.enums.AfterSaleStatusEnum;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 售后金额累计与行锁的条件断言。
 *
 * <p>两组语义错了都会造成资金问题：
 *
 * <ul>
 *   <li>**行锁**：审核会真的发起退款，没有 `FOR UPDATE` 时两个并发请求会各自读到 APPLY 并双双退款；
 *   <li>**有效状态过滤**：把已取消/已拒绝的售后也算进「已占用退款额」，
 *       买家一次取消再申请就会被判超退——申请直接被打回。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class AfterSaleRepositoryTest {

    private final AfterSaleMapper mapper = mock(AfterSaleMapper.class);
    private final AfterSaleRepository repository = new AfterSaleRepository(mapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, AfterSale.class);
    }

    /**
     * 加锁读必须带 `FOR UPDATE`。
     *
     * <p>这是「重复退款」的唯一防线，去掉后并发审核会双退款。
     */
    @Test
    @DisplayName("按单号加锁读取带 FOR UPDATE")
    void lockBySnUsesForUpdate() {
        when(mapper.selectOne(any())).thenReturn(null);

        repository.lockBySn("AS-1");

        AbstractWrapper<AfterSale, ?, ?> wrapper = capturedSelectOne();
        assertThat(wrapper.getSqlSegment()).contains("FOR UPDATE");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("AS-1");
    }

    /** 普通读取**不加锁**（只读展示不该阻塞状态流转）。 */
    @Test
    @DisplayName("普通按单号读取不加锁")
    void findBySnDoesNotLock() {
        when(mapper.selectOne(any())).thenReturn(null);

        repository.findBySn("AS-1");

        assertThat(capturedSelectOne().getSqlSegment()).doesNotContain("FOR UPDATE");
    }

    /**
     * 累计金额只统计「有效状态」的售后。
     *
     * <p>六个状态缺一不可：少一个就会让处于该状态的售后不占额度，买家可重复申请。
     */
    @Test
    @DisplayName("累计金额只统计有效状态")
    void sumOnlyCountsActiveStatuses() {
        when(mapper.selectList(any())).thenReturn(List.of());

        repository.sumRefundedAmountByOrderItemSn("OI-1", null);

        AbstractWrapper<AfterSale, ?, ?> wrapper = capturedSelectList();
        assertThat(wrapper.getSqlSegment()).contains("service_status").contains("IN");
        assertThat(wrapper.getParamNameValuePairs().values())
                .contains(
                        AfterSaleStatusEnum.APPLY.name(),
                        AfterSaleStatusEnum.PASS.name(),
                        AfterSaleStatusEnum.BUYER_RETURN.name(),
                        AfterSaleStatusEnum.SELLER_CONFIRM.name(),
                        AfterSaleStatusEnum.WAIT_REFUND.name(),
                        AfterSaleStatusEnum.COMPLETE.name())
                .doesNotContain(
                        AfterSaleStatusEnum.REFUSE.name(),
                        AfterSaleStatusEnum.BUYER_CANCEL.name(),
                        AfterSaleStatusEnum.SELLER_TERMINATION.name());
    }

    /** 审单时排除自身，否则「自己已占用的额度」会把本次申请判成超退。 */
    @Test
    @DisplayName("排除自身售后单号")
    void sumExcludesSelf() {
        when(mapper.selectList(any())).thenReturn(List.of());

        repository.sumRefundedAmountByOrderItemSn("OI-1", "AS-SELF");

        AbstractWrapper<AfterSale, ?, ?> wrapper = capturedSelectList();
        assertThat(wrapper.getSqlSegment()).contains("<>");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("AS-SELF");
    }

    /** 不传排除单号时不应该出现 `<>` 条件。 */
    @Test
    @DisplayName("不传排除单号时不加排除条件")
    void sumWithoutExcludeHasNoNeCondition() {
        when(mapper.selectList(any())).thenReturn(List.of());

        repository.sumRefundedAmountByOrderItemSn("OI-1", null);

        assertThat(capturedSelectList().getSqlSegment()).doesNotContain("<>");
    }

    /** 实际退款价优先，未实际退款才用申请价；非正数与空值不计。 */
    @Test
    @DisplayName("金额取实际退款价优先，非正数不计")
    void sumPrefersActualPriceAndSkipsNonPositive() {
        AfterSale actual = sale(10D, 99D); // 取 10
        AfterSale applyOnly = sale(null, 5D); // 取 5
        AfterSale zero = sale(0D, 0D); // 跳过
        AfterSale negative = sale(-3D, 7D); // 实际价 -3 非正 → 跳过（不会退而取申请价）
        AfterSale nulls = sale(null, null); // 跳过
        when(mapper.selectList(any())).thenReturn(List.of(actual, applyOnly, zero, negative, nulls));

        assertThat(repository.sumRefundedAmountByOrderItemSn("OI-1", null)).isEqualTo(15D);
    }

    /** 空列表返回 0，不抛异常。 */
    @Test
    @DisplayName("空结果返回零")
    void sumEmptyReturnsZero() {
        when(mapper.selectList(any())).thenReturn(List.of());

        assertThat(repository.sumRefundedAmountByOrderSn("O-1", null)).isZero();
    }

    private AfterSale sale(Double actualPrice, Double applyPrice) {
        AfterSale afterSale = new AfterSale();
        afterSale.setActualRefundPrice(actualPrice);
        afterSale.setApplyRefundPrice(applyPrice);
        return afterSale;
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<AfterSale, ?, ?> capturedSelectOne() {
        ArgumentCaptor<Wrapper<AfterSale>> captor =
                (ArgumentCaptor<Wrapper<AfterSale>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectOne(captor.capture());
        return (AbstractWrapper<AfterSale, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<AfterSale, ?, ?> capturedSelectList() {
        ArgumentCaptor<Wrapper<AfterSale>> captor =
                (ArgumentCaptor<Wrapper<AfterSale>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectList(captor.capture());
        return (AbstractWrapper<AfterSale, ?, ?>) captor.getValue();
    }
}
