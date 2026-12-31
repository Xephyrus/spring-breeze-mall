package cn.breeze.modules.connect.serviceimpl;

import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.token.Token;
import cn.breeze.common.utils.Htmls;
import cn.breeze.common.utils.HttpClientUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.SettingValues;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.utils.UuidUtils;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.message.MessageSendCallbackBuilder;
import cn.breeze.modules.connect.entity.Connect;
import cn.breeze.modules.connect.entity.dto.AuthToken;
import cn.breeze.modules.connect.entity.dto.ConnectAuthUser;
import cn.breeze.modules.connect.entity.dto.MemberConnectLoginMessage;
import cn.breeze.modules.connect.entity.dto.WechatMPLoginParams;
import cn.breeze.modules.connect.entity.enums.ConnectEnum;
import cn.breeze.modules.connect.entity.enums.SourceEnum;
import cn.breeze.modules.connect.repository.ConnectRepository;
import cn.breeze.modules.connect.service.ConnectService;
import cn.breeze.modules.connect.support.ConnectBindingSupport;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dto.ConnectQueryDTO;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.member.token.MemberTokenGenerate;
import cn.breeze.modules.system.entity.dto.connect.WechatConnectSetting;
import cn.breeze.modules.system.entity.dto.connect.dto.WechatConnectSettingItem;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.rocketmq.tags.MemberTagsEnum;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;
import java.security.Security;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.naming.NoPermissionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

/**
 * 联合登录接口实现
 * 绑定基础读写由独立组件提供，会员支持类不反向依赖本服务。
 *
 * @author Chopper
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConnectServiceImpl implements ConnectService {

    private final SettingService settingService;
    private final MemberService memberService;

    private final ConnectBindingSupport connectBindings;
    private final ConnectRepository connectRepository;
    private final MemberTokenGenerate memberTokenGenerate;
    /**
     * RocketMQ
     */
    private final BreezeMessageTemplate breezeMessageTemplate;
    /**
     * RocketMQ配置
     */
    private final RocketmqCustomProperties rocketmqCustomProperties;

    @Override
    public boolean save(Connect connect) {
        return connectRepository.insert(connect);
    }

    @Override
    public boolean updateById(Connect connect) {
        return connectRepository.updateById(connect);
    }

    @Override
    public boolean isBound(String userId, String unionType) {
        return connectRepository.findByUserIdAndType(userId, unionType).isPresent();
    }

    @Override
    public List<Connect> listByUserIdsAndType(java.util.Collection<String> userIds, String unionType) {
        return connectRepository.listByUserIdsAndType(userIds, unionType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Token unionLoginCallback(ConnectAuthUser authUser, String uuid) {
        return this.unionLoginCallback(authUser, false);
    }

    @Override
    public void bind(String unionId, String type) {
        AuthUser authUser = Objects.requireNonNull(UserContext.getCurrentUser());
        Connect connect = new Connect(authUser.getId(), unionId, type);
        connectRepository.insert(connect);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbind(String type) {

        connectRepository.deleteByUserIdAndType(UserContext.getCurrentUser().getId(), type);
    }

    @Override
    public List<String> bindList() {
        List<Connect> connects =
                connectRepository.listByUserId(UserContext.getCurrentUser().getId());
        List<String> keys = new ArrayList<>();
        connects.forEach(item -> keys.add(item.getUnionType()));
        return keys;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Token miniProgramAutoLogin(WechatMPLoginParams params) {

        Map<String, String> map = new HashMap<>(3);
        // 得到微信小程序联合登录信息
        JsonNode json = this.getConnect(params.getCode());
        // 存储session key 后续登录用得到（asString(null)：字段缺失时保留 null，与 fastjson 的 getString 一致）
        String sessionKey = json.path("session_key").asString(null);
        String unionId = json.path("unionid").asString(null);
        String openId = json.path("openid").asString(null);
        map.put("sessionKey", sessionKey);
        map.put("unionId", unionId);
        map.put("openId", openId);

        // 微信联合登录参数
        return phoneMpBindAndLogin(map.get("sessionKey"), params, map.get("openId"), map.get("unionId"));
    }

    /**
     * 通过微信返回等code 获取openid 等信息
     *
     * @param code 微信code
     * @return 微信返回的信息
     */
    public JsonNode getConnect(String code) {
        WechatConnectSettingItem setting = getWechatMPSetting();
        String url = "https://api.weixin.qq.com/sns/jscode2session?" + "appid="
                + setting.getAppId() + "&" + "secret="
                + setting.getAppSecret() + "&" + "js_code="
                + code + "&" + "grant_type=authorization_code";
        String content = HttpClientUtils.doGet(url, "UTF-8", 100, 1000);
        return JsonUtil.parseTree(content);
    }

    /**
     * 手机号 绑定 且 自动登录
     *
     * @param sessionKey 微信sessionKey
     * @param params     微信小程序自动登录参数
     * @param openId     微信openid
     * @param unionId    微信unionid
     * @return token
     * @throws RuntimeException 授权或登录失败时向外抛出，避免返回空 token 并确保事务回滚
     */
    @Transactional(rollbackFor = Exception.class)
    public Token phoneMpBindAndLogin(String sessionKey, WechatMPLoginParams params, String openId, String unionId) {
        try {
            String encryptedData = params.getEncryptedData();
            String iv = params.getIv();
            JsonNode userInfo = this.getUserInfo(encryptedData, sessionKey, iv);

            ConnectAuthUser connectAuthUser = new ConnectAuthUser();
            connectAuthUser.setUuid(openId);
            connectAuthUser.setNickname(params.getNickName());
            connectAuthUser.setAvatar(params.getImage());

            if (userInfo.has("purePhoneNumber")) {
                String phone = userInfo.path("purePhoneNumber").asString(null);
                connectAuthUser.setUsername("m" + phone);
                connectAuthUser.setPhone(phone);
            } else {
                connectAuthUser.setUsername(UuidUtils.getUUID());
            }
            connectAuthUser.setSource(ConnectEnum.WECHAT);
            connectAuthUser.setType(ClientTypeEnum.WECHAT_MP);

            AuthToken authToken = new AuthToken();
            authToken.setUnionId(unionId);
            connectAuthUser.setToken(authToken);
            return this.unionLoginCallback(connectAuthUser, true);
        } catch (Exception e) {
            log.error("手机号绑定自动登录异常", e);
            throw e;
        }
    }

    @Override
    public Connect queryConnect(ConnectQueryDTO connectQueryDTO) {
        return connectBindings.queryConnect(connectQueryDTO);
    }

    @Override
    public void deleteByMemberId(String userId) {
        connectBindings.deleteByMemberId(userId);
    }

    /**
     * 成功登录，则检测cookie中的信息，进行客户绑定
     *
     * @param userId  用户ID
     * @param unionId 第三方用户ID
     * @param type    类型
     */
    @Override
    public void loginBindUser(String userId, String unionId, String type) {
        Connect existedByUnionId =
                this.queryConnect(ConnectQueryDTO.builder().unionId(unionId).build());
        if (existedByUnionId != null) {
            if (!existedByUnionId.getUserId().equals(userId)) {
                connectRepository.deleteById(existedByUnionId.getId());
                connectRepository.insert(new Connect(userId, unionId, type));
            } else {
                if (!Objects.equals(existedByUnionId.getUnionType(), type)) {
                    existedByUnionId.setUnionType(type);
                    connectRepository.updateById(existedByUnionId);
                }
            }
            return;
        }
        Connect connect = this.queryConnect(
                ConnectQueryDTO.builder().unionId(unionId).unionType(type).build());
        // 如果未绑定则直接绑定
        if (connect == null) {
            connect = new Connect(userId, unionId, type);
            connectRepository.insert(connect);
            // 如果已绑定不是当前用户信息则删除绑定信息，重新绑定
        } else if (!connect.getUserId().equals(userId)) {
            connectRepository.deleteById(connect.getId());
            this.loginBindUser(userId, unionId, type);
        }
    }

    /**
     * 第三方联合登录
     * 1.判断是否使用开放平台
     * 1.1如果使用开放平台则使用UnionId进行登录
     * 1.2如果不适用开放平台则使用OpenId进行登录
     * <p>
     * 2.用户登录后判断绑定OpenId
     *
     * @param authUser 第三方登录封装类
     * @param longTerm 是否长时间有效
     * @return token
     * @throws NoPermissionException 不允许操作
     */
    private Token unionLoginCallback(ConnectAuthUser authUser, boolean longTerm) {

        try {
            Member member = null;
            // 判断是否传递手机号，如果传递手机号则使用手机号登录
            if (Strings.isNotBlank(authUser.getPhone())) {
                member = memberService.findByMobile(authUser.getPhone());
            }
            // 如果未查到手机号的客户则使用第三方登录
            if (member == null) {
                // 使用 UnionId 登录（否则用 OpenID）：两种分支都归约为「第三方标识 + 类型」这一对键
                String lookupUnionId;
                String lookupUnionType;
                if (authUser.getToken() != null
                        && Strings.isNotBlank(authUser.getToken().getUnionId())) {
                    lookupUnionId = authUser.getToken().getUnionId();
                    lookupUnionType = authUser.getSource().name();
                } else {
                    SourceEnum sourceEnum = SourceEnum.getSourceEnum(authUser.getSource(), authUser.getType());
                    lookupUnionId = authUser.getUuid();
                    lookupUnionType = sourceEnum.name();
                }

                // 查询绑定关系
                Connect connect = connectRepository
                        .findOneByUnionIdAndType(lookupUnionId, lookupUnionType)
                        .orElse(null);

                if (connect == null) {
                    member = memberService.autoRegister(authUser);
                } else {
                    // 查询客户
                    member = memberService.getById(connect.getUserId());
                    // 如果未绑定客户，则把刚才查询到的联合登录表数据删除
                    if (member == null) {
                        connectRepository.deleteByUnionIdAndType(lookupUnionId, lookupUnionType);
                        member = memberService.autoRegister(authUser);
                    }
                }
            }

            // 发送用户第三方登录消息
            MemberConnectLoginMessage memberConnectLoginMessage = new MemberConnectLoginMessage();
            memberConnectLoginMessage.setMember(member);
            memberConnectLoginMessage.setConnectAuthUser(authUser);
            String destination =
                    rocketmqCustomProperties.getMemberTopic() + ":" + MemberTagsEnum.MEMBER_CONNECT_LOGIN.name();
            // 发送用户第三方登录消息
            breezeMessageTemplate.asyncSend(
                    destination,
                    JsonUtil.toJson(memberConnectLoginMessage),
                    MessageSendCallbackBuilder.commonCallback());

            return memberTokenGenerate.createToken(member, longTerm);
        } catch (Exception e) {
            log.error("联合登录失败：", e);
            throw e;
        }
    }

    /**
     * 获取微信小程序配置
     *
     * @return 微信小程序配置
     */
    private WechatConnectSettingItem getWechatMPSetting() {
        WechatConnectSetting wechatConnectSetting =
                SettingValues.require(settingService, SettingEnum.WECHAT_CONNECT, WechatConnectSetting.class);

        if (wechatConnectSetting == null) {
            throw new ServiceException(ResultCode.WECHAT_CONNECT_NOT_EXIST);
        }
        // 寻找对应对微信小程序登录配置
        for (WechatConnectSettingItem wechatConnectSettingItem : wechatConnectSetting.getWechatConnectSettingItems()) {
            if (wechatConnectSettingItem.getClientType().equals(ClientTypeEnum.WECHAT_MP.name())) {
                return wechatConnectSettingItem;
            }
        }

        throw new ServiceException(ResultCode.WECHAT_CONNECT_NOT_EXIST);
    }

    /**
     * 解密，获取微信信息。仅在密文解码边界恢复 XSS 清洗产生的 HTML 实体，
     * 恢复后立即执行严格 Base64 解码，不将反转义后的内容用于 HTML 展示。
     *
     * @param encryptedData 加密信息
     * @param sessionKey    微信sessionKey
     * @param iv            微信解密向量
     * @return 用户信息
     * @throws ServiceException 参数编码非法或解密失败
     */
    public JsonNode getUserInfo(String encryptedData, String sessionKey, String iv) {

        try {
            // 客户端参数经过 XSS 清洗；服务端取得的 sessionKey 保持原样，禁止记录密钥和手机号明文。
            byte[] dataByte = Base64.getDecoder().decode(Htmls.unescape(encryptedData));
            byte[] keyByte = Base64.getDecoder().decode(sessionKey);
            byte[] ivByte = Base64.getDecoder().decode(Htmls.unescape(iv));
            // 如果密钥不足16位，那么就补足.  这个if 中的内容很重要
            int base = 16;
            if (keyByte.length % base != 0) {
                int groups = keyByte.length / base + (keyByte.length % base != 0 ? 1 : 0);
                byte[] temp = new byte[groups * base];
                Arrays.fill(temp, (byte) 0);
                System.arraycopy(keyByte, 0, temp, 0, keyByte.length);
                keyByte = temp;
            }
            // 初始化
            Security.addProvider(new BouncyCastleProvider());
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS7Padding");
            SecretKeySpec spec = new SecretKeySpec(keyByte, "AES");
            AlgorithmParameters parameters = AlgorithmParameters.getInstance("AES");
            parameters.init(new IvParameterSpec(ivByte));
            // 初始化
            cipher.init(Cipher.DECRYPT_MODE, spec, parameters);
            byte[] resultByte = cipher.doFinal(dataByte);
            if (null != resultByte && resultByte.length > 0) {
                String result = new String(resultByte, StandardCharsets.UTF_8);
                return JsonUtil.parseTree(result);
            }
        } catch (Exception e) {
            log.error("解密，获取微信信息错误", e);
        }
        throw new ServiceException(ResultCode.USER_CONNECT_ERROR);
    }
}
