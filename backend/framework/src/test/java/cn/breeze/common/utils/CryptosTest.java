package cn.breeze.common.utils;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.jupiter.api.Test;

/**
 * 支付侧摘要/AES 对照：锁死与原 Hutool {@code SecureUtil} 对齐的输出形态。
 */
class CryptosTest {

    @Test
    void digestsAreStableLowercaseHex() {
        assertThat(Digests.md5Hex("breeze"))
                .isEqualTo(Digests.md5Hex("breeze"))
                .hasSize(32)
                .matches("[0-9a-f]+");
        assertThat(Digests.sha1Hex("breeze"))
                .isEqualTo(Digests.sha1Hex("breeze"))
                .hasSize(40)
                .matches("[0-9a-f]+");
        assertThat(Digests.hmacSha256Hex("secret", "payload"))
                .isEqualTo(Digests.hmacSha256Hex("secret", "payload"))
                .hasSize(64)
                .matches("[0-9a-f]+");
    }

    @Test
    void aesRoundTripUsesMd5DerivedKeyLikePayKit() {
        String key = "pay-secret";
        byte[] aesKey = Digests.md5Hex(key).toLowerCase().getBytes(StandardCharsets.UTF_8);
        String cipher = Cryptos.aesEncryptBase64("hello-pay", aesKey);
        assertThat(cipher).isNotBlank();
        assertThat(Cryptos.aesDecryptStr(cipher, aesKey)).isEqualTo("hello-pay");
    }

    @Test
    void aesCbcDecryptMatchesJdkPkcs5Padding() throws Exception {
        byte[] key = new byte[16];
        byte[] iv = new byte[16];
        for (int i = 0; i < 16; i++) {
            key[i] = (byte) i;
            iv[i] = (byte) (15 - i);
        }
        javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(
                javax.crypto.Cipher.ENCRYPT_MODE,
                new javax.crypto.spec.SecretKeySpec(key, "AES"),
                new javax.crypto.spec.IvParameterSpec(iv));
        byte[] encrypted = cipher.doFinal("wechat-phone".getBytes(StandardCharsets.UTF_8));
        assertThat(new String(Cryptos.aesCbcDecrypt(encrypted, key, iv), StandardCharsets.UTF_8))
                .isEqualTo("wechat-phone");
    }

    @Test
    void sha1FileAndStreamMatchStringDigest() throws Exception {
        var tmp = Files.createTempFile("sha1-", ".txt");
        try {
            Files.writeString(tmp, "breeze-pay", StandardCharsets.UTF_8);
            String fromString = Digests.sha1Hex("breeze-pay");
            assertThat(Digests.sha1Hex(tmp.toFile())).isEqualTo(fromString);
            try (var in = Files.newInputStream(tmp)) {
                assertThat(Digests.sha1Hex(in)).isEqualTo(fromString);
            }
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
