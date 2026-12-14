package cn.breeze.modules.promotion.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import cn.breeze.modules.promotion.service.GiftCardCashService;
import cn.breeze.modules.promotion.service.PickupCardRuleService;
import java.lang.reflect.Constructor;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 礼品卡与轻量提货规则服务装配测试，禁止循环引用并验证普通注入不依赖 Bean 注册顺序。
 * 两个服务使用真实实现，其余边界依赖使用模拟对象，不连接数据库、Redis 或消息队列。
 *
 * <p>字段注入改构造器注入后，依赖来自**构造器参数**而不是 `@Autowired` 字段，
 * 所以这里按构造器参数类型注册 mock；断言的仍是「礼品卡服务拿到的是容器里同一个规则服务实例」。
 *
 * @author Bulbasaur
 * @since 2026-11-06
 */
class GiftCardCashServiceWiringTest {

    /**
     * 以两种注册顺序创建容器，验证礼品卡直接注入规则服务，不需要创建兑换及订单服务。
     *
     * @param pickupFirst 提货规则服务是否先注册
     */
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void wiresPickupRulesWithoutLazyProxy(boolean pickupFirst) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.getDefaultListableBeanFactory().setAllowCircularReferences(false);
            Class<?>[] services = pickupFirst
                    ? new Class<?>[] {PickupCardRuleServiceImpl.class, GiftCardCashServiceImpl.class}
                    : new Class<?>[] {GiftCardCashServiceImpl.class, PickupCardRuleServiceImpl.class};
            Set<Class<?>> dependencies = new HashSet<>();
            for (Class<?> service : services) {
                for (Constructor<?> constructor : service.getDeclaredConstructors()) {
                    for (Class<?> parameterType : constructor.getParameterTypes()) {
                        if (parameterType != PickupCardRuleService.class) {
                            dependencies.add(parameterType);
                        }
                    }
                }
            }
            dependencies.forEach(type -> registerMock(context, type));
            context.register(services);
            context.refresh();

            GiftCardCashService cashService = context.getBean(GiftCardCashService.class);
            PickupCardRuleService rules = context.getBean(PickupCardRuleService.class);
            assertThat(ReflectionTestUtils.getField(cashService, "pickupCardRuleService"))
                    .isSameAs(rules);
        }
    }

    /**
     * 按声明类型注册唯一的边界依赖，保留服务构造器参数的真实 Spring 注入过程。
     *
     * @param context Spring 容器
     * @param type    依赖类型
     */
    private static void registerMock(AnnotationConfigApplicationContext context, Class<?> type) {
        context.getBeanFactory().registerSingleton("mock_" + type.getName(), mock(type));
    }
}
