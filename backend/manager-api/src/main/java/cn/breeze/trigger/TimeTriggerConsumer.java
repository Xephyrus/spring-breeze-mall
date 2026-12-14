package cn.breeze.trigger;

import cn.breeze.cache.Cache;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.SpringContextUtil;
import cn.breeze.trigger.model.TimeTriggerMsg;
import cn.breeze.trigger.util.DelayQueueTools;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 事件触发消费者
 *
 * @author paulG
 * @since 2020/11/17 7:19 下午
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TimeTriggerConsumer {
    private final Cache<Object> cache;

    public void onMessage(TimeTriggerMsg timeTriggerMsg) {
        try {
            String key = DelayQueueTools.generateKey(
                    timeTriggerMsg.getTriggerExecutor(),
                    timeTriggerMsg.getTriggerTime(),
                    timeTriggerMsg.getUniqueKey());

            if (cache.get(key) == null) {
                log.info("执行器执行被取消：{} | 任务标识：{}", timeTriggerMsg.getTriggerExecutor(), timeTriggerMsg.getUniqueKey());
                return;
            }

            log.info("执行器执行：" + timeTriggerMsg.getTriggerExecutor());
            log.info("执行器参数：" + JsonUtil.toJson(timeTriggerMsg.getParam()));

            cache.remove(key);

            TimeTriggerExecutor executor =
                    (TimeTriggerExecutor) SpringContextUtil.getBean(timeTriggerMsg.getTriggerExecutor());
            executor.execute(timeTriggerMsg.getParam());
        } catch (Exception e) {
            log.error("mq延时任务异常", e);
        }
    }
}
