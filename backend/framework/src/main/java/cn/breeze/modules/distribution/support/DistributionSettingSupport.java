package cn.breeze.modules.distribution.support;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.DistributionSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 分销基础设置读取与归一化。
 *
 * @author Bulbasaur
 * @since 2026-07-28
 */
@Component
@RequiredArgsConstructor
public class DistributionSettingSupport {

    private final SettingService settingService;

    /**
     * 读取分销基础设置。
     *
     * @return 分销设置
     */
    public DistributionSetting getSetting() {
        Setting setting = settingService.get(SettingEnum.DISTRIBUTION_SETTING.name());
        DistributionSetting distributionSetting = setting == null || setting.getSettingValue() == null
                ? DistributionSetting.defaultSetting()
                : JsonUtil.parseObject(setting.getSettingValue(), DistributionSetting.class);
        distributionSetting.applyDefaults();
        return distributionSetting;
    }

    /**
     * 保存并校验分销基础设置。
     *
     * @param setting 分销设置
     */
    public void saveSetting(DistributionSetting setting) {
        if (setting == null) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        normalize(setting);
        Setting entity = settingService.getById(SettingEnum.DISTRIBUTION_SETTING.name());
        if (entity == null) {
            entity = new Setting();
            entity.setId(SettingEnum.DISTRIBUTION_SETTING.name());
        }
        entity.setSettingValue(JsonUtil.toJson(setting));
        settingService.saveUpdate(entity);
    }

    /**
     * 归一化并校验分销基础设置字段。
     *
     * @param setting 分销设置
     */
    public void normalize(DistributionSetting setting) {
        if (setting == null) {
            return;
        }
        setting.applyDefaults();
        if (setting.getDistributorName().length() > 20) {
            throw new ServiceException(ResultCode.PARAMS_ERROR, "分销员名称不能超过20个字符");
        }
    }
}
