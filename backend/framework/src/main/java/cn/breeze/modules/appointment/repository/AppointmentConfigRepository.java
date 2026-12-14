package cn.breeze.modules.appointment.repository;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.appointment.entity.dos.AppointmentStoreConfig;
import cn.breeze.modules.appointment.entity.dos.AppointmentSystemForm;
import cn.breeze.modules.appointment.mapper.AppointmentStoreConfigMapper;
import cn.breeze.modules.appointment.mapper.AppointmentSystemFormMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 预约配置数据访问：店铺服务模式配置 + 系统自定义表单。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Repository
@RequiredArgsConstructor
public class AppointmentConfigRepository {

    /** 表单启用状态 */
    private static final String STATUS_ENABLED = "ENABLED";

    private final AppointmentStoreConfigMapper storeConfigMapper;

    private final AppointmentSystemFormMapper systemFormMapper;

    /**
     * 店铺的全部服务模式配置（未删除）。
     *
     * @param storeId 店铺 ID
     * @return 配置列表
     */
    public List<AppointmentStoreConfig> listStoreConfig(String storeId) {
        return storeConfigMapper.selectList(new LambdaQueryWrapper<AppointmentStoreConfig>()
                .eq(AppointmentStoreConfig::getStoreId, storeId)
                .eq(AppointmentStoreConfig::getDeleteFlag, false));
    }

    /**
     * 按店铺 + 服务模式查配置（**不过滤删除标记**，保存时用于复用已有记录）。
     *
     * @param storeId     店铺 ID
     * @param serviceMode 服务模式
     * @return 配置（不存在时为空）
     */
    public Optional<AppointmentStoreConfig> findByStoreAndMode(String storeId, String serviceMode) {
        return Optional.ofNullable(storeConfigMapper.selectOne(new LambdaQueryWrapper<AppointmentStoreConfig>()
                .eq(AppointmentStoreConfig::getStoreId, storeId)
                .eq(AppointmentStoreConfig::getServiceMode, serviceMode)));
    }

    /**
     * 按店铺 + 服务模式查**生效中**（未删除）的配置。
     *
     * @param storeId     店铺 ID
     * @param serviceMode 服务模式
     * @return 配置（不存在时为空）
     */
    public Optional<AppointmentStoreConfig> findActiveByStoreAndMode(String storeId, String serviceMode) {
        return Optional.ofNullable(storeConfigMapper.selectOne(new LambdaQueryWrapper<AppointmentStoreConfig>()
                .eq(AppointmentStoreConfig::getStoreId, storeId)
                .eq(AppointmentStoreConfig::getServiceMode, serviceMode)
                .eq(AppointmentStoreConfig::getDeleteFlag, false)));
    }

    /**
     * 系统表单分页（未删除，按更新时间倒序）。
     *
     * @param storeId    店铺 ID
     * @param pageNumber 页码
     * @param pageSize   每页条数
     * @param formName   表单名（模糊，可空）
     * @param status     状态（可空）
     * @return 表单分页
     */
    public IPage<AppointmentSystemForm> pageSystemForms(
            String storeId, int pageNumber, int pageSize, String formName, String status) {
        return systemFormMapper.selectPage(
                new Page<>(pageNumber, pageSize),
                new LambdaQueryWrapper<AppointmentSystemForm>()
                        .eq(AppointmentSystemForm::getStoreId, storeId)
                        .eq(AppointmentSystemForm::getDeleteFlag, false)
                        .like(Strings.isNotBlank(formName), AppointmentSystemForm::getFormName, formName)
                        .eq(Strings.isNotBlank(status), AppointmentSystemForm::getStatus, status)
                        .orderByDesc(AppointmentSystemForm::getUpdateTime));
    }

    /**
     * 店铺启用的系统表单（按创建时间倒序）。
     *
     * @param storeId 店铺 ID
     * @return 表单列表
     */
    public List<AppointmentSystemForm> listEnabledSystemForms(String storeId) {
        return systemFormMapper.selectList(new LambdaQueryWrapper<AppointmentSystemForm>()
                .eq(AppointmentSystemForm::getStoreId, storeId)
                .eq(AppointmentSystemForm::getStatus, STATUS_ENABLED)
                .eq(AppointmentSystemForm::getDeleteFlag, false)
                .orderByDesc(AppointmentSystemForm::getCreateTime));
    }
}
