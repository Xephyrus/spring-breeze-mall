package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberShareLog;
import cn.breeze.modules.member.entity.enums.ExperienceRuleEnum;
import cn.breeze.modules.member.entity.vo.MemberShareLogVO;
import cn.breeze.modules.member.mapper.MemberExperienceLogMapper;
import cn.breeze.modules.member.service.MemberExperienceService;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.member.service.MemberShareLogService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 会员分享记录业务层实现
 */
@Service
@RequiredArgsConstructor
public class MemberShareLogServiceImpl implements MemberShareLogService {

    private final MemberService memberService;
    private final MemberExperienceService memberExperienceService;
    private final MemberExperienceLogMapper memberExperienceLogMapper;

    private final cn.breeze.modules.member.repository.MemberShareLogRepository memberShareLogRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveShareAndGrantExperience(String memberId, String shareScene, String sharePage, String relatedId) {
        Member member = memberService.getById(memberId);
        if (member == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        // 优先使用业务主键作为经验值幂等bizId，避免同一业务重复发放
        String experienceBizId = Strings.isNotBlank(relatedId) ? relatedId : null;
        if (Strings.isNotBlank(experienceBizId)) {
            Long count = memberExperienceLogMapper.countByMemberRuleAndBiz(
                    memberId, ExperienceRuleEnum.SHARE.name(), experienceBizId);
            if (count != null && count > 0) {
                return;
            }
        }
        MemberShareLog shareLog = new MemberShareLog();
        shareLog.setMemberId(memberId);
        shareLog.setShareScene(shareScene);
        shareLog.setSharePage(sharePage);
        shareLog.setRelatedId(Strings.blankToDefault(relatedId, ""));
        memberShareLogRepository.insert(shareLog);
        if (Strings.isBlank(experienceBizId)) {
            experienceBizId = shareLog.getId();
        }

        // 基于分享记录发放经验值，确保可追溯与可审计
        memberExperienceService.grantExperience(memberId, ExperienceRuleEnum.SHARE, experienceBizId, "会员分享商城页面，赠送经验值");
    }

    @Override
    public IPage<MemberShareLogVO> getShareLogPage(String memberMobile, Date startTime, Date endTime, PageVO page) {
        // 会员手机号 → 会员 ID；查不到会员时传一个不可能命中的哨兵值，保证返回空结果
        String memberId = null;
        if (Strings.isNotBlank(memberMobile)) {
            Member member = memberService.findByMobile(memberMobile);
            memberId = member == null ? "__NOT_EXIST_MEMBER__" : member.getId();
        }
        return memberShareLogRepository.pageWithMember(PageUtil.initPage(page), memberId, startTime, endTime);
    }
}
