package cn.breeze.modules.page.support;

import cn.breeze.common.security.XssSanitizer;
import cn.breeze.common.utils.Htmls;
import cn.breeze.common.utils.JsonUtil;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 装修数据（page_data）的结构化清洗。
 *
 * <p>为什么不能直接用 HTML 清洗器扫整份 JSON：JSON 是「文本里套着 HTML」，
 * 按 HTML 清洗会把 JSON 的标点当成正文转义（{@code =} 变 {@code &#61;}），
 * 既不必要，还会逼出「出库再反转义」这一步——而反转义正是 XSS 的入口。
 *
 * <p>规则（逐个字符串值）：
 * <ol>
 *   <li>先解码一次 HTML 实体（把 {@code &amp;lt;} / {@code &#60;} 还原成真实字符）</li>
 *   <li>解码后**含 {@code <}** 的才按 HTML 清洗（富文本、以及任何可能变成标签的文本）</li>
 *   <li>不含 {@code <} 的按普通文本原样保留——链接、id、标题里的 {@code =} 不会被转义</li>
 * </ol>
 * 这样既不会把恶意实体还原成可执行标签，也不会把正常链接改坏。
 *
 * <p>幂等：对清洗结果再跑一遍，输出不变。
 *
 * @author Bulishi
 */
public final class PageDataJsonSanitizer {

    private PageDataJsonSanitizer() {}

    /**
     * 按 JSON 结构清洗装修数据里的富文本值。
     *
     * @param json 装修数据 JSON 文本
     * @return 清洗后的 JSON 文本；入参为空白时原样返回
     * @throws RuntimeException 不是合法 JSON 时抛出（由调用方转成业务错误）
     */
    public static String sanitize(String json) {
        if (JsonUtil.isBlank(json)) {
            return json;
        }
        Object parsed = JsonUtil.parseUntyped(json);
        return JsonUtil.toJson(clean(parsed));
    }

    /**
     * 单个字符串值的处理：先解码，只有「可能构成标签」的内容才进 HTML 清洗器。
     *
     * @param text 原始值
     * @return 安全的值
     */
    static String cleanText(String text) {
        if (text == null) {
            return null;
        }
        String decoded = Htmls.unescape(text);
        if (decoded == null || decoded.indexOf('<') < 0) {
            return decoded;
        }
        return XssSanitizer.sanitize(decoded);
    }

    /**
     * 递归清洗：Map 只改 value，List 只改元素，字符串走 {@link #cleanText(String)}，其余原样。
     */
    private static Object clean(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> cleaned = new LinkedHashMap<>(map.size());
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                cleaned.put(String.valueOf(entry.getKey()), clean(entry.getValue()));
            }
            return cleaned;
        }
        if (value instanceof List<?> list) {
            List<Object> cleaned = new ArrayList<>(list.size());
            for (Object item : list) {
                cleaned.add(clean(item));
            }
            return cleaned;
        }
        if (value instanceof String text) {
            return cleanText(text);
        }
        return value;
    }
}
