package cn.breeze.common.utils;

import java.util.Arrays;
import java.util.Collection;

/**
 * 字符串工具：替代 Hutool 的 {@code CharSequenceUtil} / {@code StrUtil}。
 *
 * <p>只保留项目里实际用到的方法，全部基于 JDK 实现，避免为一个 {@code isBlank}
 * 引入整包第三方工具库。语义与原 Hutool 方法保持一致（null 安全、空白定义一致）。
 *
 * <p>不提供 {@code format}/{@code sub} 等方法：项目里已有 {@link StringUtils} 的同类实现，
 * 新代码请优先用 JDK（{@code String.valueOf}、{@code substring}）。
 *
 * @author Bulishi
 */
public final class Strings {

    private Strings() {}

    /**
     * 是否为空：{@code null} 或长度为 0。
     *
     * @param text 文本
     * @return 是否为空
     */
    public static boolean isEmpty(CharSequence text) {
        return text == null || text.length() == 0;
    }

    /**
     * 是否非空。
     *
     * @param text 文本
     * @return 是否非空
     */
    public static boolean isNotEmpty(CharSequence text) {
        return !isEmpty(text);
    }

    /**
     * 是否为空白：{@code null}、长度为 0，或全部是 {@link Character#isWhitespace(char)}。
     *
     * @param text 文本
     * @return 是否空白
     */
    public static boolean isBlank(CharSequence text) {
        if (text == null) {
            return true;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isWhitespace(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 是否非空白。
     *
     * @param text 文本
     * @return 是否非空白
     */
    public static boolean isNotBlank(CharSequence text) {
        return !isBlank(text);
    }

    /**
     * 是否全部为空白（含空参数列表）。
     *
     * @param texts 文本列表
     * @return 是否全部空白
     */
    public static boolean isAllBlank(CharSequence... texts) {
        if (texts == null || texts.length == 0) {
            return true;
        }
        return Arrays.stream(texts).allMatch(Strings::isBlank);
    }

    /**
     * 是否存在空白项。
     *
     * @param texts 文本列表
     * @return 是否存在空白
     */
    public static boolean hasBlank(CharSequence... texts) {
        if (texts == null || texts.length == 0) {
            return true;
        }
        return Arrays.stream(texts).anyMatch(Strings::isBlank);
    }

    /**
     * 空白时返回默认值。
     *
     * @param text         文本
     * @param defaultValue 默认值
     * @return 结果
     */
    public static String blankToDefault(CharSequence text, String defaultValue) {
        return isBlank(text) ? defaultValue : text.toString();
    }

    /**
     * null 转空串。
     *
     * @param text 文本
     * @return 结果
     */
    public static String nullToEmpty(CharSequence text) {
        return text == null ? "" : text.toString();
    }

    /**
     * null 安全相等比较。
     *
     * @param text1 文本1
     * @param text2 文本2
     * @return 是否相等
     */
    public static boolean equals(CharSequence text1, CharSequence text2) {
        if (text1 == text2) {
            return true;
        }
        if (text1 == null || text2 == null || text1.length() != text2.length()) {
            return false;
        }
        for (int i = 0; i < text1.length(); i++) {
            if (text1.charAt(i) != text2.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 与任意一个候选相等。
     *
     * @param text   文本
     * @param values 候选值
     * @return 是否相等
     */
    public static boolean equalsAny(CharSequence text, CharSequence... values) {
        if (values == null) {
            return false;
        }
        return Arrays.stream(values).anyMatch(value -> equals(text, value));
    }

    /**
     * 是否包含任意一个子串。
     *
     * @param text  文本
     * @param parts 子串
     * @return 是否包含
     */
    public static boolean containsAny(CharSequence text, CharSequence... parts) {
        if (isEmpty(text) || parts == null) {
            return false;
        }
        String source = text.toString();
        return Arrays.stream(parts).filter(Strings::isNotEmpty).anyMatch(part -> source.contains(part.toString()));
    }

    /**
     * 是否包含子串。
     *
     * @param text 文本
     * @param part 子串
     * @return 是否包含
     */
    public static boolean contains(CharSequence text, CharSequence part) {
        if (text == null || part == null) {
            return false;
        }
        return text.toString().contains(part.toString());
    }

    /**
     * 去除首尾空白；null 返回 null。
     *
     * @param text 文本
     * @return 结果
     */
    public static String trim(CharSequence text) {
        return text == null ? null : text.toString().trim();
    }

    /**
     * 去除首尾空白；null 返回空串。
     *
     * @param text 文本
     * @return 结果
     */
    public static String trimToEmpty(CharSequence text) {
        return text == null ? "" : text.toString().trim();
    }

    /**
     * 去除首尾空白；空白返回 null。
     *
     * @param text 文本
     * @return 结果
     */
    public static String trimToNull(CharSequence text) {
        String trimmed = trim(text);
        return isBlank(trimmed) ? null : trimmed;
    }

    /**
     * 去掉后缀（不匹配时原样返回）。
     *
     * @param text   文本
     * @param suffix 后缀
     * @return 结果
     */
    public static String removeSuffix(CharSequence text, CharSequence suffix) {
        if (isEmpty(text)) {
            return nullToEmpty(text);
        }
        String source = text.toString();
        if (isEmpty(suffix)) {
            return source;
        }
        String suffixText = suffix.toString();
        return source.endsWith(suffixText) ? source.substring(0, source.length() - suffixText.length()) : source;
    }

    /**
     * 没有前缀时补上前缀。
     *
     * @param text   文本
     * @param prefix 前缀
     * @return 结果
     */
    public static String addPrefixIfNot(CharSequence text, CharSequence prefix) {
        if (isEmpty(prefix)) {
            return nullToEmpty(text);
        }
        String source = nullToEmpty(text);
        String prefixText = prefix.toString();
        return source.startsWith(prefixText) ? source : prefixText + source;
    }

    /**
     * 按分隔符拼接，跳过 null 元素。
     *
     * @param separator 分隔符
     * @param parts     元素
     * @return 结果
     */
    public static String join(CharSequence separator, Object... parts) {
        if (parts == null || parts.length == 0) {
            return "";
        }
        return join(separator, Arrays.asList(parts));
    }

    /**
     * 按分隔符拼接集合，跳过 null 元素。
     *
     * @param separator 分隔符
     * @param parts     元素
     * @return 结果
     */
    public static String join(CharSequence separator, Collection<?> parts) {
        if (parts == null || parts.isEmpty()) {
            return "";
        }
        String sep = nullToEmpty(separator);
        StringBuilder builder = new StringBuilder();
        for (Object part : parts) {
            if (part == null) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(sep);
            }
            builder.append(part);
        }
        return builder.toString();
    }

    /**
     * 按分隔符切分并去除每项首尾空白，跳过空项。
     *
     * @param text      文本
     * @param separator 分隔符
     * @return 结果数组
     */
    public static java.util.List<String> splitTrim(CharSequence text, CharSequence separator) {
        if (isBlank(text)) {
            return java.util.Collections.emptyList();
        }
        String[] parts = text.toString().split(java.util.regex.Pattern.quote(nullToEmpty(separator)));
        return Arrays.stream(parts)
                .map(String::trim)
                .filter(part -> !part.isEmpty())
                .toList();
    }

    /**
     * 对象转字符串；null 返回 null（与原 Hutool {@code str} 一致）。
     *
     * @param value 值
     * @return 结果
     */
    public static String str(Object value) {
        return value == null ? null : value.toString();
    }
    /**
     * 没有后缀时补上后缀。
     *
     * @param text   文本
     * @param suffix 后缀
     * @return 结果
     */
    public static String addSuffixIfNot(CharSequence text, CharSequence suffix) {
        if (isEmpty(suffix)) {
            return nullToEmpty(text);
        }
        String source = nullToEmpty(text);
        String suffixText = suffix.toString();
        return source.endsWith(suffixText) ? source : source + suffixText;
    }

    /**
     * 忽略大小写判断是否包含子串。
     *
     * @param text 文本
     * @param part 子串
     * @return 是否包含
     */
    public static boolean containsIgnoreCase(CharSequence text, CharSequence part) {
        if (text == null || part == null) {
            return false;
        }
        return text.toString()
                .toLowerCase(java.util.Locale.ROOT)
                .contains(part.toString().toLowerCase(java.util.Locale.ROOT));
    }

    /**
     * 忽略大小写判断是否以某个后缀结尾。
     *
     * @param text   文本
     * @param suffix 后缀
     * @return 是否结尾
     */
    public static boolean endWithIgnoreCase(CharSequence text, CharSequence suffix) {
        if (text == null || suffix == null) {
            return false;
        }
        return text.toString()
                .toLowerCase(java.util.Locale.ROOT)
                .endsWith(suffix.toString().toLowerCase(java.util.Locale.ROOT));
    }

    /**
     * 用 {} 占位符格式化（按顺序替换，等价于 Hutool {@code format} 的常用子集）。
     *
     * @param template 模板
     * @param args     参数
     * @return 结果
     */
    public static String format(CharSequence template, Object... args) {
        if (template == null) {
            return null;
        }
        String text = template.toString();
        if (args == null || args.length == 0) {
            return text;
        }
        StringBuilder builder = new StringBuilder(text.length() + 16);
        int argIndex = 0;
        int cursor = 0;
        int placeholder = text.indexOf("{}", cursor);
        while (placeholder >= 0 && argIndex < args.length) {
            builder.append(text, cursor, placeholder);
            builder.append(args[argIndex] == null ? "null" : args[argIndex].toString());
            argIndex += 1;
            cursor = placeholder + 2;
            placeholder = text.indexOf("{}", cursor);
        }
        builder.append(text.substring(cursor));
        return builder.toString();
    }

    /**
     * 首字母小写。
     *
     * @param text 文本
     * @return 结果
     */
    public static String lowerFirst(CharSequence text) {
        if (isEmpty(text)) {
            return nullToEmpty(text);
        }
        String source = text.toString();
        return Character.toLowerCase(source.charAt(0)) + source.substring(1);
    }

    /**
     * 按分隔符切分为数组（保留空项，不去空白）。
     *
     * @param text      文本
     * @param separator 分隔符
     * @return 数组
     */
    public static String[] splitToArray(CharSequence text, CharSequence separator) {
        if (isEmpty(text)) {
            return new String[0];
        }
        String sep = nullToEmpty(separator);
        if (sep.isEmpty()) {
            return text.toString().split("");
        }
        return text.toString().split(java.util.regex.Pattern.quote(sep));
    }

    /**
     * 按单字符分隔符切分并去空白（跳过空项）。
     *
     * @param text      文本
     * @param separator 分隔符
     * @return 结果数组
     */
    public static java.util.List<String> splitTrim(CharSequence text, char separator) {
        return splitTrim(text, String.valueOf(separator));
    }

    /**
     * 单字符是否空白。
     *
     * @param ch 字符
     * @return 是否空白
     */
    public static boolean isBlank(char ch) {
        return Character.isWhitespace(ch);
    }

    /**
     * 单字符是否非空白。
     *
     * @param ch 字符
     * @return 是否非空白
     */
    public static boolean isNotBlank(char ch) {
        return !isBlank(ch);
    }
}
