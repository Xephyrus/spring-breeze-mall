package cn.lili.common.sensitive;

import cn.hutool.core.text.CharSequenceUtil;
import cn.lili.common.properties.SystemSettingProperties;
import cn.lili.common.utils.JsonUtil;
import cn.lili.common.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 敏感词过滤辅助类
 */
@Slf4j
@Component
public class SensitiveWordsHelper {

    /**
     * 对纯文本做敏感词过滤。
     *
     * @param scene 敏感词过滤场景分组
     * @param text  待过滤文本
     * @return 过滤后的文本
     */
    public static String filter(SensitiveFilterScene scene, String text) {
        if (CharSequenceUtil.isBlank(text)) {
            return text;
        }
        //开关判断优先，关闭的场景不读词表
        if (isEnabled(scene) && SensitiveWordsLazyLoader.ensureLoaded()) {
            return SensitiveWordsFilter.filter(text);
        }
        return text;
    }

    /**
     * 对 JSON 文本中的字符串值做敏感词过滤。
     *
     * <p>关键点：**不能就地修改**。原先基于 Hutool 的 JSONObject 是可变的，
     * 递归里直接 `set` 回原节点即可；换成 Jackson 后解析出来的是 Map/List，
     * 而 Map 的 value 可能是不可变集合，就地改容易踩 UnsupportedOperationException，
     * 所以统一用「递归重建结构」的写法，语义等价（只过滤字符串值，结构不变）。
     *
     * @param scene 敏感词场景分组
     * @param json  原始 JSON 文本
     * @return 过滤后的 JSON 文本；未开启过滤或解析失败时原样返回
     */
    public static String filterJson(SensitiveFilterScene scene, String json) {
        //开关判断与词表加载提到递归之外，同一次调用只执行一次
        if (CharSequenceUtil.isBlank(json) || !isEnabled(scene) || !SensitiveWordsLazyLoader.ensureLoaded()) {
            return json;
        }
        try {
            Object parsed = JsonUtil.parseUntyped(json);
            Object filtered = filterJsonValue(parsed);
            return JsonUtil.toJson(filtered);
        } catch (Exception e) {
            log.warn("敏感词过滤JSON解析失败，返回原始内容", e);
            return json;
        }
    }

    /**
     * 判断场景分组是否开启敏感词过滤
     *
     * @param scene 敏感词过滤场景分组
     * @return true-开启过滤，false-关闭过滤
     */
    private static boolean isEnabled(SensitiveFilterScene scene) {
        try {
            SystemSettingProperties systemSettingProperties = SpringContextUtil.getBean(SystemSettingProperties.class);
            if (systemSettingProperties != null) {
                return systemSettingProperties.isSensitiveFilterEnabled(scene);
            }
        } catch (Exception ignored) {
        }
        //获取开关失败时默认开启，保持现状
        return true;
    }

    /**
     * 递归遍历 JSON 结构，对字符串值做敏感词过滤并重建结构。
     *
     * @param value 任意 JSON 节点（Map / List / 标量）
     * @return 过滤后的节点
     */
    @SuppressWarnings("unchecked")
    private static Object filterJsonValue(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> filtered = new LinkedHashMap<>(map.size());
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                Object entryValue = entry.getValue();
                if (entryValue instanceof String text) {
                    filtered.put(String.valueOf(entry.getKey()), SensitiveWordsFilter.filter(text));
                } else {
                    filtered.put(String.valueOf(entry.getKey()), filterJsonValue(entryValue));
                }
            }
            return filtered;
        }
        if (value instanceof List<?> list) {
            List<Object> filtered = new ArrayList<>(list.size());
            for (Object item : list) {
                if (item instanceof String text) {
                    filtered.add(SensitiveWordsFilter.filter(text));
                } else {
                    filtered.add(filterJsonValue(item));
                }
            }
            return filtered;
        }
        return value;
    }
}
