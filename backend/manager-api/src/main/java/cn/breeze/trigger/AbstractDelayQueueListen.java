package cn.breeze.trigger;

import cn.breeze.cache.Cache;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.ThreadPoolUtil;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.util.CollectionUtils;

/**
 * 延时队列工厂
 *
 * @author paulG
 * @since 2020/11/7
 **/
@Slf4j
public abstract class AbstractDelayQueueListen implements ApplicationRunner {

    private final Cache<Object> cache;

    /**
     * 子类通过 protected 构造器传入缓存；抽象类不能靠 Lombok 让子类自动转发参数。
     *
     * @param cache 缓存
     */
    protected AbstractDelayQueueListen(Cache<Object> cache) {
        this.cache = cache;
    }

    /**
     * 延时队列机器开始运作
     */
    private void startDelayQueueMachine() {
        log.info("延时队列机器{}开始运作", setDelayQueueName());

        // 监听redis队列
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // 获取当前时间的时间戳
                long now = System.currentTimeMillis() / 1000;
                // 获取当前时间前需要执行的任务列表
                Set<ZSetOperations.TypedTuple<Object>> tuples = cache.zRangeByScore(setDelayQueueName(), 0, now);

                // 如果任务不为空
                if (!CollectionUtils.isEmpty(tuples)) {
                    log.info("执行任务:{}", JsonUtil.toJson(tuples));

                    for (ZSetOperations.TypedTuple<Object> tuple : tuples) {
                        String jobId = (String) tuple.getValue();
                        // 移除缓存，如果移除成功则表示当前线程处理了延时任务，则执行延时任务
                        Long num = cache.zRemove(setDelayQueueName(), jobId);
                        // 如果移除成功, 则执行
                        if (num != null && num > 0) {
                            ThreadPoolUtil.execute(() -> invoke(jobId));
                        }
                    }
                }

            } catch (Exception e) {
                log.error("处理延时任务发生异常,异常原因为{}", e.getMessage(), e);
            } finally {
                // 间隔5秒钟轮询一次
                try {
                    TimeUnit.SECONDS.sleep(5L);
                } catch (InterruptedException e) {
                    log.warn("延时队列机器{}轮询被中断", setDelayQueueName());
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /**
     * 最终执行的任务方法
     *
     * @param jobId 任务id
     */
    public abstract void invoke(String jobId);

    /**
     * 要实现延时队列的名字
     * @return 促销延时队列名称
     */
    public abstract String setDelayQueueName();

    /**
     * 监听队列（启动独立守护线程轮询，避免常驻死循环永久占用通用业务线程池核心工作线程）
     */
    public void init() {
        Thread thread = new Thread(
                this::startDelayQueueMachine,
                "breeze-delay-queue-" + setDelayQueueName().toLowerCase());
        thread.setDaemon(true);
        thread.start();
    }
}
