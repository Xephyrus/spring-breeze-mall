package cn.breeze.common.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** build(true) 同时编码 key/value，避免特殊字符破坏查询串。 */
class UrlBuilderTest {

    @Test
    void encodedQueryEscapesKeyAndValue() {
        String url = UrlBuilder.fromBaseUrl("https://example.com/callback")
                .queryParam("redirect_uri", "https://example.com/a b*c~d/e?x=1&y=2")
                .queryParam("state[]", "a b")
                .queryParam("empty", null)
                .build(true);

        assertThat(url)
                .isEqualTo("https://example.com/callback"
                        + "?redirect_uri=https%3A%2F%2Fexample.com%2Fa%20b%2Ac%7Ed%2Fe%3Fx%3D1%26y%3D2"
                        + "&state%5B%5D=a%20b"
                        + "&empty=");
    }
}
