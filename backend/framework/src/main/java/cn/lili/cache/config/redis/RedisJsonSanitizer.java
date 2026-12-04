package cn.lili.cache.config.redis;

/**
 * 缓存脏数据清洗（从原 {@code FastJsonRedisSerializer} 迁移过来的兼容逻辑）。
 *
 * <p>为什么还留着：历史缓存里出现过这几种「不是合法 JSON、但业务能跑」的值，
 * 换序列化器后如果不先洗一遍，读一条脏值就会抛异常。清洗是**兜底**，
 * 正常数据（我们自己序列化出去的）完全走不到这里。
 *
 * @author Bulishi
 */
final class RedisJsonSanitizer {

    /** 历史上容易出现嵌套未转义引号的字段 */
    private static final String[] RISKY_KEYS = {"specs", "intro", "mobileIntro", "small", "thumbnail"};

    private RedisJsonSanitizer() {
    }

    static String clean(String json) {
        if (json == null || json.isEmpty()) {
            return json;
        }
        String cleaned = normalizeEmptyTypedMaps(json);
        for (String key : RISKY_KEYS) {
            cleaned = sanitizeKey(cleaned, key);
        }
        // 历史脏数据里出现过反引号与数字后缀 L（如 0L、123L）
        cleaned = cleaned.replace("`", "");
        return cleaned.replaceAll(":\\s*(-?\\d+)L([,}\\s])", ":$1$2");
    }

    /** 把 {@code {"@type":"java.util.HashMap"}} 归一成 {@code {}}，避免空 Map 反序列化失败 */
    private static String normalizeEmptyTypedMaps(String json) {
        return json.replace("{\"@type\":\"java.util.HashMap\"}", "{}")
                .replace("{\"@class\":\"java.util.LinkedHashMap\"}", "{}")
                .replace("{\"@class\":\"java.util.HashMap\"}", "{}");
    }

    /** 修复某个 key 的字符串值里未转义的双引号 */
    private static String sanitizeKey(String text, String key) {
        String prefix = "\"" + key + "\":\"";
        int from = 0;
        while (true) {
            int keyIdx = text.indexOf(prefix, from);
            if (keyIdx == -1) {
                return text;
            }
            int valueStart = keyIdx + prefix.length();
            int endQuote = findEndQuote(text, valueStart);
            if (endQuote == -1) {
                from = valueStart;
                continue;
            }
            text = escapeSubstring(text, valueStart, endQuote);
            from = endQuote;
        }
    }

    /**
     * 找该字符串值的结束引号。
     *
     * <p>值本身是一段嵌套 JSON 时（历史 `specs`/`intro` 就是这种形态），
     * 不能用「引号后面是 , 或 }」来判断结束 —— 内层对象的右引号后面同样跟着 `}`。
     * 所以先按括号配对跳过整段嵌套结构，再取它后面的第一个引号。
     */
    private static int findEndQuote(String text, int start) {
        char first = text.charAt(start);
        if (first == '{' || first == '[') {
            int nestedEnd = findMatchingBracket(text, start);
            if (nestedEnd > 0) {
                int closing = text.indexOf('"', nestedEnd);
                if (closing > 0) {
                    return closing;
                }
            }
        }
        for (int i = start; i < text.length(); i++) {
            if (text.charAt(i) != '"') {
                continue;
            }
            boolean escaped = i > start && text.charAt(i - 1) == '\\';
            if (escaped) {
                continue;
            }
            int j = i + 1;
            while (j < text.length() && Character.isWhitespace(text.charAt(j))) {
                j++;
            }
            if (j < text.length() && (text.charAt(j) == ',' || text.charAt(j) == '}')) {
                return i;
            }
        }
        return -1;
    }

    /** 从 start 处的 { 或 [ 起，找到与之配对的右括号下标；找不到返回 -1 */
    private static int findMatchingBracket(String text, int start) {
        char open = text.charAt(start);
        char close = open == '{' ? '}' : ']';
        int depth = 0;
        for (int i = start; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == open) {
                depth++;
            } else if (ch == close) {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1;
    }
    /** 给区间内未转义的双引号补反斜杠 */
    private static String escapeSubstring(String text, int start, int endQuoteIndex) {
        String value = text.substring(start, endQuoteIndex).replace("`", "");
        StringBuilder sb = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '"' && (i == 0 || value.charAt(i - 1) != '\\')) {
                sb.append('\\');
            }
            sb.append(ch);
        }
        return text.substring(0, start) + sb + text.substring(endQuoteIndex);
    }
}
