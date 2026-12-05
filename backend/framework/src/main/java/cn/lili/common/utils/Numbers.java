package cn.lili.common.utils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 数值转换工具：替代 Hutool 的 {@code Convert} 中的常用转换。
 *
 * <p>语义与原 Hutool 保持一致：转换失败返回 {@code null}（带默认值的重载返回默认值），
 * 不抛异常。只覆盖项目实际用到的 {@code toInt/toLong/toDouble/toBigDecimal/toStr/toIntArray}。
 *
 * @author Bulishi
 */
public final class Numbers {

    private Numbers() {}

    /**
     * 转 Integer，失败返回 null。
     *
     * @param value 值
     * @return 结果
     */
    public static Integer toInt(Object value) {
        Long parsed = parseLong(value);
        return parsed == null ? null : parsed.intValue();
    }

    /**
     * 转 int，失败返回默认值。
     *
     * @param value        值
     * @param defaultValue 默认值
     * @return 结果
     */
    public static int toInt(Object value, int defaultValue) {
        Integer parsed = toInt(value);
        return parsed == null ? defaultValue : parsed;
    }

    /**
     * 转 Long，失败返回 null。
     *
     * @param value 值
     * @return 结果
     */
    public static Long toLong(Object value) {
        return parseLong(value);
    }

    /**
     * 转 long，失败返回默认值。
     *
     * @param value        值
     * @param defaultValue 默认值
     * @return 结果
     */
    public static long toLong(Object value, long defaultValue) {
        Long parsed = parseLong(value);
        return parsed == null ? defaultValue : parsed;
    }

    /**
     * 转 Double，失败返回 null。
     *
     * @param value 值
     * @return 结果
     */
    public static Double toDouble(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        try {
            return Double.parseDouble(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 转 double，失败返回默认值。
     *
     * @param value        值
     * @param defaultValue 默认值
     * @return 结果
     */
    public static double toDouble(Object value, double defaultValue) {
        Double parsed = toDouble(value);
        return parsed == null ? defaultValue : parsed;
    }

    /**
     * 转 BigDecimal，失败返回 null。
     *
     * @param value 值
     * @return 结果
     */
    public static BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return new BigDecimal(number.toString());
        }
        try {
            return new BigDecimal(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 转字符串，null 返回 null。
     *
     * @param value 值
     * @return 结果
     */
    public static String toStr(Object value) {
        return value == null ? null : value.toString();
    }

    /**
     * 转字符串，null 返回默认值。
     *
     * @param value        值
     * @param defaultValue 默认值
     * @return 结果
     */
    public static String toStr(Object value, String defaultValue) {
        return value == null ? defaultValue : value.toString();
    }

    /**
     * 转 int 数组：支持数组与逗号分隔字符串，非法项按 0 处理（与原 Hutool 行为一致）。
     *
     * @param value 值
     * @return 结果数组
     */
    public static Integer[] toIntArray(Object value) {
        List<Integer> result = new ArrayList<>();
        if (value == null) {
            return new Integer[0];
        }
        if (value instanceof Object[] array) {
            for (Object item : array) {
                Integer parsed = toInt(item);
                result.add(parsed == null ? Integer.valueOf(0) : parsed);
            }
        } else if (value instanceof Iterable<?> iterable) {
            for (Object item : iterable) {
                Integer parsed = toInt(item);
                result.add(parsed == null ? Integer.valueOf(0) : parsed);
            }
        } else {
            for (String item : value.toString().split(",")) {
                Integer parsed = toInt(item.trim());
                result.add(parsed == null ? Integer.valueOf(0) : parsed);
            }
        }
        return result.toArray(new Integer[0]);
    }

    private static Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        String text = value.toString().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            try {
                return (long) Double.parseDouble(text);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
    }
}
