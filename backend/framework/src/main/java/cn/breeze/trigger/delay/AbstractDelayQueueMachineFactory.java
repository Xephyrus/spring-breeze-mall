package cn.breeze.trigger.delay;

import cn.breeze.cache.Cache;
import cn.breeze.common.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 延时队列工厂
 *
 * @author paulG
 * @since 2020/11/7
 **/
@Slf4j
public abstract class AbstractDelayQueueMachineFactory {

    private final Cache<Object> cache;

    /**
     * 子类通过 protected 构造器传入缓存（Lombok 不会让子类自动转发 super 参数）。
     *
     * @param cache 缓存
     */
    protected AbstractDelayQueueMachineFactory(Cache<Object> cache) {
        this.cache = cache;
    }

    /**
     * 插入任务id
     *
     * @param jobId       任务id(队列内唯一)
     * @param triggerTime 执行时间 时间戳（毫秒）
     * @return 是否插入成功
     */
    public boolean addJob(String jobId, Long triggerTime) {

        // redis 中排序时间
        long delaySeconds = triggerTime / 1000;
        // 增加延时任务 参数依次为：队列名称、执行时间、任务id
        boolean result = cache.zAdd(setDelayQueueName(), delaySeconds, jobId);
        log.info("增加延时任务, 缓存key {}, 执行时间 {},任务id {}", setDelayQueueName(), DateUtil.toString(triggerTime), jobId);
        return result;
    }

    /**
     * 要实现延时队列的名字
     * @return 延时队列的名字
     */
    public abstract String setDelayQueueName();
}
