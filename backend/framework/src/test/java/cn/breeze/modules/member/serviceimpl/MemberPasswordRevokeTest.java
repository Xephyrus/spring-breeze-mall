package cn.breeze.modules.member.serviceimpl;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.security.support.LoginFailLimitSupport;
import cn.breeze.modules.member.mapper.MemberMapper;
import cn.breeze.modules.member.support.MemberAccountSupport;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 会员密码重置与修改后的会话吊销测试。
 *
 * <p>实现已经拆成两层，测试也分两层验证：</p>
 * <ul>
 *   <li>{@link MemberServiceImpl}：只负责把吊销动作委托给 {@link MemberAccountSupport}；</li>
 *   <li>{@link MemberAccountSupport}：真正清理 Redis 里买家端与商家端的 AccessToken / RefreshToken。</li>
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-11-11
 */
@ExtendWith(MockitoExtension.class)
class MemberPasswordRevokeTest {

    @Mock
    private Cache<Object> cache;

    @Mock
    private MemberMapper memberMapper;

    @Mock
    private LoginFailLimitSupport loginFailLimitSupport;

    @Mock
    private MemberAccountSupport memberAccounts;

    @InjectMocks
    private MemberServiceImpl memberService;

    @Test
    @DisplayName("MemberServiceImpl.revokeMemberTokens 委托给 MemberAccountSupport")
    void serviceDelegatesRevocationToSupport() {
        List<String> ids = Collections.singletonList("member_1001");

        memberService.revokeMemberTokens(ids);

        verify(memberAccounts).revokeMemberTokens(ids);
    }

    @Test
    @DisplayName("disableMemberLogout 同样走吊销逻辑")
    void disableMemberLogoutDelegatesRevocation() {
        List<String> ids = Collections.singletonList("member_1002");

        memberService.disableMemberLogout(ids);

        verify(memberAccounts).revokeMemberTokens(ids);
    }

    @Test
    @DisplayName("MemberAccountSupport 清理买家与商家两端的 AccessToken / RefreshToken")
    void supportClearsBothRoleTokens() {
        MemberAccountSupport support = new MemberAccountSupport(
                memberMapper,
                new cn.breeze.modules.member.repository.MemberRepository(memberMapper),
                cache,
                loginFailLimitSupport);
        List<String> ids = Collections.singletonList("member_1001");

        support.revokeMemberTokens(ids);

        verify(cache).vagueDel(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.MEMBER, "member_1001"));
        verify(cache).vagueDel(CachePrefix.REFRESH_TOKEN.getPrefix(UserEnums.MEMBER, "member_1001"));
        verify(cache).vagueDel(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.STORE, "member_1001"));
        verify(cache).vagueDel(CachePrefix.REFRESH_TOKEN.getPrefix(UserEnums.STORE, "member_1001"));
    }

    @Test
    @DisplayName("批量吊销时每个会员都清理一遍，且不重复清理")
    void supportClearsEveryMemberOnce() {
        MemberAccountSupport support = new MemberAccountSupport(
                memberMapper,
                new cn.breeze.modules.member.repository.MemberRepository(memberMapper),
                cache,
                loginFailLimitSupport);
        List<String> ids = Arrays.asList("m1", "m2");

        support.revokeMemberTokens(ids);

        verify(cache).vagueDel(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.MEMBER, "m1"));
        verify(cache).vagueDel(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.MEMBER, "m2"));
        verify(cache).vagueDel(CachePrefix.REFRESH_TOKEN.getPrefix(UserEnums.STORE, "m1"));
        verify(cache).vagueDel(CachePrefix.REFRESH_TOKEN.getPrefix(UserEnums.STORE, "m2"));
        // 每个会员 4 次清理（买家/商家 × Access/Refresh），两个会员共 8 次
        verify(cache, times(8)).vagueDel(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    @DisplayName("空列表与 null 不触发任何缓存操作")
    void supportIgnoresEmptyInput() {
        MemberAccountSupport support = new MemberAccountSupport(
                memberMapper,
                new cn.breeze.modules.member.repository.MemberRepository(memberMapper),
                cache,
                loginFailLimitSupport);

        support.revokeMemberTokens(Collections.emptyList());
        support.revokeMemberTokens(null);

        verifyNoInteractions(cache);
    }
}
