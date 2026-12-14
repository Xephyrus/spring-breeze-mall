package cn.breeze.common.security;

import cn.breeze.common.utils.Htmls;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;

/**
 * 富文本 HTML 的清洗策略（全局唯一）。
 *
 * <p>为什么单独抽出来：清洗策略原来藏在 {@code XssHttpServletRequestWrapper} 里，
 * 于是「入库时清洗」和「出库前需要按同一策略再清洗一次」两处逻辑容易走偏；
 * 现在策略只有一份，过滤器、实体 getter、装修 JSON 清洗都复用它。
 *
 * <p><b>与 XSS 的关系（重要）</b>：清洗是「先解码再清洗」才安全。
 * 如果先把内容转义存库、出库时再 {@code Htmls.unescape}，攻击者提交
 * {@code &#60;img src=x onerror=alert(1)&#62;} 就会在出库那一刻还原成活标签——
 * 这正是 {@link #decodeThenSanitize(String)} 要解决的顺序问题。
 *
 * @author Bulishi
 */
public final class XssSanitizer {

    /** 允许的标签（刻意不含 iframe，避免装修/富文本存库后形成存储型 XSS） */
    private static final String[] ALLOWED_TAGS = {
        "h1",
        "h2",
        "h3",
        "h4",
        "h5",
        "h6",
        "span",
        "strong",
        "img",
        "video",
        "source",
        "code",
        "blockquote",
        "p",
        "div",
        "ul",
        "ol",
        "li",
        "table",
        "thead",
        "caption",
        "tbody",
        "tr",
        "th",
        "td",
        "br",
        "a"
    };

    /** 需要转化（保留内容）的语义标签 */
    private static final String[] NEED_TRANSFORM_TAGS = {
        "article",
        "aside",
        "command",
        "datalist",
        "details",
        "figcaption",
        "figure",
        "footer",
        "header",
        "hgroup",
        "section",
        "summary"
    };

    /** 带有超链接/资源地址的标签 */
    private static final String[] LINK_TAGS = {"img", "video", "source", "a", "p"};

    /** 允许保留的属性 */
    private static final String[] ALLOWED_ATTRIBUTES = {"style", "src", "href", "target", "width", "height"};

    /** OWASP 清洗策略（不可变且线程安全，静态复用，避免每次调用重复构建） */
    private static final PolicyFactory POLICY = new HtmlPolicyBuilder()
            .allowStandardUrlProtocols()
            .allowElements(ALLOWED_TAGS)
            .allowElements((elementName, attributes) -> "div", NEED_TRANSFORM_TAGS)
            .allowAttributes(ALLOWED_ATTRIBUTES)
            .onElements(LINK_TAGS)
            .allowStyling()
            .toFactory();

    /**
     * 数字字符引用（如 &#xff0c; / &#65292;）。
     * <p>
     * OWASP 清洗器输出 HTML 时，会把不属于 ASCII 的字符序列化成数字实体 ——
     * 中文全角标点全部中招：写入「神秘的铂金会员，其数量寥寥无几」，
     * 库里存的却是「神秘的铂金会员&#xff0c;其数量寥寥无几」，列表/详情都会显示成实体。
     */
    private static final Pattern NUMERIC_ENTITY = Pattern.compile("&#(?:[xX]([0-9a-fA-F]{1,6})|([0-9]{1,7}));");

    private XssSanitizer() {}

    /**
     * 按白名单清洗 HTML：移除脚本/危险属性，保留排版标签与样式。
     *
     * @param value 原始内容，可为 null
     * @return 清洗后的内容；null 原样返回
     */
    public static String sanitize(String value) {
        if (value == null) {
            return null;
        }
        return restoreNonAsciiEntities(POLICY.sanitize(value));
    }

    /**
     * 先做一次实体解码，再按白名单清洗。
     *
     * <p>顺序不能反过来：只解码不清洗会把 {@code &#60;img onerror=...&#62;} 还原成可执行标签；
     * 只清洗不解码则会把本来想显示的文字（如 {@code 5 &lt; 3}）一直当实体存着。
     * 解码后立刻清洗，两种问题都不存在。
     *
     * <p>幂等：对清洗结果再调用一次，输出不变。
     *
     * @param value 可能含 HTML 实体的内容
     * @return 安全、可直接用于 v-html 的 HTML
     */
    public static String decodeThenSanitize(String value) {
        if (value == null) {
            return null;
        }
        return sanitize(Htmls.unescape(value));
    }

    /**
     * 纯文本字段（聊天消息、备注等）的整体转义：不保留任何标签。
     *
     * <p>为什么不复用 {@link #sanitize(String)}：HTML 清洗器会顺带把 {@code =} 转成
     * {@code &#61;}（对 HTML 正文无所谓，但对聊天/URL 这类纯文本会改坏内容）。
     * 这里只做实体转义，前端 v-html 渲染时浏览器解码一次，显示仍是原文。
     *
     * @param value 原始纯文本
     * @return 转义后的文本；null 原样返回
     */
    public static String escapePlainText(String value) {
        return value == null ? null : Htmls.escape(value);
    }

    /**
     * 把清洗结果里的「非 ASCII 数字实体」还原成原字符。
     * <p>
     * 安全性：HTML 危险字符（{@code < > & " '}）码位都小于 0x80，它们仍保持转义状态，
     * 因此该还原不会重新引入可执行标签；被还原的只有中文、全角标点、emoji 等文本字符。
     *
     * @param value 清洗后的字符串
     * @return 还原了非 ASCII 字符的字符串
     */
    private static String restoreNonAsciiEntities(String value) {
        if (value == null || value.indexOf("&#") < 0) {
            return value;
        }
        Matcher matcher = NUMERIC_ENTITY.matcher(value);
        StringBuilder sb = new StringBuilder(value.length());
        while (matcher.find()) {
            String hex = matcher.group(1);
            int codePoint;
            try {
                codePoint = hex != null ? Integer.parseInt(hex, 16) : Integer.parseInt(matcher.group(2));
            } catch (NumberFormatException e) {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group()));
                continue;
            }
            // ASCII 与代理区码点保持实体形态，避免还原出 < > & 或非法字符
            if (codePoint < 0x80 || (codePoint >= 0xD800 && codePoint <= 0xDFFF)) {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group()));
                continue;
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(new String(Character.toChars(codePoint))));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
