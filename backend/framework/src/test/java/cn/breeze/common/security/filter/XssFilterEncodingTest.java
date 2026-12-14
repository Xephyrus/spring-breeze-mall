package cn.breeze.common.security.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

/**
 * XSS 过滤器「纯文本 / URL 不应被改写」的回归测试。
 *
 * <p>历史行为是「所有值都按 HTML 清洗」，于是：
 * <ul>
 *   <li>{@code https://x.com/a?b=1&c=2} 被改成 {@code b&#61;1&amp;c&#61;2}，链接失效；</li>
 *   <li>{@code a=1&b=2} 这类纯文本被改成实体，库里的值与用户输入不一致；</li>
 *   <li>实体编码的标签（{@code &#60;img ...&#62;}）反而被还原成真实标签。</li>
 * </ul>
 * 现在的规则：只有原始值里出现真实 {@code <} 才清洗；其余原样保留。
 *
 * @author Bulishi
 */
class XssFilterEncodingTest {

    private String param(String value) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("p", value);
        return new XssHttpServletRequestWrapper(request).getParameter("p");
    }

    private String jsonBody(String body) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContentType("application/json");
        request.setContent(body.getBytes(StandardCharsets.UTF_8));
        try (InputStream in = new XssHttpServletRequestWrapper(request).getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    @DisplayName("表单参数：URL 与纯文本原样保留")
    void formParamKeepsPlainTextAndUrls() {
        assertEquals("https://x.com/a?b=1&c=2", param("https://x.com/a?b=1&c=2"));
        assertEquals("满100减20，a=1&b=2", param("满100减20，a=1&b=2"));
        assertEquals("正常文案", param("正常文案"));
    }

    @Test
    @DisplayName("表单参数：实体编码的标签保持为文本，不会被还原成标签")
    void formParamKeepsEncodedPayloadAsText() {
        String encoded = "&#60;img src=x onerror=alert(1)&#62;";

        String result = param(encoded);

        assertEquals(encoded, result);
        assertFalse(result.contains("<img"));
    }

    @Test
    @DisplayName("表单参数：真实标签被按白名单清洗")
    void formParamSanitisesRealTags() {
        String result = param("<img src=\"/a.png\" onerror=\"alert(1)\">");

        assertFalse(result.contains("onerror"));
        assertTrue(result.contains("/a.png"));
        assertFalse(param("<script>alert(1)</script>").contains("<script"));
    }

    @Test
    @DisplayName("JSON body：URL、纯文本、实体编码都原样保留")
    void jsonBodyKeepsPlainValues() throws Exception {
        String body = "{\"url\":\"https://example.com/path?a=1&b=2\","
                + "\"note\":\"a=1&b=2\","
                + "\"payload\":\"&#60;img src=x onerror=alert(1)&#62;\"}";

        String result = jsonBody(body);

        // 值必须逐一保持不变（键顺序会被 JSON 序列化重排，不影响语义）
        var parsed = cn.breeze.common.utils.JsonUtil.parseTree(result);
        assertEquals("https://example.com/path?a=1&b=2", parsed.path("url").asString());
        assertEquals("a=1&b=2", parsed.path("note").asString());
        assertEquals(
                "&#60;img src=x onerror=alert(1)&#62;", parsed.path("payload").asString());
    }

    @Test
    @DisplayName("JSON body：嵌套结构与内嵌 JSON 字符串同样不被改坏")
    void jsonBodyKeepsNestedValues() throws Exception {
        String nestedUrl = "{\"nested\":{\"url\":\"https://a.com/x?id=1\"}}";
        assertEquals(
                "https://a.com/x?id=1",
                cn.breeze.common.utils.JsonUtil.parseTree(jsonBody(nestedUrl))
                        .path("nested")
                        .path("url")
                        .asString());

        // 叶子值是「JSON 里再放一段 JSON」（商品 specs 这种）
        String innerJson = "{\"specs\":\"{\\\"images\\\":[\\\"a.png\\\"]}\"}";
        assertEquals(
                "{\"images\":[\"a.png\"]}",
                cn.breeze.common.utils.JsonUtil.parseTree(jsonBody(innerJson))
                        .path("specs")
                        .asString());
    }

    @Test
    @DisplayName("JSON body：富文本按白名单清洗，脚本被移除")
    void jsonBodySanitisesRichText() throws Exception {
        String rich = jsonBody("{\"intro\":\"<p>hi <strong>there</strong></p>\"}");
        assertTrue(rich.contains("<p>hi <strong>there</strong></p>"));

        String script = jsonBody("{\"intro\":\"<p>ok</p><script>alert(1)</script>\"}");
        assertFalse(script.contains("<script"));
        assertTrue(script.contains("<p>ok</p>"));
    }

    @Test
    @DisplayName("JSON body：\\u003c 这类 Unicode 转义在解析后仍会被清洗（解析先解码，清洗在后）")
    void unicodeEscapedPayloadIsSanitised() throws Exception {
        // 原始报文里没有 <，只有 \u003c；Jackson 解析后才是真正的标签，所以清洗必须发生在解析之后
        String body = "{\"intro\":\"\\u003cimg src=x onerror=alert(1)\\u003e\"}";

        String result = jsonBody(body);
        String intro =
                cn.breeze.common.utils.JsonUtil.parseTree(result).path("intro").asString();

        assertFalse(intro.contains("onerror"));
        assertFalse(intro.contains("<script"));
    }

    @Test
    @DisplayName("JSON body：\\u003cscript\\u003e 不会被执行，脚本被移除")
    void unicodeEscapedScriptIsRemoved() throws Exception {
        String body = "{\"intro\":\"\\u003cscript\\u003ealert(1)\\u003c/script\\u003e\"}";

        String intro = cn.breeze.common.utils.JsonUtil.parseTree(jsonBody(body))
                .path("intro")
                .asString();

        assertFalse(intro.contains("<script"));
    }

    @Test
    @DisplayName("纯文本里的比较符号原样保留（a < b / i<10 / <3 不会被转义成 &lt;）")
    void plainTextWithLessThanSurvives() throws Exception {
        assertEquals("a < b", param("a < b"));
        assertEquals("i<10", param("i<10"));
        assertEquals("<3", param("<3"));
        assertEquals("5 < 3 && a=1", param("5 < 3 && a=1"));

        String json = jsonBody("{\"note\":\"a < b\"}");
        assertEquals(
                "a < b",
                cn.breeze.common.utils.JsonUtil.parseTree(json).path("note").asString());
    }

    @Test
    @DisplayName("像标签的片段仍然清洗（包括无结束符的 <script 与 <<script>）")
    void tagLikeSegmentsAreStillSanitised() {
        assertFalse(param("<script>alert(1)</script>").contains("<script"));
        assertFalse(param("<<script>alert(1)</script>").contains("<script"));
        assertFalse(param("<img src=x onerror=alert(1)>").contains("onerror"));
        assertTrue(param("<p>hi</p>").contains("<p>hi</p>"));
    }
}
