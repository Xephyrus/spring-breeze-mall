package cn.breeze.common.security.context;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.enums.SecurityEnum;
import cn.breeze.common.security.token.SecretKeyUtil;
import cn.breeze.common.utils.SpringContextUtil;
import cn.breeze.common.utils.StringUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 用户上下文
 *
 * @author Chopper
 * @version v4.0
 * @since 2020/11/14 20:27
 */
public class UserContext {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserContext.class);

    /**
     * 根据request获取用户信息（已校验服务端会话有效性）
     *
     * @return 授权用户；未登录或会话已失效时返回 null
     */
    /**
     * 取当前请求的 Servlet 属性。
     *
     * <p>统一处理两件事：非 Web 上下文（异步/定时任务）返回 null；
     * `getRequestAttributes()` 不是 Servlet 实现时也不强转（避免 ClassCastException）。
     *
     * @return Servlet 请求属性，非 Web 上下文返回 null
     */
    private static ServletRequestAttributes currentRequestAttributes() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        return attributes instanceof ServletRequestAttributes servletAttributes ? servletAttributes : null;
    }

    public static AuthUser getCurrentUser() {
        // 1. 优先尝试从 Spring Security 上下文获取（已由 Filter 完成 Redis 会话强校验）
        if (SecurityContextHolder.getContext() != null) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getDetails() instanceof AuthUser authUser) {
                return authUser;
            }
        }
        // 2. 若未经过过滤器（如白名单免登录接口），从请求头解析并强制校验 Redis 存活态
        ServletRequestAttributes attributes = currentRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String accessToken = request.getHeader(SecurityEnum.HEADER_TOKEN.getValue());
            if (StringUtils.isNotEmpty(accessToken)) {
                return getAuthUserWithCache(accessToken);
            }
        }
        return null;
    }

    /**
     * 根据request获取用户信息
     *
     * @return 授权用户
     */
    public static String getUuid() {
        ServletRequestAttributes attributes = currentRequestAttributes();
        if (attributes != null) {
            return attributes.getRequest().getHeader(SecurityEnum.UUID.getValue());
        }
        return null;
    }

    /**
     * 根据jwt获取token重的用户信息
     *
     * @param cache       缓存
     * @param accessToken token
     * @return 授权用户
     */
    public static AuthUser getAuthUser(Cache<?> cache, String accessToken) {
        try {
            AuthUser authUser = getAuthUser(accessToken);
            assert authUser != null;

            if (!cache.hasKey(CachePrefix.ACCESS_TOKEN.getPrefix(authUser.getRole(), authUser.getId()) + accessToken)) {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
            return authUser;
        } catch (Exception e) {
            // 解析失败（签名不一致 / 过期 / 格式错误）时给出可定位的日志，避免上游只看到 NPE
            LOGGER.warn("JWT 解析失败：{} - {}", e.getClass().getSimpleName(), e.getMessage());
            return null;
        }
    }

    public static String getCurrentUserToken() {
        ServletRequestAttributes attributes = currentRequestAttributes();
        if (attributes != null) {
            return attributes.getRequest().getHeader(SecurityEnum.HEADER_TOKEN.getValue());
        }
        return null;
    }

    /**
     * 根据jwt获取token重的用户信息
     *
     * @param accessToken token
     * @return 授权用户
     */
    public static AuthUser getAuthUser(String accessToken) {
        try {
            // 获取token的信息
            Claims claims = Jwts.parser()
                    .verifyWith(SecretKeyUtil.generalKeyByDecoders())
                    .build()
                    .parseSignedClaims(accessToken)
                    .getPayload();
            // 获取存储在claims中的用户信息
            String json = claims.get(SecurityEnum.USER_CONTEXT.getValue()).toString();
            return JsonUtil.parseObject(json, AuthUser.class);
        } catch (Exception e) {
            // 解析失败（签名不一致 / 过期 / 格式错误）时给出可定位的日志，避免上游只看到 NPE
            LOGGER.warn("JWT 解析失败：{} - {}", e.getClass().getSimpleName(), e.getMessage());
            return null;
        }
    }

    /**
     * 根据访问令牌解析用户并校验 Redis 服务端会话存活态
     *
     * @param accessToken 访问令牌
     * @return 授权用户；若令牌非法、过期或在 Redis 中已被注销，则返回 null
     */
    private static AuthUser getAuthUserWithCache(String accessToken) {
        AuthUser authUser = getAuthUser(accessToken);
        if (authUser == null) {
            return null;
        }
        try {
            if (SpringContextUtil.getApplicationContext() != null) {
                Cache<?> cache = SpringContextUtil.getBean(Cache.class);
                if (cache != null) {
                    if (!cache.hasKey(
                            CachePrefix.ACCESS_TOKEN.getPrefix(authUser.getRole(), authUser.getId()) + accessToken)) {
                        return null;
                    }
                }
            }
        } catch (Exception ignored) {
            // 有意忽略：token 解析失败按"未登录"处理，由鉴权层返回 401
        }
        return authUser;
    }

    /**
     * 写入邀请人信息
     */
    public static void settingInviter(String memberId, Cache<Object> cache) {
        ServletRequestAttributes attributes = currentRequestAttributes();
        if (attributes != null) {
            // 邀请人id
            String inviterId = attributes.getRequest().getHeader(SecurityEnum.INVITER.getValue());
            if (StringUtils.isNotEmpty(inviterId)) {
                cache.put(CachePrefix.INVITER.getPrefix() + memberId, inviterId);
            }
        }
    }
}
