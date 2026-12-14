package cn.breeze.modules.connect.request;

import cn.breeze.cache.Cache;
import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.utils.HttpUtils;
import cn.breeze.common.utils.JsonUtil;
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
import tools.jackson.databind.JsonNode;

/**
 * 微信开放平台登录
 *
 * @author yangkai.shen (https://xkcoding.com)
 * @since 1.1.0
 */
public class BaseAuthWeChatRequest extends BaseAuthRequest {
    public BaseAuthWeChatRequest(AuthConfig config, Cache<Object> cache) {
        super(config, ConnectAuthEnum.WECHAT, cache);
    }

    /**
     * 微信的特殊性，此时返回的信息同时包含 openid 和 access_token
     *
     * @param authCallback 回调返回的参数
     * @return 所有信息
     */
    @Override
    protected AuthToken getAccessToken(AuthCallback authCallback) {
        return this.getToken(accessTokenUrl(authCallback.getCode()));
    }

    @Override
    protected ConnectAuthUser getUserInfo(AuthToken authToken) {
        String openId = authToken.getOpenId();

        String response = doGetUserInfo(authToken);
        JsonNode object = JsonUtil.parseTree(response);

        this.checkResponse(object);

        String location = String.format(
                "%s-%s-%s",
                object.path("country").asString(null),
                object.path("province").asString(null),
                object.path("city").asString(null));

        if (object.has("unionid")) {
            authToken.setUnionId(object.path("unionid").asString(null));
        }

        return ConnectAuthUser.builder()
                // 原始报文原样透传；JSONObject 本就是 Map，用 Map 承接，不把 JsonNode 带进实体
                .rawUserInfo(JsonUtil.parseMap(response))
                .username(object.path("unionid").asString(null))
                .nickname(object.path("nickname").asString(null))
                .avatar(object.path("headimgurl").asString(null))
                .location(location)
                .uuid(openId)
                .gender(AuthUserGender.getWechatRealGender(object.path("sex").asString(null)))
                .token(authToken)
                .source(ConnectEnum.WECHAT)
                .type(ClientTypeEnum.H5)
                .build();
    }

    @Override
    public AuthResponse<AuthToken> refresh(AuthToken oldToken) {
        return AuthResponse.<AuthToken>builder()
                .code(AuthResponseStatus.SUCCESS.getCode())
                .data(this.getToken(refreshTokenUrl(oldToken.getRefreshToken())))
                .build();
    }

    /**
     * 检查响应内容是否正确
     *
     * @param object 请求响应内容
     */
    private void checkResponse(JsonNode object) {
        if (object.has("errcode")) {
            throw new AuthException(
                    object.path("errcode").asInt(), object.path("errmsg").asString(null));
        }
    }

    /**
     * 获取token，适用于获取access_token和刷新token
     *
     * @param accessTokenUrl 实际请求token的地址
     * @return token对象
     */
    private AuthToken getToken(String accessTokenUrl) {
        String response = new HttpUtils(config.getHttpConfig()).get(accessTokenUrl);
        JsonNode accessTokenObject = JsonUtil.parseTree(response);

        this.checkResponse(accessTokenObject);

        return AuthToken.builder()
                .accessToken(accessTokenObject.path("access_token").asString(null))
                .refreshToken(accessTokenObject.path("refresh_token").asString(null))
                .expireIn(accessTokenObject.path("expires_in").asInt())
                .openId(accessTokenObject.path("openid").asString(null))
                .build();
    }

    /**
     * 返回带{@code state}参数的授权url，授权回调时会带上这个{@code state}
     *
     * @param state state 验证授权流程的参数，可以防止csrf
     * @return 返回授权地址
     * @since 1.9.3
     */
    @Override
    public String authorize(String state) {
        return UrlBuilder.fromBaseUrl(source.authorize())
                .queryParam("appid", config.getClientId())
                .queryParam("redirect_uri", GlobalAuthUtils.urlEncode(config.getRedirectUri()))
                .queryParam("response_type", "code")
                .queryParam("scope", "snsapi_userinfo")
                .queryParam("state", getRealState(state).concat("#wechat_redirect"))
                .build();
    }

    /**
     * 返回获取accessToken的url
     *
     * @param code 授权码
     * @return 返回获取accessToken的url
     */
    @Override
    protected String accessTokenUrl(String code) {
        return UrlBuilder.fromBaseUrl(source.accessToken())
                .queryParam("code", code)
                .queryParam("appid", config.getClientId())
                .queryParam("secret", config.getClientSecret())
                .queryParam("grant_type", "authorization_code")
                .build();
    }

    /**
     * 返回获取userInfo的url
     *
     * @param authToken 用户授权后的token
     * @return 返回获取userInfo的url
     */
    @Override
    protected String userInfoUrl(AuthToken authToken) {
        return UrlBuilder.fromBaseUrl(source.userInfo())
                .queryParam("access_token", authToken.getAccessToken())
                .queryParam("openid", authToken.getOpenId())
                .queryParam("lang", "zh_CN")
                .build();
    }

    /**
     * 返回获取userInfo的url
     *
     * @param refreshToken getAccessToken方法返回的refreshToken
     * @return 返回获取userInfo的url
     */
    @Override
    protected String refreshTokenUrl(String refreshToken) {
        return UrlBuilder.fromBaseUrl(source.refresh())
                .queryParam("appid", config.getClientId())
                .queryParam("refresh_token", refreshToken)
                .queryParam("grant_type", "refresh_token")
                .build();
    }
}
