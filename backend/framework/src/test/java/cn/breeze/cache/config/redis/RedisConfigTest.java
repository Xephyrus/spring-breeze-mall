package cn.breeze.cache.config.redis;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.redisson.config.Config;
import org.springframework.boot.data.redis.autoconfigure.DataRedisProperties;

/**
 * Redisson 配置构建：三种部署模式各自取哪一份节点列表。
 *
 * <p>这里回归的是一个**启动即崩**的缺陷：哨兵模式分支里原先遍历的是
 * {@code redisProperties.getCluster().getNodes()}——哨兵部署下 cluster 通常为 null，
 * 于是 {@code Redisson.create} 之前就 NPE，应用起不来。
 *
 * <p>之所以把构建逻辑抽成 {@code buildConfig()}（不建立连接）就是为了能测：
 * 直接调 {@code redisson(...)} 会真的去连 Redis。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
class RedisConfigTest {

    private final RedisConfig redisConfig = new RedisConfig();

    @DisplayName("哨兵模式：地址取自 sentinel.nodes，而不是 cluster.nodes")
    @Test
    void sentinelModeUsesSentinelNodes() {
        DataRedisProperties properties = new DataRedisProperties();
        DataRedisProperties.Sentinel sentinel = new DataRedisProperties.Sentinel();
        sentinel.setMaster("mymaster");
        sentinel.setNodes(List.of("127.0.0.1:26379", "127.0.0.1:26380"));
        properties.setSentinel(sentinel);
        // 故意不配置 cluster：修复前这里会 NPE
        properties.setCluster(null);

        Config config = redisConfig.buildConfig(properties);

        assertThat(config.isSentinelConfig()).isTrue();
        assertThat(config.useSentinelServers().getSentinelAddresses())
                .containsExactly("redis://127.0.0.1:26379", "redis://127.0.0.1:26380");
        assertThat(config.useSentinelServers().getMasterName()).isEqualTo("mymaster");
    }

    @DisplayName("集群模式：地址取自 cluster.nodes")
    @Test
    void clusterModeUsesClusterNodes() {
        DataRedisProperties properties = new DataRedisProperties();
        properties.setSentinel(null);
        DataRedisProperties.Cluster cluster = new DataRedisProperties.Cluster();
        cluster.setNodes(List.of("127.0.0.1:7000", "127.0.0.1:7001"));
        properties.setCluster(cluster);

        Config config = redisConfig.buildConfig(properties);

        assertThat(config.isClusterConfig()).isTrue();
        assertThat(config.useClusterServers().getNodeAddresses())
                .containsExactly("redis://127.0.0.1:7000", "redis://127.0.0.1:7001");
    }

    @DisplayName("单机模式：host:port 拼成 redis:// 地址")
    @Test
    void singleModeUsesHostAndPort() {
        DataRedisProperties properties = new DataRedisProperties();
        properties.setSentinel(null);
        properties.setCluster(null);
        properties.setHost("127.0.0.1");
        properties.setPort(6379);

        Config config = redisConfig.buildConfig(properties);

        assertThat(config.isSingleConfig()).isTrue();
        assertThat(config.useSingleServer().getAddress()).isEqualTo("redis://127.0.0.1:6379");
    }

    @DisplayName("密码为空时不下发密码，非空时下发")
    @Test
    void passwordIsOnlyAppliedWhenPresent() {
        DataRedisProperties blank = new DataRedisProperties();
        blank.setSentinel(null);
        blank.setCluster(null);
        blank.setHost("127.0.0.1");
        blank.setPort(6379);
        blank.setPassword("");
        assertThat(redisConfig.buildConfig(blank).useSingleServer().getPassword())
                .isNull();

        DataRedisProperties withPassword = new DataRedisProperties();
        withPassword.setSentinel(null);
        withPassword.setCluster(null);
        withPassword.setHost("127.0.0.1");
        withPassword.setPort(6379);
        withPassword.setPassword("secret");
        assertThat(redisConfig.buildConfig(withPassword).useSingleServer().getPassword())
                .isEqualTo("secret");
    }
}
