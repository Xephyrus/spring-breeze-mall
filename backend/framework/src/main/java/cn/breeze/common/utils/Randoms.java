package cn.breeze.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 随机值工具：替代 Hutool 的 {@code RandomUtil} 中项目实际用到的几个方法。
 *
 * <p>安全敏感场景（卡密、分享码、核销码）用 {@link SecureRandom}；
 * 非安全场景（编号后缀、随机金额）用 {@link ThreadLocalRandom}。
 *
 * @author Bulishi
 */
public final class Randoms {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final char[] UPPER_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();

    private Randoms() {}

    /**
     * 生成指定长度的大写字母 + 数字随机串（用于卡密、分享码等）。
     *
     * @param length 长度
     * @return 随机串
     */
    public static String randomStringUpper(int length) {
        if (length <= 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(UPPER_ALPHABET[SECURE_RANDOM.nextInt(UPPER_ALPHABET.length)]);
        }
        return builder.toString();
    }

    /**
     * 生成指定长度的数字随机串（可含前导 0）。
     *
     * @param length 长度
     * @return 随机数字串
     */
    public static String randomNumbers(int length) {
        if (length <= 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(SECURE_RANDOM.nextInt(10));
        }
        return builder.toString();
    }

    /**
     * 生成 [min, max) 之间的随机 long。
     *
     * @param min 最小值（含）
     * @param max 最大值（不含）
     * @return 随机值
     */
    public static long randomLong(long min, long max) {
        return ThreadLocalRandom.current().nextLong(min, max);
    }

    /**
     * 生成 [min, max) 之间的随机 BigDecimal（保留 2 位小数，向下取整）。
     *
     * @param min 最小值（含）
     * @param max 最大值（不含）
     * @return 随机金额
     */
    public static BigDecimal randomBigDecimal(BigDecimal min, BigDecimal max) {
        if (min == null || max == null || min.compareTo(max) >= 0) {
            return min == null ? BigDecimal.ZERO : min;
        }
        BigDecimal range = max.subtract(min);
        double ratio = ThreadLocalRandom.current().nextDouble();
        return min.add(range.multiply(BigDecimal.valueOf(ratio))).setScale(2, RoundingMode.DOWN);
    }
}
