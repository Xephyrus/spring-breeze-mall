package cn.breeze.common.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 摘要工具：替代 Hutool 的 {@code DigestUtil} 里项目用到的几个方法。
 *
 * <p>只做消息摘要（MD5/SHA-1/SHA-256），不包含加密；需要加密请用 {@code Cryptos}（待建）。
 * 输出统一为小写十六进制，与原 Hutool 行为一致。
 *
 * @author Bulishi
 */
public final class Digests {

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private Digests() {}

    /**
     * MD5 十六进制摘要。
     *
     * @param text 文本
     * @return 摘要
     */
    public static String md5Hex(String text) {
        return hex(digest("MD5", text.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * MD5 十六进制摘要。
     *
     * @param data 字节
     * @return 摘要
     */
    public static String md5Hex(byte[] data) {
        return hex(digest("MD5", data));
    }

    /**
     * SHA-1 十六进制摘要。
     *
     * @param text 文本
     * @return 摘要
     */
    public static String sha1Hex(String text) {
        return hex(digest("SHA-1", text.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * SHA-1 十六进制摘要。
     *
     * @param data 字节
     * @return 摘要
     */
    public static String sha1Hex(byte[] data) {
        return hex(digest("SHA-1", data));
    }

    /**
     * SHA-256 十六进制摘要。
     *
     * @param text 文本
     * @return 摘要
     */
    public static String sha256Hex(String text) {
        return hex(digest("SHA-256", text.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * SHA-256 十六进制摘要。
     *
     * @param data 字节
     * @return 摘要
     */
    public static String sha256Hex(byte[] data) {
        return hex(digest("SHA-256", data));
    }

    /**
     * HMAC-SHA256 十六进制摘要。
     *
     * @param key  密钥
     * @param text 文本
     * @return 摘要
     */
    public static String hmacSha256Hex(String key, String text) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            mac.init(new javax.crypto.spec.SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return hex(mac.doFinal(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("HmacSHA256 计算失败", e);
        }
    }

    private static byte[] digest(String algorithm, byte[] data) {
        try {
            return MessageDigest.getInstance(algorithm).digest(data);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("摘要算法不可用: " + algorithm, e);
        }
    }

    private static String hex(byte[] bytes) {
        char[] chars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int value = bytes[i] & 0xFF;
            chars[i * 2] = HEX[value >>> 4];
            chars[i * 2 + 1] = HEX[value & 0x0F];
        }
        return new String(chars);
    }
}
