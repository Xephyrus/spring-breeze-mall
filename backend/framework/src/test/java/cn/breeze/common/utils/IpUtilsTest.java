package cn.breeze.common.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IpUtilsTest {

    @Test
    void isLoopback_recognizesCommonLiterals() {
        assertTrue(IpUtils.isLoopback("127.0.0.1"));
        assertTrue(IpUtils.isLoopback("::1"));
        assertTrue(IpUtils.isLoopback("0:0:0:0:0:0:0:1"));
        assertTrue(IpUtils.isLoopback("localhost"));
        assertFalse(IpUtils.isLoopback("192.168.1.5"));
        assertFalse(IpUtils.isLoopback("10.0.0.1"));
        assertFalse(IpUtils.isLoopback(null));
    }

    @Test
    void firstForwardedIp_takesLeftmost() {
        assertEquals("203.0.113.10", IpUtils.firstForwardedIp("203.0.113.10, 10.0.0.1"));
        assertEquals("127.0.0.1", IpUtils.firstForwardedIp("127.0.0.1"));
    }

    @Test
    void getLocalIp_returnsNonNullIpv4OrLoopbackFallback() {
        String ip = IpUtils.getLocalIp();
        assertNotNull(ip);
        assertFalse(ip.isBlank());
        // 有局域网时不应仍是回环；无网环境允许回环兜底
        if (!IpUtils.isLoopback(ip)) {
            assertTrue(ip.chars().filter(ch -> ch == '.').count() == 3);
        }
    }
}
