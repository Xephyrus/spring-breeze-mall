package cn.breeze.modules.connect.request;

import cn.breeze.cache.Cache;
import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.utils.HttpUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Numbers;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.utils.UrlBuilder;
import cn.breeze.modules.connect.config.AuthConfig;
import cn.breeze.modules.connect.config.ConnectAuthEnum;
import cn.breeze.modules.connect.entity.dto.AuthCallback;
import cn.breeze.modules.connect.entity.dto.AuthResponse;
import cn.breeze.modules.connect.entity.dto.AuthToken;
import cn.breeze.modules.connect.entity.dto.ConnectAuthUser;
import cn.breeze.modules.connect.entity.enums.AuthResponseStatus;
import cn.breeze.modules.connect.entity.enums.AuthUserGender;
import cn.breeze.modules.connect.entity.enums.ConnectEnum;
import cn.breeze.modules.connect.exception.AuthException;
import cn.breeze.modules.connect.util.GlobalAuthUtils;
import java.util.Map;
import tools.jackson.databind.JsonNode;

/**
 * qq登录
 *
 * @author yadong.zhang (yadong.zhang0415(a)gmail.com)
 * @author yangkai.shen (https://xkcoding.com)
 * @since 1.1.0
 */
public class BaseAuthQQRequest extends BaseAuthRequest {

    public BaseAuthQQRequest(AuthConfig config, Cache<Object> cache) {
        super(config, ConnectAuthEnum.QQ, cache);
    }

    @Override
    protected AuthToken getAccessToken(AuthCallback authCallback) {
        String response = doGetAuthorizationCode(authCallback.getCode());
        return getAuthToken(response);
    }

    @Override
    public AuthResponse<AuthToken> refresh(AuthToken authToken) {
        String response = new HttpUtils(config.getHttpConfig()).get(refreshTokenUrl(authToken.getRefreshToken()));
        return AuthResponse.<AuthToken>builder()
                .code(AuthResponseStatus.SUCCESS.getCode())
                .data(getAuthToken(response))
                .build();
    }

    @Override
    protected ConnectAuthUser getUserInfo(AuthToken authToken) {
        String openId = this.getOpenId(authToken);
        String response = doGetUserInfo(authToken);
        JsonNode object = JsonUtil.parseTree(response);
        if (object.path("ret").asInt() != 0) {
            throw new AuthException(object.path("msg").asString(null));
        }
        String avatar = object.path("figureurl_qq_2").asString(null);
        if (StringUtils.isEmpty(avatar)) {
            avatar = object.path("figureurl_qq_1").asString(null);
        }

        String location = String.format(
                "%s-%s",
                object.path("province").asString(null), object.path("city").asString(null));
        return ConnectAuthUser.builder()
                // 原始报文原样透传；JSONObject 本就是 Map，用 Map 承接，不把 JsonNode 带进实体
                .rawUserInfo(JsonUtil.parseMap(response))
                .username(object.path("nickname").asString(null))
                .nickname(object.path("nickname").asString(null))
                .avatar(avatar)
                .location(location)
                .uuid(openId)
                .gender(AuthUserGender.getRealGender(object.path("gender").asString(null)))
                .token(authToken)
                .source(ConnectEnum.QQ)
                .type(ClientTypeEnum.PC)
                .build();
    }

    /**
     * 获取QQ用户的OpenId，支持自定义是否启用查询unionid的功能，如果启用查询unionid的功能，
     * 那就需要开发者先通过邮件申请unionid功能，参考链接 {@see http://wiki.connect.qq.com/unionid%E4%BB%8B%E7%BB%8D}
     *
     * @param authToken 通过{@link BaseAuthQQRequest#getAccessToken(AuthCallback)}获取到的{@code authToken}
     * @return openId
     */
    private String getOpenId(AuthToken authToken) {
        String response = new HttpUtils(config.getHttpConfig())
                .get(UrlBuilder.fromBaseUrl("https://graph.qq.com/oauth2.0/me")
                        .queryParam("access_token", authToken.getAccessToken())
                        .queryParam("unionid", config.isUnionId() ? 1 : 0)
                        .build());
        String removePrefix = response.replace("callback(", "");
        String removeSuffix = removePrefix.replace(");", "");
        String openId = removeSuffix.trim();
        JsonNode object = JsonUtil.parseTree(openId);
        if (object.has("error")) {
            throw new AuthException(object.path("error").asString(null) + ":"
                    + object.path("error_description").asString(null));
        }
        authToken.setOpenId(object.path("openid").asString(null));
        if (object.has("unionid")) {
            authToken.setUnionId(object.path("unionid").asString(null));
        }
        return StringUtils.isEmpty(authToken.getUnionId()) ? authToken.getOpenId() : authToken.getUnionId();
    }

    /**
     * 返回获取userInfo的url
     *
     * @param authToken 用户授权token
     * @return 返回获取userInfo的url
     */
    @Override
    protected String userInfoUrl(AuthToken authToken) {
        return UrlBuilder.fromBaseUrl(source.userInfo())
                .queryParam("access_token", authToken.getAccessToken())
                .queryParam("oauth_consumer_key", config.getClientId())
                .queryParam("openid", authToken.getOpenId())
                .build();
    }

    private AuthToken getAuthToken(String response) {
        Map<String, String> accessTokenObject = GlobalAuthUtils.parseStringToMap(response);
        if (!accessTokenObject.containsKey("access_token") || accessTokenObject.containsKey("code")) {
            throw new AuthException(accessTokenObject.get("msg"));
        }
        return AuthToken.builder()
                .accessToken(accessTokenObject.get("access_token"))
                .expireIn(Numbers.toInt(accessTokenObject.getOrDefault("expires_in", "0")))
                .refreshToken(accessTokenObject.get("refresh_token"))
                .build();
    }

    @Override
    public String authorize(String state) {
        return UrlBuilder.fromBaseUrl(super.authorize(state))
                .queryParam("scope", "get_user_info")
                .build();
    }
}
