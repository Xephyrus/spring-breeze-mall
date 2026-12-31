package cn.breeze.common.utils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Setter;

/**
 * 构造 URL（原 JustAuth / xkcoding 风格，已去掉对 simple-http MapUtil 的依赖）。
 */
@Setter
public class UrlBuilder {

    private final Map<String, String> params = new LinkedHashMap<>(7);
    private String baseUrl;

    private UrlBuilder() {}

    public static UrlBuilder fromBaseUrl(String baseUrl) {
        UrlBuilder builder = new UrlBuilder();
        builder.setBaseUrl(baseUrl);
        return builder;
    }

    public Map<String, String> getReadOnlyParams() {
        return Collections.unmodifiableMap(params);
    }

    public UrlBuilder queryParam(String key, Object value) {
        if (StringUtils.isEmpty(key)) {
            throw new RuntimeException("参数名不能为空");
        }
        this.params.put(key, value != null ? value.toString() : null);
        return this;
    }

    public UrlBuilder pathAppend(String value) {
        if (StringUtils.isEmpty(value)) {
            throw new RuntimeException("参数不能为空");
        }
        this.setBaseUrl(this.baseUrl += value);
        return this;
    }

    public String build() {
        return this.build(false);
    }

    public String build(boolean encode) {
        if (this.params.isEmpty()) {
            return this.baseUrl;
        }
        String base = StringUtils.appendIfNotContain(this.baseUrl, "?", "&");
        return base + toQueryString(this.params, encode);
    }

    private static String toQueryString(Map<String, String> params, boolean encode) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (!first) {
                sb.append('&');
            }
            first = false;
            String key = entry.getKey();
            String value = entry.getValue() == null ? "" : entry.getValue();
            if (encode) {
                value = encodeValue(value);
            }
            sb.append(key).append('=').append(value);
        }
        return sb.toString();
    }

    /**
     * 对齐 xkcoding {@code UrlUtil.urlEncode}：仅编码 value，空格为 {@code %20}，
     * 并保留其对 {@code *}、{@code ~}、{@code /} 的额外转义。
     */
    private static String encodeValue(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8)
                .replace("+", "%20")
                .replace("*", "%2A")
                .replace("~", "%7E")
                .replace("/", "%2F");
    }
}
