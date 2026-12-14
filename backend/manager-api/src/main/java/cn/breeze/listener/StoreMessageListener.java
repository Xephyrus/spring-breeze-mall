package cn.breeze.listener;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.event.StoreSettingChangeEvent;
import cn.breeze.message.QueueMessage;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.rocketmq.tags.StoreTagsEnum;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 店铺消息
 * @author chc
 * @since 2022/6/2114:46
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class StoreMessageListener {
    private final List<StoreSettingChangeEvent> storeSettingChangeEventList;

    public void onMessage(QueueMessage messageExt) {
        switch (StoreTagsEnum.valueOf(messageExt.getTags())) {
            // 修改店铺
            case EDIT_STORE_SETTING:
                for (StoreSettingChangeEvent storeSettingChangeEvent : storeSettingChangeEventList) {
                    try {
                        Store store = JsonUtil.parseObject(new String(messageExt.getBody()), Store.class);
                        storeSettingChangeEvent.storeSettingChange(store);
                    } catch (Exception e) {
                        log.error(
                                "客户{},在{}业务中，状态修改事件执行异常",
                                new String(messageExt.getBody()),
                                storeSettingChangeEvent.getClass().getName(),
                                e);
                    }
                }
                break;
            default:
                break;
        }
    }
}
