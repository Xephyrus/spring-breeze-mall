package cn.lili.modules.system.serviceimpl;

import cn.lili.cache.Cache;
import cn.lili.cache.CachePrefix;
import cn.lili.modules.system.entity.dos.Setting;
import cn.lili.modules.system.repository.SettingRepository;
import cn.lili.modules.system.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 配置业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 3:52 下午
 */
@Service
@RequiredArgsConstructor
public class SettingServiceImpl implements SettingService {

    private final Cache<Object> cache;

    private final SettingRepository settingRepository;

    @Override
    public Setting get(String key) {
        return settingRepository.findById(key).orElse(null);
    }

    @Override
    public Setting getById(String key) {
        return settingRepository.findById(key).orElse(null);
    }

    @Override
    public boolean saveUpdate(Setting setting) {
        boolean result = settingRepository.saveOrUpdate(setting);
        if (result) {
            // 删除设置缓存，保证保存即时生效
            cache.remove(CachePrefix.SETTING.getPrefix(setting.getId()));
        }
        return result;
    }
}
