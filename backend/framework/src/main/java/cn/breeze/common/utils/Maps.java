package cn.breeze.common.utils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Map 工具：替代 Hutool 的 {@code MapUtil} 中项目实际用到的能力。
 *
 * @author Bulishi
 */
public final class Maps {

    private Maps() {}

    /**
     * 按 value 排序，返回保序 Map（value 为 null 的排在最后，不参与比较）。
     *
     * @param source    源 Map
     * @param ascending 是否升序
     * @param <K>       键类型
     * @param <V>       值类型（必须实现 {@link Comparable}）
     * @return 排序后的 LinkedHashMap
     */
    public static <K, V extends Comparable<? super V>> Map<K, V> sortByValue(Map<K, V> source, boolean ascending) {
        Map<K, V> result = new LinkedHashMap<>();
        if (source == null || source.isEmpty()) {
            return result;
        }
        List<Map.Entry<K, V>> entries = new ArrayList<>(source.entrySet());
        entries.sort((left, right) -> {
            V leftValue = left.getValue();
            V rightValue = right.getValue();
            if (leftValue == null && rightValue == null) {
                return 0;
            }
            if (leftValue == null) {
                return 1;
            }
            if (rightValue == null) {
                return -1;
            }
            return ascending ? leftValue.compareTo(rightValue) : rightValue.compareTo(leftValue);
        });
        for (Map.Entry<K, V> entry : entries) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }
}
