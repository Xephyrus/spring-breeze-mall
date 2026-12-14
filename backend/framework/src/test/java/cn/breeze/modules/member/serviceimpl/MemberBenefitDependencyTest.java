package cn.breeze.modules.member.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.member.listener.PaidMemberBenefitListener;
import cn.breeze.modules.member.mapper.MemberBenefitDeliveryMapper;
import cn.breeze.modules.member.mapper.MemberBenefitMapper;
import cn.breeze.modules.member.mapper.MemberGradeBenefitGrantMapper;
import cn.breeze.modules.member.mapper.MemberGradeMapper;
import cn.breeze.modules.member.mapper.PaidMemberOrderMapper;
import cn.breeze.modules.member.service.MemberBenefitQueryService;
import cn.breeze.modules.member.service.MemberBenefitService;
import cn.breeze.modules.member.service.MemberGradeService;
import cn.breeze.modules.member.service.MemberOrderPointService;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.member.service.PaidMemberService;
import cn.breeze.modules.order.aftersale.mapper.AfterSaleMapper;
import cn.breeze.modules.order.order.mapper.OrderItemMapper;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.promotion.service.CouponService;
import cn.breeze.modules.promotion.service.MemberCouponService;
import cn.breeze.modules.store.service.StoreService;
import cn.breeze.modules.system.service.SettingService;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.SimpleTransactionStatus;

/**
 * 禁用Spring循环引用后加载实际会员资格、权益查询和发放服务，验证不再依赖双方的Lazy代理。
 * 叶子存储及其他既有业务服务使用模拟对象，不代表完整应用或数据库集成启动验证。
 * @author Bulbasaur
 * @since 2026-11-05
 */
class MemberBenefitDependencyTest {
    /** 验证单向依赖装配、接口注入以及实现类事务注解经JDK代理仍会触发异常回滚。 */
    @Test
    void memberServicesInitializeWithCircularReferencesDisabled() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getDefaultListableBeanFactory().setAllowCircularReferences(false);
            context.registerBean(MemberBenefitMapper.class, () -> mock(MemberBenefitMapper.class));
            context.registerBean(MemberGradeMapper.class, () -> mock(MemberGradeMapper.class));
            context.registerBean(MemberGradeBenefitGrantMapper.class, () -> mock(MemberGradeBenefitGrantMapper.class));
            context.registerBean(PaidMemberOrderMapper.class, () -> mock(PaidMemberOrderMapper.class));
            context.registerBean(MemberBenefitDeliveryMapper.class, () -> mock(MemberBenefitDeliveryMapper.class));
            context.registerBean(MemberService.class, () -> mock(MemberService.class));
            context.registerBean(MemberGradeService.class, () -> mock(MemberGradeService.class));
            context.registerBean(CouponService.class, () -> mock(CouponService.class));
            context.registerBean(MemberCouponService.class, () -> mock(MemberCouponService.class));
            context.registerBean(StoreService.class, () -> mock(StoreService.class));
            context.registerBean(GoodsSkuService.class, () -> mock(GoodsSkuService.class));
            context.registerBean(SettingService.class, () -> mock(SettingService.class));
            var transactions = mock(PlatformTransactionManager.class);
            when(transactions.getTransaction(any())).thenAnswer(call -> new SimpleTransactionStatus());
            context.registerBean(PlatformTransactionManager.class, () -> transactions);
            context.registerBean(
                    cn.breeze.modules.member.mapper.MemberPointsHistoryMapper.class,
                    () -> mock(cn.breeze.modules.member.mapper.MemberPointsHistoryMapper.class));
            context.registerBean(
                    cn.breeze.modules.promotion.service.PickupCardOrderService.class,
                    () -> mock(cn.breeze.modules.promotion.service.PickupCardOrderService.class));
            context.registerBean(OrderMapper.class, () -> mock(OrderMapper.class));
            context.registerBean(OrderItemMapper.class, () -> mock(OrderItemMapper.class));
            context.registerBean(AfterSaleMapper.class, () -> mock(AfterSaleMapper.class));
            context.registerBean(
                    cn.breeze.modules.member.repository.MemberGradeRepository.class,
                    () -> new cn.breeze.modules.member.repository.MemberGradeRepository(
                            mock(cn.breeze.modules.member.mapper.MemberGradeMapper.class)));
            context.registerBean(
                    cn.breeze.modules.member.repository.MemberBenefitDeliveryRepository.class,
                    () -> new cn.breeze.modules.member.repository.MemberBenefitDeliveryRepository(
                            mock(cn.breeze.modules.member.mapper.MemberBenefitDeliveryMapper.class)));
            context.registerBean(
                    cn.breeze.modules.member.repository.MemberBenefitRepository.class,
                    () -> new cn.breeze.modules.member.repository.MemberBenefitRepository(
                            mock(MemberBenefitMapper.class)));
            context.registerBean(
                    cn.breeze.modules.member.repository.MemberRepository.class,
                    () -> new cn.breeze.modules.member.repository.MemberRepository(
                            mock(cn.breeze.modules.member.mapper.MemberMapper.class)));
            context.registerBean(
                    cn.breeze.modules.member.repository.PaidMemberOrderRepository.class,
                    () -> new cn.breeze.modules.member.repository.PaidMemberOrderRepository(
                            mock(cn.breeze.modules.member.mapper.PaidMemberOrderMapper.class)));
            context.register(TransactionConfiguration.class, MemberOrderPointServiceImpl.class);
            context.register(
                    cn.breeze.modules.member.support.MemberBenefitConfigSupport.class,
                    cn.breeze.modules.member.support.MemberBenefitCouponDisplaySupport.class,
                    cn.breeze.modules.member.support.MemberBenefitGrantSupport.class);
            context.register(
                    MemberBenefitServiceImpl.class,
                    MemberBenefitQueryServiceImpl.class,
                    PaidMemberServiceImpl.class,
                    MemberBenefitDeliveryServiceImpl.class,
                    PaidMemberBenefitListener.class);
            context.refresh();
            assertThat(AopUtils.getTargetClass(context.getBean(MemberBenefitService.class)))
                    .isEqualTo(MemberBenefitServiceImpl.class);
            assertThat(context.getBean(PaidMemberService.class)).isNotNull();
            assertThat(context.getBean(MemberBenefitQueryService.class).listByIdList(null, true))
                    .isEmpty();
            assertThat(AopUtils.isJdkDynamicProxy(context.getBean(PaidMemberService.class)))
                    .isTrue();
            assertThat(AopUtils.isJdkDynamicProxy(context.getBean(MemberOrderPointService.class)))
                    .isTrue();
            assertThatThrownBy(() -> context.getBean(PaidMemberService.class).cancel("member", "PM-missing"))
                    .hasMessageContaining("仅未支付订单可以取消");
            assertThatThrownBy(
                            () -> context.getBean(MemberOrderPointService.class).complete("missing"))
                    .hasMessage("订单不存在");
            verify(transactions, times(2)).rollback(any());
        }
    }
    /**
     * 启用基于接口的事务代理，验证实现类迁移后仍能识别原有事务注解。
     * @author Bulbasaur
     * @since 2026-11-05
     */
    @Configuration(proxyBeanMethods = false)
    @EnableTransactionManagement
    static class TransactionConfiguration {}
}
