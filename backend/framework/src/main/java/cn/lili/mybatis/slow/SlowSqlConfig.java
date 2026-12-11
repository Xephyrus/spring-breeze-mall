package cn.lili.mybatis.slow;

import cn.lili.config.properties.SlowSqlProperties;
import io.micrometer.core.instrument.MeterRegistry;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 慢 SQL 拦截器装配。
 *
 * <p>注册方式说明：不依赖「把 Interceptor 声明成 Bean 再由 starter 自动收集」——
 * 那条路依赖自动配置的具体实现，一旦有人自定义 {@code SqlSessionFactory} 就会**静默失效**
 * （拦截器还在容器里，但根本没挂上，排查成本很高）。
 *
 * <p>这里用 {@link BeanPostProcessor} 在工厂初始化后显式 `addInterceptor`；
 * MyBatis 的 {@code Configuration} 在第一次执行语句前都可变，因此这个时机是安全的。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
@Configuration
@EnableConfigurationProperties(SlowSqlProperties.class)
public class SlowSqlConfig {

    /**
     * 把慢 SQL 拦截器挂到 SqlSessionFactory 上。
     *
     * @param properties    慢 SQL 配置
     * @param meterRegistry 指标注册表
     * @return 工厂后置处理器
     */
    @Bean
    public static BeanPostProcessor slowSqlInterceptorRegistrar(
            SlowSqlProperties properties, MeterRegistry meterRegistry) {
        SlowSqlInterceptor interceptor = new SlowSqlInterceptor(properties, meterRegistry);
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) {
                if (bean instanceof SqlSessionFactory factory
                        && !factory.getConfiguration()
                                .getInterceptors()
                                .contains(interceptor)) {
                    factory.getConfiguration().addInterceptor(interceptor);
                }
                return bean;
            }
        };
    }
}
