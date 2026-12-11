package cn.lili.modules.payment.kit.core.kit;

import static org.assertj.core.api.Assertions.assertThat;

import cn.lili.modules.payment.kit.core.enums.SignType;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 微信支付签名与报文转换的断言。
 *
 * <p>这三组规则错任何一条，表现都是"签名错误"（微信侧统一报这个，看不出原因），
 * 但根因完全不同：
 *
 * <ul>
 *   <li>**拼接顺序**：必须按 key 升序，且**排除 sign 字段本身**；
 *       顺序错了签名永远对不上，而入参 Map 的遍历顺序又恰好"看起来"是对的；
 *   <li>**大小写**：微信要求签名大写，Hutool 的 md5/hmac 返回小写，
 *       漏了 `toUpperCase()` 一样验不过；
 *   <li>**两种密钥后缀**：普通商户用 `&key=`，企业微信支付应用用 `&secret=`，混用就是错签。
 * </ul>
 *
 * <p>这里的期望值都用 JDK 原生 `MessageDigest` / `Mac` 独立算出，
 * 不复用被测代码，避免"自证自洽"。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class WxPayKitTest {

    private static final String PARTNER_KEY = "partner-key-123";
    private static final String SECRET = "app-secret-456";

    @DisplayName("md5：与 JDK 结果一致（小写 32 位）")
    @Test
    void md5MatchesJdk() throws Exception {
        assertThat(WxPayKit.md5("abc")).isEqualTo(jdkMd5("abc"));
    }

    @DisplayName("MD5 签名：按 key 升序拼接，尾部追加 &key=，结果大写")
    @Test
    void md5SignJoinsSortedParamsAndUppercases() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("b", "2");
        params.put("a", "1");

        String sign = WxPayKit.createSign(params, PARTNER_KEY, SignType.MD5);

        // 期望：md5("a=1&b=2&key=partner-key-123") 再转大写
        assertThat(sign).isEqualTo(jdkMd5("a=1&b=2&key=" + PARTNER_KEY).toUpperCase());
    }

    @DisplayName("签名与入参顺序无关（HashMap 的遍历顺序不影响结果）")
    @Test
    void signIsIndependentOfInsertionOrder() {
        Map<String, String> asc = new LinkedHashMap<>();
        asc.put("a", "1");
        asc.put("b", "2");
        Map<String, String> desc = new LinkedHashMap<>();
        desc.put("b", "2");
        desc.put("a", "1");

        assertThat(WxPayKit.createSign(asc, PARTNER_KEY, SignType.MD5))
                .isEqualTo(WxPayKit.createSign(desc, PARTNER_KEY, SignType.MD5));
    }

    @DisplayName("签名会从入参里移除 sign 字段（否则把自己也签进去，永远验不过）")
    @Test
    void signRemovesSignFieldFromParams() {
        Map<String, String> params = new HashMap<>();
        params.put("a", "1");
        params.put("sign", "stale-sign");

        WxPayKit.createSign(params, PARTNER_KEY, SignType.MD5);

        assertThat(params).doesNotContainKey("sign");
    }

    @DisplayName("企业微信支付：密钥后缀是 &secret=，与普通商户签名不同")
    @Test
    void secretSignUsesSecretSuffix() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("a", "1");

        String sign = WxPayKit.createSign(params, SECRET);

        assertThat(sign).isEqualTo(jdkMd5("a=1&secret=" + SECRET).toUpperCase());
        assertThat(sign).isNotEqualTo(WxPayKit.createSign(params, PARTNER_KEY, SignType.MD5));
    }

    @DisplayName("HMAC-SHA256 签名：与 JDK 结果一致（大写 64 位）")
    @Test
    void hmacSha256SignMatchesJdk() throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("a", "1");

        String sign = WxPayKit.createSign(params, PARTNER_KEY, SignType.HMACSHA256);

        assertThat(sign)
                .isEqualTo(jdkHmacSha256("a=1&key=" + PARTNER_KEY, PARTNER_KEY).toUpperCase());
        assertThat(sign).hasSize(64);
    }

    @DisplayName("验签：签名正确返回 true")
    @Test
    void verifyNotifyAcceptsCorrectSign() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("a", "1");
        String sign = WxPayKit.createSign(params, PARTNER_KEY, SignType.MD5);
        params.put("sign", sign);

        assertThat(WxPayKit.verifyNotify(params, PARTNER_KEY)).isTrue();
    }

    @DisplayName("验签：业务参数被改动后返回 false")
    @Test
    void verifyNotifyRejectsTamperedParams() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("total_fee", "100");
        String sign = WxPayKit.createSign(params, PARTNER_KEY, SignType.MD5);
        params.put("sign", sign);
        params.put("total_fee", "1");

        assertThat(WxPayKit.verifyNotify(params, PARTNER_KEY)).isFalse();
    }

    @DisplayName("验签：显式指定 HMAC-SHA256 时也能通过")
    @Test
    void verifyNotifyWithExplicitSignType() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("a", "1");
        // sign_type 本身参与签名，必须在算签名之前就在参数里
        params.put("sign_type", SignType.HMACSHA256.getType());
        String sign = WxPayKit.createSign(params, PARTNER_KEY, SignType.HMACSHA256);
        params.put("sign", sign);

        assertThat(WxPayKit.verifyNotify(params, PARTNER_KEY, SignType.HMACSHA256))
                .isTrue();
    }

    @DisplayName("buildSign：写入 sign 与 sign_type；不要 sign_type 时不写入")
    @Test
    void buildSignWritesSignAndOptionalSignType() {
        Map<String, String> withType = new LinkedHashMap<>();
        withType.put("a", "1");
        Map<String, String> built = WxPayKit.buildSign(withType, PARTNER_KEY, SignType.MD5);
        assertThat(built).containsKey("sign").containsKey("sign_type");
        assertThat(built.get("sign_type")).isEqualTo(SignType.MD5.getType());

        Map<String, String> withoutType = new LinkedHashMap<>();
        withoutType.put("a", "1");
        Map<String, String> built2 = WxPayKit.buildSign(withoutType, PARTNER_KEY, SignType.MD5, false);
        assertThat(built2).containsKey("sign").doesNotContainKey("sign_type");
    }

    @DisplayName("扫码付链接：六个占位符按顺序替换为签名/参数")
    @Test
    void bizPayUrlSubstitutesAllPlaceholders() {
        String url = WxPayKit.bizPayUrl("SIGN", "APPID", "MCHID", "PRODUCT", "TS", "NONCE");

        assertThat(url).doesNotContain("Temp");
        assertThat(url)
                .contains("sign=SIGN")
                .contains("appid=APPID")
                .contains("mch_id=MCHID")
                .contains("product_id=PRODUCT")
                .contains("time_stamp=TS")
                .contains("nonce_str=NONCE");
    }

    @DisplayName("replace：按传入顺序逐个替换占位符（占位符按正则处理）")
    @Test
    void replaceSubstitutesSequentially() {
        assertThat(WxPayKit.replace("?a=Temp&b=Temp", "Temp", "A", "B")).isEqualTo("?a=A&b=B");
    }

    @DisplayName("XML 互转：Map → XML → Map 还原")
    @Test
    void xmlRoundTrip() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("appid", "wx123");
        params.put("total_fee", "100");

        String xml = WxPayKit.toXml(params);
        assertThat(xml).contains("<appid>wx123</appid>").contains("<total_fee>100</total_fee>");
        assertThat(WxPayKit.xmlToMap(xml)).containsEntry("appid", "wx123").containsEntry("total_fee", "100");
    }

    @DisplayName("AES：加密后能解回原文（密钥取 md5 前 32 位小写）")
    @Test
    void aesRoundTrip() {
        String data = "{\"openid\":\"o1\",\"amount\":100}";

        String encrypted = WxPayKit.encryptData(data, "aes-key");

        assertThat(encrypted).isNotEqualTo(data);
        assertThat(WxPayKit.decryptData(encrypted, "aes-key")).isEqualTo(data);
    }

    @DisplayName("code 判断：只有 SUCCESS 算成功")
    @Test
    void codeIsOkOnlyAcceptsSuccess() {
        assertThat(WxPayKit.codeIsOk("SUCCESS")).isTrue();
        assertThat(WxPayKit.codeIsOk("FAIL")).isFalse();
        assertThat(WxPayKit.codeIsOk("")).isFalse();
        assertThat(WxPayKit.codeIsOk(null)).isFalse();
    }

    @DisplayName("随机串：32 位十六进制（去横线的 UUID）")
    @Test
    void generateStrIsUuidWithoutDashes() {
        String value = WxPayKit.generateStr();

        assertThat(value).hasSize(32).matches("[0-9a-f]{32}");
    }

    /**
     * 用 JDK 独立计算 MD5，避免复用被测代码。
     *
     * @param data 原文
     * @return 小写 16 进制摘要
     */
    private String jdkMd5(String data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("MD5");
        byte[] bytes = digest.digest(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    /**
     * 用 JDK 独立计算 HMAC-SHA256。
     *
     * @param data 原文
     * @param key  密钥
     * @return 小写 16 进制摘要
     */
    private String jdkHmacSha256(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] bytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
