package cn.breeze.common.properties;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.sensitive.SensitiveFilterScene;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.SpringContextUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.SecuritySetting;
import cn.breeze.modules.system.entity.dto.SensitiveWordsSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 系统设置
 *
 * @author Chopper
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "breeze.system")
public class SystemSettingProperties {

    /**
     * 是否是演示站点
     */
    private Boolean isDemoSite = false;

    /**
     * 测试模式
     * 验证码短信为6个1
     */
    private Boolean isTestModel = false;

    /**
     * 脱敏级别：
     * 0：不做脱敏处理
     * 1：管理端用户手机号等信息脱敏
     * 2：商家端信息脱敏（为2时，表示管理端，商家端同时脱敏）
     */
    private Integer sensitiveLevel = 0;

    /**
     * 敏感词设置缓存时间（秒），兜底5分钟
     */
    private static final long SENSITIVE_WORDS_SETTING_CACHE_TIME = 300L;

    private SecuritySetting getSecuritySetting() {
        try {
            SettingService settingService = SpringContextUtil.getBean(SettingService.class);
            if (settingService != null) {
                Setting setting = settingService.get(SettingEnum.SECURITY_SETTING.name());
                if (setting != null && Strings.isNotBlank(setting.getSettingValue())) {
                    return JsonUtil.parseObject(setting.getSettingValue(), SecuritySetting.class);
                }
            }
        } catch (Exception ignored) {
            // 有意忽略：配置解析失败时回退默认值，不阻断启动
        }
        return null;
    }

    public Boolean getDemoSite() {
        SecuritySetting securitySetting = getSecuritySetting();
        if (securitySetting != null && securitySetting.getIsDemoSite() != null) {
            return securitySetting.getIsDemoSite();
        }
        if (isDemoSite == null) {
            return false;
        }
        return isDemoSite;
    }

    public Boolean getTestModel() {
        if (isTestModel == null) {
            return false;
        }
        return isTestModel;
    }

    public Integer getSensitiveLevel() {
        SecuritySetting securitySetting = getSecuritySetting();
        if (securitySetting != null && securitySetting.getSensitiveLevel() != null) {
            return securitySetting.getSensitiveLevel();
        }
        if (sensitiveLevel == null) {
            return 0;
        }
        return sensitiveLevel;
    }

    private SensitiveWordsSetting getSensitiveWordsSetting() {
        String settingKey = SettingEnum.SENSITIVE_WORDS_SETTING.name();
        String cacheKey = CachePrefix.SETTING.getPrefix(settingKey);
        try {
            // Spring 按 Class 取泛型 bean 时类型被擦除，这里的转换由容器保证安全
            @SuppressWarnings("unchecked")
            Cache<Object> cache = SpringContextUtil.getBean(Cache.class);
            if (cache != null) {
                String cacheValue = cache.getString(cacheKey);
                if (Strings.isNotBlank(cacheValue)) {
                    return JsonUtil.parseObject(cacheValue, SensitiveWordsSetting.class);
                }
            }
            SettingService settingService = SpringContextUtil.getBean(SettingService.class);
            if (settingService != null) {
                Setting setting = settingService.get(settingKey);
                if (setting != null && Strings.isNotBlank(setting.getSettingValue())) {
                    if (cache != null) {
                        cache.put(cacheKey, setting.getSettingValue(), SENSITIVE_WORDS_SETTING_CACHE_TIME);
                    }
                    return JsonUtil.parseObject(setting.getSettingValue(), SensitiveWordsSetting.class);
                }
            }
        } catch (Exception ignored) {
            // 有意忽略：配置解析失败时回退默认值，不阻断启动
        }
        return null;
    }

    /**
     * 判断某个场景分组是否开启敏感词过滤
     * 设置不存在或解析失败时默认开启，保持现状
     *
     * @param scene 敏感词过滤场景分组
     * @return true-开启过滤，false-关闭过滤
     */
    public boolean isSensitiveFilterEnabled(SensitiveFilterScene scene) {
        SensitiveWordsSetting sensitiveWordsSetting = getSensitiveWordsSetting();
        if (sensitiveWordsSetting == null) {
            return true;
        }
        if (Boolean.FALSE.equals(sensitiveWordsSetting.getEnabled())) {
            return false;
        }
        if (scene == null) {
            return true;
        }
        return sensitiveWordsSetting.getDisabledGroups() == null
                || !sensitiveWordsSetting.getDisabledGroups().contains(scene.name());
    }
}
