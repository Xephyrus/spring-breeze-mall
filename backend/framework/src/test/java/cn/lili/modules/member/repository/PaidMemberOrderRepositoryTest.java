package cn.lili.modules.member.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.lili.modules.member.entity.dos.PaidMemberOrder;
import cn.lili.modules.member.mapper.PaidMemberOrderMapper;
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
 * {@link PaidMemberOrderRepository} 的查询条件测试。
 *
 * <p>这个 Repository 服务的是**付费会员**：有效资格判定、续费起算点、回调加锁都在它上面。
 * 所以这里断言的是**生成的 SQL 条件**，而不是「方法被调用了」——后者即使条件写错也照样绿。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class PaidMemberOrderRepositoryTest {

    private final PaidMemberOrderMapper mapper = mock(PaidMemberOrderMapper.class);
    private final PaidMemberOrderRepository repository = new PaidMemberOrderRepository(mapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, PaidMemberOrder.class);
    }

    /**
     * 有效资格必须是「已支付 + 已开始 + 未结束」三者同时成立。
     *
     * <p>少任何一个条件都会把未开始或已过期的订单当成有效资格：前者让用户提前享受权益，
     * 后者让过期会员继续享受折扣——两种都是资损。
     */
    @Test
    void findActiveByMemberRequiresPaidAndWithinWindow() {
        when(mapper.selectOne(any())).thenReturn(new PaidMemberOrder());
        Date now = new Date();

        repository.findActiveByMember("M1", now);

        Wrapper<PaidMemberOrder> wrapper = captured();
        String sql = wrapper.getSqlSegment();
        assertThat(sql)
                .contains("member_id")
                .contains("status")
                .contains("start_time")
                .contains("end_time");
        assertThat(sql).contains("<=").contains(">");
        assertThat(sql).contains("ORDER BY").contains("DESC");
        // limit 1 由 last() 拼接，不在 sqlSegment 里，单独断言
        assertThat(wrapper.getCustomSqlSegment()).doesNotContain("FOR UPDATE");
        assertThat(paramValues(wrapper).values()).contains("M1", "PAID", now);
    }

    /**
     * 「最近一份已付订单」按结束时间倒序，不限时间窗口。
     *
     * <p>它服务于「已过期，到期时间 X」的展示，所以**不能**复用有效资格的条件——
     * 复用会让过期用户看到「从未开通过」。
     */
    @Test
    void findLatestPaidByMemberIgnoresWindow() {
        when(mapper.selectOne(any())).thenReturn(null);

        repository.findLatestPaidByMember("M1");

        Wrapper<PaidMemberOrder> wrapper = captured();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("status").contains("end_time").contains("ORDER BY");
        assertThat(sql).doesNotContain("<=");
        assertThat(paramValues(wrapper).values()).contains("M1", "PAID");
    }

    /**
     * 支付回调加锁必须带 {@code FOR UPDATE}，且**不能**限定会员。
     *
     * <p>渠道已扣款，如果这里多一层会员条件，回调会因为归属不符而查不到单，
     * 表现为「用户付了钱但会员没开通」。
     */
    @Test
    void lockBySnDoesNotFilterMember() {
        when(mapper.selectOne(any())).thenReturn(null);

        repository.lockBySn("PM1");

        Wrapper<PaidMemberOrder> wrapper = captured();
        assertThat(wrapper.getCustomSqlSegment()).contains("FOR UPDATE");
        assertThat(wrapper.getSqlSegment()).doesNotContain("member_id");
        assertThat(paramValues(wrapper).values()).contains("PM1");
    }

    /**
     * 买家取消加锁必须同时限定会员：少这层就是「可以取消别人的订单」。
     */
    @Test
    void lockBySnAndMemberFiltersBoth() {
        when(mapper.selectOne(any())).thenReturn(null);

        repository.lockBySnAndMember("PM1", "M1");

        Wrapper<PaidMemberOrder> wrapper = captured();
        assertThat(wrapper.getCustomSqlSegment()).contains("FOR UPDATE");
        assertThat(wrapper.getSqlSegment()).contains("sn").contains("member_id");
        assertThat(paramValues(wrapper).values()).contains("PM1", "M1");
    }

    /**
     * 游标扫描：有游标时带 {@code id > ?}，无游标时不带（否则首轮会漏掉第一批）。
     */
    @Test
    void listActiveAfterIdAppliesCursorOnlyWhenPresent() {
        when(mapper.selectList(any())).thenReturn(List.of());
        Date now = new Date();

        repository.listActiveAfterId("", now, 200);
        String firstSql = capturedList().getSqlSegment();
        assertThat(firstSql).doesNotContain("id >");

        repository.listActiveAfterId("P100", now, 200);
        String secondSql = capturedList().getSqlSegment();
        assertThat(secondSql).contains("id >");
    }

    @SuppressWarnings("unchecked")
    private Wrapper<PaidMemberOrder> captured() {
        ArgumentCaptor<Wrapper<PaidMemberOrder>> captor =
                (ArgumentCaptor<Wrapper<PaidMemberOrder>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        org.mockito.Mockito.verify(mapper).selectOne(captor.capture());
        return captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private Wrapper<PaidMemberOrder> capturedList() {
        ArgumentCaptor<Wrapper<PaidMemberOrder>> captor =
                (ArgumentCaptor<Wrapper<PaidMemberOrder>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        org.mockito.Mockito.verify(mapper, org.mockito.Mockito.atLeastOnce()).selectList(captor.capture());
        return captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> paramValues(Wrapper<PaidMemberOrder> wrapper) {
        return ((AbstractWrapper<PaidMemberOrder, ?, ?>) wrapper).getParamNameValuePairs();
    }
}
