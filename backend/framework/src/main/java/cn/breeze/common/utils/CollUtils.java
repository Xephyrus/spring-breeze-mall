package cn.breeze.common.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 集合工具：替代 Hutool 的 {@code CollUtil}。
 *
 * <p>只保留项目实际用到的方法，基于 JDK 实现。空值判断同时支持
 * {@link Collection}、{@link Map} 与数组，便于替换原调用点。
 *
 * @author Bulishi
 */
public final class CollUtils {

    private CollUtils() {}

    /**
     * 集合是否为空。
     *
     * @param collection 集合
     * @return 是否为空
     */
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * 集合是否非空。
     *
     * @param collection 集合
     * @return 是否非空
     */
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }

    /**
     * Map 是否为空。
     *
     * @param map Map
     * @return 是否为空
     */
    public static boolean isEmpty(Map<?, ?> map) {
        return map == null || map.isEmpty();
    }

    /**
     * Map 是否非空。
     *
     * @param map Map
     * @return 是否非空
     */
    public static boolean isNotEmpty(Map<?, ?> map) {
        return !isEmpty(map);
    }

    /**
     * 数组是否为空。
     *
     * @param array 数组
     * @return 是否为空
     */
    public static boolean isEmpty(Object[] array) {
        return array == null || array.length == 0;
    }

    /**
     * 数组是否非空。
     *
     * @param array 数组
     * @return 是否非空
     */
    public static boolean isNotEmpty(Object[] array) {
        return !isEmpty(array);
    }

    /**
     * 可迭代对象是否为空（无法判断时不视为空）。
     *
     * @param iterable 可迭代对象
     * @return 是否为空
     */
    public static boolean isEmpty(Iterable<?> iterable) {
        if (iterable == null) {
            return true;
        }
        if (iterable instanceof Collection<?> collection) {
            return collection.isEmpty();
        }
        return !iterable.iterator().hasNext();
    }

    /**
     * 可迭代对象是否非空。
     *
     * @param iterable 可迭代对象
     * @return 是否非空
     */
    public static boolean isNotEmpty(Iterable<?> iterable) {
        return !isEmpty(iterable);
    }

    /**
     * 由可变参数构造可变列表（等价于 {@code CollUtil.newArrayList}）。
     *
     * @param values 元素
     * @param <T>    元素类型
     * @return 列表
     */
    @SafeVarargs
    public static <T> List<T> newArrayList(T... values) {
        List<T> list = new ArrayList<>(values == null ? 0 : values.length);
        if (values != null) {
            for (T value : values) {
                list.add(value);
            }
        }
        return list;
    }

    /**
     * 用分隔符拼接集合元素（跳过 null）。
     *
     * @param values    集合
     * @param separator 分隔符
     * @param <T>       元素类型
     * @return 结果
     */
    public static <T> String join(Iterable<T> values, CharSequence separator) {
        return Strings.join(separator, values);
    }
}
