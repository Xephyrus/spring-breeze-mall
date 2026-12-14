package cn.breeze.modules.system.entity.dto.connect;

import cn.breeze.modules.system.entity.dto.connect.dto.QQConnectSettingItem;
import java.util.List;
import lombok.Data;

/**
 * QQ联合登录设置
 *
 * @author Chopper
 * @since 2020/11/17 7:59 下午
 */
@Data
public class QQConnectSetting {

    /**
     * qq联合登录配置
     */
    List<QQConnectSettingItem> qqConnectSettingItemList;
}
