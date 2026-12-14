package cn.breeze.common.utils;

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

    /**
     * 是否大于。
     *
     * @param left  左值
     * @param right 右值
     * @return 是否大于
     */
    public static boolean isGreater(Number left, Number right) {
        if (left == null || right == null) {
            return false;
        }
        return toBigDecimal(left).compareTo(toBigDecimal(right)) > 0;
    }

    /**
     * 解析 int；无法解析时抛 IllegalArgumentException（查询参数非法应当立刻暴露）。
     *
     * @param text 文本
     * @return 结果
     */
    public static int parseInt(String text) {
        Integer parsed = toInt(text);
        if (parsed == null) {
            throw new IllegalArgumentException("无法解析为整数: " + text);
        }
        return parsed;
    }

    /**
     * 是否为整数（含负数、数字字符串）。
     *
     * @param value 值
     * @return 是否整数
     */
    public static boolean isInteger(Object value) {
        if (value == null) {
            return false;
        }
        if (value instanceof Integer || value instanceof Long || value instanceof Short) {
            return true;
        }
        String text = value.toString().trim();
        if (text.isEmpty()) {
            return false;
        }
        return text.matches("[-+]?\\d+");
    }

    /**
     * 相加。
     *
     * @param values 数值
     * @return 结果
     */
    public static double add(Number... values) {
        double total = 0D;
        if (values != null) {
            for (Number value : values) {
                if (value != null) {
                    total += value.doubleValue();
                }
            }
        }
        return total;
    }

    /**
     * 相乘。
     *
     * @param values 数值
     * @return 结果
     */
    public static double mul(Number... values) {
        double total = 1D;
        if (values != null) {
            for (Number value : values) {
                if (value == null) {
                    return 0D;
                }
                total *= value.doubleValue();
            }
        }
        return total;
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
