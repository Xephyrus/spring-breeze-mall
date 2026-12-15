package cn.breeze.it.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.mapper.GoodsSkuMapper;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 核心库存持久化集成测试：真实 MySQL + Flyway + MyBatis。
 *
 * <p>验证 GoodsSkuMapper 的原子扣减/增加 SQL：库存不足时影响行数为 0 且不写负库存；
 * 并发扣减不会超卖。默认跳过，CI 设置 BREEZE_TEST_CORE_IT=true 后运行。
 */
@EnabledIfEnvironmentVariable(named = "BREEZE_TEST_CORE_IT", matches = "(?i)true")
@SpringBootTest(
        properties = {
            "spring.flyway.enabled=true",
            "spring.flyway.placeholder-replacement=false",
            "breeze.live.mqtt.enabled=false",
        })
class StockPersistenceIntegrationTest {

    private static final String TEST_USER = "it-core-stock";
    private static final AtomicLong IDS =
            new AtomicLong(8_100_000_000_000_000_000L + (System.currentTimeMillis() % 1_000_000_000L) * 100L);

    @Autowired
    private GoodsSkuMapper goodsSkuMapper;

    @Test
    @Timeout(60)
    void atomicDeductAndIncreaseNeverWriteNegativeStock() {
        String skuId = nextId();
        goodsSkuMapper.insert(newSku(skuId));
        try {
            assertEquals(1, goodsSkuMapper.reduceStock(skuId, 4));
            assertEquals(6, goodsSkuMapper.selectById(skuId).getQuantity());

            assertEquals(0, goodsSkuMapper.reduceStock(skuId, 7), "库存不足时扣减必须返回 0");
            assertEquals(6, goodsSkuMapper.selectById(skuId).getQuantity(), "失败扣减不能写负库存");

            assertEquals(1, goodsSkuMapper.increaseStock(skuId, 3));
            assertEquals(9, goodsSkuMapper.selectById(skuId).getQuantity());
        } finally {
            goodsSkuMapper.deleteById(skuId);
        }
    }

    @Test
    @Timeout(60)
    void concurrentDeductionsNeverOversell() throws Exception {
        String skuId = nextId();
        goodsSkuMapper.insert(newSku(skuId));
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Integer> first = pool.submit(() -> {
                ready.countDown();
                start.await();
                return goodsSkuMapper.reduceStock(skuId, 6);
            });
            Future<Integer> second = pool.submit(() -> {
                ready.countDown();
                start.await();
                return goodsSkuMapper.reduceStock(skuId, 6);
            });
            ready.await(10, TimeUnit.SECONDS);
            start.countDown();

            int succeeded = first.get(20, TimeUnit.SECONDS) + second.get(20, TimeUnit.SECONDS);
            assertEquals(1, succeeded, "10 件库存只允许一笔 6 件扣减成功");
            assertEquals(4, goodsSkuMapper.selectById(skuId).getQuantity());
        } finally {
            pool.shutdownNow();
            goodsSkuMapper.deleteById(skuId);
        }
    }

    private static GoodsSku newSku(String id) {
        GoodsSku sku = new GoodsSku();
        sku.setId(id);
        sku.setCreateBy(TEST_USER);
        sku.setRecommend(false);
        sku.setGoodsId("IT-GOODS");
        sku.setGoodsName("IT stock sku");
        sku.setSn("IT-SKU-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        sku.setQuantity(10);
        return sku;
    }

    private static String nextId() {
        return Long.toString(IDS.incrementAndGet());
    }
}
