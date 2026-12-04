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
 *   <li><b>容错反序列化</b>：历史缓存里出现过反引号、未转义引号、{@code 123L} 这类脏数据，
 *       原实现会先清洗再重试；这里保留同样的兜底，否则读一条脏值就让整个接口 500。</li>
 *   <li><b>读不出来按未命中处理</b>：序列化器换代（或数据损坏）时返回 {@code null} 并记日志，
 *       而不是抛异常打断业务 —— 缓存的定位就是「可丢」。</li>
 * </ol>
 *
 * @author Bulishi
 */
@Slf4j
public class JacksonRedisSerializer implements RedisSerializer<Object> {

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

        // 1) 本序列化器写出的值：带 @class，按类型还原
        try {
            return MAPPER.readValue(json, Object.class);
        } catch (RuntimeException typedFailure) {
            String cleaned = RedisJsonSanitizer.clean(json);

            // 2) 清洗后再试一次（历史脏数据）
            if (!cleaned.equals(json)) {
                try {
                    return MAPPER.readValue(cleaned, Object.class);
                } catch (RuntimeException ignored) {
                    // 继续降级
                }
            }

            // 3) 仍失败：可能是别的组件/历史版本直接写入的普通 JSON（没有 @class），
            //    用无类型信息的 mapper 读成 Map/List，总比整条缓存不可用强
            try {
                return PLAIN_MAPPER.readValue(cleaned, Object.class);
            } catch (RuntimeException plainFailure) {
                log.warn("Redis 缓存值无法反序列化，按未命中处理（长度 {}）：{}", json.length(),
                        plainFailure.getMessage());
                return null;
            }
        }
    }

    /** 供测试断言序列化文本 */
    static String toJson(Object value) {
        return MAPPER.writeValueAsString(value);
    }
}
