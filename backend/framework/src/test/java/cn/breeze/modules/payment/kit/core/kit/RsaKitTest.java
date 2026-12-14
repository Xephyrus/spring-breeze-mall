package cn.breeze.modules.payment.kit.core.kit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * RSA 加解密与签名的往返断言。
 *
 * <p>这个类直接用在**支付回调验签**与**敏感字段加密**上，错一处就是钱进不来或数据泄露。
 * 三处最容易错、且错了不一定报错：
 *
 * <ul>
 *   <li>**分段长度**：1024 位 RSA 单块最多加密 117 字节、解密 128 字节。分段边界算错，
 *       长报文会被截断或抛 `IllegalBlockSizeException`——而短报文仍然正常，测试很容易漏；
 *   <li>**填充模式**：微信链路用 OAEP-SHA1，其他链路用 PKCS#1。两者密文不互通，
 *       用错填充会导致解出来的不是原文（或直接解密失败）；
 *   <li>**签名/验签必须成对**：私钥签名用 SHA256withRSA，验签也要同算法；
 *       内容或签名被篡改一个字节就必须返回 false，而不是抛异常。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class RsaKitTest {

    /** 1024 位 RSA 单块可加密的最大明文长度 */
    private static final int MAX_ENCRYPT_BLOCK = 117;

    private static String publicKeyStr;
    private static String privateKeyStr;

    @BeforeAll
    static void generateKeys() throws Exception {
        Map<String, String> keys = RsaKit.getKeys();
        publicKeyStr = keys.get("publicKey");
        privateKeyStr = keys.get("privateKey");
    }

    @DisplayName("生成密钥对：公钥私钥都非空且可反解")
    @Test
    void getKeysReturnsUsablePair() throws Exception {
        assertThat(publicKeyStr).isNotBlank();
        assertThat(privateKeyStr).isNotBlank();

        assertThat(RsaKit.loadPublicKey(publicKeyStr)).isNotNull();
        assertThat(RsaKit.loadPrivateKey(privateKeyStr)).isNotNull();
    }

    @DisplayName("短报文往返：公钥加密 → 私钥解密还原原文")
    @Test
    void shortPayloadRoundTrip() throws Exception {
        String content = "我是,I am ";

        String encrypted = RsaKit.encryptByPublicKey(content, publicKeyStr);
        String decrypted = RsaKit.decryptByPrivateKey(encrypted, privateKeyStr);

        assertThat(decrypted).isEqualTo(content);
    }

    @DisplayName("长报文（超过单块 117 字节）：分段加密后仍能完整还原")
    @Test
    void longPayloadRoundTripAcrossBlocks() throws Exception {
        // 300 字节 ≈ 3 个加密块，分段边界算错就会截断或抛异常
        String content = "a".repeat(300);

        String encrypted = RsaKit.encryptByPublicKey(content, publicKeyStr);
        String decrypted = RsaKit.decryptByPrivateKey(encrypted, privateKeyStr);

        assertThat(decrypted).isEqualTo(content);
    }

    @DisplayName("恰好一个块边界（117 字节）：不多分一块也不截断")
    @Test
    void payloadExactlyOneBlockRoundTrip() throws Exception {
        String content = "b".repeat(MAX_ENCRYPT_BLOCK);

        String decrypted = RsaKit.decryptByPrivateKey(RsaKit.encryptByPublicKey(content, publicKeyStr), privateKeyStr);

        assertThat(decrypted).isEqualTo(content);
    }

    @DisplayName("超过一个块一个字节（118 字节）：必须分两块")
    @Test
    void payloadOneByteOverBlockRoundTrip() throws Exception {
        String content = "c".repeat(MAX_ENCRYPT_BLOCK + 1);

        String decrypted = RsaKit.decryptByPrivateKey(RsaKit.encryptByPublicKey(content, publicKeyStr), privateKeyStr);

        assertThat(decrypted).isEqualTo(content);
    }

    @DisplayName("微信链路（OAEP-SHA1）：加解密互通，且与 PKCS1 密文不通用")
    @Test
    void wechatOaepRoundTripDiffersFromPkcs1() throws Exception {
        String content = "wx-payload";

        String oaep = RsaKit.encryptByPublicKeyByWx(content, publicKeyStr);
        assertThat(RsaKit.decryptByPrivateKeyByWx(oaep, privateKeyStr)).isEqualTo(content);

        // PKCS1 解 OAEP 密文必须失败（填充模式不通用，混用就是解密出垃圾或抛异常）
        assertThatThrownBy(() -> RsaKit.decryptByPrivateKey(oaep, privateKeyStr))
                .isInstanceOf(Exception.class);
    }

    @DisplayName("签名与验签：私钥签名、公钥验签通过")
    @Test
    void signAndVerifyWithStringKeys() throws Exception {
        String content = "orderSn=O-1&amount=100";

        String sign = RsaKit.encryptByPrivateKey(content, privateKeyStr);

        assertThat(RsaKit.checkByPublicKey(content, sign, publicKeyStr)).isTrue();
    }

    @DisplayName("验签：内容被改动一个字节就失败（不能把篡改当合法）")
    @Test
    void verifyFailsWhenContentTampered() throws Exception {
        String content = "orderSn=O-1&amount=100";
        String sign = RsaKit.encryptByPrivateKey(content, privateKeyStr);

        assertThat(RsaKit.checkByPublicKey("orderSn=O-1&amount=101", sign, publicKeyStr))
                .isFalse();
    }

    @DisplayName("验签：签名被改动就失败")
    @Test
    void verifyFailsWhenSignatureTampered() throws Exception {
        String content = "orderSn=O-1";
        byte[] signBytes = java.util.Base64.getDecoder().decode(RsaKit.encryptByPrivateKey(content, privateKeyStr));
        // 翻转中间一个字节后重新编码：保持长度合法，确保测的是"签名不对"而不是"长度不对"
        signBytes[signBytes.length / 2] ^= 0x01;
        String tampered = java.util.Base64.getEncoder().encodeToString(signBytes);

        assertThat(RsaKit.checkByPublicKey(content, tampered, publicKeyStr)).isFalse();
    }

    @DisplayName("验签：签名长度非法时抛异常（调用方要 catch，不能当成 false）")
    @Test
    void malformedSignatureThrows() throws Exception {
        String content = "orderSn=O-1";
        String sign = RsaKit.encryptByPrivateKey(content, privateKeyStr);
        // 直接把签名截短一个字符：Base64 解码后长度不对
        String truncated = sign.substring(0, sign.length() - 2);

        assertThatThrownBy(() -> RsaKit.checkByPublicKey(content, truncated, publicKeyStr))
                .isInstanceOf(java.security.SignatureException.class);
    }

    @DisplayName("密钥对象重载：签名/验签结果与字符串重载一致")
    @Test
    void signAndVerifyWithKeyObjects() throws Exception {
        String content = "orderSn=O-2";
        PrivateKey privateKey = RsaKit.loadPrivateKey(privateKeyStr);
        PublicKey publicKey = RsaKit.loadPublicKey(publicKeyStr);

        String sign = RsaKit.encryptByPrivateKey(content, privateKey);

        assertThat(RsaKit.checkByPublicKey(content, sign, publicKey)).isTrue();
    }

    @DisplayName("非法密钥：给出可读原因，而不是裸的 InvalidKeySpecException")
    @Test
    void invalidKeysReportReadableReason() {
        String garbage = java.util.Base64.getEncoder().encodeToString("not-a-key".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> RsaKit.loadPublicKey(garbage)).hasMessageContaining("公钥非法");
        assertThatThrownBy(() -> RsaKit.loadPrivateKey(garbage)).hasMessageContaining("私钥非法");
    }

    @DisplayName("按模与指数构造公钥：与生成的公钥同模数，可用于验签")
    @Test
    void publicKeyFromModulusAndExponentVerifiesSignature() throws Exception {
        RSAPublicKey original = (RSAPublicKey) RsaKit.loadPublicKey(publicKeyStr);
        RSAPublicKey rebuilt = RsaKit.getPublicKey(
                original.getModulus().toString(), original.getPublicExponent().toString());

        assertThat(rebuilt).isNotNull();
        assertThat(rebuilt.getModulus()).isEqualTo(original.getModulus());

        String content = "modulus-check";
        String sign = RsaKit.encryptByPrivateKey(content, privateKeyStr);
        assertThat(RsaKit.checkByPublicKey(content, sign, RsaKit.getPublicKeyStr(rebuilt)))
                .isTrue();
    }

    @DisplayName("模数非法：返回 null 而不是抛异常（保持原契约）")
    @Test
    void invalidModulusReturnsNull() {
        assertThat(RsaKit.getPublicKey("not-a-number", "65537")).isNull();
    }
}
