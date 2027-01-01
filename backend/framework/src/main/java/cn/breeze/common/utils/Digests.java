package cn.breeze.common.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 摘要工具：替代 Hutool 的 {@code DigestUtil}/{@code SecureUtil} 里项目用到的摘要方法。
 *
 * <p>只做消息摘要与 HMAC（MD5/SHA-1/SHA-256/HmacSHA256），不包含对称加密；加密见 {@link Cryptos}。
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
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException("HmacSHA256 计算失败", e);
        }
    }

    /**
     * 对输入流做 SHA-1（小写十六进制）。
     *
     * @param data 输入流（调用方负责关闭）
     * @return 摘要
     */
    public static String sha1Hex(java.io.InputStream data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = data.read(buffer)) >= 0) {
                if (read > 0) {
                    digest.update(buffer, 0, read);
                }
            }
            return hex(digest.digest());
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 流摘要失败", e);
        }
    }

    /**
     * 对文件做 SHA-1（小写十六进制）。
     *
     * @param file 文件
     * @return 摘要
     */
    public static String sha1Hex(java.io.File file) {
        try (java.io.InputStream in = new java.io.FileInputStream(file)) {
            return sha1Hex(in);
        } catch (IOException e) {
            throw new IllegalStateException("SHA-1 文件摘要失败", e);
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
