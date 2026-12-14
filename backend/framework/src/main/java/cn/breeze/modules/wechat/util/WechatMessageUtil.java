package cn.breeze.modules.wechat.util;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.JsonNode;

/**
 * 微信消息响应处理工具。
 * 场景化模板消息发送已由 {@link WechatSceneMessageSender} 接管。
 *
 * @author Chopper
 * @version v1.0
 * 2020-12-10 19:12
 */
@Slf4j
public class WechatMessageUtil {

    /**
     * 如果返回信息有错误
     *
     * @param jsonObject 返回消息
     */
    public static void wechatHandler(JsonNode jsonObject) {
        if (jsonObject.has("errmsg")) {
            // asString(null)：字段缺失时保留 null，与 fastjson 的 getString 一致，避免把错误码/文案改写成空串
            String errmsg = jsonObject.path("errmsg").asString(null);
            if (("ok").equals(errmsg)) {
                return;
            }
            log.error("微信接口异常，错误码" + jsonObject.path("errcode").asInt() + "，" + errmsg);
            throw new ServiceException(ResultCode.WECHAT_ERROR);
        }
    }

    /**
     * 如果返回信息有错误
     *
     * @param string 返回消息
     */
    public static String wechatHandler(String string) {
        wechatHandler(JsonUtil.parseTree(string));
        return string;
    }
}
