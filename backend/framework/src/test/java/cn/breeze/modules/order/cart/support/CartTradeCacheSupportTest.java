package cn.breeze.modules.order.cart.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.cache.Cache;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.appointment.service.AppointmentService;
import cn.breeze.modules.goods.service.CardKeyService;
import cn.breeze.modules.member.entity.dos.MemberAddress;
import cn.breeze.modules.member.service.MemberAddressService;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.enums.CartTypeEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.data.redis.serializer.SerializationException;
import tools.jackson.core.JacksonException;

/**
 * 购物车交易上下文缓存的读取语义断言。
 *
 * <p>这个类同时承担三件事：给交易上下文补默认地址、对卡券/预约类交易做归一化、
 * 以及**缓存损坏时的降级策略**。三件事错任何一个都不是"少个字段"，而是结算走不下去：
 *
 * <ul>
 *   <li>普通交易没补默认地址 → 下单页要求重新选地址；
 *   <li>卡券/预约交易被补了地址 → 免地址商品被强制要地址；
 *   <li>缓存反序列化失败被当成普通异常抛出 → 前端看到 500 而不是"请刷新重试"，
 *       或者更糟：被当成未命中而**覆盖**掉可修复的旧数据。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class CartTradeCacheSupportTest {

    private static final String MEMBER_ID = "member-1";
    private static final String MEMBER_NAME = "buyer";

    private Cache<Object> cache;
    private MemberAddressService memberAddressService;
    private CardKeyService cardKeyService;
    private AppointmentService appointmentService;
    private CartTradeCacheSupport support;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        cache = mock(Cache.class);
        memberAddressService = mock(MemberAddressService.class);
        cardKeyService = mock(CardKeyService.class);
        appointmentService = mock(AppointmentService.class);
        support = new CartTradeCacheSupport(cache, memberAddressService, cardKeyService, appointmentService);
    }

    @DisplayName("缓存未命中：新建上下文并带上当前会员，同时补默认地址")
    @Test
    void readDtoBuildsNewTradeForCacheMiss() {
        MemberAddress address = new MemberAddress();
        when(cache.get(cacheKey(CartTypeEnum.CART))).thenReturn(null);
        when(memberAddressService.getDefaultMemberAddress()).thenReturn(address);

        MockedStatic<UserContext> users = mockMember();
        try (users) {
            TradeDTO trade = support.readDTO(CartTypeEnum.CART);

            assertThat(trade.getMemberId()).isEqualTo(MEMBER_ID);
            assertThat(trade.getMemberName()).isEqualTo(MEMBER_NAME);
            assertThat(trade.getMemberAddress()).isSameAs(address);
            assertThat(trade.getCartTypeEnum()).isEqualTo(CartTypeEnum.CART);
        }
    }

    @DisplayName("命中缓存且已有地址：不再查默认地址")
    @Test
    void readDtoKeepsExistingAddress() {
        TradeDTO cached = new TradeDTO(CartTypeEnum.BUY_NOW);
        cached.setMemberAddress(new MemberAddress());
        when(cache.get(cacheKey(CartTypeEnum.BUY_NOW))).thenReturn(cached);

        MockedStatic<UserContext> users = mockMember();
        try (users) {
            TradeDTO trade = support.readDTO(CartTypeEnum.BUY_NOW);

            assertThat(trade).isSameAs(cached);
        }

        verify(memberAddressService, never()).getDefaultMemberAddress();
    }

    @DisplayName("卡券类交易：不补地址，只做归一化")
    @Test
    void readDtoNormalizesECouponOnlyTradeWithoutAddress() {
        TradeDTO cached = new TradeDTO(CartTypeEnum.VIRTUAL);
        when(cache.get(cacheKey(CartTypeEnum.VIRTUAL))).thenReturn(cached);
        when(cardKeyService.isECouponOnlyTrade(cached)).thenReturn(true);
        when(appointmentService.isAppointmentOnlyTrade(cached)).thenReturn(false);

        MockedStatic<UserContext> users = mockMember();
        try (users) {
            TradeDTO trade = support.readDTO(CartTypeEnum.VIRTUAL);

            assertThat(trade).isSameAs(cached);
        }

        verify(memberAddressService, never()).getDefaultMemberAddress();
        verify(cardKeyService).normalizeECouponTrade(cached);
        verify(appointmentService, never()).normalizeAppointmentTrade(any());
    }

    @DisplayName("预约类交易：不补地址，只做归一化")
    @Test
    void readDtoNormalizesAppointmentOnlyTradeWithoutAddress() {
        TradeDTO cached = new TradeDTO(CartTypeEnum.BUY_NOW);
        when(cache.get(cacheKey(CartTypeEnum.BUY_NOW))).thenReturn(cached);
        when(cardKeyService.isECouponOnlyTrade(cached)).thenReturn(false);
        when(appointmentService.isAppointmentOnlyTrade(cached)).thenReturn(true);

        MockedStatic<UserContext> users = mockMember();
        try (users) {
            TradeDTO trade = support.readDTO(CartTypeEnum.BUY_NOW);

            assertThat(trade).isSameAs(cached);
        }

        verify(memberAddressService, never()).getDefaultMemberAddress();
        verify(appointmentService).normalizeAppointmentTrade(cached);
    }

    @DisplayName("缓存反序列化失败：购物车场景提示刷新，且不删除原缓存")
    @Test
    void readDtoReportsCartSerializationFailureAndKeepsCache() {
        when(cache.get(cacheKey(CartTypeEnum.CART)))
                .thenThrow(new IllegalStateException("bad json", new SerializationException("boom")));

        MockedStatic<UserContext> users = mockMember();
        try (users) {
            assertThatThrownBy(() -> support.readDTO(CartTypeEnum.CART))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("购物车数据读取失败");
        }

        // 关键：缓存必须保留，等待人工/后续修复，不能被当成未命中覆盖掉
        verify(cache, never()).remove(any());
        verify(cache, never()).put(any(), any());
    }

    @DisplayName("缓存反序列化失败：结算场景提示重新购买")
    @Test
    void readDtoReportsCheckoutSerializationFailure() {
        when(cache.get(cacheKey(CartTypeEnum.BUY_NOW)))
                .thenThrow(new IllegalStateException("bad json", new JacksonException("boom") {}));

        MockedStatic<UserContext> users = mockMember();
        try (users) {
            assertThatThrownBy(() -> support.readDTO(CartTypeEnum.BUY_NOW))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("结算信息已失效");
        }
    }

    @DisplayName("非反序列化异常：原样抛出，不包装成业务提示")
    @Test
    void readDtoRethrowsOtherCacheFailures() {
        when(cache.get(cacheKey(CartTypeEnum.CART))).thenThrow(new IllegalStateException("redis down"));

        MockedStatic<UserContext> users = mockMember();
        try (users) {
            assertThatThrownBy(() -> support.readDTO(CartTypeEnum.CART))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("redis down");
        }
    }

    @DisplayName("写回：按购买方式前缀 + 会员主键落键")
    @Test
    void resetTradeDtoUsesCartTypePrefix() {
        TradeDTO trade = new TradeDTO(CartTypeEnum.POINTS);

        MockedStatic<UserContext> users = mockMember();
        try (users) {
            support.resetTradeDTO(trade);
        }

        verify(cache).put(eq("{POINTS}_" + MEMBER_ID), eq(trade));
    }

    @DisplayName("清理购物车：只删普通购物车键，不影响结算上下文")
    @Test
    void cleanCartOnlyRemovesCartKey() {
        MockedStatic<UserContext> users = mockMember();
        try (users) {
            support.cleanCart();
        }

        verify(cache).remove("{CART}_" + MEMBER_ID);
        verify(cache, never()).remove("{BUY_NOW}_" + MEMBER_ID);
    }

    @DisplayName("购买方式为空：拒绝生成缓存键")
    @Test
    void resetTradeDtoRejectsNullCartType() {
        TradeDTO trade = new TradeDTO();
        trade.setCartTypeEnum(null);

        MockedStatic<UserContext> users = mockMember();
        try (users) {
            assertThatThrownBy(() -> support.resetTradeDTO(trade))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining(ResultCode.ERROR.message());
        }
    }

    /**
     * 普通会员身份。
     *
     * @return UserContext 的静态 mock
     */
    private MockedStatic<UserContext> mockMember() {
        MockedStatic<UserContext> users = mockStatic(UserContext.class);
        users.when(UserContext::getCurrentUser)
                .thenReturn(AuthUser.builder()
                        .id(MEMBER_ID)
                        .username(MEMBER_NAME)
                        .role(UserEnums.MEMBER)
                        .build());
        return users;
    }

    /**
     * 按实现约定拼出缓存键：`{枚举名}_` + 会员主键。
     *
     * @param cartType 购买方式
     * @return 缓存键
     */
    private String cacheKey(CartTypeEnum cartType) {
        return "{" + cartType.name() + "}_" + MEMBER_ID;
    }
}
