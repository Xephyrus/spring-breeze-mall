package cn.breeze.common.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * HTML 实体工具：替代 Hutool 的 {@code HtmlUtil}。
 *
 * <p>覆盖两类场景：输出时的转义（只转义 5 个危险字符），以及入参/回调数据的实体反转义
 * （命名实体 + 十进制/十六进制数字实体）。**不是完整的 HTML5 实体表**，
 * 常用的拉丁字符与标点已覆盖；遇到未知命名实体时保留原样，不静默丢字符。
 *
 * @author Bulishi
 */
public final class Htmls {

    /** 转义/反转义使用的命名实体表（常见子集） */
    private static final Map<String, String> ENTITIES = new HashMap<>();

    static {
        ENTITIES.put("amp", "&");
        ENTITIES.put("lt", "<");
        ENTITIES.put("gt", ">");
        ENTITIES.put("quot", "\"");
        ENTITIES.put("apos", "'");
        ENTITIES.put("nbsp", "\u00A0");
        ENTITIES.put("copy", "\u00A9");
        ENTITIES.put("reg", "\u00AE");
        ENTITIES.put("trade", "\u2122");
        ENTITIES.put("hellip", "\u2026");
        ENTITIES.put("mdash", "\u2014");
        ENTITIES.put("ndash", "\u2013");
        ENTITIES.put("lsquo", "\u2018");
        ENTITIES.put("rsquo", "\u2019");
        ENTITIES.put("ldquo", "\u201C");
        ENTITIES.put("rdquo", "\u201D");
        ENTITIES.put("laquo", "\u00AB");
        ENTITIES.put("raquo", "\u00BB");
        ENTITIES.put("middot", "\u00B7");
        ENTITIES.put("bull", "\u2022");
        ENTITIES.put("times", "\u00D7");
        ENTITIES.put("divide", "\u00F7");
        ENTITIES.put("plusmn", "\u00B1");
        ENTITIES.put("deg", "\u00B0");
        ENTITIES.put("yen", "\u00A5");
        ENTITIES.put("euro", "\u20AC");
        ENTITIES.put("pound", "\u00A3");
        ENTITIES.put("cent", "\u00A2");
        ENTITIES.put("sect", "\u00A7");
        ENTITIES.put("para", "\u00B6");
        ENTITIES.put("ensp", "\u2002");
        ENTITIES.put("emsp", "\u2003");
    }

    private Htmls() {}

    /**
     * HTML 转义（{@code & < > " '}）。
     *
     * @param text 文本
     * @return 结果
     */
    public static String escape(CharSequence text) {
        if (text == null) {
            return null;
        }
        String source = text.toString();
        StringBuilder builder = new StringBuilder(source.length() + 16);
        for (int i = 0; i < source.length(); i++) {
            char ch = source.charAt(i);
            switch (ch) {
                case '&' -> builder.append("&amp;");
                case '<' -> builder.append("&lt;");
                case '>' -> builder.append("&gt;");
                case '"' -> builder.append("&quot;");
                case '\'' -> builder.append("&#39;");
                default -> builder.append(ch);
            }
        }
        return builder.toString();
    }

    /**
     * HTML 实体反转义：支持命名实体（常见子集）与数字实体，未知实体保持原样。
     *
     * @param text 文本
     * @return 结果
     */
    public static String unescape(CharSequence text) {
        if (text == null) {
            return null;
        }
        String source = text.toString();
        int amp = source.indexOf('&');
        if (amp < 0) {
            return source;
        }
        StringBuilder builder = new StringBuilder(source.length());
        builder.append(source, 0, amp);
        int cursor = amp;
        while (cursor < source.length()) {
            int start = source.indexOf('&', cursor);
            if (start < 0) {
                builder.append(source, cursor, source.length());
                break;
            }
            builder.append(source, cursor, start);
            int end = source.indexOf(';', start + 1);
            if (end < 0) {
                builder.append(source, start, source.length());
                break;
            }
            String body = source.substring(start + 1, end);
            String decoded = decodeEntity(body);
            if (decoded == null) {
                builder.append('&').append(body).append(';');
            } else {
                builder.append(decoded);
            }
            cursor = end + 1;
        }
        return builder.toString();
    }

    private static String decodeEntity(String body) {
        if (body.isEmpty()) {
            return null;
        }
        if (body.charAt(0) == '#') {
            try {
                int codePoint = body.length() > 1 && (body.charAt(1) == 'x' || body.charAt(1) == 'X')
                        ? Integer.parseInt(body.substring(2), 16)
                        : Integer.parseInt(body.substring(1));
                return new String(Character.toChars(codePoint));
            } catch (RuntimeException e) {
                return null;
            }
        }
        return ENTITIES.get(body);
    }
}
