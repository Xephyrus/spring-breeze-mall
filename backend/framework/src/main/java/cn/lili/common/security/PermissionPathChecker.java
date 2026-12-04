package cn.lili.common.security;

import cn.lili.common.exception.ServiceException;
import cn.lili.common.enums.ResultCode;

import java.util.Locale;

/**
 * 权限匹配用的请求路径规整。
 *
 * <p>为什么需要：管理端/商家端的权限校验拿的是 {@code request.getRequestURI()}（原始、未解码的路径），
 * 而 Spring MVC 真正分发用的是容器规整并解码后的路径。两者不一致时会出现
 * 「权限匹配看到的是 A，实际执行的是 B」——典型利用是带 {@code %2e%2e}、{@code //}
 * 之类的变形路径，让权限规则匹配到一个宽松前缀（例如 {@code /manager/goods*}），
 * 实际却落到另一个接口上。
 *
 * <p>这里的策略是「只接受规整路径」：出现编码过的点/斜杠、反斜杠、{@code ..} 或连续斜杠一律拒绝。
 * 这些形态在本项目的接口里没有任何合法用途（路径变量都是雪花 id / 业务编号）。
 *
 * @author Bulishi
 */
public final class PermissionPathChecker {

    private PermissionPathChecker() {
    }

    /**
     * 校验并返回可用于权限匹配的路径。
     *
     * @param rawUri 原始请求路径
     * @return 可安全用于权限匹配的路径
     * @throws ServiceException 路径包含可疑变形时抛出（调用方按 403 处理）
     */
    public static String check(String rawUri) {
        if (rawUri == null || rawUri.isEmpty()) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        String lower = rawUri.toLowerCase(Locale.ROOT);
        if (lower.contains("%2e")      // 编码的点：%2e / %2E
                || lower.contains("%2f")   // 编码的斜杠
                || lower.contains("%5c")   // 编码的反斜杠
                || lower.contains("..")    // 目录穿越
                || rawUri.contains("//")   // 连续斜杠（部分容器会合并，权限匹配不会）
                || rawUri.indexOf('\\') >= 0) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        return rawUri;
    }
}
