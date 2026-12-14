package cn.breeze.modules.system.service;

import cn.breeze.modules.system.entity.dos.Setting;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

/**
 * 配置业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:46 下午
 */
@CacheConfig(cacheNames = "{setting}")
public interface SettingService {

    /**
     * 按配置 key 查询配置（与 {@link #get(String)} 同源，不走缓存）。
     *
     * @param key 配置 key
     * @return 配置，不存在时返回 null
     */
    Setting getById(String key);

    /**
     * 通过key获取
     *
     * @param key
     * @return
     */
    @Cacheable(key = "#key")
    Setting get(String key);

    /**
     * 修改
     *
     * @param setting
     * @return
     */
    @CacheEvict(key = "#setting.id")
    boolean saveUpdate(Setting setting);
}
