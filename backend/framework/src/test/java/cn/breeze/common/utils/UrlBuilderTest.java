package cn.breeze.common.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * 锁死原 xkcoding MapUtil 的 URL 编码语义：只编码 value，key 原样保留。
 */
class UrlBuilderTest {

    @Test
    void encodedQueryKeepsKeyAndPercentEncodesValue() {
        String url = UrlBuilder.fromBaseUrl("https://example.com/callback")
                .queryParam("redirect_uri", "https://example.com/a b*c~d/e?x=1&y=2")
                .queryParam("state[]", "a b")
                .queryParam("empty", null)
                .build(true);

        assertThat(url)
                .isEqualTo("https://example.com/callback"
                        + "?redirect_uri=https%3A%2F%2Fexample.com%2Fa%20b%2Ac%7Ed%2Fe%3Fx%3D1%26y%3D2"
                        + "&state[]=a%20b"
                        + "&empty=");
    }
}
