package cn.breeze.modules.member.support;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.security.support.LoginFailLimitSupport;
import cn.breeze.common.utils.UuidUtils;
import cn.breeze.modules.connect.support.ConnectBindingSupport;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.repository.MemberRepository;
import cn.breeze.modules.member.service.MemberService;
import java.util.Collections;
import java.util.Objects;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 客户账号安全、密码与注销业务支持类
 * 注销时通过独立绑定组件删除联合登录记录，不依赖完整联合登录服务。
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
@Component
public class MemberSecuritySupport {

    private final Cache<Object> cache;

    private final LoginFailLimitSupport loginFailLimitSupport;

    private final ConnectBindingSupport connectBindings;

    private final MemberRepository memberRepository;

    /**
     * 注入账号缓存、登录失败限制、联合登录绑定组件与会员数据访问。
     *
     * @param cache 账号相关缓存
     * @param loginFailLimitSupport 登录失败限制维护
     * @param connectBindings 联合登录绑定存储组件
     * @param memberRepository 会员数据访问（改密码/手机号）
     */
    public MemberSecuritySupport(
            Cache<Object> cache,
            LoginFailLimitSupport loginFailLimitSupport,
            ConnectBindingSupport connectBindings,
            MemberRepository memberRepository) {
        this.cache = cache;
        this.loginFailLimitSupport = loginFailLimitSupport;
        this.connectBindings = connectBindings;
        this.memberRepository = memberRepository;
    }

    /**
     * 修改密码
     *
     * @param memberService 客户服务实例
     * @param oldPassword   旧密码
     * @param newPassword   新密码
     * @return 修改后的客户对象
     */
    public Member modifyPass(MemberService memberService, String oldPassword, String newPassword) {
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        Member member = memberService.getById(tokenUser.getId());
        if (!new BCryptPasswordEncoder().matches(oldPassword, member.getPassword())) {
            throw new ServiceException(ResultCode.USER_OLD_PASSWORD_ERROR);
        }
        memberRepository.updatePassword(member.getId(), new BCryptPasswordEncoder().encode(newPassword));
        memberService.revokeMemberTokens(Collections.singletonList(member.getId()));
        return member;
    }

    /**
     * 校验当前登录用户是否处于默认初始化密码状态
     *
     * @param memberService 客户服务实例
     * @return 是否可初始化密码
     */
    public boolean canInitPass(MemberService memberService) {
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        Member member = memberService.getById(tokenUser.getId());
        return member != null && MemberService.DEFAULT_PASSWORD.equals(member.getPassword());
    }

    /**
     * 初始化客户密码
     *
     * @param memberService 客户服务实例
     * @param password      新密码
     */
    public void initPass(MemberService memberService, String password) {
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        Member member = memberService.getById(tokenUser.getId());
        if (member != null && MemberService.DEFAULT_PASSWORD.equals(member.getPassword())) {
            memberRepository.updatePassword(member.getId(), new BCryptPasswordEncoder().encode(password));
            memberService.revokeMemberTokens(Collections.singletonList(member.getId()));
            return;
        }
        throw new ServiceException(ResultCode.UNINITIALIZED_PASSWORD);
    }

    /**
     * 注销当前登录客户账号
     *
     * @param memberService 客户服务实例
     */
    public void cancellation(MemberService memberService) {
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        Member member = memberService.getById(tokenUser.getId());
        if (member != null) {
            if (connectBindings != null) {
                connectBindings.deleteByMemberId(member.getId());
            }
            confusionMember(memberService, member);
        }
    }

    /**
     * 混淆注销客户个人敏感信息
     *
     * @param memberService 客户服务实例
     * @param member        客户对象
     */
    public void confusionMember(MemberService memberService, Member member) {
        member.setUsername(UuidUtils.getUUID());
        member.setMobile(UuidUtils.getUUID() + member.getMobile());
        member.setNickName("用户已注销");
        member.setDisabled(false);
        memberService.updateById(member);
    }

    /**
     * 修改当前登录客户手机号
     *
     * @param memberService 客户服务实例
     * @param mobile        新手机号
     * @return 是否修改成功
     */
    public boolean changeMobile(MemberService memberService, String mobile) {
        AuthUser tokenUser = Objects.requireNonNull(UserContext.getCurrentUser());
        Member member = memberService.findByUsername(tokenUser.getUsername());
        if (member == null || !Objects.equals(tokenUser.getId(), member.getId())) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        return changeMobile(memberService, member.getId(), mobile);
    }

    /**
     * 修改指定客户手机号
     *
     * @param memberService 客户服务实例
     * @param memberId      客户ID
     * @param mobile        新手机号
     * @return 是否修改成功
     */
    public boolean changeMobile(MemberService memberService, String memberId, String mobile) {
        return memberRepository.updateMobile(memberId, mobile) > 0;
    }

    /**
     * 根据手机验证码凭据重置密码
     *
     * @param memberService 客户服务实例
     * @param uuid          验证凭证UUID
     * @param password      新密码
     * @return 是否重置成功
     */
    public boolean resetByMobile(MemberService memberService, String uuid, String password) {
        Object phoneObj = cache.get(CachePrefix.FIND_MOBILE + uuid);
        if (phoneObj == null) {
            throw new ServiceException(ResultCode.USER_PHONE_NOT_EXIST);
        }
        String phone = phoneObj.toString();
        Member member = memberService.findByMobile(phone);
        if (member == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        cache.remove(CachePrefix.FIND_MOBILE + uuid);
        boolean updated =
                memberRepository.updatePasswordByMobile(phone, new BCryptPasswordEncoder().encode(password)) > 0;
        if (updated) {
            memberService.revokeMemberTokens(Collections.singletonList(member.getId()));
            if (loginFailLimitSupport != null) {
                loginFailLimitSupport.clearLoginFail(UserEnums.MEMBER, member.getUsername());
            }
        }
        return updated;
    }
}
