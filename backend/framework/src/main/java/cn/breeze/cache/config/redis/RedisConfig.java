package cn.breeze.cache.config.redis;

import cn.breeze.common.utils.Strings;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.ClusterServersConfig;
import org.redisson.config.Config;
import org.redisson.config.SentinelServersConfig;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.data.redis.autoconfigure.DataRedisProperties;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Role;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * 自定义redis配置
 *
 * @author Chopper
 * @version v4.0
 * @since 2021/3/20 09:37
 */
@Slf4j
@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@ConditionalOnClass(RedisOperations.class)
@EnableConfigurationProperties(DataRedisProperties.class)
public class RedisConfig {

    private static final String REDIS_PREFIX = "redis://";

    @Value("${breeze.cache.timeout:7200}")
    private Integer timeout;

    /**
     * 当有多个管理器的时候，必须使用该注解在一个管理器上注释：表示该管理器为默认的管理器
     *
     * @param connectionFactory 链接工厂
     * @return 缓存
     */
    @Bean
    @Primary
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // 初始化一个RedisCacheWriter
        RedisCacheWriter redisCacheWriter = RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory);
        // 序列化方式2
        JacksonRedisSerializer jacksonRedisSerializer = new JacksonRedisSerializer();
        RedisSerializationContext.SerializationPair<Object> pair =
                RedisSerializationContext.SerializationPair.fromSerializer(jacksonRedisSerializer);
        RedisCacheConfiguration defaultCacheConfig =
                RedisCacheConfiguration.defaultCacheConfig().serializeValuesWith(pair);
        // 设置过期时间
        defaultCacheConfig = defaultCacheConfig.entryTtl(Duration.ofSeconds(timeout));

        return new RedisCacheManager(redisCacheWriter, defaultCacheConfig);
    }

    @Bean(name = "redisTemplate")
    @ConditionalOnMissingBean(name = "redisTemplate")
    public RedisTemplate<Object, Object> redisTemplate(LettuceConnectionFactory lettuceConnectionFactory) {
        RedisTemplate<Object, Object> template = new RedisTemplate<>();
        // 使用 Jackson 序列化（带类型信息与脏数据兜底）
        JacksonRedisSerializer jacksonRedisSerializer = new JacksonRedisSerializer();
        // value 值的序列化采用 Jackson（替代原 fastjson）
        template.setValueSerializer(jacksonRedisSerializer);
        template.setHashValueSerializer(jacksonRedisSerializer);
        // key的序列化采用StringRedisSerializer
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setConnectionFactory(lettuceConnectionFactory);
        return template;
    }

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redisson(DataRedisProperties redisProperties) {
        return Redisson.create(buildConfig(redisProperties));
    }

    /**
     * 按配置构建 Redisson {@link Config}（不建立连接）。
     *
     * <p>单独抽出来是为了能测：直接调 {@code redisson(...)} 会真的去连 Redis，
     * 单测里无法断言「哨兵模式取的到底是 sentinel.nodes 还是 cluster.nodes」——
     * 而这正是曾经的缺陷（哨兵部署启动即 NPE）。
     *
     * @param redisProperties Redis 配置
     * @return Redisson 配置
     */
    Config buildConfig(DataRedisProperties redisProperties) {
        Config config = new Config();
        DataRedisProperties.Sentinel sentinel = redisProperties.getSentinel();
        DataRedisProperties.Cluster cluster = redisProperties.getCluster();
        String password = redisProperties.getPassword();
        List<String> configuredSentinelNodes = sentinel == null ? null : sentinel.getNodes();
        List<String> configuredClusterNodes = cluster == null ? null : cluster.getNodes();
        if (configuredSentinelNodes != null && !configuredSentinelNodes.isEmpty()) {
            // 哨兵模式
            SentinelServersConfig sentinelServersConfig = config.useSentinelServers();
            sentinelServersConfig.setMasterName(sentinel.getMaster());
            List<String> sentinelAddress = new ArrayList<>();
            // 哨兵模式要连的是 sentinel.nodes；原先这里读的是 cluster.nodes，
            // 哨兵部署下 cluster 通常为 null → 启动即 NPE。
            for (String node : configuredSentinelNodes) {
                sentinelAddress.add(REDIS_PREFIX + node);
            }
            sentinelServersConfig.setSentinelAddresses(sentinelAddress);
            if (Strings.isNotEmpty(sentinel.getPassword())) {
                sentinelServersConfig.setSentinelPassword(sentinel.getPassword());
            }
        } else if (configuredClusterNodes != null && !configuredClusterNodes.isEmpty()) {
            // 集群模式
            ClusterServersConfig clusterServersConfig = config.useClusterServers();
            List<String> clusterNodes = new ArrayList<>();
            for (String node : configuredClusterNodes) {
                clusterNodes.add(REDIS_PREFIX + node);
            }
            clusterServersConfig.setNodeAddresses(clusterNodes);
            if (Strings.isNotEmpty(password)) {
                clusterServersConfig.setPassword(password);
            }
        } else {
            SingleServerConfig singleServerConfig = config.useSingleServer();
            singleServerConfig.setAddress(REDIS_PREFIX + redisProperties.getHost() + ":" + redisProperties.getPort());
            if (Strings.isNotEmpty(password)) {
                singleServerConfig.setPassword(password);
            }
        }
        return config;
    }
}
