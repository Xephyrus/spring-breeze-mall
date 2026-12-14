package cn.breeze.modules.file.plugin;

import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.LocalFileProperties;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.file.entity.enums.OssEnum;
import cn.breeze.modules.file.plugin.impl.AliFilePlugin;
import cn.breeze.modules.file.plugin.impl.HuaweiFilePlugin;
import cn.breeze.modules.file.plugin.impl.LocalFilePlugin;
import cn.breeze.modules.file.plugin.impl.MinioFilePlugin;
import cn.breeze.modules.file.plugin.impl.TencentFilePlugin;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.OssSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 文件服务抽象工厂 直接返回操作类
 *
 * @author Chopper
 * @version v1.0
 * 2022-06-06 11:35
 */
@Component
@RequiredArgsConstructor
public class FilePluginFactory {

    private final SettingService settingService;
    private final LocalFileProperties localFileProperties;

    /**
     * 获取oss client
     *
     * @return
     */
    public FilePlugin filePlugin() {

        OssSetting ossSetting = null;
        try {
            Setting setting = settingService.get(SettingEnum.OSS_SETTING.name());
            if (setting == null || Strings.isBlank(setting.getSettingValue())) {
                ossSetting = this.createDefaultLocalSetting();
            } else {
                ossSetting = JsonUtil.parseObject(setting.getSettingValue(), OssSetting.class);
            }

            switch (OssEnum.valueOf(ossSetting.getType())) {
                case MINIO:
                    return new MinioFilePlugin(ossSetting);
                case ALI_OSS:
                    return new AliFilePlugin(ossSetting);
                case HUAWEI_OBS:
                    return new HuaweiFilePlugin(ossSetting);
                case TENCENT_COS:
                    return new TencentFilePlugin(ossSetting);
                case LOCAL:
                    fillLocalDefault(ossSetting);
                    return new LocalFilePlugin(ossSetting);
                default:
                    throw new ServiceException();
            }
        } catch (Exception e) {
            throw new ServiceException();
        }
    }

    private OssSetting createDefaultLocalSetting() {
        OssSetting ossSetting = new OssSetting();
        ossSetting.setType(OssEnum.LOCAL.name());
        fillLocalDefault(ossSetting);
        return ossSetting;
    }

    private void fillLocalDefault(OssSetting ossSetting) {
        if (Strings.isBlank(ossSetting.getLocalFilePath())) {
            ossSetting.setLocalFilePath(localFileProperties.getPath());
        }
        if (Strings.isBlank(ossSetting.getLocalFileUrlPrefix())) {
            ossSetting.setLocalFileUrlPrefix(localFileProperties.getUrlPrefix());
        }
    }
}
