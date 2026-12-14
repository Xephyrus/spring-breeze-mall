package cn.breeze.modules.distribution.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.distribution.entity.dos.DistributionCustomerRelationLog;
import cn.breeze.modules.distribution.entity.dto.DistributionCustomerRelationLogSearchParams;
import cn.breeze.modules.distribution.entity.vos.DistributionCustomerRelationLogVO;
import cn.breeze.modules.distribution.mapper.DistributionCustomerRelationLogMapper;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

/**
 * 后台「绑定日志」分页。
 *
 * <p>回归背景：前端「绑定日志」tab 一直在请求 `/customerRelation/logs`（后端没有这个路由），
 * 查询参数也对不上，页面必然拿不到数据。这里补了 `/customerRelation/log/page`，
 * 用例守住三条：按客户反查会员后再过滤、变更类型过滤、查不到客户时返回空页且不查日志表。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
class DistributionCustomerRelationLogPageTest {

    private DistributionCustomerRelationServiceImpl service;
    private DistributionCustomerRelationLogMapper relationLogMapper;
    private MemberService memberService;

    @BeforeAll
    static void initMybatisEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, DistributionCustomerRelationLog.class);
        TableInfoHelper.initTableInfo(assistant, Member.class);
    }

    @BeforeEach
    void setUp() {
        relationLogMapper = mock(DistributionCustomerRelationLogMapper.class);
        memberService = mock(MemberService.class);
        service = spy(new DistributionCustomerRelationServiceImpl(
                null, relationLogMapper, null, null, memberService, null, null, null, null));
    }

    private PageVO page() {
        PageVO page = new PageVO();
        page.setPageNumber(1);
        page.setPageSize(10);
        return page;
    }

    @Test
    void logPageFiltersByResolvedMembers() {
        Member member = new Member();
        member.setId("M1");
        when(memberService.list(ArgumentMatchers.<Wrapper<Member>>any())).thenReturn(List.of(member));

        DistributionCustomerRelationLog log = new DistributionCustomerRelationLog();
        log.setId("L1");
        log.setMemberId("M1");
        log.setChangeType("ADMIN_REBIND");
        log.setCreateTime(new Date());
        Page<DistributionCustomerRelationLog> stored = new Page<>(1, 10, 1);
        stored.setRecords(List.of(log));
        when(relationLogMapper.selectPage(any(), any())).thenReturn(stored);

        DistributionCustomerRelationLogSearchParams params = new DistributionCustomerRelationLogSearchParams();
        params.setMemberName("张");
        params.setChangeType("ADMIN_REBIND");
        params.setStartDate(new Date());

        var result = service.logPage(params, page());

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getRecords()).hasSize(1);
        DistributionCustomerRelationLogVO vo = result.getRecords().get(0);
        assertThat(vo.getId()).isEqualTo("L1");
        assertThat(vo.getChangeType()).isEqualTo("ADMIN_REBIND");
    }

    @Test
    void logPageReturnsEmptyWhenMemberNotFound() {
        when(memberService.list(ArgumentMatchers.<Wrapper<Member>>any())).thenReturn(List.of());

        DistributionCustomerRelationLogSearchParams params = new DistributionCustomerRelationLogSearchParams();
        params.setMemberMobile("13800000000");

        var result = service.logPage(params, page());

        assertThat(result.getTotal()).isZero();
        assertThat(result.getRecords()).isEmpty();
        // 客户查不到时不应该再去查日志表
        verify(relationLogMapper, never()).selectPage(any(), any());
    }
}
