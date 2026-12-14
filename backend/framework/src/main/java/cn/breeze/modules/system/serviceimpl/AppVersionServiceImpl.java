package cn.breeze.modules.system.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.system.entity.dos.AppVersion;
import cn.breeze.modules.system.repository.SystemSettingRepository;
import cn.breeze.modules.system.service.AppVersionService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * APP版本控制业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 8:02 下午
 */
@Service
@RequiredArgsConstructor
public class AppVersionServiceImpl implements AppVersionService {

    private final SystemSettingRepository systemSettingRepository;

    @Override
    public boolean save(AppVersion appVersion) {
        return systemSettingRepository.insertAppVersion(appVersion);
    }

    @Override
    public AppVersion getById(String id) {
        return systemSettingRepository.findAppVersionById(id).orElse(null);
    }

    @Override
    public boolean updateById(AppVersion appVersion) {
        return systemSettingRepository.updateAppVersion(appVersion);
    }

    @Override
    public boolean removeById(String id) {
        return systemSettingRepository.deleteAppVersionById(id);
    }

    @Override
    public AppVersion getAppVersion(String appType) {
        return systemSettingRepository.findLatestAppVersion(appType).orElse(null);
    }

    @Override
    public boolean checkAppVersion(AppVersion appVersion) {
        if (null == appVersion) {
            throw new ServiceException(ResultCode.APP_VERSION_PARAM_ERROR);
        }
        if (StringUtils.isBlank(appVersion.getType())) {
            throw new ServiceException(ResultCode.APP_VERSION_TYPE_ERROR);
        }
        // 检测版本是否存在（同类型APP下版本不允许重复）
        if (systemSettingRepository.existsByVersionAndType(
                appVersion.getVersion(), appVersion.getType(), appVersion.getId())) {
            throw new ServiceException(ResultCode.APP_VERSION_EXIST);
        }
        return true;
    }

    @Override
    public IPage<AppVersion> pageByType(String type, PageVO pageVO) {
        return systemSettingRepository.pageByType(PageUtil.initPage(pageVO), type);
    }
}
