package cn.breeze.common.security;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * SecurityBean
 *
 * @author Chopper
 * @version v1.0
 * 2020-11-14 15:03
 */
@Configuration
public class SecurityBean {

    /**
     * 允许跨域的前端来源（逗号分隔，支持 Spring 的 origin pattern 写法，端口可写 [*]）。
     *
     * <p>为什么不再用 {@code *}：原来同时开了 {@code allowCredentials(true)} 和
     * {@code allowedOriginPatterns("*")}，等于任意站点都能带着 cookie 跨域请求本服务，
     * 生产环境是明确的 CSRF / 越权风险。现在改为白名单，默认只放行本机与内网开发地址，
     * 生产通过 {@code BREEZE_CORS_ALLOWED_ORIGINS} 或配置中心覆盖。</p>
     */
    @Value("${breeze.cors.allowed-origin-patterns:http://localhost:[*],http://127.0.0.1:[*],http://192.168.*:[*]}")
    private String allowedOriginPatterns;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * JWT 认证不依赖 Spring Security 默认内存用户，提供占位 Bean 避免自动生成随机密码。
     */
    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnMissingBean(UserDetailsService.class)
    public UserDetailsService userDetailsService() {
        return username -> {
            throw new UsernameNotFoundException(username);
        };
    }

    /**
     * 定义跨域配置
     *
     * @return bean
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        List<String> patterns = parsePatterns(allowedOriginPatterns);
        // 只有在来源被限制（不含 *）时才允许携带凭证；配 * 属于错误配置，这里直接拒绝启动前的危险组合
        boolean wildcard = patterns.stream().anyMatch(p -> p.trim().equals("*"));
        if (wildcard) {
            throw new IllegalStateException(
                    "breeze.cors.allowed-origin-patterns 不能为 *：与 allowCredentials 组合会让任意站点携带凭证访问，"
                            + "请配置具体来源（如 https://admin.example.com）");
        }
        config.setAllowCredentials(true);
        config.setAllowedOriginPatterns(patterns);
        config.addAllowedHeader(CorsConfiguration.ALL);
        config.addAllowedMethod(CorsConfiguration.ALL);
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    private static List<String> parsePatterns(String raw) {
        List<String> patterns = new ArrayList<>();
        if (raw == null) {
            return patterns;
        }
        Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .forEach(patterns::add);
        if (patterns.isEmpty()) {
            throw new IllegalStateException("breeze.cors.allowed-origin-patterns 不能为空");
        }
        return patterns;
    }
}
