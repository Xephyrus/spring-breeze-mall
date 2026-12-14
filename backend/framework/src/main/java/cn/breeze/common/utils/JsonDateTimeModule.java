package cn.breeze.common.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Date;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.module.SimpleModule;

/**
 * 日期/时间与 fastjson2 输出格式对齐的 Jackson 模块。
 *
 * <p>为什么要单独写序列化器：
 * <ul>
 *   <li>fastjson2 默认把 {@link Date} 与 {@link LocalDateTime} 输出成 {@code yyyy-MM-dd HH:mm:ss}，
 *       Jackson 默认是 ISO（带 {@code T}、带时区/毫秒）。这些字符串会进入落库 JSON、MQ 消息与哈希，
 *       格式一变就与存量数据对不上，所以这里显式锁定格式。</li>
 *   <li>反序列化要同时兼容「我们写出去的格式」和「历史数据里的格式」（ISO、纯数字时间戳），
 *       避免读老数据时直接抛异常。</li>
 * </ul>
 *
 * @author Bulishi
 */
final class JsonDateTimeModule {

    /** 与 fastjson2 默认时区一致 */
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private JsonDateTimeModule() {}

    /** 严格解析：`uuuu` + STRICT 才会拒绝 2026-02-30 这种不存在的日期 */
    private static final class DateFormats {
        private static final DateTimeFormatter DATE_TIME =
                DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss").withResolverStyle(ResolverStyle.STRICT);
        private static final DateTimeFormatter DATE =
                DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

        private DateFormats() {}
    }

    static SimpleModule create() {
        SimpleModule module = new SimpleModule("breeze-json-date");
        module.addSerializer(Date.class, new DateSerializer());
        module.addDeserializer(Date.class, new DateDeserializer());
        module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer());
        module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer());
        module.addSerializer(LocalDate.class, new LocalDateSerializer());
        module.addDeserializer(LocalDate.class, new LocalDateDeserializer());
        return module;
    }

    /** {@link Date} → 毫秒时间戳或 {@code yyyy-MM-dd HH:mm:ss} 字符串都能读回 */
    private static final class DateSerializer extends ValueSerializer<Date> {
        private final DateTimeFormatter formatter;

        private DateSerializer() {
            this.formatter = DateFormats.DATE_TIME.withZone(ZONE);
        }

        @Override
        public void serialize(Date value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
            gen.writeString(formatter.format(value.toInstant()));
        }

        @Override
        public void serializeWithType(
                Date value,
                JsonGenerator gen,
                SerializationContext ctxt,
                tools.jackson.databind.jsontype.TypeSerializer typeSer)
                throws JacksonException {
            // 缓存序列化器开启了 default typing，带类型的序列化必须显式实现，
            // 否则 Jackson 会抛 "Type id handling not implemented"（曾经导致商品详情 400）
            tools.jackson.core.type.WritableTypeId typeId =
                    typeSer.writeTypePrefix(gen, ctxt, typeSer.typeId(value, JsonToken.VALUE_STRING));
            serialize(value, gen, ctxt);
            typeSer.writeTypeSuffix(gen, ctxt, typeId);
        }
    }

    private static final class DateDeserializer extends ValueDeserializer<Date> {
        private final DateTimeFormatter formatter;

        private DateDeserializer() {
            this.formatter = DateFormats.DATE_TIME.withZone(ZONE);
        }

        @Override
        public Date deserialize(JsonParser parser, DeserializationContext ctxt) throws JacksonException {
            if (parser.currentToken() == JsonToken.VALUE_NUMBER_INT) {
                return new Date(parser.getLongValue());
            }
            String text = parser.getValueAsString();
            if (text == null || text.isBlank() || "null".equals(text)) {
                return null;
            }
            try {
                return Date.from(
                        LocalDateTime.parse(text, formatter).atZone(ZONE).toInstant());
            } catch (DateTimeParseException ignored) {
                // 历史数据可能用 ISO-8601（带 T 与时区），退一步按 Instant 解析
                try {
                    return Date.from(Instant.parse(text));
                } catch (DateTimeParseException ex) {
                    throw InvalidFormatException.from(parser, "无法解析日期: " + text, text, Date.class);
                }
            }
        }
    }

    private static final class LocalDateTimeSerializer extends ValueSerializer<LocalDateTime> {
        private final DateTimeFormatter formatter = DateFormats.DATE_TIME;

        @Override
        public void serialize(LocalDateTime value, JsonGenerator gen, SerializationContext ctxt)
                throws JacksonException {
            gen.writeString(formatter.format(value));
        }

        @Override
        public void serializeWithType(
                LocalDateTime value,
                JsonGenerator gen,
                SerializationContext ctxt,
                tools.jackson.databind.jsontype.TypeSerializer typeSer)
                throws JacksonException {
            // 缓存序列化器开启了 default typing，带类型的序列化必须显式实现，
            // 否则 Jackson 会抛 "Type id handling not implemented"（曾经导致商品详情 400）
            tools.jackson.core.type.WritableTypeId typeId =
                    typeSer.writeTypePrefix(gen, ctxt, typeSer.typeId(value, JsonToken.VALUE_STRING));
            serialize(value, gen, ctxt);
            typeSer.writeTypeSuffix(gen, ctxt, typeId);
        }
    }

    private static final class LocalDateTimeDeserializer extends ValueDeserializer<LocalDateTime> {
        private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        @Override
        public LocalDateTime deserialize(JsonParser parser, DeserializationContext ctxt) throws JacksonException {
            String text = parser.getValueAsString();
            if (text == null || text.isBlank() || "null".equals(text)) {
                return null;
            }
            try {
                return LocalDateTime.parse(text, formatter);
            } catch (DateTimeParseException ignored) {
                // 兼容 ISO（Jackson 默认输出的 2026-12-04T19:30:15）
                try {
                    return LocalDateTime.parse(text);
                } catch (DateTimeParseException ex) {
                    throw InvalidFormatException.from(parser, "无法解析时间: " + text, text, LocalDateTime.class);
                }
            }
        }
    }

    private static final class LocalDateSerializer extends ValueSerializer<LocalDate> {
        private static final DateTimeFormatter FORMATTER = DateFormats.DATE;

        @Override
        public void serialize(LocalDate value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
            gen.writeString(FORMATTER.format(value));
        }

        @Override
        public void serializeWithType(
                LocalDate value,
                JsonGenerator gen,
                SerializationContext ctxt,
                tools.jackson.databind.jsontype.TypeSerializer typeSer)
                throws JacksonException {
            // 缓存序列化器开启了 default typing，带类型的序列化必须显式实现，
            // 否则 Jackson 会抛 "Type id handling not implemented"（曾经导致商品详情 400）
            tools.jackson.core.type.WritableTypeId typeId =
                    typeSer.writeTypePrefix(gen, ctxt, typeSer.typeId(value, JsonToken.VALUE_STRING));
            serialize(value, gen, ctxt);
            typeSer.writeTypeSuffix(gen, ctxt, typeId);
        }
    }

    private static final class LocalDateDeserializer extends ValueDeserializer<LocalDate> {
        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        @Override
        public LocalDate deserialize(JsonParser parser, DeserializationContext ctxt) throws JacksonException {
            String text = parser.getValueAsString();
            if (text == null || text.isBlank() || "null".equals(text)) {
                return null;
            }
            try {
                return LocalDate.parse(text, FORMATTER);
            } catch (DateTimeParseException ex) {
                throw InvalidFormatException.from(parser, "无法解析日期: " + text, text, LocalDate.class);
            }
        }
    }
}
