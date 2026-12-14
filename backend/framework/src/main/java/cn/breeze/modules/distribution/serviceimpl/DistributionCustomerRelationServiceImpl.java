package cn.breeze.modules.distribution.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.distribution.entity.dos.Distribution;
import cn.breeze.modules.distribution.entity.dos.DistributionCustomerRelation;
import cn.breeze.modules.distribution.entity.dos.DistributionCustomerRelationLog;
import cn.breeze.modules.distribution.entity.dto.DistributionBuyerCustomerQueryDTO;
import cn.breeze.modules.distribution.entity.dto.DistributionCustomerRelationLogSearchParams;
import cn.breeze.modules.distribution.entity.dto.DistributionCustomerRelationSearchParams;
import cn.breeze.modules.distribution.entity.enums.DistributionRelationStatusEnum;
import cn.breeze.modules.distribution.entity.vos.DistributionBuyerCustomerDetailVO;
import cn.breeze.modules.distribution.entity.vos.DistributionBuyerCustomerPageVO;
import cn.breeze.modules.distribution.entity.vos.DistributionCustomerRelationDetailVO;
import cn.breeze.modules.distribution.entity.vos.DistributionCustomerRelationLogVO;
import cn.breeze.modules.distribution.entity.vos.DistributionCustomerRelationVO;
import cn.breeze.modules.distribution.mapper.DistributionCustomerRelationLogMapper;
import cn.breeze.modules.distribution.mapper.DistributionCustomerRelationMapper;
import cn.breeze.modules.distribution.mapper.DistributionMapper;
import cn.breeze.modules.distribution.repository.DistributionCustomerRelationLogRepository;
import cn.breeze.modules.distribution.repository.DistributionCustomerRelationRepository;
import cn.breeze.modules.distribution.service.DistributionCustomerRelationService;
import cn.breeze.modules.distribution.support.DistributionBuyerCustomerSupport;
import cn.breeze.modules.distribution.support.DistributionCustomerRelationBindSupport;
import cn.breeze.modules.distribution.support.DistributionCustomerRelationLogSupport;
import cn.breeze.modules.distribution.support.DistributionMemberSupport;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.DistributionCustomerSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 分销客户关系服务实现
 *
 * @author pikachu
 */
@Service
@RequiredArgsConstructor
public class DistributionCustomerRelationServiceImpl implements DistributionCustomerRelationService {

    private final SettingService settingService;

    private final DistributionCustomerRelationLogMapper relationLogMapper;

    private final DistributionMapper distributionMapper;

    private final DistributionMemberSupport distributionMemberSupport;

    private final MemberService memberService;

    private final Cache<Object> cache;

    private final DistributionCustomerRelationRepository relationRepository;

    /**
     * 仅转发给买家客户支撑类做自定义 SQL 分页，业务代码不直接拼 SQL。
     */
    private final DistributionCustomerRelationMapper customerRelationMapper;

    @Override
    public DistributionCustomerRelation getById(String id) {
        return relationRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(DistributionCustomerRelation relation) {
        return relationRepository.updateById(relation);
    }

    @Override
    public boolean saveOrUpdate(DistributionCustomerRelation relation) {
        return relationRepository.saveOrUpdate(relation);
    }

    private final DistributionCustomerRelationLogRepository relationLogRepository;

    @Override
    public DistributionCustomerSetting getCustomerSetting() {
        Setting setting = settingService.get(SettingEnum.DISTRIBUTION_CUSTOMER_SETTING.name());
        if (setting == null || setting.getSettingValue() == null) {
            return DistributionCustomerRelationBindSupport.defaultCustomerSetting();
        }
        return JsonUtil.parseObject(setting.getSettingValue(), DistributionCustomerSetting.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindOnScan(String distributionId, String memberId, String source) {
        DistributionCustomerRelationBindSupport.bindOnScan(
                this,
                relationRepository,
                distributionMemberSupport,
                relationLogMapper,
                distributionMapper,
                cache,
                distributionId,
                memberId,
                source);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindPermanentOnPaid(String memberId, String orderSn) {
        DistributionCustomerRelationBindSupport.bindPermanentOnPaid(
                this, relationRepository, relationLogMapper, distributionMapper, memberId, orderSn);
    }

    @Override
    public DistributionCustomerRelation getActiveRelation(String memberId) {
        return DistributionCustomerRelationBindSupport.getActiveRelation(this, relationRepository, memberId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminRebind(String memberId, String distributionId, String reason, String operatorId) {
        DistributionCustomerRelationBindSupport.adminRebind(
                this,
                relationRepository,
                relationLogMapper,
                distributionMapper,
                cache,
                memberId,
                distributionId,
                reason,
                operatorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminUnbind(String memberId, String reason, String operatorId) {
        DistributionCustomerRelationBindSupport.adminUnbind(
                this, relationRepository, relationLogMapper, distributionMapper, cache, memberId, reason, operatorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int expirePendingRelations() {
        return DistributionCustomerRelationBindSupport.expirePendingRelations(
                this, relationRepository, relationLogMapper, distributionMapper, cache);
    }

    @Override
    public IPage<DistributionCustomerRelationVO> relationPage(
            DistributionCustomerRelationSearchParams params, PageVO page) {
        LambdaQueryWrapper<DistributionCustomerRelation> queryWrapper = params.queryWrapper();
        // 按客户手机号反查会员 ID
        if (StringUtils.isNotEmpty(params.getMemberMobile())) {
            List<String> memberIds =
                    memberService
                            .list(new LambdaQueryWrapper<Member>().like(Member::getMobile, params.getMemberMobile()))
                            .stream()
                            .map(Member::getId)
                            .collect(Collectors.toList());
            if (memberIds.isEmpty()) {
                return emptyRelationPage(page);
            }
            queryWrapper.in(DistributionCustomerRelation::getMemberId, memberIds);
        }
        // 按分销员手机号反查分销员 ID
        if (StringUtils.isNotEmpty(params.getDistributionMobile())) {
            List<String> distributorMemberIds = memberService
                    .list(new LambdaQueryWrapper<Member>().like(Member::getMobile, params.getDistributionMobile()))
                    .stream()
                    .map(Member::getId)
                    .collect(Collectors.toList());
            if (distributorMemberIds.isEmpty()) {
                return emptyRelationPage(page);
            }
            List<String> distributionIds = distributionMapper
                    .selectList(
                            new LambdaQueryWrapper<Distribution>().in(Distribution::getMemberId, distributorMemberIds))
                    .stream()
                    .map(Distribution::getId)
                    .collect(Collectors.toList());
            if (distributionIds.isEmpty()) {
                return emptyRelationPage(page);
            }
            queryWrapper.in(DistributionCustomerRelation::getDistributionId, distributionIds);
        }
        // 绑定时间范围
        Date bindTimeStart = params.getBindTimeStart();
        Date bindTimeEnd = params.getBindTimeEnd();
        if (bindTimeStart != null && bindTimeEnd != null) {
            queryWrapper.between(
                    DistributionCustomerRelation::getBindTime, bindTimeStart, DateUtil.endOfDate(bindTimeEnd));
        } else if (bindTimeStart != null) {
            queryWrapper.ge(DistributionCustomerRelation::getBindTime, bindTimeStart);
        } else if (bindTimeEnd != null) {
            queryWrapper.le(DistributionCustomerRelation::getBindTime, DateUtil.endOfDate(bindTimeEnd));
        }
        // 是否有效关系
        if (params.getRelationEffective() != null) {
            if (Boolean.TRUE.equals(params.getRelationEffective())) {
                queryWrapper.notIn(
                        DistributionCustomerRelation::getRelationStatus,
                        DistributionRelationStatusEnum.EXPIRED.name(),
                        DistributionRelationStatusEnum.UNBOUND.name());
            } else {
                queryWrapper.in(
                        DistributionCustomerRelation::getRelationStatus,
                        DistributionRelationStatusEnum.EXPIRED.name(),
                        DistributionRelationStatusEnum.UNBOUND.name());
            }
        }
        // 是否有到期时间
        if (params.getHasDeadline() != null) {
            if (Boolean.TRUE.equals(params.getHasDeadline())) {
                queryWrapper.isNotNull(DistributionCustomerRelation::getExpireAt);
            } else {
                queryWrapper.isNull(DistributionCustomerRelation::getExpireAt);
            }
        }
        IPage<DistributionCustomerRelation> relationPage =
                relationRepository.pageMatching(PageUtil.<DistributionCustomerRelation>initPage(page), queryWrapper);
        Page<DistributionCustomerRelationVO> result =
                new Page<>(relationPage.getCurrent(), relationPage.getSize(), relationPage.getTotal());
        result.setRecords(relationPage.getRecords().stream().map(this::toVO).toList());
        return result;
    }

    @Override
    public DistributionCustomerRelationDetailVO getRelationDetail(String id) {
        DistributionCustomerRelation relation = getById(id);
        if (relation == null) {
            throw new ServiceException(ResultCode.ERROR);
        }
        return toDetailVO(relation);
    }

    @Override
    public List<DistributionCustomerRelationLogVO> listRelationLogs(String relationId) {
        return DistributionCustomerRelationLogSupport.listRelationLogs(
                relationLogMapper, memberService, distributionMemberSupport, relationId);
    }

    @Override
    public IPage<DistributionCustomerRelationLogVO> logPage(
            DistributionCustomerRelationLogSearchParams params, PageVO page) {
        LambdaQueryWrapper<DistributionCustomerRelationLog> queryWrapper = new LambdaQueryWrapper<>();
        // 按客户昵称 / 手机号模糊反查会员 ID
        String memberName = params.getMemberName();
        String memberMobile = params.getMemberMobile();
        if (StringUtils.isNotEmpty(memberName) || StringUtils.isNotEmpty(memberMobile)) {
            LambdaQueryWrapper<Member> memberQuery = new LambdaQueryWrapper<Member>()
                    .like(StringUtils.isNotEmpty(memberName), Member::getNickName, memberName)
                    .like(StringUtils.isNotEmpty(memberMobile), Member::getMobile, memberMobile);
            List<String> memberIds =
                    memberService.list(memberQuery).stream().map(Member::getId).collect(Collectors.toList());
            if (memberIds.isEmpty()) {
                return emptyLogPage(page);
            }
            queryWrapper.in(DistributionCustomerRelationLog::getMemberId, memberIds);
        }
        if (StringUtils.isNotEmpty(params.getChangeType())) {
            queryWrapper.eq(DistributionCustomerRelationLog::getChangeType, params.getChangeType());
        }
        if (params.getStartDate() != null) {
            queryWrapper.ge(DistributionCustomerRelationLog::getCreateTime, params.getStartDate());
        }
        if (params.getEndDate() != null) {
            queryWrapper.le(DistributionCustomerRelationLog::getCreateTime, DateUtil.endOfDate(params.getEndDate()));
        }
        queryWrapper.orderByDesc(DistributionCustomerRelationLog::getCreateTime);
        IPage<DistributionCustomerRelationLog> logPage =
                relationLogMapper.selectPage(PageUtil.initPage(page), queryWrapper);
        Page<DistributionCustomerRelationLogVO> result =
                new Page<>(logPage.getCurrent(), logPage.getSize(), logPage.getTotal());
        result.setRecords(logPage.getRecords().stream()
                .map(log ->
                        DistributionCustomerRelationLogSupport.toLogVO(log, memberService, distributionMemberSupport))
                .toList());
        return result;
    }

    private Page<DistributionCustomerRelationLogVO> emptyLogPage(PageVO page) {
        Page<DistributionCustomerRelationLogVO> result = new Page<>(page.getPageNumber(), page.getPageSize(), 0);
        result.setRecords(List.of());
        return result;
    }

    @Override
    public DistributionBuyerCustomerPageVO pageBuyerCustomers(
            String distributionId, DistributionBuyerCustomerQueryDTO query) {
        return DistributionBuyerCustomerSupport.pageBuyerCustomers(customerRelationMapper, distributionId, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBuyerCustomerStarred(String distributionId, String relationId, Boolean starred) {
        DistributionBuyerCustomerSupport.updateBuyerCustomerStarred(this, distributionId, relationId, starred);
    }

    @Override
    public DistributionBuyerCustomerDetailVO getBuyerCustomerDetail(String distributionId, String relationId) {
        if (StringUtils.isBlank(distributionId) || StringUtils.isBlank(relationId)) {
            throw new ServiceException(ResultCode.ERROR);
        }
        DistributionCustomerRelation relation = getById(relationId);
        return DistributionBuyerCustomerSupport.getBuyerCustomerDetail(
                customerRelationMapper, memberService, relation, distributionId);
    }

    private Page<DistributionCustomerRelationVO> emptyRelationPage(PageVO page) {
        Page<DistributionCustomerRelationVO> result = new Page<>(page.getPageNumber(), page.getPageSize(), 0);
        result.setRecords(List.of());
        return result;
    }

    private DistributionCustomerRelationVO toVO(DistributionCustomerRelation relation) {
        DistributionCustomerRelationVO vo = new DistributionCustomerRelationVO();
        vo.setId(relation.getId());
        vo.setMemberId(relation.getMemberId());
        vo.setDistributionId(relation.getDistributionId());
        vo.setRelationStatus(relation.getRelationStatus());
        vo.setBindTime(relation.getBindTime());
        vo.setExpireAt(relation.getExpireAt());
        vo.setBindSource(relation.getBindSource());
        vo.setBindMode(relation.getBindMode());
        vo.setHasDeadline(relation.getExpireAt() != null);
        vo.setRelationEffective(isRelationEffective(relation));
        if (!Boolean.TRUE.equals(vo.getRelationEffective())) {
            fillInvalidInfo(vo, relation);
        }
        Member member = memberService.getById(relation.getMemberId());
        if (member != null) {
            vo.setMemberMobile(member.getMobile());
            vo.setMemberNickname(member.getNickName());
        }
        if (relation.getDistributionId() != null) {
            Distribution distribution = distributionMemberSupport.getById(relation.getDistributionId());
            if (distribution != null) {
                vo.setDistributionNickname(distribution.getMemberName());
                Member distributorMember = memberService.getById(distribution.getMemberId());
                if (distributorMember != null) {
                    vo.setDistributionMobile(distributorMember.getMobile());
                }
            }
        }
        return vo;
    }

    private DistributionCustomerRelationDetailVO toDetailVO(DistributionCustomerRelation relation) {
        DistributionCustomerRelationVO base = toVO(relation);
        DistributionCustomerRelationDetailVO detail = new DistributionCustomerRelationDetailVO();
        detail.setId(base.getId());
        detail.setMemberId(base.getMemberId());
        detail.setMemberMobile(base.getMemberMobile());
        detail.setMemberNickname(base.getMemberNickname());
        detail.setDistributionId(base.getDistributionId());
        detail.setDistributionMobile(base.getDistributionMobile());
        detail.setDistributionNickname(base.getDistributionNickname());
        detail.setRelationStatus(base.getRelationStatus());
        detail.setRelationEffective(base.getRelationEffective());
        detail.setInvalidTime(base.getInvalidTime());
        detail.setInvalidReason(base.getInvalidReason());
        detail.setHasDeadline(base.getHasDeadline());
        detail.setBindTime(base.getBindTime());
        detail.setExpireAt(base.getExpireAt());
        detail.setBindSource(base.getBindSource());
        detail.setBindMode(base.getBindMode());
        detail.setInviteCode(relation.getInviteCode());
        detail.setPermanentBindMode(relation.getPermanentBindMode());
        detail.setLastScanTime(relation.getLastScanTime());
        detail.setPermanentAt(relation.getPermanentAt());
        detail.setPendingPermanentDeadline(relation.getPendingPermanentDeadline());
        detail.setTriggerOrderSn(relation.getTriggerOrderSn());
        detail.setCreateTime(relation.getCreateTime());
        detail.setUpdateTime(relation.getUpdateTime());
        return detail;
    }

    private boolean isRelationEffective(DistributionCustomerRelation relation) {
        if (relation == null || relation.getRelationStatus() == null) {
            return false;
        }
        String status = relation.getRelationStatus();
        return !DistributionRelationStatusEnum.EXPIRED.name().equals(status)
                && !DistributionRelationStatusEnum.UNBOUND.name().equals(status);
    }

    private void fillInvalidInfo(DistributionCustomerRelationVO vo, DistributionCustomerRelation relation) {
        DistributionCustomerRelationLog log =
                relationLogRepository.findLatestInvalidLog(relation.getId()).orElse(null);
        if (log != null) {
            vo.setInvalidTime(log.getCreateTime());
            vo.setInvalidReason(DistributionCustomerRelationLogSupport.resolveInvalidReason(log));
            return;
        }
        vo.setInvalidTime(relation.getUpdateTime());
        vo.setInvalidReason(
                DistributionCustomerRelationLogSupport.resolveInvalidReasonByStatus(relation.getRelationStatus()));
    }
}
