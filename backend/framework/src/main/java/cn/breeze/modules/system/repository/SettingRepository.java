package cn.breeze.modules.system.repository;

import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.mapper.SettingMapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 系统配置数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@Repository
@RequiredArgsConstructor
public class SettingRepository {

    private final SettingMapper settingMapper;

    /**
     * 按配置 key 查询配置。
     *
     * @param id 配置 key（主键）
     * @return 配置（不存在时为空）
     */
    public Optional<Setting> findById(String id) {
        return Optional.ofNullable(settingMapper.selectById(id));
    }

    /**
     * 新增或更新配置（主键已存在则更新，否则新增）。
     *
     * @param setting 配置
     * @return 是否成功
     */
    public boolean saveOrUpdate(Setting setting) {
        if (setting.getId() != null && settingMapper.selectById(setting.getId()) != null) {
            return settingMapper.updateById(setting) > 0;
        }
        return settingMapper.insert(setting) > 0;
    }
}
