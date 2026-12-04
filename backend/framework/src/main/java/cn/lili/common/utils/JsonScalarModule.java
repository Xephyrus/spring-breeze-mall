package cn.lili.common.utils;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.module.SimpleModule;

/**
 * 标量兼容模块：让布尔字段接受历史数据里常见的 {@code "1"} / {@code "0"}。
 *
 * <p>为什么需要：设置类配置存在数据库里是 JSON 文本，历史上由 Hutool 解析，
 * 它会把 {@code "1"} 强转成 {@code true}；Jackson 默认只认 {@code true}/{@code false}，
 * 直接迁移会让「老配置读不出来」变成启动/保存时的异常。这里补上等价能力，
 * 范围仅限布尔（数字、日期已由 {@link JsonDateTimeModule} 处理）。
 *
 * @author Bulishi
 */
final class JsonScalarModule {

    private JsonScalarModule() {
    }

    static SimpleModule create() {
        SimpleModule module = new SimpleModule("lili-json-scalar");
        module.addDeserializer(Boolean.class, new LenientBooleanDeserializer());
        module.addDeserializer(boolean.class, new LenientBooleanDeserializer());
        return module;
    }

    /** true/false、"true"/"false"、"1"/"0" 都能读；其它值交给上层报错 */
    private static final class LenientBooleanDeserializer extends ValueDeserializer<Boolean> {
        @Override
        public Boolean deserialize(JsonParser parser, DeserializationContext ctxt) throws JacksonException {
            if (parser.currentToken() == JsonToken.VALUE_TRUE) {
                return Boolean.TRUE;
            }
            if (parser.currentToken() == JsonToken.VALUE_FALSE) {
                return Boolean.FALSE;
            }
            if (parser.currentToken() == JsonToken.VALUE_NUMBER_INT) {
                return parser.getIntValue() != 0;
            }
            String text = parser.getValueAsString();
            if (text == null) {
                return null;
            }
            String normalized = text.trim();
            if (normalized.isEmpty() || "null".equalsIgnoreCase(normalized)) {
                return null;
            }
            if ("true".equalsIgnoreCase(normalized) || "1".equals(normalized)) {
                return Boolean.TRUE;
            }
            if ("false".equalsIgnoreCase(normalized) || "0".equals(normalized)) {
                return Boolean.FALSE;
            }
            return ctxt.reportInputMismatch(Boolean.class, "无法把 %s 解析为布尔值", text);
        }
    }
}
