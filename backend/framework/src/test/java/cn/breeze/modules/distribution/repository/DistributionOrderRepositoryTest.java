package cn.breeze.modules.distribution.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.distribution.entity.dos.DistributionOrder;
import cn.breeze.modules.distribution.mapper.DistributionOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * {@link DistributionOrderRepository} 的结算与佣金口径测试。
 *
 * <p>两个容易被「优化」掉的条件都在这里锁住：抢结算的状态守卫、佣金汇总只排除退款。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class DistributionOrderRepositoryTest {

    private final DistributionOrderMapper mapper = mock(DistributionOrderMapper.class);
    private final DistributionOrderRepository repository = new DistributionOrderRepository(mapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, DistributionOrder.class);
    }

    /**
     * 抢结算必须是「条件更新」：只有当前状态是未完成时才改成已完成。
     *
     * <p>订单完成消息会重复投递。没有这个守卫，第二次投递会把同一笔佣金再结算一次、
     * 等级指标再累计一次（佣金被算两遍）。
     */
    @Test
    void claimSettlementGuardsCurrentStatus() {
        when(mapper.update(any(), any())).thenReturn(1);
        Date settleTime = new Date();

        assertThat(repository.claimSettlement("OI1", "NO_COMPLETED", "COMPLETE", settleTime))
                .isTrue();

        AbstractWrapper<DistributionOrder, ?, ?> wrapper = captured();
        String sql = wrapper.getSqlSegment();
        // WHERE 里必须同时有明细编号与旧状态
        assertThat(sql).contains("order_item_sn").contains("distribution_order_status");
        // SET 里必须同时写新状态与结算时间
        assertThat(wrapper.getSqlSet()).contains("distribution_order_status").contains("settle_time");
        Map<String, Object> params = wrapper.getParamNameValuePairs();
        assertThat(params.values()).contains("OI1", "NO_COMPLETED", "COMPLETE", settleTime);
    }

    /**
     * 抢结算未命中（返回 0）时调用方不应去结算钱包——方法必须如实返回 false。
     */
    @Test
    void claimSettlementReturnsFalseWhenNotClaimed() {
        when(mapper.update(any(), any())).thenReturn(0);

        assertThat(repository.claimSettlement("OI1", "NO_COMPLETED", "COMPLETE", new Date()))
                .isFalse();
    }

    /**
     * 佣金汇总只排除 `REFUND`，**不**排除未完成结算的订单。
     *
     * <p>顺手「优化」成只统计 COMPLETE 的话，累计佣金会在订单完成前显示为 0，
     * 运营会以为系统没数据。
     */
    @Test
    void listNonRefundedBetweenOnlyExcludesRefund() {
        when(mapper.selectList(any())).thenReturn(List.of());
        Date start = new Date(1000L);
        Date end = new Date(2000L);

        repository.listNonRefundedBetween(start, end, "REFUND");

        AbstractWrapper<DistributionOrder, ?, ?> wrapper = capturedList();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("create_time").contains("<>").contains("distribution_order_status");
        assertThat(wrapper.getParamNameValuePairs().values())
                .contains("REFUND")
                .doesNotContain("COMPLETE")
                .doesNotContain("NO_COMPLETED");
    }

    /** 时间参数为空时不得生成时间条件（否则会统计成 1970 年之后，看似正常实则错）。 */
    @Test
    void listNonRefundedBetweenSkipsTimeFilterWhenNull() {
        when(mapper.selectList(any())).thenReturn(List.of());

        repository.listNonRefundedBetween(null, null, "REFUND");

        AbstractWrapper<DistributionOrder, ?, ?> wrapper = capturedList();
        assertThat(wrapper.getSqlSegment()).doesNotContain("create_time");
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<DistributionOrder, ?, ?> captured() {
        ArgumentCaptor<Wrapper<DistributionOrder>> captor =
                (ArgumentCaptor<Wrapper<DistributionOrder>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).update(any(), captor.capture());
        return (AbstractWrapper<DistributionOrder, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<DistributionOrder, ?, ?> capturedList() {
        ArgumentCaptor<Wrapper<DistributionOrder>> captor =
                (ArgumentCaptor<Wrapper<DistributionOrder>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectList(captor.capture());
        return (AbstractWrapper<DistributionOrder, ?, ?>) captor.getValue();
    }
}
