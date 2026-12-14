package cn.breeze.common.utils;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 线程工具：替代 Hutool 的 {@code ThreadFactoryBuilder} 常用能力。
 *
 * @author Bulishi
 */
public final class Threads {

    private Threads() {}

    /**
     * 创建具名线程工厂。
     *
     * @param namePrefix 线程名前缀
     * @param daemon     是否守护线程
     * @param handler    未捕获异常处理器（可为 null）
     * @return 线程工厂
     */
    public static ThreadFactory namedFactory(
            String namePrefix, boolean daemon, Thread.UncaughtExceptionHandler handler) {
        AtomicInteger counter = new AtomicInteger(0);
        return runnable -> {
            Thread thread = new Thread(runnable, namePrefix + counter.incrementAndGet());
            thread.setDaemon(daemon);
            if (handler != null) {
                thread.setUncaughtExceptionHandler(handler);
            }
            return thread;
        };
    }
}
