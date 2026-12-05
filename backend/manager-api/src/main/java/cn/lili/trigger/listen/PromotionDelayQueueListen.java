package cn.lili.trigger.listen;

import cn.lili.common.utils.JsonUtil;
import cn.lili.trigger.AbstractDelayQueueListen;
import cn.lili.trigger.enums.DelayQueueEnums;
import cn.lili.trigger.interfaces.TimeTrigger;
import cn.lili.trigger.model.TimeTriggerMsg;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;

/**
 * PromotionTimeTriggerListen
 *
 * @author Chopper
 * @version v1.0
 * 2021-06-11 10:47
 */
@Component
public class PromotionDelayQueueListen extends AbstractDelayQueueListen {

    private final TimeTrigger timeTrigger;

    /**
     * 依赖全部构造器注入；缓存由抽象基类持有。
     *
     * @param timeTrigger 延时任务执行器
     * @param cache       延时队列缓存
     */
    public PromotionDelayQueueListen(TimeTrigger timeTrigger, cn.lili.cache.Cache<Object> cache) {
        super(cache);
        this.timeTrigger = timeTrigger;
    }

    @Override
    public void invoke(String jobId) {
        timeTrigger.execute(JsonUtil.parseObject(jobId, TimeTriggerMsg.class));
    }

    @Override
    public String setDelayQueueName() {
        return DelayQueueEnums.PROMOTION.name();
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        this.init();
    }
}
