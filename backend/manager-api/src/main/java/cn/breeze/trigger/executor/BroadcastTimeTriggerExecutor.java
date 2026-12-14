package cn.breeze.trigger.executor;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.goods.service.StudioService;
import cn.breeze.trigger.TimeTriggerExecutor;
import cn.breeze.trigger.message.BroadcastMessage;
import cn.breeze.trigger.model.TimeExecuteConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 直播间事件触发
 *
 * @author Bulbasaur
 * @since 2021/6/1 5:02 下午
 */
@Slf4j
@Component(TimeExecuteConstant.BROADCAST_EXECUTOR)
@RequiredArgsConstructor
public class BroadcastTimeTriggerExecutor implements TimeTriggerExecutor {

    private final StudioService studioService;

    @Override
    public void execute(Object object) {
        // 直播间订单消息
        BroadcastMessage broadcastMessage = JsonUtil.parseObject(JsonUtil.toJson(object), BroadcastMessage.class);
        if (broadcastMessage != null && broadcastMessage.getStudioId() != null) {
            log.info("直播间消费：{}", broadcastMessage);
            // 修改直播间状态
            studioService.updateStudioStatus(broadcastMessage);
        }
    }
}
