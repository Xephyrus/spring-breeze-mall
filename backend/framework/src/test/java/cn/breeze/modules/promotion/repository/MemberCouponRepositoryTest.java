package cn.breeze.modules.promotion.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.promotion.entity.dos.MemberCoupon;
import cn.breeze.modules.promotion.mapper.MemberCouponMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 会员券核销与撤销的条件断言。
 *
 * <p>**一张券只能核销一次**：`markUsedCas` 的 WHERE 必须同时含「券主键 + 会员 + 仍是 NEW」。
 * 少了会员条件 → 能拿别人的券 id 核销；少了状态条件 → 同一张券被两个订单同时抵扣。
 *
 * <p>这两个条件都不能靠 Service 层的前置查询保证：前置查询与更新之间有时间窗，
 * 并发下必然穿透。所以断言落在**最终 SQL** 上。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class MemberCouponRepositoryTest {

    private final MemberCouponMapper mapper = mock(MemberCouponMapper.class);
    private final MemberCouponRepository repository = new MemberCouponRepository(mapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, MemberCoupon.class);
    }

    /** 核销：WHERE 必须含 id + member_id + member_coupon_status 三个条件。 */
    @Test
    void markUsedCasGuardsMemberAndStatus() {
        when(mapper.update(any(), any())).thenReturn(1);
        Date now = new Date(1000L);

        assertThat(repository.markUsedCas("MC-1", "M-1", "NEW", "USED", now)).isTrue();

        AbstractWrapper<MemberCoupon, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment()).contains("id").contains("member_id").contains("member_coupon_status");
        assertThat(wrapper.getSqlSet()).contains("member_coupon_status").contains("consumption_time");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("MC-1", "M-1", "NEW", "USED", now);
    }

    /** 撤销核销：把状态退回未使用并清空核销时间（否则券「未用」却留着使用时间）。 */
    @Test
    void recoverToNewClearsConsumptionTime() {
        when(mapper.update(any(), any())).thenReturn(2);

        assertThat(repository.recoverToNew(List.of("MC-1", "MC-2"), "NEW")).isEqualTo(2);

        AbstractWrapper<MemberCoupon, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment()).contains("id").contains("IN");
        assertThat(wrapper.getSqlSet()).contains("member_coupon_status").contains("consumption_time");
        // 清空操作用的是 set 空值，参数里会出现 null
        assertThat(wrapper.getParamNameValuePairs().values()).contains("NEW");
        assertThat(wrapper.getParamNameValuePairs().values()).containsNull();
    }

    /** 空集合不生成 `IN ()`，直接返回 0。 */
    @Test
    void emptyCollectionIsNoop() {
        assertThat(repository.recoverToNew(List.of(), "NEW")).isZero();
        assertThat(repository.closeByCouponIds(List.of(), "CLOSED")).isZero();
        verify(mapper, org.mockito.Mockito.never()).update(any(), any());
    }

    /** 注销券：状态置关闭 **且** 打删除标记（只改状态会让角标继续统计）。 */
    @Test
    void voidByCouponIdAlsoMarksDeleted() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.voidByCouponId("CP-1", "CLOSED");

        AbstractWrapper<MemberCoupon, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSet()).contains("member_coupon_status").contains("delete_flag");
    }

    /** 过期：只处理仍是 NEW 且已过结束时间的券。 */
    @Test
    void markExpiredOnlyTouchesNewAndPastEndTime() {
        when(mapper.update(any(), any())).thenReturn(3);
        Date now = new Date(2000L);

        repository.markExpired("M-1", "NEW", "EXPIRE", now);

        AbstractWrapper<MemberCoupon, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment())
                .contains("member_id")
                .contains("member_coupon_status")
                .contains("end_time")
                .contains("<=");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("M-1", "NEW", now);
    }

    /** 领券上限统计必须按「券 + 会员」两个条件，只按券会统计到所有人。 */
    @SuppressWarnings("unchecked")
    @Test
    void countByCouponIdAndMemberIdFiltersBoth() {
        when(mapper.selectCount(any())).thenReturn(1L);

        assertThat(repository.countByCouponIdAndMemberId("CP-1", "M-1")).isEqualTo(1L);

        ArgumentCaptor<Wrapper<MemberCoupon>> captor =
                (ArgumentCaptor<Wrapper<MemberCoupon>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectCount(captor.capture());
        AbstractWrapper<MemberCoupon, ?, ?> wrapper = (AbstractWrapper<MemberCoupon, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("coupon_id").contains("member_id");
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<MemberCoupon, ?, ?> capturedUpdate() {
        ArgumentCaptor<Wrapper<MemberCoupon>> captor =
                (ArgumentCaptor<Wrapper<MemberCoupon>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).update(any(), captor.capture());
        return (AbstractWrapper<MemberCoupon, ?, ?>) captor.getValue();
    }
}
