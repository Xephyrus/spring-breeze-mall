package cn.breeze.modules.system.entity.dto.connect;

import cn.breeze.modules.system.entity.dto.connect.dto.WechatConnectSettingItem;
import java.util.List;
import lombok.Data;

/**
 * 微信设置
 *
 * @author Chopper
 * @since 2020/11/17 8:00 下午
 */
@Data
public class WechatConnectSetting {

    /**
     * 微信联合登录配置
     */
    List<WechatConnectSettingItem> wechatConnectSettingItems;
}
