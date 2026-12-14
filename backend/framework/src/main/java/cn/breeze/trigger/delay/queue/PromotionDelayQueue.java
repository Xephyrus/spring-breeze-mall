package cn.breeze.trigger.delay.queue;

import cn.breeze.trigger.delay.AbstractDelayQueueMachineFactory;
import cn.breeze.trigger.enums.DelayQueueEnums;
import org.springframework.stereotype.Component;

/**
 * 促销延迟队列
 *
 * @author paulG
 * @version v4.1
 * @since 2020/11/17 7:19 下午
 * @since 1
 */
@Component
public class PromotionDelayQueue extends AbstractDelayQueueMachineFactory {

    /**
     * 缓存由抽象基类持有。
     *
     * @param cache 延时队列缓存
     */
    public PromotionDelayQueue(cn.breeze.cache.Cache<Object> cache) {
        super(cache);
    }

    @Override
    public String setDelayQueueName() {
        return DelayQueueEnums.PROMOTION.name();
    }
}
