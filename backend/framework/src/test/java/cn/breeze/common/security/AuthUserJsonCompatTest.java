package cn.breeze.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.payment.kit.plugin.wechat.WechatTransferSupport.MerchantTransferWithAuthorizationRequest;
import org.junit.jupiter.api.Test;

/**
 * 锁死 AuthUser / 微信转账请求在 Gson→JsonUtil 迁移后的字段名兼容。
 */
class AuthUserJsonCompatTest {

    @Test
    void authUserRoundTripKeepsRoleAndFlags() {
        AuthUser user = AuthUser.builder()
                .id("1")
                .username("u")
                .nickName("n")
                .face("f")
                .role(UserEnums.MEMBER)
                .longTerm(true)
                .isSuper(true)
                .storeId("s1")
                .build();
        AuthUser parsed = JsonUtil.parseObject(JsonUtil.toJson(user), AuthUser.class);
        assertThat(parsed.getId()).isEqualTo("1");
        assertThat(parsed.getRole()).isEqualTo(UserEnums.MEMBER);
        assertThat(parsed.getLongTerm()).isTrue();
        assertThat(parsed.getIsSuper()).isTrue();
        assertThat(parsed.getStoreId()).isEqualTo("s1");
    }

    @Test
    void authUserParsesLegacyGsonShapedClaim() {
        // 旧 Gson 按字段名输出的形态；顺序无关，关键是字段名可被 Jackson 读回
        String legacy =
                "{\"face\":\"f\",\"id\":\"1\",\"isSuper\":true,\"longTerm\":false,\"nickName\":\"n\",\"role\":\"MEMBER\",\"username\":\"u\"}";
        AuthUser parsed = JsonUtil.parseObject(legacy, AuthUser.class);
        assertThat(parsed.getUsername()).isEqualTo("u");
        assertThat(parsed.getRole()).isEqualTo(UserEnums.MEMBER);
        assertThat(parsed.getIsSuper()).isTrue();
        assertThat(parsed.getLongTerm()).isFalse();
    }

    @Test
    void wechatTransferRequestKeepsSnakeCaseJsonNames() {
        MerchantTransferWithAuthorizationRequest req = new MerchantTransferWithAuthorizationRequest();
        req.setAppid("wx123");
        req.setOutBillNo("out-1");
        req.setTransferAmount(100L);
        req.setOpenid("oid");
        String json = JsonUtil.toJson(req);
        assertThat(json)
                .contains("\"appid\":\"wx123\"")
                .contains("\"out_bill_no\":\"out-1\"")
                .contains("\"transfer_amount\":100")
                .contains("\"openid\":\"oid\"")
                .doesNotContain("outBillNo")
                .doesNotContain("transferAmount");
    }
}
