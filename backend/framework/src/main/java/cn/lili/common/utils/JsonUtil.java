package cn.lili.common.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.List;
import java.util.Map;

/**
 * JSON 工具：全项目统一的 Jackson 入口（替代原先直接调用 fastjson2 的写法）。
 *
 * <p>为什么要有这一层：
 * <ol>
 *   <li>原代码是 {@code JSON.parseObject(...)} 这种静态调用，散落在 70 多个文件里；
 *       统一走这里，迁移时调用点只换 import，语义集中在一处，后续再换实现成本也低。</li>
 *   <li>**显式对齐历史输出**。fastjson2 有几个默认行为与 Jackson 不同（空字段省略、字段按字母序、
 *       日期输出 {@code yyyy-MM-dd HH:mm:ss}），这些差异会悄悄改变落库 JSON、MQ 消息与哈希值，
 *       所以在这里一次性配置成与旧输出一致，而不是让每个调用方各自处理。</li>
 * </ol>
 *
 * <p>注意：这里**不用** Spring 的 ObjectMapper（那个服务于 HTTP 响应，保持 Boot 默认行为），
 * 两者互不干扰。缓存序列化另有 {@code JacksonRedisSerializer}，它额外需要类型信息与容错。
 *
 * @author Bulishi
 */
public final class JsonUtil {


    /** 业务默认 mapper：严格解析 + 与旧输出对齐 */
    private static final ObjectMapper MAPPER = buildMapper(false);

    /** 规范 mapper：Map 键排序，用于哈希/签名等需要稳定字节的场景 */
    private static final ObjectMapper CANONICAL_MAPPER = buildMapper(true);

    private JsonUtil() {
    }

    private static ObjectMapper buildMapper(boolean canonical) {
        JsonMapper.Builder builder = JsonMapper.builder()
                // fastjson 默认省略 null 字段，Jackson 默认输出，必须对齐
                .changeDefaultPropertyInclusion(include -> include
                        .withValueInclusion(JsonInclude.Include.NON_NULL)
                        // Map 的 null 值由内容包含策略控制，与 fastjson「省略 null」对齐
                        .withContentInclusion(JsonInclude.Include.NON_NULL))
                // fastjson 默认按字段名字母序输出，Jackson 默认按声明序
                .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
                // fastjson 忽略多余字段、空 bean 输出 {}
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)
                // 历史数据里可能存着已删除的枚举值（如 FLASH_DISCOUNT）：
                // fastjson2 读成 null，Jackson 默认抛异常，这里保持宽容
                .enable(EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)
                .addModule(JsonDateTimeModule.create())
                // 布尔兼容 "1"/"0"（历史 Hutool 落库的配置里有这种写法）
                .addModule(JsonScalarModule.create());
        if (canonical) {
            builder.enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);
        }
        return builder.build();
    }

    /**
     * 日期模块（供缓存序列化器等复用，保证各处时间格式一致）。
     */
    public static JacksonModule dateModule() {
        return JsonDateTimeModule.create();
    }
    /** 业务默认 mapper（只读用，禁止在调用方修改配置） */
    public static ObjectMapper mapper() {
        return MAPPER;
    }

    /**
     * 序列化为 JSON；null 输出 {@code null} 字面量，与 fastjson 一致。
     */
    public static String toJson(Object value) {
        if (value == null) {
            return "null";
        }
        return MAPPER.writeValueAsString(value);
    }

    /**
     * 序列化为「键有序」的 JSON，用于哈希/签名：同样输入必须得到同样字节。
     */
    public static String toCanonicalJson(Object value) {
        if (value == null) {
            return "null";
        }
        return CANONICAL_MAPPER.writeValueAsString(value);
    }

    /**
     * 解析为对象；空串/空白返回 {@code null}（fastjson2 的行为，Jackson 默认会抛异常）。
     */
    public static <T> T parseObject(String json, Class<T> type) {
        if (isBlank(json)) {
            return null;
        }
        return MAPPER.readValue(json, type);
    }

    /**
     * 解析为无类型对象（Map/List/String/Number），对应原先 {@code JSON.parse(...)} 的用法。
     */
    public static Object parseUntyped(String json) {
        if (isBlank(json)) {
            return null;
        }
        return MAPPER.readValue(json, Object.class);
    }
    /**
     * 解析为带泛型的对象，例如 {@code new TypeReference<List<Foo>>(){}}。
     */
    public static <T> T parseObject(String json, TypeReference<T> type) {
        if (isBlank(json)) {
            return null;
        }
        return MAPPER.readValue(json, type);
    }

    /**
     * 解析为列表；空串返回空列表（避免调用方到处判空）。
     */
    public static <T> List<T> parseArray(String json, Class<T> type) {
        if (isBlank(json)) {
            return List.of();
        }
        return MAPPER.readValue(json, MAPPER.getTypeFactory().constructCollectionType(List.class, type));
    }

    /**
     * 解析为 {@code Map<String, Object>}，用于原先 {@code JSON.parseObject(str)} 的场景。
     */
    public static Map<String, Object> parseMap(String json) {
        return parseObject(json, new TypeReference<Map<String, Object>>() {
        });
    }

    /**
     * 解析为 {@code List<Map<String, Object>>}，用于原先 {@code JSON.parseArray(str)} 的场景。
     */
    public static List<Map<String, Object>> parseMapList(String json) {
        if (isBlank(json)) {
            return List.of();
        }
        return MAPPER.readValue(json, new TypeReference<List<Map<String, Object>>>() {
        });
    }

    /**
     * 解析为 {@link JsonNode} 树，用于只需要按 key 取值、不打算建 DTO 的场景。
     */
    public static JsonNode parseTree(String json) {
        if (isBlank(json)) {
            return null;
        }
        return MAPPER.readTree(json);
    }

    /** 是否为 null / 空白 / 字面量 {@code null} */
    public static boolean isBlank(String json) {
        return json == null || json.isBlank() || "null".equals(json.trim());
    }

    /**
     * 判断字符串是否是合法 JSON 对象/数组（替代原先的「解析 + catch」写法）。
     */
    public static boolean isValid(String json) {
        if (isBlank(json)) {
            return false;
        }
        try {
            MAPPER.readTree(json);
            return true;
        } catch (JacksonException ex) {
            return false;
        }
    }
    /**
     * 取字符串字段，语义与原 Hutool `JSONObject.getStr` 对齐：
     * 缺失/JSON null → {@code null}；数字/布尔 → 文本；对象/数组 → 其 JSON 文本。
     *
     * <p>为什么不直接用 {@code node.path(k).asString()}：那对缺失字段返回空串、
     * 对对象节点返回 null，会把「没配」和「配了空串」混为一谈，也读不到嵌套 JSON。
     */
    public static String getText(JsonNode node, String field) {
        JsonNode value = node == null ? null : node.get(field);
        if (value == null || value.isNull() || value.isMissingNode()) {
            return null;
        }
        if (value.isContainer()) {
            return toJson(value);
        }
        return value.asString();
    }

    /**
     * 取整数字段，语义与原 Hutool `JSONObject.getInt` 对齐：文本 "7" 也能读成 7，读不出返回 null。
     */
    public static Integer getInt(JsonNode node, String field) {
        JsonNode value = node == null ? null : node.get(field);
        if (value == null || value.isNull() || value.isMissingNode()) {
            return null;
        }
        if (value.isNumber()) {
            return value.asInt();
        }
        String text = value.asString();
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(text.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * 取布尔字段，语义与原 Hutool `JSONObject.getBool` 对齐：文本 "true"/"1" 也能读成 true。
     */
    public static Boolean getBool(JsonNode node, String field) {
        JsonNode value = node == null ? null : node.get(field);
        if (value == null || value.isNull() || value.isMissingNode()) {
            return null;
        }
        if (value.isBoolean()) {
            return value.asBoolean();
        }
        String text = value.asString();
        if (text == null || text.isBlank()) {
            return null;
        }
        String normalized = text.trim();
        if ("true".equalsIgnoreCase(normalized) || "1".equals(normalized)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(normalized) || "0".equals(normalized)) {
            return Boolean.FALSE;
        }
        return null;
    }

    /**
     * 拼签名/幂等串时用的取值：字符串保持裸文本，其它类型走 JSON。
     *
     * <p>为什么单独一个方法：Hutool 的 `toJsonStr` 对标量的行为反直觉
     * （数字、布尔会得到 {@code {}}），而直接把 Jackson 的 {@code toJson} 放进来
     * 又会给字符串加引号，两者都会改变签名结果。这里按「签名需要什么」显式定义一次。
     */
    public static String toSignValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof CharSequence || value instanceof Number || value instanceof Boolean
                || value instanceof Character || value instanceof Enum<?>) {
            return String.valueOf(value);
        }
        return toJson(value);
    }

    /**
     * 是否是合法的 JSON 对象（对应原 Hutool `isJsonObj` 的用法）。
     */
    public static boolean isJsonObject(String json) {
        if (isBlank(json)) {
            return false;
        }
        try {
            return MAPPER.readTree(json).isObject();
        } catch (JacksonException ex) {
            return false;
        }
    }
}
