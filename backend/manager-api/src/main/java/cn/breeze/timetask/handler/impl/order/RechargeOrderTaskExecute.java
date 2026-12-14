package cn.breeze.timetask.handler.impl.order;

import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.SettingValues;
import cn.breeze.modules.system.entity.dto.OrderSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.modules.wallet.service.RechargeService;
import cn.breeze.timetask.handler.EveryMinuteExecute;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 充值订单自动取消（每分钟执行）
 *
 * @author zhuhai
 * @since 2021/3/11
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class RechargeOrderTaskExecute implements EveryMinuteExecute {
    /**
     * 充值
     */
    private final RechargeService rechargeService;
    /**
     * 设置
     */
    private final SettingService settingService;

    @Override
    public void execute() {
        OrderSetting orderSetting =
                SettingValues.optional(settingService, SettingEnum.ORDER_SETTING, OrderSetting.class);
        if (orderSetting != null && orderSetting.getAutoCancel() != null) {
            // 充值订单自动取消时间 = 当前时间 - 自动取消时间分钟数
            Date cancelTime = DateUtil.offsetMinute(DateUtil.date(), -orderSetting.getAutoCancel());
            // 查询条件收进 RechargeService：这里只要「超时未支付的单号」
            for (String sn : rechargeService.listUnpaidSnBefore(cancelTime)) {
                rechargeService.rechargeOrderCancel(sn);
            }
        }
    }
}
