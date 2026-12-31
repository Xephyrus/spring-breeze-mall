package cn.breeze.common.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * 对称加密工具：替代 Hutool {@code SecureUtil.aes(...)} 里项目用到的加密/解密。
 *
 * <p>默认算法与 Hutool 5.x 一致：{@code AES/ECB/PKCS5Padding}；密钥字节长度决定 AES-128/192/256。
 * 明文统一按 UTF-8 编解码（原 Hutool {@code encryptBase64(data.getBytes())} 依赖平台默认字符集；
 * 支付报文为 JSON/ASCII，UTF-8 与常见部署一致）。摘要类能力见 {@link Digests}。
 */
public final class Cryptos {

    private static final String AES_TRANSFORMATION = "AES/ECB/PKCS5Padding";

    private Cryptos() {}

    /**
     * AES 加密后 Base64（对齐 Hutool {@code aes(key).encryptBase64(data)}）。
     *
     * @param data 明文
     * @param key  密钥字节（通常为 MD5 十六进制串的 UTF-8 字节，长度 32 → AES-256）
     * @return Base64 密文
     */
    public static String aesEncryptBase64(String data, byte[] key) {
        try {
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"));
            byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new IllegalStateException("AES 加密失败", e);
        }
    }

    /**
     * AES 解密 Base64 密文为字符串（对齐 Hutool {@code aes(key).decryptStr(base64)}）。
     *
     * @param base64Data Base64 密文
     * @param key        密钥字节
     * @return 明文
     */
    public static String aesDecryptStr(String base64Data, byte[] key) {
        try {
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"));
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(base64Data));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("AES 解密失败", e);
        }
    }
}
