package cn.breeze.modules.payment.kit.core.kit;

import static org.assertj.core.api.Assertions.assertThat;

import cn.breeze.modules.payment.kit.core.enums.RequestMethodEnums;
import cn.breeze.modules.payment.kit.core.enums.SignType;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.ArrayList;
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

    @DisplayName("JSAPI 二次签名：paySign 可用 JDK 独立复算出来")
    @Test
    void prepayIdCreateSignIsIndependentlyReproducible() throws Exception {
        Map<String, String> params = WxPayKit.prepayIdCreateSign("PREPAY-1", "wx-app", PARTNER_KEY, SignType.MD5);

        assertThat(params).containsKeys("appId", "timeStamp", "nonceStr", "package", "signType", "paySign");
        assertThat(params.get("package")).isEqualTo("prepay_id=PREPAY-1");
        assertThat(params.get("signType")).isEqualTo(SignType.MD5.getType());
        // 用 JDK 独立复算：paySign 不参与签名
        assertThat(params.get("paySign")).isEqualTo(expectedMd5Sign(params, PARTNER_KEY, "paySign"));
    }

    @DisplayName("APP 二次签名：package 固定 Sign=WXPay，sign 可独立复算")
    @Test
    void appPrepayIdCreateSignIsIndependentlyReproducible() throws Exception {
        Map<String, String> params = WxPayKit.appPrepayIdCreateSign("wx-app", "mch-1", "PREPAY-1", PARTNER_KEY, null);

        assertThat(params.get("package")).isEqualTo("Sign=WXPay");
        assertThat(params.get("partnerid")).isEqualTo("mch-1");
        // signType 为 null 时默认 MD5
        assertThat(params.get("sign")).isEqualTo(expectedMd5Sign(params, PARTNER_KEY, "sign"));
    }

    @DisplayName("小程序二次签名：paySign 可独立复算")
    @Test
    void miniAppPrepayIdCreateSignIsIndependentlyReproducible() throws Exception {
        Map<String, String> params =
                WxPayKit.miniAppPrepayIdCreateSign("wx-app", "PREPAY-1", PARTNER_KEY, SignType.MD5);

        assertThat(params.get("package")).isEqualTo("prepay_id=PREPAY-1");
        assertThat(params.get("paySign")).isEqualTo(expectedMd5Sign(params, PARTNER_KEY, "paySign"));
    }

    @DisplayName("v3 授权头：按微信规范拼出五个字段")
    @Test
    void buildAuthorizationHasExpectedShape() throws Exception {
        KeyPairHolder keys = KeyPairHolder.create();
        String header = WxPayKit.buildAuthorization(
                RequestMethodEnums.POST,
                "/v3/pay/transactions/jsapi",
                "mch-1",
                "SERIAL-1",
                keys.privateKey,
                "{\"a\":1}",
                "nonce-1",
                1700000000L,
                "WECHATPAY2-SHA256-RSA2048");

        assertThat(header).startsWith("WECHATPAY2-SHA256-RSA2048 ");
        assertThat(header)
                .contains("mchid=\"mch-1\"")
                .contains("serial_no=\"SERIAL-1\"")
                .contains("nonce_str=\"nonce-1\"")
                .contains("timestamp=\"1700000000\"")
                .contains("signature=\"");
    }

    @DisplayName("v3 授权头：signature 可用公钥按规范消息独立验签通过")
    @Test
    void buildAuthorizationSignatureVerifiesWithPublicKey() throws Exception {
        KeyPairHolder keys = KeyPairHolder.create();
        String body = "{\"amount\":100}";
        String nonce = "nonce-2";
        long ts = 1700000001L;

        String header = WxPayKit.buildAuthorization(
                RequestMethodEnums.POST,
                "/v3/refund/domestic/refunds",
                "mch-1",
                "SERIAL-1",
                keys.privateKey,
                body,
                nonce,
                ts,
                "WECHATPAY2-SHA256-RSA2048");

        String signatureB64 = extractField(header, "signature");
        // 微信 v3 规范：METHOD\nURL\nTIMESTAMP\nNONCE\nBODY\n
        String message = "POST\n/v3/refund/domestic/refunds\n" + ts + "\n" + nonce + "\n" + body + "\n";

        Signature verifier = Signature.getInstance("SHA256withRSA");
        verifier.initVerify(keys.publicKey);
        verifier.update(message.getBytes(StandardCharsets.UTF_8));
        assertThat(verifier.verify(java.util.Base64.getDecoder().decode(signatureB64)))
                .isTrue();
    }

    @DisplayName("v3 授权：请求体不同则签名不同（防复用旧签名）")
    @Test
    void authorizationSignatureDiffersByBody() throws Exception {
        KeyPairHolder keys = KeyPairHolder.create();

        String a = WxPayKit.buildAuthorization(
                RequestMethodEnums.POST, "/v3/x", "mch-1", "S-1", keys.privateKey, "{\"a\":1}", "n", 1700000000L, "T");
        String b = WxPayKit.buildAuthorization(
                RequestMethodEnums.POST, "/v3/x", "mch-1", "S-1", keys.privateKey, "{\"a\":2}", "n", 1700000000L, "T");

        assertThat(extractField(a, "signature")).isNotEqualTo(extractField(b, "signature"));
    }

    @DisplayName("v3 授权便捷重载：自动生成 nonce 与当前秒级时间戳")
    @Test
    void buildAuthorizationConvenienceOverload() throws Exception {
        KeyPairHolder keys = KeyPairHolder.create();
        long before = System.currentTimeMillis() / 1000;

        String header = WxPayKit.buildAuthorization(
                RequestMethodEnums.GET, "/v3/certificates", "mch-1", "SERIAL-1", keys.privateKey, "");

        long ts = Long.parseLong(extractField(header, "timestamp"));
        assertThat(ts).isBetween(before - 2, before + 2);
        assertThat(extractField(header, "nonce_str")).hasSize(32);
    }

    @DisplayName("getAuthorization：字段按 key 升序、逗号分隔、值带引号")
    @Test
    void getAuthorizationJoinsFieldsInOrder() {
        String header = PayKit.getAuthorization("mch", "serial", "nonce", "123", "sig", "TYPE");

        assertThat(header)
                .isEqualTo(
                        "TYPE mchid=\"mch\",nonce_str=\"nonce\",serial_no=\"serial\",signature=\"sig\",timestamp=\"123\"");
    }

    /**
     * 用 JDK 独立复算 MD5 签名（排除指定字段），不复用被测代码。
     *
     * @param params    参与签名的参数
     * @param key       密钥
     * @param exclude   不参与签名的字段名
     * @return 大写签名
     */
    private String expectedMd5Sign(Map<String, String> params, String key, String exclude) throws Exception {
        ArrayList<String> keys = new ArrayList<>(params.keySet());
        keys.remove(exclude);
        java.util.Collections.sort(keys);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < keys.size(); i++) {
            if (i > 0) sb.append("&");
            sb.append(keys.get(i)).append("=").append(params.get(keys.get(i)));
        }
        sb.append("&key=").append(key);
        return jdkMd5(sb.toString()).toUpperCase();
    }

    /**
     * 从 Authorization 头里取出某个字段的值。
     *
     * @param header 授权头
     * @param field  字段名
     * @return 字段值
     */
    private String extractField(String header, String field) {
        String marker = field + "=\"";
        int start = header.indexOf(marker);
        assertThat(start).isGreaterThanOrEqualTo(0);
        int from = start + marker.length();
        return header.substring(from, header.indexOf('"', from));
    }

    /** 一次性生成的 RSA 密钥对，供 v3 授权测试使用 */
    private record KeyPairHolder(PrivateKey privateKey, PublicKey publicKey) {
        static KeyPairHolder create() throws Exception {
            java.util.Map<String, String> keys = RsaKit.getKeys();
            return new KeyPairHolder(
                    RsaKit.loadPrivateKey(keys.get("privateKey")), RsaKit.loadPublicKey(keys.get("publicKey")));
        }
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
