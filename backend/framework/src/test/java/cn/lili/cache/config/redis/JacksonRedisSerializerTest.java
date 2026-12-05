package cn.lili.cache.config.redis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 缓存序列化器测试（替代原 {@code FastJsonRedisSerializerTest}）。
 *
 * <p>重点不是「能序列化」，而是三件会直接影响线上行为的事：
 * 类型信息能还原（否则取出来是 LinkedHashMap）、脏数据不炸、换格式后按未命中处理。
 *
 * @author Bulishi
 */
public class JacksonRedisSerializerTest {

    private final JacksonRedisSerializer serializer = new JacksonRedisSerializer();

    /** 带嵌套结构的业务对象，用来验证多态还原 */
    static class CachePayload {
        public String key = "k1";
        public List<String> tags = new ArrayList<>(List.of("a", "b"));
        public Map<String, Integer> counters = new HashMap<>(Map.of("n", 1));

        public CachePayload() {
        }
    }

    private byte[] bytes(Object value) {
        return serializer.serialize(value);
    }

    @Test
    @DisplayName("往返：字符串、数字、布尔、null")
    void roundTripScalars() {
        assertEquals("abc", serializer.deserialize(bytes("abc")));
        assertEquals(42, serializer.deserialize(bytes(42)));
        assertEquals(Boolean.TRUE, serializer.deserialize(bytes(true)));
        assertTrue(serializer.serialize(null).length == 0);
        assertNull(serializer.deserialize(new byte[0]));
        assertNull(serializer.deserialize(null));
    }

    @Test
    @DisplayName("往返：自定义类型能还原成原类型，而不是 Map")
    void roundTripCustomType() {
        CachePayload payload = new CachePayload();

        Object restored = serializer.deserialize(bytes(payload));

        assertInstanceOf(CachePayload.class, restored);
        CachePayload actual = (CachePayload) restored;
        assertEquals("k1", actual.key);
        assertEquals(List.of("a", "b"), actual.tags);
        assertEquals(1, actual.counters.get("n"));
    }

    @Test
    @DisplayName("往返：集合与 Map 的结构不丢")
    void roundTripCollections() {
        List<Object> list = new ArrayList<>(List.of("x", 1, true));
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", "two");

        Object restoredList = serializer.deserialize(bytes(list));
        Object restoredMap = serializer.deserialize(bytes(map));

        assertInstanceOf(List.class, restoredList);
        assertEquals(3, ((List<?>) restoredList).size());
        assertInstanceOf(Map.class, restoredMap);
        assertEquals(1, ((Map<?, ?>) restoredMap).get("a"));
        assertEquals("two", ((Map<?, ?>) restoredMap).get("b"));
    }

    /** 带日期的业务对象：开启 default typing 后，日期序列化器必须实现 serializeWithType */
    static class DatePayload {
        public String name = "d1";
        public java.util.Date createdAt = new java.util.Date(1700000000000L);
        public java.time.LocalDateTime updatedAt = java.time.LocalDateTime.of(2026, 12, 4, 20, 0, 0);

        public DatePayload() {
        }
    }

    @Test
    @DisplayName("带日期的对象在「带类型」序列化下不报错，且能原样读回")
    void typedDateSerialization() {
        // 回归：日期序列化器若不实现 serializeWithType，这里会抛
        // "Type id handling (method serializeWithType()) not implemented"，
        // 线上表现为「商品详情 400」（详情走缓存序列化）
        DatePayload payload = new DatePayload();

        Object restored = serializer.deserialize(bytes(payload));

        assertInstanceOf(DatePayload.class, restored);
        DatePayload actual = (DatePayload) restored;
        assertEquals(payload.createdAt, actual.createdAt);
        assertEquals(payload.updatedAt, actual.updatedAt);
        assertEquals("d1", actual.name);
    }
    @Test
    @DisplayName("序列化结果带类型信息（@class），否则无法还原具体类")
    void serializeWritesTypeProperty() {
        String json = JacksonRedisSerializer.toJson(new CachePayload());

        assertTrue(json.contains("@class"), "缓存值必须带类型信息: " + json);
        assertTrue(json.contains("CachePayload"), json);
    }

    @Test
    @DisplayName("脏数据：没有类型信息的结构化 JSON 按未命中处理，不返回 Map 让业务强转炸掉")
    void sanitizesLegacyDirtyPayload() {
        String dirty = "{\"name\":\"a`b\",\"count\":0L}";

        // 以前这里会清洗后返回 Map，业务侧 List<VO> 强转就 ClassCastException；
        // 缓存按「可丢」处理，返回 null 让业务重新加载更安全
        assertNull(serializer.deserialize(dirty.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("脏数据：未转义引号（历史 specs/intro 字段）不会抛异常，按未命中处理")
    void sanitizesUnescapedQuotes() {
        String dirty = "{\"specs\":\"{\"color\":\"red\"}\"}";

        // 关键是不抛异常（不能让一条脏缓存把接口打成 500）
        assertNull(serializer.deserialize(dirty.getBytes(StandardCharsets.UTF_8)));
    }

    /** 只有标量字段的旧对象：fastjson 的 @type 归一后可以按类型还原 */
    static class ScalarPayload {
        public String key;

        public ScalarPayload() {
        }
    }

    @Test
    @DisplayName("旧格式（fastjson 的 @type）+ 标量字段：仍能还原成原类型")
    void legacyFastjsonTypeMarkerRestoresTypedObject() {
        // 迁移前 fastjson 写的是 @type；升级后 Redis 里还留着这种值。
        // 归一成 @class 后，白名单内的类型能按类型读回。
        String legacy = "{\"@type\":\"cn.lili.cache.config.redis.JacksonRedisSerializerTest$ScalarPayload\","
                + "\"key\":\"k1\"}";

        Object restored = serializer.deserialize(legacy.getBytes(StandardCharsets.UTF_8));

        assertInstanceOf(ScalarPayload.class, restored);
        assertEquals("k1", ((ScalarPayload) restored).key);
    }

    @Test
    @DisplayName("旧格式里的嵌套集合缺失类型包装时按未命中处理，不返回 Map")
    void legacyFastjsonNestedCollectionsBecomeMiss() {
        // fastjson 的集合是普通数组，而 Jackson 默认类型要求 ["java.util.ArrayList",[...]] 包装；
        // 读不回来时按未命中处理，避免业务侧强转 VO 时 ClassCastException
        String legacy = "{\"@type\":\"cn.lili.cache.config.redis.JacksonRedisSerializerTest$CachePayload\","
                + "\"key\":\"k1\",\"tags\":[\"a\"],\"counters\":{\"n\":1}}";

        assertNull(serializer.deserialize(legacy.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("旧格式类型不在白名单时按未命中处理")
    void legacyTypeMarkerOutsideWhitelistIsRejected() {
        String legacy = "{\"@type\":\"java.lang.Runtime\",\"key\":\"k1\"}";

        assertNull(serializer.deserialize(legacy.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("标量 JSON（手工写入的字符串）仍能读出")
    void plainScalarStillReadable() {
        Object restored = serializer.deserialize("\"{\\\"a\\\":1}\"".getBytes(StandardCharsets.UTF_8));

        assertInstanceOf(String.class, restored);
        assertEquals("{\"a\":1}", restored);
    }

    @Test
    @DisplayName("空容器：序列化带类型信息，往返后仍是 Map")
    void emptyContainers() {
        String json = JacksonRedisSerializer.toJson(new HashMap<>());

        assertTrue(json.contains("@class"), "空 Map 也要带类型信息才能还原: " + json);
        assertInstanceOf(Map.class, serializer.deserialize(bytes(new HashMap<>())));
        assertTrue(((Map<?, ?>) serializer.deserialize(bytes(new HashMap<>()))).isEmpty());
    }
}
