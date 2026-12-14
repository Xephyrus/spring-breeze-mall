package cn.breeze.modules.sms.plugin;

import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.sms.entity.enums.SmsEnum;
import cn.breeze.modules.sms.plugin.impl.AliSmsPlugin;
import cn.breeze.modules.sms.plugin.impl.HuaweiSmsPlugin;
import cn.breeze.modules.sms.plugin.impl.TencentSmsPlugin;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.SmsSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 短信服务抽象工厂 直接返回操作类
 *
 * @author Bulbasaur
 * @version v1.0
 * @since 2023-02-16
 */
@Component
@RequiredArgsConstructor
public class SmsPluginFactory {

    private final SettingService settingService;

    /**
     * 获取oss client
     *
     * @return
     */
    public SmsPlugin smsPlugin() {

        SmsSetting smsSetting = null;
        try {
            Setting setting = settingService.get(SettingEnum.SMS_SETTING.name());

            smsSetting = JsonUtil.parseObject(setting.getSettingValue(), SmsSetting.class);

            switch (SmsEnum.valueOf(smsSetting.getType())) {
                case ALI:
                    return new AliSmsPlugin(smsSetting);
                case TENCENT:
                    return new TencentSmsPlugin(smsSetting);
                case HUAWEI:
                    return new HuaweiSmsPlugin(smsSetting);
                default:
                    throw new ServiceException();
            }
        } catch (Exception e) {
            throw new ServiceException();
        }
    }
}
