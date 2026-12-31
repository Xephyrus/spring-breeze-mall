package cn.breeze.modules.wechat.util;

import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.Digests;
import cn.breeze.common.utils.HttpClientUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.connect.entity.Connect;
import cn.breeze.modules.connect.entity.enums.ConnectEnum;
import cn.breeze.modules.connect.entity.enums.SourceEnum;
import cn.breeze.modules.connect.repository.ConnectRepository;
import cn.breeze.modules.connect.service.ConnectService;
import cn.breeze.modules.member.entity.dto.ConnectQueryDTO;
import cn.breeze.modules.member.entity.enums.ExperienceRuleEnum;
import cn.breeze.modules.member.service.MemberExperienceService;
import cn.breeze.modules.payment.kit.core.XmlHelper;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.WechatOfficialAccountSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Slf4j
@Component
@RequiredArgsConstructor
public class WechatUtil {

    private static final String CREATE_QR_CODE_API = "https://api.weixin.qq.com/cgi-bin/qrcode/create?access_token=";
    private static final String SHOW_QR_CODE_API = "https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=";
    private static final String USER_INFO_API = "https://api.weixin.qq.com/cgi-bin/user/info?access_token=";

    private static final String XML_MSG_TYPE = "/xml/MsgType";
    private static final String XML_FROM_USER = "/xml/FromUserName";
    private static final String XML_TO_USER = "/xml/ToUserName";
    private static final String XML_EVENT = "/xml/Event";
    private static final String XML_EVENT_KEY = "/xml/EventKey";

    private final WechatAccessTokenUtil wechatAccessTokenUtil;
    private final ConnectService connectService;
    private final MemberExperienceService memberExperienceService;
    private final SettingService settingService;

    private final ConnectRepository connectRepository;

    /**
     * 校验微信公众号服务器接入签名
     */
    public boolean checkSignature(String signature, String timestamp, String nonce) {
        if (Strings.isBlank(signature) || Strings.isBlank(timestamp) || Strings.isBlank(nonce)) {
            return false;
        }
        WechatOfficialAccountSetting oaSetting = getOaSetting();
        String token = oaSetting == null ? null : oaSetting.getServerToken();
        if (Strings.isBlank(token)) {
            // 未配置 token 时默认放行（方便开发调试）
            return true;
        }
        String[] arr = new String[] {token, timestamp, nonce};
        Arrays.sort(arr);
        String combined = arr[0] + arr[1] + arr[2];
        String calculated = Digests.sha1Hex(combined);
        return calculated.equalsIgnoreCase(signature);
    }

    public String h5QrCodeBase64(String scene, Integer expireSeconds) {
        String accessToken = wechatAccessTokenUtil.cgiAccessToken(ClientTypeEnum.H5);
        if (Strings.isBlank(accessToken)) {
            throw new ServiceException(ResultCode.WECHAT_CONNECT_NOT_EXIST);
        }

        String sceneStr = Strings.isBlank(scene) ? "breeze" : scene;
        int expire = expireSeconds == null ? 2592000 : Math.min(expireSeconds, 2592000);

        Map<String, Object> params = new HashMap<>(4);
        params.put("expire_seconds", expire);
        params.put("action_name", "QR_STR_SCENE");
        Map<String, Object> actionInfo = new HashMap<>(1);
        Map<String, Object> sceneMap = new HashMap<>(1);
        sceneMap.put("scene_str", sceneStr);
        actionInfo.put("scene", sceneMap);
        params.put("action_info", actionInfo);

        try {
            String content = HttpClientUtils.doPostJson(
                    CREATE_QR_CODE_API + accessToken,
                    JsonUtil.toJson(params),
                    null,
                    HttpClientUtils.LONG_CONNECT_TIMEOUT_MS,
                    HttpClientUtils.LONG_READ_TIMEOUT_MS);
            JsonNode jsonObject = JsonUtil.parseTree(content);
            JsonNode errcodeNode = jsonObject.path("errcode");
            if (errcodeNode.isNumber() && errcodeNode.asInt() != 0) {
                log.error("微信公众号二维码创建失败:{}", content);
                throw new ServiceException(ResultCode.WECHAT_QRCODE_ERROR);
            }
            String ticket = jsonObject.path("ticket").asString(null);
            if (Strings.isBlank(ticket)) {
                log.error("微信公众号二维码创建返回缺少ticket:{}", content);
                throw new ServiceException(ResultCode.WECHAT_QRCODE_ERROR);
            }

            String showUrl = SHOW_QR_CODE_API + URLEncoder.encode(ticket, StandardCharsets.UTF_8);
            byte[] imageBytes = HttpClientUtils.doGetBytes(showUrl);
            return Base64.getEncoder().encodeToString(imageBytes);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException(ResultCode.WECHAT_QRCODE_ERROR);
        }
    }

    /**
     * 处理微信公众号事件推送
     *
     * @param xml 微信发送的 XML 请求体
     * @return 返回被动回复的 XML，或者 "success"
     */
    public String handleH5Callback(String xml) {
        if (Strings.isBlank(xml)) {
            return "success";
        }
        XmlHelper xmlHelper = XmlHelper.of(xml);

        String msgType = xmlHelper.getString(XML_MSG_TYPE);
        String fromUser = xmlHelper.getString(XML_FROM_USER); // 粉丝 openId
        String toUser = xmlHelper.getString(XML_TO_USER); // 公众号 gh_id
        String event = xmlHelper.getString(XML_EVENT);
        String eventKey = xmlHelper.getString(XML_EVENT_KEY);

        log.info(
                "微信公众号回调 msgType={}, fromUser={}, toUser={}, event={}, eventKey={}",
                msgType,
                fromUser,
                toUser,
                event,
                eventKey);

        if (!"event".equalsIgnoreCase(msgType)) {
            return "success";
        }

        // 1. 取消关注事件：解绑公众号 openId
        if ("unsubscribe".equalsIgnoreCase(event)) {
            if (Strings.isNotBlank(fromUser)) {
                connectRepository.deleteByUnionIdAndType(fromUser, SourceEnum.WECHAT_OFFIACCOUNT_OPEN_ID.name());
                log.info("微信公众号用户取消关注，已解除绑定 openId={}", fromUser);
            }
            return "success";
        }

        // 2. 关注 (subscribe) 或 扫码 (SCAN) 事件
        if (!"subscribe".equalsIgnoreCase(event) && !"SCAN".equalsIgnoreCase(event)) {
            return "success";
        }
        if (Strings.isBlank(fromUser)) {
            return "success";
        }

        try {
            String openIdUnionType = SourceEnum.WECHAT_OFFIACCOUNT_OPEN_ID.name();
            String unionIdUnionType = ConnectEnum.WECHAT.name();

            // 优先从微信拉取粉丝的 unionId
            String unionId = getWechatUnionId(fromUser);

            // 解析 memberId：
            // A. 带参数二维码方式（扫码后 eventKey 中有 scene_str/memberId）
            String memberId = null;
            if (Strings.isNotBlank(eventKey)) {
                String scene = eventKey.startsWith("qrscene_") ? eventKey.substring("qrscene_".length()) : eventKey;
                memberId = resolveMemberId(scene);
            }

            // B. 文章引导手动关注方式（没有带参数二维码，通过同一个微信开放平台的 unionId 匹配会员）
            if (Strings.isBlank(memberId) && Strings.isNotBlank(unionId)) {
                Connect unionConnect = connectService.queryConnect(ConnectQueryDTO.builder()
                        .unionType(unionIdUnionType)
                        .unionId(unionId)
                        .build());
                if (unionConnect != null) {
                    memberId = unionConnect.getUserId();
                    log.info("微信公众号关注通过 UnionId 自动匹配会员成功: unionId={}, memberId={}", unionId, memberId);
                } else {
                    log.warn("微信公众号关注未匹配到会员(该用户可能未在小程序/APP等使用微信登录): openId={}, unionId={}", fromUser, unionId);
                }
            }

            if (Strings.isNotBlank(memberId)) {
                Connect existedOpenId = connectService.queryConnect(ConnectQueryDTO.builder()
                        .unionType(openIdUnionType)
                        .unionId(fromUser)
                        .build());
                Connect existedUnionId = Strings.isBlank(unionId)
                        ? null
                        : connectService.queryConnect(ConnectQueryDTO.builder()
                                .unionType(unionIdUnionType)
                                .unionId(unionId)
                                .build());
                Connect existedMemberOpenId = connectService.queryConnect(ConnectQueryDTO.builder()
                        .unionType(openIdUnionType)
                        .userId(memberId)
                        .build());
                Connect existedMemberUnionId = connectService.queryConnect(ConnectQueryDTO.builder()
                        .unionType(unionIdUnionType)
                        .userId(memberId)
                        .build());

                if (existedOpenId != null && !memberId.equals(existedOpenId.getUserId())) {
                    log.warn(
                            "微信公众号回调绑定冲突: memberId={}, openId={} 已绑定到 userId={}",
                            memberId,
                            fromUser,
                            existedOpenId.getUserId());
                    return buildTextReply(fromUser, toUser, "绑定失败：该微信已被其他账号绑定");
                }
                if (existedUnionId != null && !memberId.equals(existedUnionId.getUserId())) {
                    log.warn(
                            "微信公众号回调绑定冲突: memberId={}, unionId={} 已绑定到 userId={}",
                            memberId,
                            unionId,
                            existedUnionId.getUserId());
                    return buildTextReply(fromUser, toUser, "绑定失败：该微信已被其他账号绑定");
                }

                boolean alreadyBound = existedOpenId != null
                        || existedUnionId != null
                        || existedMemberOpenId != null
                        || existedMemberUnionId != null;

                if (existedOpenId == null) {
                    connectService.loginBindUser(memberId, fromUser, openIdUnionType);
                }
                if (Strings.isNotBlank(unionId) && existedUnionId == null) {
                    connectService.loginBindUser(memberId, unionId, unionIdUnionType);
                }

                if (!alreadyBound) {
                    memberExperienceService.grantExperience(
                            memberId, ExperienceRuleEnum.BIND_WECHAT, fromUser, "绑定微信公众号");
                }
            }

            // 如果后台配置了关注自动回复文案，则被动回复粉丝
            WechatOfficialAccountSetting oaSetting = getOaSetting();
            String reply = oaSetting == null ? null : oaSetting.getSubscribeReply();
            if (Strings.isNotBlank(reply)) {
                return buildTextReply(fromUser, toUser, reply);
            }
        } catch (Exception e) {
            log.error("微信公众号关注绑定/自动回复处理失败 openId={}", fromUser, e);
        }

        return "success";
    }

    private String buildTextReply(String toUser, String fromUser, String content) {
        if (Strings.isBlank(content) || Strings.isBlank(toUser) || Strings.isBlank(fromUser)) {
            return "success";
        }
        long createTime = System.currentTimeMillis() / 1000;
        return "<xml>\n" + "  <ToUserName><![CDATA["
                + toUser + "]]></ToUserName>\n" + "  <FromUserName><![CDATA["
                + fromUser + "]]></FromUserName>\n" + "  <CreateTime>"
                + createTime + "</CreateTime>\n" + "  <MsgType><![CDATA[text]]></MsgType>\n"
                + "  <Content><![CDATA["
                + content + "]]></Content>\n" + "</xml>";
    }

    private WechatOfficialAccountSetting getOaSetting() {
        try {
            Setting setting = settingService.get(SettingEnum.WECHAT_OFFICIAL_ACCOUNT_SETTING.name());
            if (setting != null && Strings.isNotBlank(setting.getSettingValue())) {
                return JsonUtil.parseObject(setting.getSettingValue(), WechatOfficialAccountSetting.class);
            }
        } catch (Exception e) {
            log.warn("获取公众号通知配置异常", e);
        }
        return null;
    }

    private String resolveMemberId(String scene) {
        return scene;
    }

    private String getWechatUnionId(String openId) {
        try {
            String accessToken = wechatAccessTokenUtil.cgiAccessToken(ClientTypeEnum.H5);
            if (Strings.isBlank(accessToken)) {
                return null;
            }
            String url = USER_INFO_API + accessToken + "&openid="
                    + URLEncoder.encode(openId, StandardCharsets.UTF_8) + "&lang=zh_CN";
            String content = HttpClientUtils.doGet(
                    url,
                    null,
                    null,
                    HttpClientUtils.LONG_CONNECT_TIMEOUT_MS,
                    HttpClientUtils.LONG_READ_TIMEOUT_MS);
            JsonNode jsonObject = JsonUtil.parseTree(content);
            JsonNode errcodeNode = jsonObject.path("errcode");
            if (errcodeNode.isNumber() && errcodeNode.asInt() != 0) {
                log.info("获取微信unionId失败 openId={}, resp={}", openId, content);
                return null;
            }
            return jsonObject.path("unionid").asString(null);
        } catch (Exception e) {
            log.error("获取微信unionId异常 openId={}", openId, e);
            return null;
        }
    }
}
