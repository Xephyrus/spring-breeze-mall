package cn.breeze.modules.wechat.util;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.HttpClientUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.connect.WechatConnectSetting;
import cn.breeze.modules.system.entity.dto.connect.dto.WechatConnectSettingItem;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

/**
 * 微信API交互token
 *
 * @author Chopper
 * @version v1.0
 * 2020-12-10 19:25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WechatAccessTokenUtil {
    private final Cache<Object> cache;
    private final SettingService settingService;

    /**
     * 获取某一平台等cgi token 用于业务调用，例如发送公众号消息
     *
     * @param clientTypeEnum h5 公众号 / wechatMP 微信小程序
     * @return
     */
    public String cgiAccessToken(ClientTypeEnum clientTypeEnum) {
        // h5 和MP 才有获取token的能力
        if (clientTypeEnum.equals(ClientTypeEnum.H5) || clientTypeEnum.equals(ClientTypeEnum.WECHAT_MP)) {

            // 缓存一下token
            String token = cache.getString(CachePrefix.WECHAT_CGI_ACCESS_TOKEN.getPrefix() + clientTypeEnum.name());
            if (token != null) {
                return token;
            }
            // 获取微信配置
            Setting setting = settingService.get(SettingEnum.WECHAT_CONNECT.name());
            if (setting == null) {
                log.error("获取token客户端异常" + clientTypeEnum.name() + ",客户端未配置微信参数，请前往后台=》联合登录，进行对应微信配置");
                return null;
            }
            // 获取配置，获取对应的配置
            WechatConnectSetting wechatConnectSetting =
                    new Gson().fromJson(setting.getSettingValue(), WechatConnectSetting.class);
            WechatConnectSettingItem item = null;
            for (WechatConnectSettingItem wechatConnectSettingItem :
                    wechatConnectSetting.getWechatConnectSettingItems()) {
                if (wechatConnectSettingItem.getClientType().equals(clientTypeEnum.name())) {
                    item = wechatConnectSettingItem;
                }
            }
            // 微信h5配置与否
            if (item == null) {
                return null;
            }
            // 获取token
            String content = HttpClientUtils.doGet(
                    "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential"
                            + "&appid=" + item.getAppId() + "&secret=" + item.getAppSecret());

            JsonNode object = JsonUtil.parseTree(content);
            log.info("token获取【" + clientTypeEnum.name() + "】返回" + object);
            String accessToken = object.path("access_token").asString(null);
            cache.put(
                    CachePrefix.WECHAT_CGI_ACCESS_TOKEN.getPrefix() + clientTypeEnum.name(),
                    accessToken,
                    longValue(object, "expires_in"));
            return accessToken;
        } else {
            log.error("获取token客户端异常" + clientTypeEnum.name());
            return null;
        }
    }

    /**
     * 获取某一平台等cgi token 用于业务调用，例如发送公众号消息
     *
     * @param clientTypeEnum
     * @return
     */
    public String cgiJsApiTicket(ClientTypeEnum clientTypeEnum) {
        // 缓存一下token
        String token = cache.getString(CachePrefix.WECHAT_JS_API_TOKEN.getPrefix() + clientTypeEnum.name());
        if (token != null) {
            return token;
        }
        String accessToken = this.cgiAccessToken(clientTypeEnum);
        try {
            String content = HttpClientUtils.doGet(
                    "https://api.weixin.qq.com/cgi-bin/ticket/getticket?access_token=" + accessToken
                            + "&type=jsapi");

            JsonNode object = JsonUtil.parseTree(content);
            String ticket = object.path("ticket").asString(null);
            cache.put(
                    CachePrefix.WECHAT_JS_API_TOKEN.getPrefix() + clientTypeEnum.name(),
                    ticket,
                    longValue(object, "expires_in"));
            return ticket;
        } catch (Exception e) {
            log.error("微信JsApi签名异常", e);
            throw new ServiceException(ResultCode.WECHAT_JSAPI_SIGN_ERROR);
        }
    }

    /**
     * 清除 token
     * @param clientTypeEnum
     */
    public void removeAccessToken(ClientTypeEnum clientTypeEnum) {
        cache.remove(CachePrefix.WECHAT_CGI_ACCESS_TOKEN.getPrefix() + clientTypeEnum.name());
    }

    /**
     * 取数值字段；缺失或非数字返回 null，与原先 fastjson 的 {@code getLong} 一致。
     * 返回 null 而不是 0，避免把「接口没给有效期」误当成 0 秒缓存。
     */
    private static Long longValue(JsonNode object, String field) {
        JsonNode value = object.path(field);
        return value.isNumber() ? value.asLong() : null;
    }
}
