package cn.breeze.security;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.properties.IgnoredUrlsProperties;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.enums.SecurityEnum;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.security.token.SecretKeyUtil;
import cn.breeze.common.utils.ResponseUtil;
import cn.breeze.common.utils.Strings;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.util.PatternMatchUtils;

/**
 * 认证结果过滤器
 *
 * @author Chopper
 * @version v4.1
 * @since 2020/11/17 3:37 下午
 * @since
 */
@Slf4j
public class BuyerAuthenticationFilter extends BasicAuthenticationFilter {

    private static final org.springframework.util.AntPathMatcher PUBLIC_PATH_MATCHER =
            new org.springframework.util.AntPathMatcher();

    private final Cache<Object> cache;

    private final IgnoredUrlsProperties ignoredUrlsProperties;

    /**
     * 自定义构造器
     *
     * @param authenticationManager  认证管理器
     * @param cache                  缓存
     * @param ignoredUrlsProperties  忽略鉴权配置
     */
    public BuyerAuthenticationFilter(
            AuthenticationManager authenticationManager,
            Cache<Object> cache,
            IgnoredUrlsProperties ignoredUrlsProperties) {
        super(authenticationManager);
        this.cache = cache;
        this.ignoredUrlsProperties = ignoredUrlsProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        String requestUri = request.getRequestURI();
        // 礼包 GET 详情：游客可浏览；若带 Token 仍尝试注入，便于前端「已登录态」展示
        boolean couponPackagePublic = "GET".equals(request.getMethod())
                && PUBLIC_PATH_MATCHER.match(BuyerSecurityConfig.COUPON_PACKAGE_DETAIL_PATH, requestUri);
        boolean ignored = couponPackagePublic || isIgnoredUrl(requestUri);

        String jwt = request.getHeader(SecurityEnum.HEADER_TOKEN.getValue());
        if (Strings.isBlank(jwt)) {
            // 无 Token：白名单直接放行；非白名单交给 Security 的 authenticated() 拒绝
            chain.doFilter(request, response);
            return;
        }

        try {
            UsernamePasswordAuthenticationToken authentication = getAuthentication(jwt, response);
            if (authentication != null) {
                SecurityContextHolder.getContext().setAuthentication(authentication);
                chain.doFilter(request, response);
            } else if (ignored) {
                // 白名单上失效 Token 仍放行（不注入上下文），避免支付回调旁路被误伤
                chain.doFilter(request, response);
            } else if (!response.isCommitted()) {
                ResponseUtil.output(response, 403, ResponseUtil.resultMap(false, 403, "登录已失效，请重新登录"));
            }
        } catch (Exception e) {
            log.error("BuyerAuthenticationFilter-> member authentication exception:", e);
            if (!response.isCommitted()) {
                if (ignored) {
                    chain.doFilter(request, response);
                } else {
                    ResponseUtil.output(response, 403, ResponseUtil.resultMap(false, 403, "登录已失效，请重新登录"));
                }
            }
        }
    }

    private boolean isIgnoredUrl(String requestUri) {
        if (ignoredUrlsProperties == null || ignoredUrlsProperties.getUrls() == null) {
            return false;
        }
        for (String url : ignoredUrlsProperties.getUrls()) {
            if (PatternMatchUtils.simpleMatch(url, requestUri)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 解析用户
     *
     * @param jwt      token
     * @param response 响应
     * @return 认证信息
     */
    private UsernamePasswordAuthenticationToken getAuthentication(String jwt, HttpServletResponse response) {

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(SecretKeyUtil.generalKeyByDecoders())
                    .build()
                    .parseSignedClaims(jwt)
                    .getPayload();
            // 获取存储在claims中的用户信息
            String json = claims.get(SecurityEnum.USER_CONTEXT.getValue()).toString();
            AuthUser authUser = JsonUtil.parseObject(json, AuthUser.class);

            // 校验redis中是否有权限
            if (cache.hasKey(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.MEMBER, authUser.getId()) + jwt)) {
                // 构造返回信息
                List<GrantedAuthority> auths = new ArrayList<>();
                auths.add(
                        new SimpleGrantedAuthority("ROLE_" + authUser.getRole().name()));
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(authUser.getUsername(), null, auths);
                authentication.setDetails(authUser);
                return authentication;
            }
        } catch (ExpiredJwtException e) {
            log.debug("user token expired: {}", e.getMessage());
        } catch (JwtException e) {
            log.warn("user token invalid: {}", e.getMessage());
        } catch (Exception e) {
            log.error("user analysis exception:", e);
        }
        return null;
    }
}
