package cn.lili.modules.order.order.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.modules.order.order.entity.dos.Order;
import cn.lili.modules.order.order.mapper.OrderMapper;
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
 * {@link OrderRepository} 的状态迁移守卫测试。
 *
 * <p>这些用例断言的是**生成的 SQL 条件与参数值**，而不只是「调用方拿到 0 会抛错」：
 * 后者用 mock mapper 就能满足，即使守卫条件被删掉测试也照样绿——那就成了假测试。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
class OrderRepositoryTest {

    private final OrderMapper orderMapper = mock(OrderMapper.class);
    private final OrderRepository repository = new OrderRepository(orderMapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    /** 发货收尾必须带「待发货/部分发货」状态守卫。 */
    @Test
    void markDeliveredGuardsAllowedStatuses() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        int affected = repository.markDelivered(
                "O001", List.of("UNDELIVERED", "PARTS_DELIVERED"), "SF", "顺丰", "SF123", new Date());

        assertThat(affected).isEqualTo(1);
        Wrapper<Order> wrapper = capturedWrapper();
        assertThat(wrapper.getSqlSegment()).contains("order_status").contains("IN");
        assertThat(paramValues(wrapper).values()).contains("UNDELIVERED", "PARTS_DELIVERED");
    }

    /** 发货收尾同时写物流快照与 deliver_status。 */
    @Test
    void markDeliveredAlsoWritesLogisticsSnapshot() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.markDelivered("O001", List.of("UNDELIVERED"), "SF", "顺丰", "SF123", new Date());

        assertThat(paramValues(capturedWrapper()).values()).contains("DELIVERED", "SF123", "顺丰");
    }

    /** 部分发货只允许从 UNDELIVERED 进入。 */
    @Test
    void markPartsDeliveredOnlyFromUndelivered() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.markPartsDelivered("O001");

        Wrapper<Order> wrapper = capturedWrapper();
        assertThat(wrapper.getSqlSegment()).contains("order_status").contains("=");
        assertThat(paramValues(wrapper).values()).contains("UNDELIVERED", "PARTS_DELIVERED");
    }

    /**
     * 不变量：发货相关的状态迁移必须同时写 `order_status` 与 `deliver_status`。
     *
     * <p>两列值域重叠（UNDELIVERED / PARTS_DELIVERED / DELIVERED），历史漂移正是「只写一列」造成的。
     * 这里断言同一条 UPDATE 里两个值都出现，防止以后有人只改 order_status。
     */
    @Test
    void deliveredWritesBothStatusColumns() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.markDelivered("O001", List.of("UNDELIVERED"), "SF", "顺丰", "SF123", new Date());

        assertThat(countOf(paramValues(capturedWrapper()), "DELIVERED")).isEqualTo(2);
    }

    /** 同上：部分发货时两列必须同为 PARTS_DELIVERED。 */
    @Test
    void partsDeliveredWritesBothStatusColumns() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.markPartsDelivered("O001");

        assertThat(countOf(paramValues(capturedWrapper()), "PARTS_DELIVERED")).isEqualTo(2);
    }

    /** 完成订单必须带「已发货 / 待核验 / 待自提」白名单，不能放行未支付订单。 */
    @Test
    void completeGuardsAllowedStatuses() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.complete("O001", List.of("DELIVERED", "TAKE", "STAY_PICKED_UP"), new Date());

        Wrapper<Order> wrapper = capturedWrapper();
        assertThat(wrapper.getSqlSegment()).contains("order_status").contains("IN");
        assertThat(paramValues(wrapper).values()).contains("DELIVERED", "TAKE", "STAY_PICKED_UP");
    }

    /** 空的状态集合直接返回 0，不产生 UPDATE。 */
    @Test
    void emptyAllowedFromSkipsUpdate() {
        assertThat(repository.markDelivered("O001", List.of(), "SF", "顺丰", "SF123", new Date()))
                .isZero();
        assertThat(repository.transitionStatus("O001", List.of(), "DELIVERED")).isZero();
        assertThat(repository.cancelWithReason("O001", List.of(), "reason")).isZero();
        verify(orderMapper, never()).update(any(), any());
    }

    /**
     * 取消订单：必须带「允许取消的状态」守卫，并写入取消原因。
     *
     * <p>少了守卫，已发货甚至已完成的订单也能被取消——用户会看到「已完成的订单被取消」。
     */
    @Test
    void cancelWithReasonGuardsStatusAndWritesReason() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        int affected = repository.cancelWithReason("O001", List.of("UNPAID", "PAID"), "买家取消");

        assertThat(affected).isEqualTo(1);
        Wrapper<Order> wrapper = capturedWrapper();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("sn").contains("order_status").contains("IN");
        assertThat(wrapper.getSqlSet()).contains("order_status").contains("cancel_reason");
        assertThat(paramValues(wrapper).values()).contains("O001", "UNPAID", "PAID", "CANCELLED", "买家取消");
    }

    /**
     * 支付记账：条件里必须**同时**有 {@code order_status=UNPAID} 与 {@code pay_status=UNPAID}。
     *
     * <p>只有其中一个是重复支付回调的漏洞来源：第二次回调仍会命中，把已支付订单再记一次账。
     */
    @Test
    void markPaidRequiresBothUnpaidFlags() {
        when(orderMapper.update(any(), any())).thenReturn(1);
        Date payTime = new Date();

        repository.markPaid("O001", payTime, "WECHAT", "T001", false);

        Wrapper<Order> wrapper = capturedWrapper();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("order_status").contains("pay_status");
        // 两个 UNPAID 各出现一次：一个在 WHERE，一个是被 set 的新值 PAID 之外的旧值
        assertThat(countOf(paramValues(wrapper), "UNPAID")).isEqualTo(2);
        assertThat(wrapper.getSqlSet())
                .contains("payment_time")
                .contains("payment_method")
                .contains("pay_status")
                .contains("order_status")
                .contains("receivable_no")
                .contains("can_return");
        assertThat(paramValues(wrapper).values()).contains("O001", payTime, "WECHAT", "PAID", "T001", false);
    }

    /** 提货卡/银行转账类订单必须允许把 canReturn 记成 false（否则会被误判为可退款）。 */
    @Test
    void markPaidRecordsCanReturnFlag() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.markPaid("O001", new Date(), "WALLET", "T002", false);

        assertThat(paramValues(capturedWrapper()).values()).contains(false);
    }

    /**
     * 带类型校验的迁移：除状态外还必须匹配订单类型。
     *
     * <p>虚拟商品、电子券、预约单各自有专用流程，少了类型条件，普通订单会被
     * 「虚拟商品完成」这类调用顺手改状态。
     */
    @Test
    void transitionStatusIfTypeGuardsOrderType() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.transitionStatusIfType("O001", "VIRTUAL", List.of("PAID"), "COMPLETED");

        Wrapper<Order> wrapper = capturedWrapper();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("sn").contains("order_type").contains("order_status");
        assertThat(paramValues(wrapper).values()).contains("O001", "VIRTUAL", "PAID", "COMPLETED");
    }

    /**
     * 只写完成时间、**不改状态**（电子券履约收尾用）。
     *
     * <p>顺手把状态也改掉会破坏「履约完成 ≠ 订单完成」的现有语义。
     */
    @Test
    void markCompleteTimeDoesNotTouchStatus() {
        when(orderMapper.update(any(), any())).thenReturn(1);
        Date completeTime = new Date();

        repository.markCompleteTime("O001", completeTime);

        Wrapper<Order> wrapper = capturedWrapper();
        // 先渲染 WHERE 段：MyBatis-Plus 的参数是在生成 SQL 片段时才填充的
        assertThat(wrapper.getSqlSegment()).contains("sn");
        assertThat(wrapper.getSqlSet()).contains("complete_time").doesNotContain("order_status");
        assertThat(paramValues(wrapper).values()).contains("O001", completeTime);
    }

    /** 软删除只写 delete_flag，不物理删除（订单要留档供对账）。 */
    @Test
    void markDeletedBySnOnlySetsFlag() {
        when(orderMapper.update(any(), any())).thenReturn(1);

        repository.markDeletedBySn("O001");

        Wrapper<Order> wrapper = capturedWrapper();
        assertThat(wrapper.getSqlSegment()).contains("sn");
        assertThat(wrapper.getSqlSet()).contains("delete_flag").doesNotContain("order_status");
        assertThat(paramValues(wrapper).values()).contains("O001", true);
        verify(orderMapper, never()).deleteById(any());
    }

    @SuppressWarnings("unchecked")
    private Wrapper<Order> capturedWrapper() {
        ArgumentCaptor<Wrapper<Order>> captor =
                (ArgumentCaptor<Wrapper<Order>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(orderMapper).update(any(), captor.capture());
        return captor.getValue();
    }

    private static int countOf(Map<String, Object> values, String expected) {
        return (int) values.values().stream().filter(expected::equals).count();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> paramValues(Wrapper<Order> wrapper) {
        return ((AbstractWrapper<Order, ?, ?>) wrapper).getParamNameValuePairs();
    }
}
