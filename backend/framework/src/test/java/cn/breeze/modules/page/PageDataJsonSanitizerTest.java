package cn.breeze.modules.page;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.page.support.PageDataJsonSanitizer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 装修数据「按 JSON 结构清洗」的回归测试。
 *
 * <p>装修数据是「JSON 里套 HTML」：只能对字符串值逐个做「解码 + 清洗」，
 * 不能把整份 JSON 当 HTML 清洗（会把 JSON 标点转义成实体，进而逼出「出库再反转义」，
 * 而反转义正是 XSS 入口）。
 *
 * @author Bulishi
 */
class PageDataJsonSanitizerTest {

    @Test
    @DisplayName("富文本值保持为真正的 HTML（不是被转义的文本）")
    void keepsRichTextAsRealHtml() {
        String json = "{\"list\":[{\"type\":\"richText\",\"res\":{\"content\":\"<p>限时 <strong>5 折</strong></p>\"}}]}";

        String cleaned = PageDataJsonSanitizer.sanitize(json);

        assertEquals(json, cleaned);
        assertEquals(
                "<p>限时 <strong>5 折</strong></p>",
                JsonUtil.parseTree(cleaned)
                        .path("list")
                        .path(0)
                        .path("res")
                        .path("content")
                        .asString());
    }

    @Test
    @DisplayName("实体编码的恶意标签在清洗后不会还原成活标签")
    void neutralisesEncodedPayload() {
        String json = "{\"list\":[{\"title\":\"&#60;img src=x onerror=alert(1)&#62;\"}]}";

        String cleaned = PageDataJsonSanitizer.sanitize(json);
        String title =
                JsonUtil.parseTree(cleaned).path("list").path(0).path("title").asString();

        // 编码的 <img> 会被解码后按白名单清洗：标签可留，事件属性必须消失
        assertFalse(title.contains("onerror"));
        assertFalse(title.contains("<script"));
    }

    @Test
    @DisplayName("脚本标签被移除，但同层其它字段保留")
    void removesScriptButKeepsSiblingFields() {
        String json = "{\"a\":\"<script>alert(1)</script>\",\"b\":\"正常文案\"}";

        String cleaned = PageDataJsonSanitizer.sanitize(json);

        assertEquals("正常文案", JsonUtil.parseTree(cleaned).path("b").asString());
        assertFalse(JsonUtil.parseTree(cleaned).path("a").asString().contains("<script"));
    }

    @Test
    @DisplayName("结构、键顺序、数字与 null 处理保持既有约定")
    void keepsStructureAndDefaults() {
        String json = "{\"name\":\"首页\",\"version\":2,\"top\":12.5,\"list\":[1,2],\"deletedAt\":null}";

        String cleaned = PageDataJsonSanitizer.sanitize(json);

        // 键顺序不变；null 字段按既有约定省略（与 Hutool 一致）
        assertEquals("{\"name\":\"首页\",\"version\":2,\"top\":12.5,\"list\":[1,2]}", cleaned);
    }

    @Test
    @DisplayName("清洗幂等：保存两次不会继续变形")
    void idempotent() {
        String json = "{\"t\":\"5 &lt; 3\",\"img\":\"<img src=\\\"/a.png\\\" onerror=\\\"x\\\">\"}";

        String once = PageDataJsonSanitizer.sanitize(json);
        String twice = PageDataJsonSanitizer.sanitize(once);

        assertEquals(once, twice);
    }

    @Test
    @DisplayName("非法 JSON 抛出异常，由业务层转成「页面数据格式非法」")
    void rejectsInvalidJson() {
        assertThrows(RuntimeException.class, () -> PageDataJsonSanitizer.sanitize("{\"a\":1,}"));
    }

    @Test
    @DisplayName("空白输入原样返回")
    void blankInputPassesThrough() {
        assertEquals("", PageDataJsonSanitizer.sanitize(""));
        assertTrue(JsonUtil.isBlank(null));
    }

    @Test
    @DisplayName("普通文本与链接原样保留：= 不会被转义成实体（否则装修链接会被改坏）")
    void keepsPlainTextAndLinksUntouched() {
        String json = "{\"link\":\"/pages/goods?id=123&from=home\",\"title\":\"限时 5 折\",\"note\":\"a & b\"}";

        String cleaned = PageDataJsonSanitizer.sanitize(json);

        assertEquals(json, cleaned);
    }

    @Test
    @DisplayName("文本里的 < 会被转义（渲染仍显示为字符，不会变成标签）")
    void escapesLoneAngleBracketInText() {
        String json = "{\"note\":\"5 < 3\"}";

        String cleaned = PageDataJsonSanitizer.sanitize(json);
        String note = JsonUtil.parseTree(cleaned).path("note").asString();

        assertEquals("5 &lt; 3", note);
    }
}
