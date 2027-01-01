package cn.breeze.modules.distribution.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.excel.ExcelUtil;
import cn.breeze.common.excel.ExcelWriter;
import cn.breeze.modules.connect.repository.ConnectRepository;
import cn.breeze.modules.connect.service.ConnectService;
import cn.breeze.modules.distribution.entity.dos.Distribution;
import cn.breeze.modules.distribution.entity.dos.DistributionGrade;
import cn.breeze.modules.distribution.entity.dos.DistributionImportBatch;
import cn.breeze.modules.distribution.entity.dos.DistributionImportItem;
import cn.breeze.modules.distribution.entity.enums.DistributionStatusEnum;
import cn.breeze.modules.distribution.mapper.DistributionImportItemMapper;
import cn.breeze.modules.distribution.repository.DistributionImportBatchRepository;
import cn.breeze.modules.distribution.repository.DistributionImportItemRepository;
import cn.breeze.modules.distribution.service.DistributionCustomerRelationService;
import cn.breeze.modules.distribution.service.DistributionGradeService;
import cn.breeze.modules.distribution.service.DistributionService;
import cn.breeze.modules.distribution.support.DistributionMemberSupport;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;

/**
 * 分销员批量导入的**逐行事务**行为。
 *
 * <p>导入是「一行一个事务」：单行失败只回滚该行，其余行照常提交。
 * 原实现把 `@Transactional` 标在 `importOneRow` 上，但它是被同类内部调用的（自调用），
 * **不经过 Spring 代理，注解完全不生效**——失败行会留下半条会员/分销员数据。
 *
 * <p>现在由 `importExcel` 用 `TransactionTemplate` 显式逐行开启事务。
 * 这里用 Mockito 的事务管理器断言：两行数据 → 开两次事务、提交一次、回滚一次。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DistributionMemberImportRowTransactionTest {

    @Mock
    private DistributionImportItemMapper importItemMapper;

    @Mock
    private MemberService memberService;

    @Mock
    private ConnectService connectService;

    @Mock
    private DistributionMemberSupport distributionMemberSupport;

    @Mock
    private DistributionGradeService gradeService;

    @Mock
    private DistributionService distributionService;

    @Mock
    private DistributionCustomerRelationService customerRelationService;

    @Mock
    private DistributionImportBatchRepository importBatchRepository;

    @Mock
    private DistributionImportItemRepository importItemRepository;

    @Mock
    private ConnectRepository connectRepository;

    @Mock
    private PlatformTransactionManager transactionManager;

    private DistributionMemberImportServiceImpl service;

    @BeforeEach
    void setUp() {
        service = spy(new DistributionMemberImportServiceImpl(
                importItemMapper,
                memberService,
                connectService,
                distributionMemberSupport,
                gradeService,
                distributionService,
                customerRelationService,
                importBatchRepository,
                importItemRepository,
                connectRepository,
                transactionManager));

        // 批次记录已收口到 DistributionImportBatchRepository（这里是 mock，直接打桩）
        doReturn(true).when(importBatchRepository).insert(any(DistributionImportBatch.class));
        doReturn(true).when(importBatchRepository).updateById(any(DistributionImportBatch.class));

        // 事务管理器：返回一个空的 TransactionStatus 即可，断言的是调用次数
        when(transactionManager.getTransaction(any())).thenReturn(mock(TransactionStatus.class));
    }

    /**
     * 生成一份两行数据的导入文件：一行合法、一行手机号非法。
     *
     * @return 上传文件
     */
    private MockMultipartFile twoRowExcel() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        try (writer) {
            List<List<Object>> rows = new ArrayList<>();
            rows.add(List.of("手机号", "分销员openid", "昵称", "邀请人手机号", "邀请人openid", "等级序号"));
            rows.add(List.of("13800000001", "", "张三", "", "", "1"));
            rows.add(List.of("abc", "", "李四", "", "", "1"));
            writer.write(rows);
            writer.flush(out);
        }
        return new MockMultipartFile("file", "import.xlsx", null, out.toByteArray());
    }

    /**
     * 合法行的依赖桩：已存在的会员、可用的等级、无历史分销员记录。
     */
    private void givenValidRowDependencies() {
        Member member = new Member();
        member.setId("M1");
        when(memberService.findByMobile("13800000001")).thenReturn(member);
        when(memberService.updateById(member)).thenReturn(true);

        DistributionGrade grade = new DistributionGrade();
        grade.setId("G1");
        when(gradeService.resolveGrade(anyString())).thenReturn(grade);

        when(distributionMemberSupport.getByMemberId("M1")).thenReturn(null);
        Distribution distribution = new Distribution();
        distribution.setId("D1");
        distribution.setDistributionStatus(DistributionStatusEnum.PASS.name());
        when(distributionMemberSupport.activateOnRecruitPass(eq("M1"), anyString()))
                .thenReturn(distribution);
    }

    @DisplayName("两行数据（一成一败）→ 开两次事务、提交一次、回滚一次")
    @Test
    void eachRowRunsInItsOwnTransaction() {
        givenValidRowDependencies();

        DistributionImportBatch batch = service.importExcel(twoRowExcel());

        // 每一行都独立开启事务
        verify(transactionManager, times(2)).getTransaction(any());
        // 成功行提交、失败行回滚
        verify(transactionManager, times(1)).commit(any());
        verify(transactionManager, times(1)).rollback(any());

        assertThat(batch.getStatus()).isEqualTo("DONE");
        assertThat(batch.getSuccessCount()).isEqualTo(1);
        assertThat(batch.getFailCount()).isEqualTo(1);
        assertThat(batch.getTotalCount()).isEqualTo(2);
        // 失败行也要落一条明细，便于下载失败列表
        verify(importItemMapper, times(2)).insert(any(DistributionImportItem.class));
    }

    @DisplayName("全部成功时不产生回滚")
    @Test
    void allSuccessRowsCommitOnly() {
        givenValidRowDependencies();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        try (writer) {
            List<List<Object>> rows = new ArrayList<>();
            rows.add(List.of("手机号", "分销员openid", "昵称", "邀请人手机号", "邀请人openid", "等级序号"));
            rows.add(List.of("13800000001", "", "张三", "", "", "1"));
            writer.write(rows);
            writer.flush(out);
        }

        DistributionImportBatch batch =
                service.importExcel(new MockMultipartFile("file", "ok.xlsx", null, out.toByteArray()));

        verify(transactionManager, times(1)).getTransaction(any());
        verify(transactionManager, times(1)).commit(any());
        verify(transactionManager, times(0)).rollback(any());
        assertThat(batch.getSuccessCount()).isEqualTo(1);
        assertThat(batch.getFailCount()).isZero();
    }
}
