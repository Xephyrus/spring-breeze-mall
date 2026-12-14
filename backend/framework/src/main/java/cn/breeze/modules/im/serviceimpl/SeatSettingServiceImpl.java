package cn.breeze.modules.im.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.modules.im.entity.dos.SeatSetting;
import cn.breeze.modules.im.repository.SeatRepository;
import cn.breeze.modules.im.service.SeatSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 坐席设置业务层实现
 *
 * @author pikachu
 * @since 2020-02-18 16:18:56
 */
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class SeatSettingServiceImpl implements SeatSettingService {

    private final SeatRepository seatRepository;

    @Override
    public SeatSetting getSetting(String storeId) {
        SeatSetting seatSetting = seatRepository.findSettingByTenantId(storeId).orElse(null);
        if (seatSetting == null) {
            seatSetting = new SeatSetting();
            seatSetting.setOutLineAutoReply("您好，我现在不在线，请您留下关键内容和联系方式，我看到后会立马回电。");
            seatSetting.setLongTermAutoReply("您好，我正在查阅相关资料，请您稍等。");
            seatSetting.setWelcome("您好，请问有什么可以帮您？");
            seatSetting.setTenantId(storeId);
            seatRepository.insertSetting(seatSetting);
        }
        return seatSetting;
    }

    @Override
    public SeatSetting updateByStore(SeatSetting seatSetting) {
        SeatSetting oldSetting =
                seatRepository.findSettingById(seatSetting.getId()).orElse(null);
        if (oldSetting == null) {
            throw new ServiceException(ResultCode.ERROR);
        }
        if (oldSetting.getTenantId().equals(seatSetting.getTenantId())) {
            seatRepository.updateSetting(seatSetting);
        } else {
            throw new ServiceException(ResultCode.ERROR);
        }
        return seatSetting;
    }
}
