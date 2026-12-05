package cn.lili.cache.config.redis;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.serializer.RedisSerializer;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;

import cn.lili.common.utils.JsonUtil;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Redis 值序列化：Jackson 实现，替代原先基于 fastjson2 的 {@code FastJsonRedisSerializer}。
 *
 * <p>三个必须保留的历史行为（换库时最容易丢，丢了就是线上事故）：
 * <ol>
 *   <li><b>写类型信息</b>：缓存里存的是 {@code Object}，读回来要还原成具体类型。
 *       原先靠 fastjson 的 {@code WriteClassName} + autoType 白名单；这里用
 *       {@code activateDefaultTypingAsProperty} 写 {@code @class}，并用
 *       {@link BasicPolymorphicTypeValidator} 限定只能还原 {@code cn.lili.}/{@code java.util.}/
 *       {@code java.time.} 前缀的类型 —— 等价于原来的白名单，避免反序列化被利用。</li>
 *   <li><b>解析旧版类型标记</b>：迁移前 fastjson 写的是 {@code @type}，现在默认类型属性是
 *       {@code @class}。升级期间 Redis 里还躺着 {@code @type} 的旧值（{@code ONLINE_MEMBER_} 就是），
 *       直接读会失败并退化成 Map，业务侧取元素时抛 {@code ClassCastException}
 *       （2026-12-05 回归时整点统计任务就因此失败）。这里先把 {@code @type} 归一成 {@code @class}
 *       再走带类型的读取，白名单校验仍然生效。</li>
 *   <li><b>读不出来按未命中处理</b>：序列化器换代（或数据损坏、字段类型对不上）时返回 {@code null}
 *       并记日志，而不是抛异常打断业务 —— 缓存的定位就是「可丢」。
 *       <b>没有类型信息的结构化 JSON 也按未命中处理</b>：返回 Map/List 只会把问题推到业务侧
 *       （强转时 {@code ClassCastException}），不如当缓存不存在让业务重新加载。</li>
 * </ol>
 *
 * @author Bulishi
 */
@Slf4j
public class JacksonRedisSerializer implements RedisSerializer<Object> {

    /** fastjson 的类型属性（迁移前的缓存值用它） */
    private static final Pattern LEGACY_TYPE_PROPERTY = Pattern.compile("\"@type\"\\s*:");

    /** 与 fastjson 的 autoType 白名单对齐 */
    private static final PolymorphicTypeValidator TYPE_VALIDATOR = BasicPolymorphicTypeValidator.builder()
            .allowIfSubType("cn.lili.")
            .allowIfSubType("java.util.")
            .allowIfSubType("java.time.")
            .allowIfSubTypeIsArray()
            .build();

    /** 不带类型信息的 mapper：用于读取历史缓存或别的组件直接写入的普通 JSON */
    private static final ObjectMapper PLAIN_MAPPER = JsonMapper.builder()
            .changeDefaultPropertyInclusion(include -> include
                    .withValueInclusion(JsonInclude.Include.NON_NULL)
                    .withContentInclusion(JsonInclude.Include.NON_NULL))
            .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
            .addModule(JsonUtil.dateModule())
            .build();

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .changeDefaultPropertyInclusion(include -> include
                    .withValueInclusion(JsonInclude.Include.NON_NULL)
                    .withContentInclusion(JsonInclude.Include.NON_NULL))
            .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
            .addModule(JsonUtil.dateModule())
            .activateDefaultTypingAsProperty(TYPE_VALIDATOR, DefaultTyping.NON_FINAL, "@class")
            .build();

    @Override
    public byte[] serialize(Object value) {
        if (value == null) {
            return new byte[0];
        }
        return MAPPER.writeValueAsString(value).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public Object deserialize(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        String json = new String(bytes, StandardCharsets.UTF_8);

        // 0) 旧版（fastjson）类型标记归一：@type -> @class，白名单校验仍然生效
        String normalized = normalizeLegacyTypeMarker(json);

        // 1) 本序列化器写出的值（或归一后的旧值）：带类型信息，按类型还原
        try {
            return MAPPER.readValue(normalized, Object.class);
        } catch (RuntimeException typedFailure) {
            String cleaned = RedisJsonSanitizer.clean(normalized);

            // 2) 清洗后再试一次（历史脏数据）
            if (!cleaned.equals(normalized)) {
                try {
                    return MAPPER.readValue(cleaned, Object.class);
                } catch (RuntimeException ignored) {
                    // 继续降级
                }
            }

            // 3) 结构化但读不出类型：按未命中处理。
            //    以前这里会退化成 Map/List 返回，业务侧强转成 VO 时抛 ClassCastException，
            //    比缓存未命中更难排查（整点在线统计任务就踩过）。
            String trimmed = cleaned.trim();
            if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
                log.warn("Redis 缓存值与当前类型不兼容，按未命中处理（长度 {}）：{}",
                        json.length(), typedFailure.getMessage());
                return null;
            }

            // 4) 标量（字符串/数字/布尔）仍按普通 JSON 读，兼容手工写入的简单值
            try {
                return PLAIN_MAPPER.readValue(cleaned, Object.class);
            } catch (RuntimeException plainFailure) {
                log.warn("Redis 缓存值无法反序列化，按未命中处理（长度 {}）：{}", json.length(),
                        plainFailure.getMessage());
                return null;
            }
        }
    }

    /**
     * 把 fastjson 的 {@code @type} 类型属性归一成 Jackson 默认类型属性 {@code @class}。
     *
     * <p>只做字符串替换、不引入 fastjson；替换后的类型仍要过 {@link #TYPE_VALIDATOR} 白名单，
     * 所以不存在「兼容旧格式 = 放开反序列化面」的问题。
     *
     * @param json 原始缓存值
     * @return 归一后的 JSON（没有 {@code @type} 时原样返回）
     */
    private static String normalizeLegacyTypeMarker(String json) {
        if (json == null || !json.contains("@type")) {
            return json;
        }
        return LEGACY_TYPE_PROPERTY.matcher(json).replaceAll("\"@class\":");
    }

    /** 供测试断言序列化文本 */
    static String toJson(Object value) {
        return MAPPER.writeValueAsString(value);
    }
}
