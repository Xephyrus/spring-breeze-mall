package cn.breeze.modules.connect.request;

import cn.breeze.cache.Cache;
import cn.breeze.common.utils.HttpClientUtils;
import cn.breeze.common.utils.IpUtils;
import cn.breeze.common.utils.JsonUtil;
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
import java.util.LinkedHashMap;
import java.util.Map;
import tools.jackson.databind.JsonNode;

/**
 * 微博登录
 *
 * @author yadong.zhang (yadong.zhang0415(a)gmail.com)
 * @since 1.0.0
 */
public class BaseAuthWeiboRequest extends BaseAuthRequest {

    public BaseAuthWeiboRequest(AuthConfig config, Cache<Object> cache) {
        super(config, ConnectAuthEnum.WEIBO, cache);
    }

    @Override
    protected AuthToken getAccessToken(AuthCallback authCallback) {
        String response = doPostAuthorizationCode(authCallback.getCode());
        JsonNode accessTokenObject = JsonUtil.parseTree(response);
        if (accessTokenObject.has("error")) {
            throw new AuthException(accessTokenObject.path("error_description").asString(null));
        }
        return AuthToken.builder()
                .accessToken(accessTokenObject.path("access_token").asString(null))
                .uid(accessTokenObject.path("uid").asString(null))
                .openId(accessTokenObject.path("uid").asString(null))
                .expireIn(accessTokenObject.path("expires_in").asInt())
                .build();
    }

    @Override
    protected ConnectAuthUser getUserInfo(AuthToken authToken) {
        String accessToken = authToken.getAccessToken();
        String uid = authToken.getUid();
        String oauthParam = String.format("uid=%s&access_token=%s", uid, accessToken);

        Map<String, String> headers = new LinkedHashMap<>(2);
        headers.put("Authorization", "OAuth2 " + oauthParam);
        headers.put("API-RemoteIP", IpUtils.getLocalIp());
        String userInfo = HttpClientUtils.doGet(
                userInfoUrl(authToken),
                null,
                headers,
                HttpClientUtils.AUTH_CONNECT_TIMEOUT_MS,
                HttpClientUtils.AUTH_READ_TIMEOUT_MS);
        JsonNode object = JsonUtil.parseTree(userInfo);
        if (object.has("error")) {
            throw new AuthException(object.path("error").asString(null));
        }
        String url = object.path("url").asString(null);
        return ConnectAuthUser.builder()
                // 原始报文原样透传；JSONObject 本就是 Map，用 Map 承接，不把 JsonNode 带进实体
                .rawUserInfo(JsonUtil.parseMap(userInfo))
                .uuid(object.path("id").asString(null))
                .username(object.path("name").asString(null))
                .avatar(object.path("profile_image_url").asString(null))
                .blog(
                        StringUtils.isEmpty(url)
                                ? "https://weibo.com/"
                                        + object.path("profile_url").asString(null)
                                : url)
                .nickname(object.path("screen_name").asString(null))
                .location(object.path("location").asString(null))
                .remark(object.path("description").asString(null))
                .gender(AuthUserGender.getRealGender(object.path("gender").asString(null)))
                .token(authToken)
                .source(ConnectEnum.WEIBO)
                .build();
    }

    /**
     * 返回获取userInfo的url
     *
     * @param authToken authToken
     * @return 返回获取userInfo的url
     */
    @Override
    protected String userInfoUrl(AuthToken authToken) {
        return UrlBuilder.fromBaseUrl(source.userInfo())
                .queryParam("access_token", authToken.getAccessToken())
                .queryParam("uid", authToken.getUid())
                .build();
    }

    @Override
    public String authorize(String state) {
        return UrlBuilder.fromBaseUrl(super.authorize(state))
                .queryParam("scope", "all")
                .build();
    }

    @Override
    public AuthResponse<Object> revoke(AuthToken authToken) {
        String response = doGetRevoke(authToken);
        JsonNode object = JsonUtil.parseTree(response);
        if (object.has("error")) {
            return AuthResponse.builder()
                    .code(AuthResponseStatus.FAILURE.getCode())
                    .msg(object.path("error").asString(null))
                    .build();
        }
        // 返回 result = true 表示取消授权成功，否则失败
        AuthResponseStatus status =
                object.path("result").asBoolean() ? AuthResponseStatus.SUCCESS : AuthResponseStatus.FAILURE;
        return AuthResponse.builder()
                .code(status.getCode())
                .msg(status.getMsg())
                .build();
    }
}
