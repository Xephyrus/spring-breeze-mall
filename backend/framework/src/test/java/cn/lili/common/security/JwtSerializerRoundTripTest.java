package cn.lili.common.security;

import cn.lili.common.security.enums.SecurityEnum;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 守住 JWT 的信封序列化链路。
 *
 * <p>背景：JJWT 需要一个 JSON 实现来写/读 JWT 的 header 与 payload，本项目用的是
 * {@code jjwt-gson}（换成它之前是 {@code jjwt-jackson}，会把 Jackson 2 拖回来）。
 * 如果哪天有人把这个依赖删掉或换错，编译不会报错、单元测试也可能照过，
 * 但真实登录会在这里炸 {@code UnsupportedJwtException} / {@code NoClassDefFoundError}。
 *
 * <p>本用例只验证「本项目实际用到的那三种 claim」能完整往返：
 * 一个 Gson 序列化后的字符串 claim、subject、expiration（与
 * {@code TokenUtil#createToken} 完全一致），不引入任何自定义对象。
 *
 * @author Bulbasaur
 * @since 2026-12-02
 */
class JwtSerializerRoundTripTest {

    private static final String SECRET = "spring-breeze-mall-jwt-serializer-round-trip-secret-key";

    private static SecretKey key() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void roundTripsStringClaimSubjectAndExpiration() {
        // 与 TokenUtil#createToken 一样的 claim 形态：值是一个 Gson 序列化出来的字符串
        String userContextJson = "{\"username\":\"admin\",\"role\":\"MANAGER\",\"id\":\"1\"}";
        Date expiration = new Date(System.currentTimeMillis() + 60_000);

        String token = Jwts.builder()
                .claim(SecurityEnum.USER_CONTEXT.getValue(), userContextJson)
                .subject("admin")
                .expiration(expiration)
                .signWith(key())
                .compact();

        assertThat(token).isNotBlank();
        // JWT 是三段式，信封必须被正确写入
        assertThat(token.split("\\.")).hasSize(3);

        Claims claims = Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(claims.getSubject()).isEqualTo("admin");
        assertThat(claims.get(SecurityEnum.USER_CONTEXT.getValue())).isEqualTo(userContextJson);
        // 往返后过期时间精确到秒，允许 1 秒误差
        assertThat(claims.getExpiration().getTime()).isBetween(expiration.getTime() - 1000, expiration.getTime());
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = Jwts.builder()
                .claim(SecurityEnum.USER_CONTEXT.getValue(), "{}")
                .subject("admin")
                .signWith(key())
                .compact();

        // 改掉最后一位签名，必须验签失败（防止「换了序列化实现后验签变空转」）
        char lastChar = token.charAt(token.length() - 1);
        String tampered = token.substring(0, token.length() - 1) + (lastChar == 'A' ? 'B' : 'A');

        assertThrows(JwtException.class, () ->
                Jwts.parser().verifyWith(key()).build().parseSignedClaims(tampered));
    }
}
