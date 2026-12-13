package cn.lili.modules.member.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import cn.lili.cache.Cache;
import cn.lili.modules.connect.entity.dto.ConnectAuthUser;
import cn.lili.modules.connect.support.ConnectBindingSupport;
import cn.lili.modules.member.entity.dos.Member;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 联合登录支持类单元测试
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
// Mockito/MyBatis-Plus 的泛型在运行时擦除，这里的 unchecked 告警无法在不改变语义前提下消除。
@SuppressWarnings("unchecked")
class MemberConnectSupportTest {

    private ConnectBindingSupport connectBindings;
    private Cache<Object> cache;
    private MemberConnectSupport connectSupport;

    /**
     * 按当前构造器注入联合登录绑定组件及其他模拟依赖。
     */
    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        connectBindings = mock(ConnectBindingSupport.class);
        cache = mock(Cache.class);
        connectSupport = new MemberConnectSupport(connectBindings, cache);
    }

    @Test
    @DisplayName("测试微信默认昵称带后缀自动注册")
    void testAutoRegisterWithDefaultWechatNickname() {
        ConnectAuthUser authUser = new ConnectAuthUser();
        authUser.setUsername("wx_openid_123456");
        authUser.setNickname("微信用户");
        authUser.setUuid("openid_12345678");

        AtomicBoolean handlerCalled = new AtomicBoolean(false);
        Member member = connectSupport.autoRegister(authUser, m -> handlerCalled.set(true));

        assertNotNull(member);
        assertTrue(handlerCalled.get());
        assertEquals("微信用户5678", member.getNickName());
    }

    @Test
    @DisplayName("测试微信OpenId后缀提取")
    void testOpenIdSuffix() {
        assertEquals("5678", connectSupport.openIdSuffix("12345678"));
        assertEquals("123", connectSupport.openIdSuffix("123"));
        assertNotNull(connectSupport.openIdSuffix(null));
    }
}
