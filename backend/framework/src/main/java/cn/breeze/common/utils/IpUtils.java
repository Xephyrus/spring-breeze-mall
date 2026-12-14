package cn.breeze.common.utils;

import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import lombok.extern.slf4j.Slf4j;

/**
 * 客户端 / 本机 IP 工具。
 *
 * <p>本地用浏览器访问 {@code localhost} 时，{@code remoteAddr} 常为 {@code 127.0.0.1} /
 * {@code ::1}。操作日志希望看到本机局域网地址（如 {@code 192.168.1.5}），因此对回环地址
 * 回退到 {@link #getLocalIp()}。
 */
@Slf4j
public final class IpUtils {

    private static final AtomicReference<String> LOCAL_IP_CACHE = new AtomicReference<>();

    private IpUtils() {}

    /**
     * 本机优先局域网 IPv4（跳过回环 / 虚拟网卡优先顺序靠后）。结果会缓存。
     */
    public static String getLocalIp() {
        String cached = LOCAL_IP_CACHE.get();
        if (cached != null) {
            return cached;
        }
        String resolved = resolveLocalLanIp();
        LOCAL_IP_CACHE.compareAndSet(null, resolved);
        return LOCAL_IP_CACHE.get();
    }

    /**
     * 获取客户端 IP；若为回环地址则替换为本机局域网 IP（便于本地开发看日志）。
     */
    public static String getIpAddress(HttpServletRequest request) {
        String ip = firstHeader(
                request,
                "X-Forwarded-For",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        ip = firstForwardedIp(ip);
        if (isLoopback(ip)) {
            String local = getLocalIp();
            return local != null ? local : ip;
        }
        return ip;
    }

    /** 是否为 IPv4/IPv6 回环地址（含常见字面量与解析结果）。 */
    public static boolean isLoopback(String ip) {
        if (ip == null || ip.isBlank()) {
            return false;
        }
        String trimmed = ip.trim();
        if ("127.0.0.1".equals(trimmed)
                || "localhost".equalsIgnoreCase(trimmed)
                || "::1".equals(trimmed)
                || "0:0:0:0:0:0:0:1".equals(trimmed)
                || "https://example.com/user/juliet".equals(trimmed)) {
            return true;
        }
        try {
            return InetAddress.getByName(trimmed).isLoopbackAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }

    static String firstForwardedIp(String ip) {
        if (ip == null) {
            return null;
        }
        int comma = ip.indexOf(',');
        return comma > 0 ? ip.substring(0, comma).trim() : ip.trim();
    }

    private static String firstHeader(HttpServletRequest request, String... names) {
        for (String name : names) {
            String value = request.getHeader(name);
            if (value != null && !value.isEmpty() && !"unknown".equalsIgnoreCase(value)) {
                return value;
            }
        }
        return null;
    }

    private static String resolveLocalLanIp() {
        List<String> candidates = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) {
                return fallbackLocalHost();
            }
            for (NetworkInterface nif : Collections.list(interfaces)) {
                if (!nif.isUp() || nif.isLoopback() || nif.isVirtual()) {
                    continue;
                }
                String name = nif.getName() == null ? "" : nif.getName().toLowerCase();
                // 跳过常见虚拟/隧道网卡，优先物理 / WLAN
                if (name.startsWith("docker")
                        || name.startsWith("br-")
                        || name.startsWith("veth")
                        || name.contains("vmnet")
                        || name.contains("vbox")
                        || name.contains("hyper-v")
                        || name.startsWith("tun")
                        || name.startsWith("tap")) {
                    continue;
                }
                for (InetAddress addr : Collections.list(nif.getInetAddresses())) {
                    if (addr.isLoopbackAddress()
                            || addr.isLinkLocalAddress()
                            || addr.getHostAddress().contains(":")) {
                        continue;
                    }
                    String host = addr.getHostAddress();
                    if (addr.isSiteLocalAddress()) {
                        return host;
                    }
                    candidates.add(host);
                }
            }
        } catch (SocketException e) {
            log.warn("枚举网卡获取本机 IP 失败", e);
        }
        if (!candidates.isEmpty()) {
            return candidates.get(0);
        }
        return fallbackLocalHost();
    }

    private static String fallbackLocalHost() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            log.warn("获取本机 IP 失败", e);
            return "127.0.0.1";
        }
    }
}
