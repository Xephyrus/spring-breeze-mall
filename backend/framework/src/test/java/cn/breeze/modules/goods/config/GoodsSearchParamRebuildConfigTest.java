package cn.breeze.modules.goods.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.ThreadPoolExecutor;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 全量重建专用执行器：单线程、队列容量 1、拒绝丢弃。
 *
 * @author Mike
 * @date 2026-09-03
 */
class GoodsSearchParamRebuildConfigTest {

    /**
     * 验证搜索参数重建线程池使用单线程、单任务队列及丢弃策略。
     */
    @Test
    void executorIsSingleThreadWithQueueOneAndDiscardPolicy() {
        GoodsSearchParamRebuildConfig config = new GoodsSearchParamRebuildConfig();
        ThreadPoolTaskExecutor executor = config.goodsSearchParamRebuildExecutor();
        try {
            assertThat(executor.getCorePoolSize()).isEqualTo(1);
            assertThat(executor.getMaxPoolSize()).isEqualTo(1);
            assertThat(executor.getThreadNamePrefix()).isEqualTo("goods-search-param-rebuild-");
            ThreadPoolExecutor raw = executor.getThreadPoolExecutor();
            assertThat(raw.getQueue().remainingCapacity()).isEqualTo(1);
            assertThat(raw.getRejectedExecutionHandler()).isInstanceOf(ThreadPoolExecutor.DiscardPolicy.class);
        } finally {
            executor.shutdown();
        }
    }
}
