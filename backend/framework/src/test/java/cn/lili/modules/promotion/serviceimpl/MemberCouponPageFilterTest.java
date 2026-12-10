package cn.lili.modules.promotion.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.modules.promotion.entity.dos.MemberCoupon;
import cn.lili.modules.promotion.entity.dto.search.MemberCouponSearchParams;
import cn.lili.modules.promotion.entity.enums.PromotionsScopeTypeEnum;
import cn.lili.modules.promotion.entity.vos.MemberCouponVO;
import cn.lili.modules.promotion.mapper.MemberCouponMapper;
import cn.lili.modules.promotion.repository.MemberCouponRepository;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 管理端「领取记录」列表的筛选条件断言。
 *
 * <p>这里修过一个真实缺陷：`mc.scope_type` 的取值写成了 `param.getPromotionStatus()`，
 * 而条件判的是 `param.getScopeType()`。后果取决于前端传了什么：
 *
 * <ul>
 *   <li>只传 `scopeType`（管理端正常用法）→ 值的表达式是 null，
 *       拼出 `mc.scope_type = null`，**列表永远为空**；
 *   <li>只传 `promotionStatus` → 条件不成立，筛选**静默失效**；
 *   <li>两个都传 → 用活动状态值去比范围类型列，同样查不到。
 * </ul>
 *
 * <p>三种情况都不报错，只有运营发现「筛出来的都是空列表」。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class MemberCouponPageFilterTest {

    private MemberCouponMapper memberCouponMapper;
    private MemberCouponServiceImpl service;

    /** 构造被测服务：`getMemberCouponsPage` 走 `this.baseMapper`，必须注入。 */
    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        memberCouponMapper = mock(MemberCouponMapper.class);
        service = new MemberCouponServiceImpl(null, null, null, new MemberCouponRepository(memberCouponMapper));
        org.springframework.test.util.ReflectionTestUtils.setField(service, "baseMapper", memberCouponMapper);
    }

    /** MyBatis-Plus 的字符串列名条件不需要实体元数据，但分页对象需要初始化。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, MemberCoupon.class);
    }

    /**
     * 只传范围类型时，`mc.scope_type` 必须等于该枚举名——而不是 null、也不是活动状态。
     *
     * <p>这是修复前必然失败的用例：修复前传进来的值来自 `promotionStatus`（此处为 null），
     * 断言「参数里含 ALL」会失败。
     */
    @Test
    @DisplayName("按范围类型筛选时取 scopeType 而非 promotionStatus")
    void scopeTypeFilterUsesScopeTypeValue() {
        when(memberCouponMapper.getMemberCoupons(any(), any())).thenReturn(new Page<>());

        MemberCouponSearchParams params = new MemberCouponSearchParams();
        params.setScopeType(PromotionsScopeTypeEnum.PORTION_GOODS.name());
        service.getMemberCouponsPage(new Page<>(), params);

        AbstractWrapper<MemberCouponVO, ?, ?> wrapper = captured();
        assertThat(wrapper.getSqlSegment()).contains("mc.scope_type");
        assertThat(wrapper.getParamNameValuePairs().values())
                .as("范围类型的取值必须来自 scopeType")
                .contains(PromotionsScopeTypeEnum.PORTION_GOODS.name())
                .doesNotContainNull();
    }

    /** 不传范围类型时不生成该条件（不能拼成 `= null`）。 */
    @Test
    @DisplayName("不传范围类型时不拼该条件")
    void noScopeTypeMeansNoCondition() {
        when(memberCouponMapper.getMemberCoupons(any(), any())).thenReturn(new Page<>());

        service.getMemberCouponsPage(new Page<>(), new MemberCouponSearchParams());

        AbstractWrapper<MemberCouponVO, ?, ?> wrapper = captured();
        assertThat(wrapper.getSqlSegment()).doesNotContain("scope_type");
    }

    /**
     * 只传活动状态时**不应该**影响范围类型条件。
     *
     * <p>修复前：条件判 scopeType 为空 → 不拼条件（这条其实是通过的）；
     * 但若两个都传，修复前会用活动状态值去比范围类型列。这里固定「两者互不串味」。
     */
    @Test
    @DisplayName("活动状态不会被当成范围类型值")
    void promotionStatusDoesNotLeakIntoScopeType() {
        when(memberCouponMapper.getMemberCoupons(any(), any())).thenReturn(new Page<>());

        MemberCouponSearchParams params = new MemberCouponSearchParams();
        params.setPromotionStatus("START");

        service.getMemberCouponsPage(new Page<>(), params);

        AbstractWrapper<MemberCouponVO, ?, ?> wrapper = captured();
        assertThat(wrapper.getSqlSegment()).doesNotContain("scope_type");
        assertThat(wrapper.getParamNameValuePairs().values()).doesNotContain("START");
    }

    /** 两个都传时，范围类型列取的仍是范围类型值（不是活动状态）。 */
    @Test
    @DisplayName("两者同时传入时各取各的值")
    void bothFiltersUseTheirOwnValues() {
        when(memberCouponMapper.getMemberCoupons(any(), any())).thenReturn(new Page<>());

        MemberCouponSearchParams params = new MemberCouponSearchParams();
        params.setScopeType(PromotionsScopeTypeEnum.ALL.name());
        params.setPromotionStatus("START");

        service.getMemberCouponsPage(new Page<>(), params);

        AbstractWrapper<MemberCouponVO, ?, ?> wrapper = captured();
        assertThat(wrapper.getSqlSegment()).contains("mc.scope_type");
        assertThat(wrapper.getParamNameValuePairs().values())
                .contains(PromotionsScopeTypeEnum.ALL.name())
                .doesNotContain("START");
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<MemberCouponVO, ?, ?> captured() {
        ArgumentCaptor<Wrapper<MemberCouponVO>> captor =
                (ArgumentCaptor<Wrapper<MemberCouponVO>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(memberCouponMapper).getMemberCoupons(any(), captor.capture());
        return (AbstractWrapper<MemberCouponVO, ?, ?>) captor.getValue();
    }
}
