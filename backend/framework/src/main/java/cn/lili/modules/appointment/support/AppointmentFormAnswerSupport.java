package cn.lili.modules.appointment.support;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.lili.common.utils.JsonUtil;
import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 预约补充信息：买家答案按字段 ID 存成 map，并带上字段快照便于展示。
 *
 * <pre>
 * {
 *   "systemFormId": "...",
 *   "formSubmitMode": "PER_ORDER",
 *   "fields": [{ "fieldKey": "80943e0a-...", "fieldLabel": "身份证号", "fieldType": "TEXT" }],
 *   "answers": [{ "80943e0a-...": "310..." }]
 * }
 * </pre>
 *
 * @author Bulbasaur
 * @since 2026-09-20
 */
public final class AppointmentFormAnswerSupport {

    public static final String MODE_PER_ORDER = "PER_ORDER";
    public static final String MODE_PER_APPOINTMENT = "PER_APPOINTMENT";

    private AppointmentFormAnswerSupport() {
    }

    /**
     * 解析表单字段；没有 field_key 时按序号生成兼容键。
     *
     * @param schemaJson 系统表单 schema / 发品快照
     * @return 可填写字段（不含富文本）
     */
    public static List<JsonNode> parseFillableFields(String schemaJson) {
        List<JsonNode> all = parseFields(schemaJson);
        List<JsonNode> fillable = new ArrayList<>();
        for (JsonNode field : all) {
            if (!isRichText(JsonUtil.getText(field, "fieldType"))) {
                fillable.add(field);
            }
        }
        return fillable;
    }

    /**
     * 解析全部字段（含富文本）。
     *
     * @param schemaJson 表单 JSON
     * @return 字段列表
     */
    public static List<JsonNode> parseFields(String schemaJson) {
        List<JsonNode> fields = new ArrayList<>();
        if (CharSequenceUtil.isBlank(schemaJson)) {
            return fields;
        }
        JsonNode array = parseSchemaArray(schemaJson);
        if (array == null) {
            return fields;
        }
        for (int i = 0; i < array.size(); i++) {
            JsonNode field = array.get(i);
            if (field == null || !field.isObject()) {
                continue;
            }
            String key = firstNonBlank(field, "field_key", "fieldKey", "id", "key");
            if (CharSequenceUtil.isBlank(key)) {
                key = "field_" + i;
            }
            String label = firstNonBlank(field, "field_label", "fieldLabel", "label", "title");
            String type = firstNonBlank(field, "field_type", "fieldType", "type");
            String resolvedType = CharSequenceUtil.blankToDefault(type, "TEXT");
            Map<String, Object> normalized = new LinkedHashMap<>();
            normalized.put("fieldKey", key);
            normalized.put("fieldLabel", CharSequenceUtil.blankToDefault(label, key));
            normalized.put("fieldType", resolvedType);
            normalized.put("required", isRequired(field));
            normalized.put("hint", firstNonBlank(field, "hint_text", "hintText", "hint", "placeholder"));
            if (isRichText(resolvedType)) {
                normalized.put("richTextContent", firstNonBlank(field,
                        "rich_text_content", "richTextContent", "content"));
            }
            fields.add(toFieldNode(normalized));
        }
        return fields;
    }

    /**
     * 将买家提交的答案规范成落库 JSON；按字段 ID 存值。
     *
     * @param rawJson        买家提交
     * @param schemaJson     表单快照
     * @param systemFormId   表单 ID
     * @param formSubmitMode 提交粒度
     * @param quantity       购买件数
     * @return 规范化 JSON；未关联表单时返回 null
     */
    public static String normalize(String rawJson,
                                   String schemaJson,
                                   String systemFormId,
                                   String formSubmitMode,
                                   int quantity) {
        if (CharSequenceUtil.isBlank(systemFormId) && CollUtil.isEmpty(parseFillableFields(schemaJson))) {
            return null;
        }
        List<JsonNode> fields = parseFields(schemaJson);
        List<JsonNode> fillable = parseFillableFields(schemaJson);
        int groupCount = resolveGroupCount(formSubmitMode, quantity);
        List<Map<String, Object>> answerGroups = extractAnswerGroups(rawJson, fillable);
        if (answerGroups.size() != groupCount) {
            throw new ServiceException(ResultCode.APPOINTMENT_FORM_INCOMPLETE);
        }
        for (JsonNode field : fillable) {
            if (!Boolean.TRUE.equals(JsonUtil.getBool(field, "required"))) {
                continue;
            }
            String fieldKey = JsonUtil.getText(field, "fieldKey");
            for (Map<String, Object> group : answerGroups) {
                if (isBlankValue(group.get(fieldKey))) {
                    throw new ServiceException(ResultCode.APPOINTMENT_FORM_INCOMPLETE);
                }
            }
        }
        List<Map<String, Object>> fieldSnap = new ArrayList<>();
        for (JsonNode field : fields) {
            Map<String, Object> snap = new LinkedHashMap<>();
            snap.put("fieldKey", JsonUtil.getText(field, "fieldKey"));
            snap.put("fieldLabel", JsonUtil.getText(field, "fieldLabel"));
            snap.put("fieldType", JsonUtil.getText(field, "fieldType"));
            fieldSnap.add(snap);
        }
        Map<String, Object> stored = new LinkedHashMap<>();
        stored.put("systemFormId", systemFormId);
        stored.put("formSubmitMode", CharSequenceUtil.blankToDefault(formSubmitMode, MODE_PER_APPOINTMENT));
        stored.put("fields", fieldSnap);
        stored.put("answers", answerGroups);
        return JsonUtil.toJson(stored);
    }

    /**
     * 给 schema 补 field_key，写入商品快照。
     *
     * @param schemaJson 原始 schema
     * @return 带稳定 field_key 的 JSON
     */
    public static String snapshotSchema(String schemaJson) {
        if (CharSequenceUtil.isBlank(schemaJson)) {
            return schemaJson;
        }
        JsonNode array = parseSchemaArray(schemaJson);
        if (array == null) {
            return schemaJson;
        }
        // schema 需要保留调用方提交的未知字段并回写，只有转成 Map 才能原地补键。
        Object parsed = JsonUtil.parseUntyped(JsonUtil.toJson(array));
        if (!(parsed instanceof List<?> items)) {
            return schemaJson;
        }
        for (Object item : items) {
            if (!(item instanceof Map<?, ?>)) {
                continue;
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> field = (Map<String, Object>) item;
            String key = firstNonBlank(field, "field_key", "fieldKey", "id", "key");
            if (CharSequenceUtil.isBlank(key)) {
                key = UUID.randomUUID().toString();
            }
            if (CharSequenceUtil.isBlank(textValue(field.get("field_key")))) {
                field.put("field_key", key);
            }
            String type = firstNonBlank(field, "field_type", "fieldType", "type");
            if (CharSequenceUtil.isNotBlank(type) && CharSequenceUtil.isBlank(textValue(field.get("field_type")))) {
                field.put("field_type", type.toUpperCase().replace("-", "_"));
            }
            String label = firstNonBlank(field, "field_label", "fieldLabel", "label", "title");
            if (CharSequenceUtil.isNotBlank(label) && CharSequenceUtil.isBlank(textValue(field.get("field_label")))) {
                field.put("field_label", label);
            }
        }
        return JsonUtil.toJson(items);
    }

    private static int resolveGroupCount(String formSubmitMode, int quantity) {
        int qty = Math.max(quantity, 1);
        if (MODE_PER_ORDER.equalsIgnoreCase(formSubmitMode)) {
            return 1;
        }
        return qty;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> extractAnswerGroups(String rawJson, List<JsonNode> fillable) {
        List<Map<String, Object>> groups = new ArrayList<>();
        if (CharSequenceUtil.isBlank(rawJson)) {
            return groups;
        }
        Object parsed;
        try {
            parsed = JsonUtil.parseUntyped(rawJson);
        } catch (Exception e) {
            throw new ServiceException(ResultCode.APPOINTMENT_FORM_INCOMPLETE);
        }
        if (parsed instanceof Map) {
            Map<String, Object> object = (Map<String, Object>) parsed;
            if (object.containsKey("answers")) {
                groups.addAll(fromAnswersNode(object.get("answers"), fillable));
            } else {
                groups.add(toValueMap(object, fillable));
            }
        } else if (parsed instanceof List) {
            groups.addAll(fromAnswersNode(parsed, fillable));
        }
        return groups;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> fromAnswersNode(Object node, List<JsonNode> fillable) {
        List<Map<String, Object>> groups = new ArrayList<>();
        if (!(node instanceof List)) {
            if (node instanceof Map) {
                groups.add(toValueMap((Map<String, Object>) node, fillable));
            }
            return groups;
        }
        for (Object item : (List<Object>) node) {
            if (item instanceof Map) {
                groups.add(toValueMap((Map<String, Object>) item, fillable));
            } else if (item instanceof List) {
                groups.add(fromFieldArray((List<Object>) item, fillable));
            }
        }
        return groups;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> fromFieldArray(List<Object> array, List<JsonNode> fillable) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (Object item : array) {
            if (!(item instanceof Map)) {
                continue;
            }
            Map<String, Object> object = (Map<String, Object>) item;
            String key = firstNonBlank(object, "field_key", "fieldKey", "id", "key");
            Object value = object.containsKey("value") ? object.get("value") : object.get("val");
            if (CharSequenceUtil.isNotBlank(key)) {
                values.put(key, value);
            }
        }
        return restrictToFields(values, fillable);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> toValueMap(Map<String, Object> object, List<JsonNode> fillable) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : object.entrySet()) {
            String key = entry.getKey();
            if ("systemFormId".equals(key) || "formSubmitMode".equals(key)
                    || "fields".equals(key) || "answers".equals(key)) {
                continue;
            }
            Object value = entry.getValue();
            if (value instanceof Map && ((Map<String, Object>) value).containsKey("value")) {
                values.put(key, ((Map<String, Object>) value).get("value"));
            } else {
                values.put(key, value);
            }
        }
        return restrictToFields(values, fillable);
    }

    private static Map<String, Object> restrictToFields(Map<String, Object> values, List<JsonNode> fillable) {
        Map<String, Object> restricted = new LinkedHashMap<>();
        if (CollUtil.isEmpty(fillable)) {
            restricted.putAll(values);
            return restricted;
        }
        for (JsonNode field : fillable) {
            String key = JsonUtil.getText(field, "fieldKey");
            if (values.containsKey(key)) {
                restricted.put(key, values.get(key));
            }
        }
        return restricted;
    }

    private static JsonNode parseSchemaArray(String schemaJson) {
        try {
            JsonNode parsed = JsonUtil.parseTree(schemaJson);
            if (parsed == null) {
                return null;
            }
            if (parsed.isArray()) {
                return parsed;
            }
            if (parsed.isObject()) {
                JsonNode fields = parsed.path("fields");
                if (fields.isArray()) {
                    return fields;
                }
            }
        } catch (Exception ignored) {
            return null;
        }
        return null;
    }

    private static boolean isRichText(String type) {
        if (CharSequenceUtil.isBlank(type)) {
            return false;
        }
        return "RICH_TEXT".equalsIgnoreCase(type)
                || "richtext".equalsIgnoreCase(type.replace("-", "_"));
    }

    private static boolean isRequired(JsonNode field) {
        JsonNode required = field.get("required");
        if (required == null || required.isNull()) {
            return false;
        }
        if (required.isBoolean()) {
            return required.asBoolean();
        }
        return Boolean.parseBoolean(required.asString());
    }

    private static boolean isBlankValue(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof String text) {
            return CharSequenceUtil.isBlank(text);
        }
        if (value instanceof Collection<?> collection) {
            return collection.isEmpty();
        }
        return false;
    }

    private static String firstNonBlank(JsonNode object, String... keys) {
        for (String key : keys) {
            String value = JsonUtil.getText(object, key);
            if (CharSequenceUtil.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private static String firstNonBlank(Map<String, Object> object, String... keys) {
        for (String key : keys) {
            String value = textValue(object.get(key));
            if (CharSequenceUtil.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private static String textValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Map || value instanceof Collection) {
            return JsonUtil.toJson(value);
        }
        return String.valueOf(value);
    }

    private static JsonNode toFieldNode(Map<String, Object> values) {
        return JsonUtil.parseTree(JsonUtil.toJson(values));
    }
}
