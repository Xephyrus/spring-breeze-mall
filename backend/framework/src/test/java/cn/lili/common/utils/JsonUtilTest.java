package cn.lili.common.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JSON 输出/解析的兼容性测试。
 *
 * <p>这些断言是**迁移前用 fastjson2 实测出来的真实输出**（见提交说明），锁死的原因：
 * 这些 JSON 会落库、进 MQ、参与哈希，格式一变就会出现「代码不报错但数据对不上」。
 * 任何人调整 {@link JsonUtil} 的 mapper 配置，必须同步审视这里。
 *
 * @author Bulishi
 */
public class JsonUtilTest {

    /** 覆盖 null、空串、日期、精度等边界 */
    static class Probe {
        public String name = "张三";
        public String empty = null;
        public String blank = "";
        public Integer number = 42;
        public BigDecimal money = new BigDecimal("12.30");
        public Long bigLong = 9007199254740993L;
        public Date legacyDate = new Date(1700000000000L);
        public LocalDateTime localDateTime = LocalDateTime.of(2026, 12, 4, 19, 30, 15);
        public LocalDate localDate = LocalDate.of(2026, 12, 4);
        public boolean flag = true;
        public static String STATIC_FIELD = "静态字段";
    }

    /** 迁移前 fastjson2 的实际输出（字段字母序、省略 null、日期空格分隔） */
    private static final String GOLDEN_PROBE =
            "{\"bigLong\":9007199254740993,\"blank\":\"\",\"flag\":true,"
                    + "\"legacyDate\":\"2023-11-15 06:13:20\",\"localDate\":\"2026-12-04\","
                    + "\"localDateTime\":\"2026-12-04 19:30:15\",\"money\":12.30,"
                    + "\"name\":\"张三\",\"number\":42}";

    @Test
    @DisplayName("序列化：与 fastjson2 的输出逐字符一致（字段序/null/日期/精度）")
    void toJsonMatchesLegacyFastjsonOutput() {
        assertEquals(GOLDEN_PROBE, JsonUtil.toJson(new Probe()));
    }

    @Test
    @DisplayName("静态字段不参与序列化（fastjson2 与 Jackson 一致）")
    void staticFieldsAreIgnored() {
        assertFalse(JsonUtil.toJson(new Probe()).contains("静态字段"));
    }

    @Test
    @DisplayName("Map：保持插入顺序且省略 null 值")
    void mapKeepsInsertionOrderAndDropsNulls() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("z", 1);
        map.put("a", 2);
        map.put("m", null);

        assertEquals("{\"z\":1,\"a\":2}", JsonUtil.toJson(map));
    }

    @Test
    @DisplayName("规范 JSON：键按字母排序，用于哈希/签名")
    void canonicalJsonSortsKeys() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("z", 1);
        map.put("a", 2);

        assertEquals("{\"a\":2,\"z\":1}", JsonUtil.toCanonicalJson(map));
        // 同一份数据多次序列化结果必须稳定
        assertEquals(JsonUtil.toCanonicalJson(map), JsonUtil.toCanonicalJson(map));
    }

    @Test
    @DisplayName("解析：忽略未知字段，不抛异常（fastjson2 的行为）")
    void parseIgnoresUnknownFields() {
        Probe parsed = JsonUtil.parseObject("{\"name\":\"李四\",\"unknownField\":1}", Probe.class);

        assertNotNull(parsed);
        assertEquals("李四", parsed.name);
        assertEquals(42, parsed.number);
    }

    @Test
    @DisplayName("解析：空串与 null 字面量返回 null，不抛异常")
    void parseBlankReturnsNull() {
        assertNull(JsonUtil.parseObject("", Probe.class));
        assertNull(JsonUtil.parseObject("   ", Probe.class));
        assertNull(JsonUtil.parseObject("null", Probe.class));
        assertTrue(JsonUtil.parseArray("", Probe.class).isEmpty());
        assertNull(JsonUtil.parseTree(""));
    }

    @Test
    @DisplayName("日期双向：Date 与 LocalDateTime 写出后能原样读回")
    void dateRoundTrip() {
        Probe source = new Probe();
        Probe parsed = JsonUtil.parseObject(JsonUtil.toJson(source), Probe.class);

        assertEquals(source.legacyDate, parsed.legacyDate);
        assertEquals(source.localDateTime, parsed.localDateTime);
        assertEquals(source.localDate, parsed.localDate);
    }

    @Test
    @DisplayName("日期解析：兼容历史数据里的毫秒时间戳与 ISO 字符串")
    void dateParsingAcceptsLegacyFormats() {
        Probe fromEpoch = JsonUtil.parseObject("{\"legacyDate\":1700000000000}", Probe.class);
        assertEquals(new Date(1700000000000L), fromEpoch.legacyDate);

        Probe fromIso = JsonUtil.parseObject("{\"localDateTime\":\"2026-12-04T19:30:15\"}", Probe.class);
        assertEquals(LocalDateTime.of(2026, 12, 4, 19, 30, 15), fromIso.localDateTime);

        Probe fromPattern = JsonUtil.parseObject("{\"localDateTime\":\"2026-12-04 19:30:15\"}", Probe.class);
        assertEquals(LocalDateTime.of(2026, 12, 4, 19, 30, 15), fromPattern.localDateTime);
    }

    @Test
    @DisplayName("集合与泛型：parseArray / parseMap / parseMapList")
    void collectionsAndGenerics() {
        List<Integer> numbers = JsonUtil.parseArray("[1,2,3]", Integer.class);
        assertEquals(Arrays.asList(1, 2, 3), numbers);

        Map<String, Object> map = JsonUtil.parseMap("{\"a\":1,\"b\":\"x\"}");
        assertEquals(1, map.get("a"));
        assertEquals("x", map.get("b"));

        List<Map<String, Object>> list = JsonUtil.parseMapList("[{\"id\":1},{\"id\":2}]");
        assertEquals(2, list.size());
        assertEquals(1, list.get(0).get("id"));
    }

    @Test
    @DisplayName("JsonNode：按 key 取值，缺失时给安全默认值")
    void parseTreeAllowsSafeNavigation() {
        JsonNode node = JsonUtil.parseTree("{\"name\":\"张三\",\"nested\":{\"n\":2}}");

        assertNotNull(node);
        assertEquals("张三", node.path("name").asString());
        assertEquals(2, node.path("nested").path("n").asInt());
        assertEquals("", node.path("missing").asString());
        assertTrue(node.path("missing").isMissingNode());
    }

    @Test
    @DisplayName("isValid：能识别合法/非法 JSON，不抛异常")
    void isValidDetectsMalformedJson() {
        assertTrue(JsonUtil.isValid("{\"a\":1}"));
        assertTrue(JsonUtil.isValid("[1,2]"));
        assertFalse(JsonUtil.isValid("{'a':1}"));          // 单引号：业务解析保持严格
        assertFalse(JsonUtil.isValid("{\"a\":1,}"));        // 尾逗号
        assertFalse(JsonUtil.isValid(""));
        assertFalse(JsonUtil.isValid("not json"));
    }
    // ------------------------------------------------------------------
    // 以下断言对齐原 Hutool `JSONObject.getStr/getInt/getBool` 的实测行为：
    //   缺失 → null；数字/布尔 → 文本；嵌套对象 → JSON 文本；文本 "7" → 7
    // ------------------------------------------------------------------

    @Test
    @DisplayName("getText：缺失给 null，数字/布尔转文本，嵌套对象转 JSON 文本")
    void getTextMatchesHutoolSemantics() {
        var node = JsonUtil.parseTree("{\"num\":5,\"b\":true,\"nested\":{\"k\":1},\"empty\":null,\"blank\":\"\"}");

        assertNull(JsonUtil.getText(node, "missing"));
        assertNull(JsonUtil.getText(node, "empty"));
        assertEquals("", JsonUtil.getText(node, "blank"));
        assertEquals("5", JsonUtil.getText(node, "num"));
        assertEquals("true", JsonUtil.getText(node, "b"));
        assertEquals("{\"k\":1}", JsonUtil.getText(node, "nested"));
        assertNull(JsonUtil.getText(null, "any"));
    }

    @Test
    @DisplayName("getInt：文本 \"7\" 也能读成 7，读不出给 null")
    void getIntMatchesHutoolSemantics() {
        var node = JsonUtil.parseTree("{\"n\":3,\"s\":\"7\",\"bad\":\"x\",\"empty\":null}");

        assertEquals(3, JsonUtil.getInt(node, "n"));
        assertEquals(7, JsonUtil.getInt(node, "s"));
        assertNull(JsonUtil.getInt(node, "bad"));
        assertNull(JsonUtil.getInt(node, "empty"));
        assertNull(JsonUtil.getInt(node, "missing"));
    }

    @Test
    @DisplayName("getBool：文本 true/1 都能读成 true，读不出给 null")
    void getBoolMatchesHutoolSemantics() {
        var node = JsonUtil.parseTree("{\"b\":true,\"t\":\"true\",\"one\":\"1\",\"f\":\"false\",\"zero\":\"0\",\"bad\":\"x\"}");

        assertEquals(Boolean.TRUE, JsonUtil.getBool(node, "b"));
        assertEquals(Boolean.TRUE, JsonUtil.getBool(node, "t"));
        assertEquals(Boolean.TRUE, JsonUtil.getBool(node, "one"));
        assertEquals(Boolean.FALSE, JsonUtil.getBool(node, "f"));
        assertEquals(Boolean.FALSE, JsonUtil.getBool(node, "zero"));
        assertNull(JsonUtil.getBool(node, "bad"));
    }

    @Test
    @DisplayName("toSignValue：字符串裸文本、数字/布尔保持原样、对象转 JSON")
    void toSignValueKeepsSignatureStable() {
        assertEquals("abc", JsonUtil.toSignValue("abc"));
        assertEquals("2", JsonUtil.toSignValue(2));
        assertEquals("true", JsonUtil.toSignValue(true));
        assertEquals("null", JsonUtil.toSignValue(null));
        assertEquals("{\"a\":1}", JsonUtil.toSignValue(java.util.Map.of("a", 1)));
    }

    @Test
    @DisplayName("isJsonObject：只认 JSON 对象，数组/标量/空串都不算")
    void isJsonObjectDetectsObjectOnly() {
        assertTrue(JsonUtil.isJsonObject("{\"a\":1}"));
        assertFalse(JsonUtil.isJsonObject("[1,2]"));
        assertFalse(JsonUtil.isJsonObject("abc"));
        assertFalse(JsonUtil.isJsonObject(""));
        assertFalse(JsonUtil.isJsonObject("{'a':1}"));
    }
    /** 布尔字段要能读历史数据里的 "1"/"0" 与数字 1/0（Hutool 曾这样强转） */
    static class BoolProbe {
        public Boolean enabled;
        public boolean flag;
    }

    @Test
    @DisplayName("布尔兼容：\"1\"/\"0\" 与数字 1/0 都能读")
    void lenientBoolean() {
        assertEquals(Boolean.TRUE, JsonUtil.parseObject("{\"enabled\":\"1\"}", BoolProbe.class).enabled);
        assertEquals(Boolean.FALSE, JsonUtil.parseObject("{\"enabled\":\"0\"}", BoolProbe.class).enabled);
        assertEquals(Boolean.TRUE, JsonUtil.parseObject("{\"enabled\":1}", BoolProbe.class).enabled);
        assertEquals(Boolean.FALSE, JsonUtil.parseObject("{\"enabled\":0}", BoolProbe.class).enabled);
        assertEquals(Boolean.TRUE, JsonUtil.parseObject("{\"flag\":\"true\"}", BoolProbe.class).flag);
    }
}
