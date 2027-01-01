package cn.breeze.modules.sms.impl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.CommonUtil;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.sms.SmsUtil;
import cn.breeze.modules.sms.plugin.SmsPluginFactory;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.SmsSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.modules.verification.entity.enums.VerificationEnums;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 短信网管阿里云实现
 *
 * @author Chopper
 * @version v4.0
 * @since 2020/11/30 15:44
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SmsUtilAliImplService implements SmsUtil {

    private final Cache<Object> cache;
    private final SettingService settingService;
    private final MemberService memberService;
    private final SmsPluginFactory smsPluginFactory;

    @Override
    public void sendSmsCode(String mobile, VerificationEnums verificationEnums, String uuid) {
        // 获取短信配置
        Setting setting = settingService.get(SettingEnum.SMS_SETTING.name());
        if (Strings.isBlank(setting.getSettingValue())) {
            throw new ServiceException(ResultCode.ALI_SMS_SETTING_ERROR);
        }
        SmsSetting smsSetting = JsonUtil.parseObject(setting.getSettingValue(), SmsSetting.class);

        // 验证码
        String code = CommonUtil.getRandomNum();

        // 准备发送短信参数
        Map<String, String> params = new HashMap<>(2);
        // 验证码内容
        params.put("code", code);

        // 模版 默认为登录验证
        String templateCode;

        // 如果某个模版需要自定义，则在此处进行调整
        switch (verificationEnums) {
            // 登录
            case LOGIN: {
                templateCode = smsSetting.getLoginTemplateCode();
                break;
            }
            // 注册
            case BIND_MOBILE:
            case REGISTER: {
                templateCode = smsSetting.getRegisterTemplateCode();
                break;
            }
            // 找回密码
            case FIND_USER: {
                templateCode = smsSetting.getFindPasswordTemplateCode();
                break;
            }
            // 修改密码
            case UPDATE_PASSWORD: {
                Member member =
                        memberService.getById(UserContext.getCurrentUser().getId());
                // 对齐原 xkcoding StringUtil.isEmpty：空白手机号也视为未绑定
                if (member == null || Strings.isBlank(member.getMobile())) {
                    return;
                }
                // 更新为用户最新手机号
                mobile = member.getMobile();
                templateCode = smsSetting.getFindPasswordTemplateCode();
                break;
            }
            // 设置支付密码
            case WALLET_PASSWORD: {
                Member member =
                        memberService.getById(UserContext.getCurrentUser().getId());
                // 更新为用户最新手机号
                mobile = member.getMobile();
                templateCode = smsSetting.getWalletPasswordTemplateCode();
                break;
            }
            // 如果不是有效的验证码手段，则此处不进行短信操作
            default:
                return;
        }
        // 按最终手机号限流（改密等场景会改写 mobile）
        assertMobileSendRate(mobile);
        // 如果是测试模式 默认验证码 6个1；正式环境禁止把验证码打进日志
        if (smsSetting.getIsTestModel()) {
            code = "111111";
            log.info("测试模式 - 已生成短信验证码，mobile={}", mobile);
        } else {
            log.info("短信验证码已发送，mobile={}", mobile);
            smsPluginFactory.smsPlugin().sendSmsCode(smsSetting.getSignName(), mobile, params, templateCode);
        }
        // 缓存中写入要验证的信息
        cache.put(cacheKey(verificationEnums, mobile, uuid), code, 300L);
        // 发送成功后再记频率，避免配置错误时误锁手机号
        cache.put(CachePrefix.SMS_SEND_RATE.getPrefix() + mobile, "1", 60L);
    }

    /** 同一手机号 60 秒内已发送过则拒绝 */
    private void assertMobileSendRate(String mobile) {
        if (Strings.isBlank(mobile)) {
            return;
        }
        if (cache.hasKey(CachePrefix.SMS_SEND_RATE.getPrefix() + mobile)) {
            throw new ServiceException(ResultCode.LIMIT_ERROR, "短信发送过于频繁，请稍后再试");
        }
    }

    @Override
    public boolean verifyCode(String mobile, VerificationEnums verificationEnums, String uuid, String code) {
        Object result = cache.get(cacheKey(verificationEnums, mobile, uuid));
        if (code.equals(result)) {
            // 校验之后，删除
            cache.remove(cacheKey(verificationEnums, mobile, uuid));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void sendNoticeSms(String signName, String mobile, String templateCode, Map<String, String> param) {
        smsPluginFactory.smsPlugin().sendSmsCode(signName, mobile, param, templateCode);
    }

    /**
     * 生成缓存key
     *
     * @param verificationEnums 验证场景
     * @param mobile            手机号码
     * @param uuid              用户标识 uuid
     * @return
     */
    static String cacheKey(VerificationEnums verificationEnums, String mobile, String uuid) {
        return CachePrefix.SMS_CODE.getPrefix() + verificationEnums.name() + uuid + mobile;
    }
}
