package cn.breeze.modules.page;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.breeze.common.utils.JsonUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 装修页 pageData 的 JSON 往返测试。
 *
 * <p>为什么单独锁这条：装修数据是整页组件树（几十 KB），保存时会经过
 * 「解析 → 敏感词过滤 → 重新序列化」再落库。如果序列化结果与前端提交的不一致，
 * 每保存一次页面就会漂移一点（字段消失、数字变形、中文变 U+XXXX 转义），
 * 而前端又是 `JSON.parse` 后按组件渲染，很难第一时间发现。
 *
 * <p>这里用一份从真实页面数据里裁剪出来的结构做基准：组件数组、嵌套 options、
 * 数字（整数/小数）、中文、emoji、富文本 HTML、字符串里的引号、以及 null 字段。
 * 断言的是「原样返回」——迁移前用 Hutool 跑同样的数据，输出也是原样。
 *
 * @author Bulishi
 */
public class PageDataJsonRoundTripTest {

    /** 取自真实 H5 首页装修数据的裁剪版：保留会踩坑的形态 */
    private static final String PAGE_DATA = "{\"name\":\"Black Friday\",\"title\":\"黑色星期五\","
            + "\"bgType\":\"color\",\"bgColor\":\"#F5F5F5\",\"bgImage\":\"\",\"bgFill\":\"stretch\","
            + "\"list\":[{\"type\":\"homeComb\",\"name\":\"头部组件\",\"icon\":\"Menu\",\"notAdd\":true,"
            + "\"options\":{\"searType\":\"full\",\"placeWords\":\"搜索商品名称\",\"hotWords\":[\"兰蔻小黑瓶\"],"
            + "\"hotInterval\":3,\"searchRadius\":30,\"showTabs\":true,"
            + "\"tabList\":[{\"title\":\"精选\",\"dataType\":\"category\",\"value\":\"\"}]}},"
            + "{\"type\":\"title\",\"name\":\"标题\",\"options\":{\"title\":\"限时 5 折 \\\"秒杀\\\" 🔥\","
            + "\"subtitle\":\"<p>仅限今日 &amp; 明日</p>\",\"align\":\"center\",\"fontSize\":28,"
            + "\"opacity\":0.85,\"top\":12.5,\"sort\":1699999999999}}],"
            + "\"pageId\":\"2125254162560884738\",\"version\":2}";

    @Test
    @DisplayName("装修数据往返后逐字节不变（组件树、数字、中文、emoji、转义引号）")
    void roundTripIsByteIdentical() {
        String once = JsonUtil.toJson(JsonUtil.parseUntyped(PAGE_DATA));

        assertEquals(PAGE_DATA, once);
    }

    @Test
    @DisplayName("再次往返仍不变（幂等，保存多次不会漂移）")
    void roundTripIsIdempotent() {
        String once = JsonUtil.toJson(JsonUtil.parseUntyped(PAGE_DATA));
        String twice = JsonUtil.toJson(JsonUtil.parseUntyped(once));

        assertEquals(once, twice);
    }

    @Test
    @DisplayName("嵌套组件数组与数字类型保持原样")
    void keepsStructureAndNumbers() {
        var root = JsonUtil.parseTree(PAGE_DATA);

        assertTrue(root.path("list").isArray());
        assertEquals(2, root.path("list").size());
        assertEquals("homeComb", root.path("list").path(0).path("type").asString());
        assertEquals(
                3, root.path("list").path(0).path("options").path("hotInterval").asInt());
        assertEquals(
                0.85, root.path("list").path(1).path("options").path("opacity").asDouble());
        assertEquals(12.5, root.path("list").path(1).path("options").path("top").asDouble());
        assertEquals(
                1699999999999L,
                root.path("list").path(1).path("options").path("sort").asLong());
        assertEquals("2125254162560884738", root.path("pageId").asString());
    }

    @Test
    @DisplayName("中文与 emoji 保持原字符，不被转成 Unicode 转义")
    void keepsUnicodeRaw() {
        String json = JsonUtil.toJson(JsonUtil.parseUntyped(PAGE_DATA));

        assertTrue(json.contains("黑色星期五"));
        assertTrue(json.contains("🔥"));
        assertFalse(json.contains("\\u"));
    }

    @Test
    @DisplayName("JSON null 字段在往返后消失（与迁移前 Hutool 的行为一致）")
    void dropsNullFields() {
        // 原样例带一个 null 字段，单独造出来验证「null 被省略」这一行为
        String withNull = PAGE_DATA.replace(",\"version\":2}", ",\"version\":2,\"deletedAt\":null}");
        assertTrue(withNull.contains("\"deletedAt\":null"));

        String json = JsonUtil.toJson(JsonUtil.parseUntyped(withNull));

        // Hutool 的 toString 会省略 null 字段，新管线保持一致；
        // 前端渲染按「字段不存在」处理，两者等价。
        assertFalse(json.contains("\"deletedAt\""));
    }
}
