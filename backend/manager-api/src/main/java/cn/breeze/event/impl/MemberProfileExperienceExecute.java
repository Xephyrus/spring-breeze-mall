package cn.breeze.event.impl;

import cn.breeze.common.utils.Strings;
import cn.breeze.event.MemberInfoChangeEvent;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.enums.ExperienceRuleEnum;
import cn.breeze.modules.member.service.MemberExperienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberProfileExperienceExecute implements MemberInfoChangeEvent {

    private final MemberExperienceService memberExperienceService;

    @Override
    public void memberInfoChange(Member member) {
        if (member == null || Strings.isBlank(member.getId())) {
            return;
        }
        if (isProfileCompleted(member)) {
            memberExperienceService.grantExperience(
                    member.getId(), ExperienceRuleEnum.PROFILE, member.getId(), "完善个人信息，赠送经验值");
        }
    }

    private boolean isProfileCompleted(Member member) {
        if (Strings.isBlank(member.getNickName())) {
            return false;
        }
        if (member.getSex() == null) {
            return false;
        }
        return member.getBirthday() != null;
    }
}
