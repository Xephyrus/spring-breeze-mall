package cn.lili.event.impl;

import cn.lili.common.utils.Strings;
import cn.lili.event.MemberConnectLoginEvent;
import cn.lili.event.MemberLoginEvent;
import cn.lili.modules.connect.entity.dto.ConnectAuthUser;
import cn.lili.modules.connect.entity.enums.SourceEnum;
import cn.lili.modules.connect.service.ConnectService;
import cn.lili.modules.member.entity.dos.Member;
import cn.lili.modules.member.service.MemberService;
import cn.lili.modules.system.service.SettingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 客户自身业务
 * 客户登录，客户第三方登录
 *
 * @author Chopper
 * @version v1.0
 * 2022-01-11 11:08
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberExecute implements MemberLoginEvent, MemberConnectLoginEvent {
    private final MemberService memberService;
    private final ConnectService connectService;
    private final SettingService settingService;

    @Override
    public void memberLogin(Member member) {
        memberService.updateMemberLoginTime(member.getId());
    }

    @Override
    public void memberConnectLogin(Member member, ConnectAuthUser authUser) {
        // 保存UnionID
        if (Strings.isNotBlank(authUser.getToken().getUnionId())) {
            connectService.loginBindUser(
                    member.getId(),
                    authUser.getToken().getUnionId(),
                    authUser.getSource().name());
        }
        // 保存OpenID
        if (Strings.isNotBlank(authUser.getUuid())) {
            SourceEnum sourceEnum = SourceEnum.getSourceEnum(authUser.getSource(), authUser.getType());
            if (!Strings.equals(authUser.getUuid(), authUser.getToken().getUnionId())) {
                connectService.loginBindUser(member.getId(), authUser.getUuid(), sourceEnum.name());
            }
        }
        // 保存手机号，判断用户是否存手机号，如果不存在则保存手机号
        if (Strings.isNotBlank(authUser.getPhone()) && Strings.isBlank(member.getMobile())) {
            memberService.changeMobile(member.getId(), member.getMobile());
        }
    }
}
