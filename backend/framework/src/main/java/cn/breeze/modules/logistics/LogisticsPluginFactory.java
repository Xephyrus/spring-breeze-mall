package cn.breeze.modules.logistics;

import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.logistics.entity.enums.LogisticsEnum;
import cn.breeze.modules.logistics.plugin.kdniao.KdniaoPlugin;
import cn.breeze.modules.logistics.plugin.kuaidi100.Kuaidi100Plugin;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.LogisticsSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 文件服务抽象工厂 直接返回操作类
 *
 * @author Bulbasaur
 * @version v1.0
 * 2022-06-06 11:35
 */
@Component
@RequiredArgsConstructor
public class LogisticsPluginFactory {

    private final SettingService settingService;

    /**
     * 获取logistics client
     *
     * @return
     */
    public LogisticsPlugin filePlugin() {

        LogisticsSetting logisticsSetting = null;
        try {
            Setting setting = settingService.get(SettingEnum.LOGISTICS_SETTING.name());
            logisticsSetting = JsonUtil.parseObject(setting.getSettingValue(), LogisticsSetting.class);
            switch (LogisticsEnum.valueOf(logisticsSetting.getType())) {
                case KDNIAO:
                    return new KdniaoPlugin(logisticsSetting);
                case KUAIDI100:
                    return new Kuaidi100Plugin(logisticsSetting);
                default:
                    throw new ServiceException();
            }
        } catch (Exception e) {
            throw new ServiceException();
        }
    }
}
