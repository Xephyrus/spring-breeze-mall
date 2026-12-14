package cn.breeze.modules.distribution.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.modules.distribution.entity.dos.Distribution;
import cn.breeze.modules.distribution.entity.dos.DistributionCustomerRelation;
import cn.breeze.modules.distribution.entity.dos.DistributionRecruitApplication;
import cn.breeze.modules.distribution.entity.dto.DistributionRecruitApplyDTO;
import cn.breeze.modules.distribution.entity.enums.DistributionStatusEnum;
import cn.breeze.modules.distribution.entity.enums.RecruitApplyModeEnum;
import cn.breeze.modules.distribution.entity.enums.RecruitAuditModeEnum;
import cn.breeze.modules.distribution.entity.enums.RecruitJoinConditionTypeEnum;
import cn.breeze.modules.distribution.entity.vos.DistributionRecruitConditionProgressVO;
import cn.breeze.modules.distribution.mapper.DistributionRecruitApplicationMapper;
import cn.breeze.modules.distribution.repository.DistributionRecruitApplicationRepository;
import cn.breeze.modules.distribution.service.DistributionCustomerRelationService;
import cn.breeze.modules.distribution.support.DistributionMemberSupport;
import cn.breeze.modules.distribution.support.DistributionParentBindSupport;
import cn.breeze.modules.distribution.support.DistributionRecruitPendingTokenSupport;
import cn.breeze.modules.distribution.support.DistributionRecruitSettingSupport;
import cn.breeze.modules.distribution.support.DistributionSettingSupport;
import cn.breeze.modules.goods.service.GoodsService;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.order.order.repository.OrderItemRepository;
import cn.breeze.modules.order.order.repository.OrderRepository;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.system.entity.dto.DistributionRecruitSetting;
import cn.breeze.modules.system.entity.dto.DistributionSetting;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 分销招募申请的门禁断言。
 *
 * <p>招募申请是这个系统里「用户能主动把自己变成分销员」的唯一入口，六道门禁错一道都会出问题：
 *
 * <ul>
 *   <li>分销总开关关闭时仍能提交 → 分销已停运却还在发资格；
 *   <li>已清退的人能再次申请 → 清退失去意义（**必须独立错误码**，不能被「已申请」掩盖）；
 *   <li>已有申请/审核中重复提交 → 刷单式堆积；
 *   <li>线上入口关闭却无有效邀请 → 绕过关闭状态自助加入；
 *   <li>有协议但未勾选 → 没有同意记录却建立了推广关系；
 *   <li>有条件加入但未达标 → 门槛形同虚设。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class DistributionRecruitServiceImplTest {

    private DistributionSettingSupport distributionSettingSupport;
    private DistributionRecruitSettingSupport recruitSettingSupport;
    private DistributionRecruitApplicationMapper applicationMapper;
    private DistributionMemberSupport distributionMemberSupport;
    private DistributionCustomerRelationService customerRelationService;
    private DistributionRecruitPendingTokenSupport pendingTokenSupport;
    private MemberService memberService;
    private DistributionRecruitServiceImpl service;

    @BeforeEach
    void setUp() {
        distributionSettingSupport = mock(DistributionSettingSupport.class);
        recruitSettingSupport = mock(DistributionRecruitSettingSupport.class);
        applicationMapper = mock(DistributionRecruitApplicationMapper.class);
        distributionMemberSupport = mock(DistributionMemberSupport.class);
        customerRelationService = mock(DistributionCustomerRelationService.class);
        pendingTokenSupport = mock(DistributionRecruitPendingTokenSupport.class);
        memberService = mock(MemberService.class);

        service = spy(new DistributionRecruitServiceImpl(
                recruitSettingSupport,
                distributionSettingSupport,
                applicationMapper,
                distributionMemberSupport,
                customerRelationService,
                mock(DistributionParentBindSupport.class),
                pendingTokenSupport,
                memberService,
                mock(OrderService.class),
                mock(OrderItemService.class),
                mock(GoodsService.class),
                mock(GoodsSkuService.class),
                mock(DistributionRecruitApplicationRepository.class),
                mock(OrderRepository.class),
                mock(OrderItemRepository.class)));

        // 默认：分销开放、方案已配置、无历史记录、入口可见、无条件要求
        when(distributionSettingSupport.getSetting()).thenReturn(distributionOpen(true));
        when(recruitSettingSupport.readSetting()).thenReturn(setting(1, RecruitAuditModeEnum.MANUAL));
        when(distributionMemberSupport.getByMemberId(anyString())).thenReturn(null);
        when(distributionMemberSupport.isBlockingRecruitApply(any())).thenReturn(false);
        doReturn(null).when(service).getPendingApplicationByMemberId(anyString());
        doReturn(satisfied(true)).when(service).getConditionProgress(anyString());
        when(distributionMemberSupport.markAsPendingApply(anyString(), anyString()))
                .thenAnswer(inv -> {
                    Distribution pending = distribution(DistributionStatusEnum.APPLY.name());
                    pending.setId("D-PENDING");
                    return pending;
                });
        when(applicationMapper.insert(any(DistributionRecruitApplication.class)))
                .thenAnswer(inv -> {
                    DistributionRecruitApplication arg = inv.getArgument(0);
                    arg.setId("APP-1");
                    return 1;
                });
    }

    /** 分销总开关关闭 → 直接拒绝。 */
    @Test
    @DisplayName("分销关闭时拒绝提交")
    void rejectsWhenDistributionClosed() {
        when(distributionSettingSupport.getSetting()).thenReturn(distributionOpen(false));

        assertThatThrownBy(() -> service.submitApplicationForMember("M1", dto()))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.DISTRIBUTION_CLOSE);
        verify(applicationMapper, never()).insert(any(DistributionRecruitApplication.class));
    }

    /** 未配置招募方案（planVersion 为空）→ 参数错误。 */
    @Test
    @DisplayName("未配置招募方案时拒绝")
    void rejectsWithoutPlanVersion() {
        when(recruitSettingSupport.readSetting()).thenReturn(setting(null, RecruitAuditModeEnum.MANUAL));

        assertThatThrownBy(() -> service.submitApplicationForMember("M1", dto()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("暂无分销招募设置");
    }

    /**
     * 已清退 → 独立错误码 `DISTRIBUTION_RETREATED`。
     *
     * <p>不能复用「已申请」的码：前端据此展示「你已被清退」，复用会显示成「请勿重复提交」。
     */
    @Test
    @DisplayName("已清退的会员不能再次申请，且错误码独立")
    void rejectsRetreatedMemberWithDistinctCode() {
        when(distributionMemberSupport.getByMemberId("M1"))
                .thenReturn(distribution(DistributionStatusEnum.RETREAT.name()));

        assertThatThrownBy(() -> service.submitApplicationForMember("M1", dto()))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.DISTRIBUTION_RETREATED)
                .isNotEqualTo(ResultCode.DISTRIBUTION_IS_APPLY);
    }

    /** 已有分销身份（申请中/已通过）→ 拒绝重复申请。 */
    @Test
    @DisplayName("已有分销身份时拒绝重复申请")
    void rejectsWhenAlreadyApplied() {
        when(distributionMemberSupport.getByMemberId("M1"))
                .thenReturn(distribution(DistributionStatusEnum.APPLY.name()));
        when(distributionMemberSupport.isBlockingRecruitApply(any())).thenReturn(true);

        assertThatThrownBy(() -> service.submitApplicationForMember("M1", dto()))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.DISTRIBUTION_IS_APPLY);
    }

    /** 存在待审核申请 → 拒绝重复提交（即使还没有分销身份）。 */
    @Test
    @DisplayName("存在待审核申请时拒绝重复提交")
    void rejectsWhenPendingApplicationExists() {
        doReturn(new DistributionRecruitApplication()).when(service).getPendingApplicationByMemberId("M1");

        assertThatThrownBy(() -> service.submitApplicationForMember("M1", dto()))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.DISTRIBUTION_IS_APPLY);
    }

    /** 线上入口关闭 + 无邀请 token → 拒绝（不能自助加入）。 */
    @Test
    @DisplayName("入口关闭且无邀请时拒绝")
    void rejectsClosedEntryWithoutInvite() {
        DistributionRecruitSetting s = setting(1, RecruitAuditModeEnum.MANUAL);
        s.setOnlineEntryVisible(false);
        when(recruitSettingSupport.readSetting()).thenReturn(s);
        DistributionRecruitApplyDTO dto = dto();
        dto.setRecruitToken(null);

        assertThatThrownBy(() -> service.submitApplicationForMember("M1", dto))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.DISTRIBUTION_ONLINE_ENTRY_CLOSED);
    }

    /** 线上入口关闭 + token 无法解析出有效邀请人 → 拒绝（token 存在不等于有效）。 */
    @Test
    @DisplayName("入口关闭且邀请无效时拒绝")
    void rejectsClosedEntryWithInvalidInvite() {
        DistributionRecruitSetting s = setting(1, RecruitAuditModeEnum.MANUAL);
        s.setOnlineEntryVisible(false);
        when(recruitSettingSupport.readSetting()).thenReturn(s);
        when(distributionMemberSupport.getById("D-GHOST")).thenReturn(null);
        DistributionRecruitApplyDTO dto = dto();
        dto.setRecruitToken("D-GHOST");

        assertThatThrownBy(() -> service.submitApplicationForMember("M1", dto))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.DISTRIBUTION_RECRUIT_INVITE_INVALID);
    }

    /** 有协议但未勾选 → 拒绝（不能没有同意记录就建立推广关系）。 */
    @Test
    @DisplayName("未勾选协议时拒绝")
    void rejectsWhenAgreementNotAccepted() {
        DistributionRecruitSetting s = setting(1, RecruitAuditModeEnum.MANUAL);
        s.setAgreementContent("服务协议正文");
        when(recruitSettingSupport.readSetting()).thenReturn(s);
        DistributionRecruitApplyDTO dto = dto();
        dto.setAgreementAccepted(false);

        assertThatThrownBy(() -> service.submitApplicationForMember("M1", dto))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("分销推广服务协议");
    }

    /** 有条件加入但未达标 → 拒绝。 */
    @Test
    @DisplayName("未满足加入条件时拒绝")
    void rejectsWhenConditionUnsatisfied() {
        DistributionRecruitSetting s = setting(1, RecruitAuditModeEnum.MANUAL);
        s.setJoinConditionType(RecruitJoinConditionTypeEnum.CONDITIONAL.name());
        when(recruitSettingSupport.readSetting()).thenReturn(s);
        doReturn(satisfied(false)).when(service).getConditionProgress(anyString());

        assertThatThrownBy(() -> service.submitApplicationForMember("M1", dto()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("尚未满足加入条件");
    }

    /**
     * 正常提交：钉住三个容易被改坏的写入值。
     *
     * <p>`applySource` 由**申请模式**决定而不是审核模式；
     * `boundDistributorId` 来自当前活跃推广关系，审核通过时据此确定上级归属。
     */
    @Test
    @DisplayName("正常提交写入来源、绑定推广员与协议快照")
    void submitWritesSourceAndBoundDistributor() {
        DistributionRecruitSetting s = setting(3, RecruitAuditModeEnum.MANUAL);
        s.setApplyMode(RecruitApplyModeEnum.AUTO.name());
        s.setAgreementContent("服务协议正文");
        when(recruitSettingSupport.readSetting()).thenReturn(s);
        DistributionCustomerRelation relation = new DistributionCustomerRelation();
        relation.setDistributionId("D-INVITER");
        when(customerRelationService.getActiveRelation("M1")).thenReturn(relation);
        DistributionRecruitApplyDTO dto = dto();
        dto.setAgreementAccepted(true);

        service.submitApplicationForMember("M1", dto);

        var captor = org.mockito.ArgumentCaptor.forClass(DistributionRecruitApplication.class);
        verify(applicationMapper).insert(captor.capture());
        DistributionRecruitApplication saved = captor.getValue();
        assertThat(saved.getApplySource()).isEqualTo("AUTO_ENTRY");
        assertThat(saved.getBoundDistributorId()).isEqualTo("D-INVITER");
        assertThat(saved.getPlanVersion()).isEqualTo(3);
        assertThat(saved.getAgreementAcceptTime()).isNotNull();
        assertThat(saved.getApplicationStatus()).isEqualTo("PENDING");
        // 待审 token 必须清掉，否则同一 token 可被反复使用
        verify(pendingTokenSupport).clear("M1");
    }

    /** 人工审核模式：先建「待审核」分销员记录并回填到申请上。 */
    @Test
    @DisplayName("人工审核模式回填待审核分销员")
    void manualModeBindsPendingDistribution() {
        Distribution pending = distribution(DistributionStatusEnum.APPLY.name());
        pending.setId("D-PENDING");
        when(distributionMemberSupport.markAsPendingApply(anyString(), anyString()))
                .thenReturn(pending);

        service.submitApplicationForMember("M1", dto());

        var captor = org.mockito.ArgumentCaptor.forClass(DistributionRecruitApplication.class);
        verify(applicationMapper).insert(captor.capture());
        assertThat(captor.getValue().getDistributionId()).isEqualTo("D-PENDING");
    }

    /**
     * 自动通过模式：插入后立即审核。
     *
     * <p>顺序不能反——先审核再插入会拿到一个还不存在的申请 ID。
     */
    @Test
    @DisplayName("自动通过模式插入后立即审核")
    void autoPassModeAuditsAfterInsert() {
        when(recruitSettingSupport.readSetting()).thenReturn(setting(1, RecruitAuditModeEnum.AUTO_PASS));
        when(applicationMapper.selectById("APP-1")).thenReturn(new DistributionRecruitApplication());
        doNothing().when(service).auditApplication(anyString(), anyBoolean(), anyString(), anyString());

        service.submitApplicationForMember("M1", dto());

        var inOrder = org.mockito.Mockito.inOrder(applicationMapper, service);
        inOrder.verify(applicationMapper).insert(any(DistributionRecruitApplication.class));
        inOrder.verify(service).auditApplication("APP-1", true, "自动审核通过", "system");
    }

    private DistributionRecruitSetting setting(Integer planVersion, RecruitAuditModeEnum auditMode) {
        DistributionRecruitSetting s = new DistributionRecruitSetting();
        s.setPlanVersion(planVersion);
        s.setAuditMode(auditMode.name());
        s.setApplyMode(RecruitApplyModeEnum.MANUAL.name());
        s.setJoinConditionType(RecruitJoinConditionTypeEnum.NONE.name());
        s.setOnlineEntryVisible(true);
        return s;
    }

    private DistributionSetting distributionOpen(boolean open) {
        DistributionSetting s = new DistributionSetting();
        s.setIsOpen(open);
        return s;
    }

    private Distribution distribution(String status) {
        Distribution d = new Distribution();
        d.setId("D-1");
        d.setMemberId("M1");
        d.setDistributionStatus(status);
        return d;
    }

    private DistributionRecruitConditionProgressVO satisfied(boolean ok) {
        DistributionRecruitConditionProgressVO vo = new DistributionRecruitConditionProgressVO();
        vo.setSatisfied(ok);
        return vo;
    }

    private DistributionRecruitApplyDTO dto() {
        DistributionRecruitApplyDTO dto = new DistributionRecruitApplyDTO();
        dto.setRecruitToken("D-INVITER");
        dto.setAgreementAccepted(true);
        return dto;
    }
}
