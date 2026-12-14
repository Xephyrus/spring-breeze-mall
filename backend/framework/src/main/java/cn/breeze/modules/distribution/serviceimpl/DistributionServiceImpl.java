package cn.breeze.modules.distribution.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.distribution.entity.dos.Distribution;
import cn.breeze.modules.distribution.entity.dos.DistributionCustomerRelation;
import cn.breeze.modules.distribution.entity.dos.DistributionGrade;
import cn.breeze.modules.distribution.entity.dos.DistributionRecruitApplication;
import cn.breeze.modules.distribution.entity.dto.DistributionInviteeQueryDTO;
import cn.breeze.modules.distribution.entity.dto.DistributionMemberBatchGradeDTO;
import cn.breeze.modules.distribution.entity.dto.DistributionMemberCreateDTO;
import cn.breeze.modules.distribution.entity.dto.DistributionMemberUpdateDTO;
import cn.breeze.modules.distribution.entity.dto.DistributionSearchParams;
import cn.breeze.modules.distribution.entity.enums.DistributionStatusEnum;
import cn.breeze.modules.distribution.entity.vos.DistributionInviteCardVO;
import cn.breeze.modules.distribution.entity.vos.DistributionInvitePageVO;
import cn.breeze.modules.distribution.entity.vos.DistributionMemberDetailVO;
import cn.breeze.modules.distribution.entity.vos.DistributionMemberVO;
import cn.breeze.modules.distribution.entity.vos.DistributionPromotionPosterVO;
import cn.breeze.modules.distribution.service.DistributionCustomerRelationService;
import cn.breeze.modules.distribution.service.DistributionGradeService;
import cn.breeze.modules.distribution.service.DistributionRecruitService;
import cn.breeze.modules.distribution.service.DistributionService;
import cn.breeze.modules.distribution.support.DistributionMemberAdminSupport;
import cn.breeze.modules.distribution.support.DistributionMemberExportSupport;
import cn.breeze.modules.distribution.support.DistributionMemberSupport;
import cn.breeze.modules.distribution.support.DistributionParentBindSupport;
import cn.breeze.modules.distribution.support.DistributionPromotionSupport;
import cn.breeze.modules.distribution.support.DistributionSettingSupport;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.system.entity.dto.DistributionSetting;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 分销员接口实现，管理维护、导出及推广组件均为必需依赖，不在业务入口手动创建支持类
 *
 * @author pikachu
 * @since 2020-03-14 23:04:56
 */
@Service
@RequiredArgsConstructor
public class DistributionServiceImpl implements DistributionService {

    private final MemberService memberService;
    private final DistributionCustomerRelationService customerRelationService;
    private final DistributionRecruitService recruitService;
    private final DistributionGradeService gradeService;
    private final DistributionMemberSupport distributionMemberSupport;
    private final DistributionSettingSupport distributionSettingSupport;
    private final DistributionParentBindSupport distributionParentBindSupport;
    private final DistributionMemberAdminSupport distributionMemberAdminSupport;
    private final DistributionMemberExportSupport distributionMemberExportSupport;
    private final DistributionPromotionSupport distributionPromotionSupport;

    private final cn.breeze.modules.distribution.repository.DistributionRepository distributionRepository;

    /**
     * 仅转发给导出/管理支撑类做订单级聚合，业务代码不直接拼 SQL。
     */
    private final cn.breeze.modules.distribution.mapper.DistributionMapper distributionMapper;

    @Override
    public Distribution getById(String id) {
        return distributionRepository.findById(id).orElse(null);
    }

    @Override
    public Distribution getByMemberId(String memberId) {
        return distributionRepository.findByMemberId(memberId).orElse(null);
    }

    @Override
    public java.util.List<Distribution> listByIds(java.util.Collection<String> ids) {
        return distributionRepository.listByIds(ids);
    }

    @Override
    public boolean updateById(Distribution distribution) {
        return distributionRepository.updateById(distribution);
    }

    @Override
    public Distribution getByIdForUpdate(String id) {
        return distributionRepository.findByIdForUpdate(id).orElse(null);
    }

    @Override
    public boolean updateBatchById(java.util.List<Distribution> distributions) {
        return distributionRepository.updateBatchById(distributions);
    }

    @Override
    public IPage<Distribution> distributionPage(DistributionSearchParams distributionSearchParams, PageVO page) {
        return distributionMemberAdminSupport
                .buildMemberQueryWrapper(this, distributionSearchParams)
                .map(queryWrapper -> distributionRepository.pageMatching(PageUtil.initPage(page), queryWrapper))
                .orElseGet(() -> new Page<>(page.getPageNumber(), page.getPageSize(), 0));
    }

    @Override
    public Distribution getDistribution() {
        return getByMemberId(UserContext.getCurrentUser().getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean audit(String id, String status) {
        // 检查分销开关
        checkDistributionSetting();

        // 根据id获取分销员
        Distribution distribution = distributionRepository.findById(id).orElse(null);
        if (Optional.ofNullable(distribution).isPresent()) {
            // 存在招募申请时走招募审核流程，与旧版直接审核互斥
            DistributionRecruitApplication pendingApplication =
                    recruitService.getPendingApplicationByMemberId(distribution.getMemberId());
            if (pendingApplication != null) {
                boolean pass = DistributionStatusEnum.PASS.name().equals(status);
                String operatorId = UserContext.getCurrentUser() == null
                        ? null
                        : UserContext.getCurrentUser().getId();
                String remark = pass ? "审核通过" : "审核拒绝";
                recruitService.auditApplication(pendingApplication.getId(), pass, remark, operatorId);
                return true;
            }
            if (status.equals(DistributionStatusEnum.PASS.name())) {
                distribution.setDistributionStatus(DistributionStatusEnum.PASS.name());
                distribution.setJoinTime(new Date());
                if (distribution.getInviteCode() == null) {
                    distribution.setInviteCode(distributionMemberSupport.generateInviteCode());
                }
                gradeService.assignBaseGradeIfAbsent(distribution);
                // 审核通过时按配置绑定上级分销员
                bindParentOnAuditPass(distribution.getId(), null, getBoundDistributorId(distribution.getMemberId()));
            } else {
                distribution.setDistributionStatus(DistributionStatusEnum.REFUSE.name());
            }
            return distributionRepository.updateById(distribution);
        }
        return false;
    }

    @Override
    public boolean retreat(String id) {
        // 检查分销开关
        checkDistributionSetting();

        // 根据id获取分销员
        Distribution distribution = distributionRepository.findById(id).orElse(null);
        if (Optional.ofNullable(distribution).isPresent()) {
            distribution.setDistributionStatus(DistributionStatusEnum.RETREAT.name());
            return distributionRepository.updateById(distribution);
        }
        return false;
    }

    @Override
    public boolean resume(String id) {
        // 检查分销开关
        checkDistributionSetting();

        // 根据id获取分销员
        Distribution distribution = distributionRepository.findById(id).orElse(null);
        if (Optional.ofNullable(distribution).isPresent()) {
            distribution.setDistributionStatus(DistributionStatusEnum.PASS.name());
            return distributionRepository.updateById(distribution);
        }
        return false;
    }

    @Override
    public void bindingDistribution(String distributionId) {
        // 判断用户是否登录，未登录不能进行绑定
        if (UserContext.getCurrentUser() == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        String memberId = UserContext.getCurrentUser().getId();
        customerRelationService.bindOnScan(distributionId, memberId, "SCAN");
    }

    @Override
    public void checkDistributionSetting() {
        DistributionSetting distributionSetting = distributionSettingSupport.getSetting();
        if (Boolean.FALSE.equals(distributionSetting.getIsOpen())) {
            throw new ServiceException(ResultCode.DISTRIBUTION_CLOSE);
        }
    }

    @Override
    public void subRebate(Double canRebate, String distributionId, Double distributionOrderPrice) {
        distributionRepository.subRebate(canRebate, distributionId, distributionOrderPrice);
    }

    @Override
    public void addRebate(Double rebate, String distributionId, Double distributionOrderPrice) {
        distributionRepository.addRebate(rebate, distributionId, distributionOrderPrice);
    }

    @Override
    public void addCanRebate(Double rebate, String distributionId) {
        distributionRepository.addCanRebate(rebate, distributionId);
    }

    @Override
    public void addCashRebate(Double rebate, String distributionId) {
        distributionRepository.addCashRebate(rebate, distributionId);
    }

    @Override
    public void subCashRebate(Double rebate, String distributionId) {
        distributionRepository.subCashRebate(rebate, distributionId);
    }

    @Override
    public boolean isRetreated(String memberId) {
        Distribution distribution = getByMemberId(memberId);
        return distribution != null
                && DistributionStatusEnum.RETREAT.name().equals(distribution.getDistributionStatus());
    }

    @Override
    public IPage<DistributionMemberVO> getMemberPage(DistributionSearchParams distributionSearchParams, PageVO page) {
        if (DistributionStatusEnum.APPLY.name().equals(distributionSearchParams.getDistributionStatus())) {
            recruitService.syncPendingApplyDistributions();
        }
        IPage<Distribution> distributionPage = distributionPage(distributionSearchParams, page);
        Page<DistributionMemberVO> result =
                new Page<>(distributionPage.getCurrent(), distributionPage.getSize(), distributionPage.getTotal());
        result.setRecords(
                distributionPage.getRecords().stream().map(this::toMemberVO).toList());
        return result;
    }

    @Override
    public DistributionMemberDetailVO getMemberDetail(String id) {
        return distributionMemberAdminSupport.getMemberDetail(this, distributionMapper, id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DistributionMemberVO updateMember(String id, DistributionMemberUpdateDTO updateDTO) {
        Distribution distribution = distributionRepository.findById(id).orElse(null);
        if (distribution == null) {
            throw new ServiceException(ResultCode.DISTRIBUTION_NOT_EXIST);
        }
        String nickname =
                updateDTO.getNickname() == null ? null : updateDTO.getNickname().trim();
        if (StringUtils.isEmpty(nickname)) {
            throw new ServiceException(ResultCode.PARAMS_ERROR, "昵称不能为空");
        }
        Member member = memberService != null ? memberService.getById(distribution.getMemberId()) : null;
        if (member != null) {
            member.setNickName(nickname);
            memberService.updateById(member);
        }
        distribution.setMemberName(nickname);

        if (StringUtils.isNotEmpty(updateDTO.getGradeId())) {
            DistributionGrade grade = gradeService.resolveGrade(updateDTO.getGradeId());
            if (grade == null) {
                throw new ServiceException(ResultCode.PARAMS_ERROR, "分销等级不存在");
            }
            distribution.setGradeId(updateDTO.getGradeId());
            gradeService.normalizeGradeReference(distribution);
        }

        if (updateDTO.getInviterMobile() != null) {
            String inviterMobile = updateDTO.getInviterMobile().trim();
            String operatorId = UserContext.getCurrentUser() == null
                    ? null
                    : UserContext.getCurrentUser().getId();
            if (StringUtils.isEmpty(inviterMobile)) {
                String oldParentId = distribution.getParentDistributionId();
                updateParentByAdmin(id, null);
                distribution.setParentDistributionId(null);
                if (member != null && StringUtils.isNotEmpty(oldParentId) && customerRelationService != null) {
                    DistributionCustomerRelation customerRelation =
                            customerRelationService.getActiveRelation(member.getId());
                    if (customerRelation != null && oldParentId.equals(customerRelation.getDistributionId())) {
                        customerRelationService.adminUnbind(member.getId(), "后台编辑分销员清除邀请人", operatorId);
                    }
                }
            } else {
                if (member != null && inviterMobile.equals(member.getMobile())) {
                    throw new ServiceException(ResultCode.PARAMS_ERROR, "邀请人不能是本人");
                }
                String parentDistributionId =
                        distributionMemberAdminSupport.resolveDistributionIdByMobile(this, inviterMobile);
                distributionMemberAdminSupport.validateInviteCycle(this, id, parentDistributionId);
                updateParentByAdmin(id, parentDistributionId);
                distribution.setParentDistributionId(parentDistributionId);
                if (member != null && customerRelationService != null) {
                    customerRelationService.adminRebind(member.getId(), parentDistributionId, "后台编辑分销员", operatorId);
                }
            }
        }

        if (!distributionRepository.updateById(distribution)) {
            throw new ServiceException(ResultCode.DISTRIBUTION_EDIT_ERROR);
        }
        return toMemberVO(distributionRepository.findById(id).orElse(null));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DistributionMemberVO createMember(DistributionMemberCreateDTO createDTO) {
        return distributionMemberAdminSupport.createMember(this, createDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateGrade(DistributionMemberBatchGradeDTO batchGradeDTO) {
        distributionMemberAdminSupport.batchUpdateGrade(this, batchGradeDTO);
    }

    @Override
    public void exportMembers(HttpServletResponse response, DistributionSearchParams distributionSearchParams) {
        if (DistributionStatusEnum.APPLY.name().equals(distributionSearchParams.getDistributionStatus())) {
            recruitService.syncPendingApplyDistributions();
        }
        List<Distribution> distributions = distributionMemberAdminSupport
                .buildMemberQueryWrapper(this, distributionSearchParams)
                .map(distributionRepository::listMatching)
                .orElse(Collections.emptyList());
        distributionMemberExportSupport.exportMembers(this, distributionMapper, response, distributions);
    }

    @Override
    public DistributionPromotionPosterVO getPromotionPoster() {
        checkDistributionSetting();
        Distribution distribution = getDistribution();
        if (distribution == null || isRetreated(distribution.getMemberId())) {
            throw new ServiceException(ResultCode.DISTRIBUTION_NOT_EXIST);
        }
        return distributionPromotionSupport.getPromotionPoster(distribution);
    }

    @Override
    public DistributionInviteCardVO getInviteCard() {
        checkDistributionSetting();
        Distribution distribution = getDistribution();
        if (distribution == null || isRetreated(distribution.getMemberId())) {
            throw new ServiceException(ResultCode.DISTRIBUTION_NOT_EXIST);
        }
        return distributionPromotionSupport.getInviteCard(distribution);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindParentOnAuditPass(String childDistributionId, String recruitInviterId, String boundDistributorId) {
        distributionParentBindSupport.bindParentOnAuditPass(childDistributionId, recruitInviterId, boundDistributorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateParentByAdmin(String childDistributionId, String parentDistributionId) {
        Distribution child = getById(childDistributionId);
        if (child == null) {
            return;
        }
        String oldParentId = child.getParentDistributionId();
        if (parentDistributionId == null) {
            if (StringUtils.isEmpty(oldParentId)) {
                return;
            }
            distributionRepository.clearParent(childDistributionId);
            syncInviteCountAndGrade(oldParentId);
            return;
        }
        if (Objects.equals(oldParentId, parentDistributionId)) {
            return;
        }
        child.setParentDistributionId(parentDistributionId);
        distributionRepository.updateById(child);
        syncInviteCountAndGrade(oldParentId);
        syncInviteCountAndGrade(parentDistributionId);
    }

    @Override
    public DistributionInvitePageVO pageInvitees(String parentDistributionId, DistributionInviteeQueryDTO query) {
        return distributionPromotionSupport.pageInvitees(parentDistributionId, query);
    }

    private DistributionMemberVO toMemberVO(Distribution distribution) {
        return distributionMemberAdminSupport.toMemberVO(this, distribution);
    }

    private String getBoundDistributorId(String memberId) {
        DistributionCustomerRelation relation = customerRelationService.getActiveRelation(memberId);
        return relation == null ? null : relation.getDistributionId();
    }

    private void syncInviteCountAndGrade(String distributionId) {
        distributionParentBindSupport.syncInviteCountAndGrade(distributionId);
    }
}
