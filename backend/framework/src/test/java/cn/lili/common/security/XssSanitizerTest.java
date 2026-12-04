package cn.lili.common.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 富文本清洗策略的回归测试。
 *
 * <p>这组用例锁的是「XSS 只能被清洗一次，绝不能再解码一次」这条规则：
 * 历史上 {@code Goods#getIntro()} 等 getter 会在出库时 {@code HtmlUtil.unescape}，
 * 攻击者提交 {@code &#60;img src=x onerror=alert(1)&#62;} 就能在出库时还原成活标签。
 *
 * @author Bulishi
 */
class XssSanitizerTest {

    @Test
    @DisplayName("原始脚本标签与事件属性被移除")
    void removesScriptAndEventHandlers() {
        assertEquals("", XssSanitizer.sanitize("<script>alert(1)</script>"));
        assertEquals(
                "<img src=\"/a.png\" />",
                XssSanitizer.sanitize("<img src=\"/a.png\" onerror=\"alert(1)\" />"));
    }

    @Test
    @DisplayName("只清洗不解码：实体编码的标签保持为文本，不会变回标签")
    void encodedPayloadStaysTextAfterSanitize() {
        String sanitized = XssSanitizer.sanitize("&#60;img src=x onerror=alert(1)&#62;");

        assertFalse(sanitized.contains("<img"));
        assertFalse(sanitized.contains("<script"));
    }

    @Test
    @DisplayName("先解码再清洗：实体编码被还原后仍会被清洗掉危险属性")
    void decodeThenSanitizeNeutralisesPayload() {
        String cleaned = XssSanitizer.decodeThenSanitize("&#60;img src=x onerror=alert(1)&#62;");

        // 允许的 img 标签可以保留，但事件属性必须被剥掉——这才是「无脚本可执行」的判据
        assertFalse(cleaned.contains("onerror"));
        assertFalse(cleaned.contains("<script"));
        assertFalse(cleaned.toLowerCase().contains("javascript:"));

        // 脚本形式同样无效
        assertFalse(XssSanitizer.decodeThenSanitize("&#60;script&#62;alert(1)&#60;/script&#62;").contains("<script"));
    }

    @Test
    @DisplayName("清洗是幂等的，重复执行不会继续改变内容")
    void sanitizeIsIdempotent() {
        String[] samples = {
                "<p style=\"color:red\">hi</p>",
                "5 &lt; 3 &amp;&amp; 2 &gt; 1",
                "<img src=\"/a.png\" onerror=\"alert(1)\" />",
                "中文，全角标点与 emoji 😀",
        };
        for (String sample : samples) {
            String once = XssSanitizer.sanitize(sample);
            assertEquals(once, XssSanitizer.sanitize(once), "不幂等: " + sample);
        }
    }

    @Test
    @DisplayName("合法的排版标签与样式保留，中文不被转成实体")
    void keepsAllowedMarkupAndChinese() {
        String html = "<p style=\"color:red\">商品<strong>详情</strong></p>";
        assertEquals(html, XssSanitizer.sanitize(html));

        String chinese = "神秘的铂金会员，其数量寥寥无几";
        assertEquals(chinese, XssSanitizer.sanitize(chinese));
        assertFalse(XssSanitizer.sanitize(chinese).contains("&#"));
    }

    @Test
    @DisplayName("纯文本里的 < > & 会被转义成实体（前端渲染时再解码，显示仍正确）")
    void escapesPlainTextSpecialChars() {
        String sanitized = XssSanitizer.sanitize("5 < 3 && 2 > 1");

        assertFalse(sanitized.contains("< 3"));
        assertTrue(sanitized.contains("&lt;"));
    }

    @Test
    @DisplayName("null 原样返回，避免调用方引入 NPE")
    void nullSafe() {
        assertNull(XssSanitizer.sanitize(null));
        assertNull(XssSanitizer.decodeThenSanitize(null));
    }
}
