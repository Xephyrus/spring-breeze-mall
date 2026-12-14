package cn.breeze.modules.live.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import cn.breeze.cache.Cache;
import cn.breeze.modules.live.repository.LiveRelationRepository;
import cn.breeze.modules.live.support.LiveCouponReadSupport;
import cn.breeze.modules.live.util.MqttUtil;
import cn.breeze.modules.order.order.service.OrderItemService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 直播服务：空集合不得抛 NPE。
 *
 * <p>这三个方法都是「拿列表第一个元素的房间号，再按房间做清理/广播」，写法上默认列表非空。
 * 一旦调用方传入空集合（前端清空所有商品/优惠券后保存、批量删除时选中项已被别处删掉），
 * 直接 `get(0)` 就是 `IndexOutOfBoundsException`，接口 500。
 *
 * <p>空集合的正确语义都是**无操作**：没有房间要清、没有商品要发、没有 id 要删。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class LiveServiceEmptyCollectionTest {

    @SuppressWarnings("unchecked")
    @DisplayName("直播优惠券：空批次直接返回，不查询、不保存、不发消息")
    @Test
    void saveBatchLiveCouponWithEmptyListIsNoop() {
        LiveRelationRepository liveRelationRepository = mock(LiveRelationRepository.class);
        LiveCouponServiceImpl service = spy(new LiveCouponServiceImpl(
                mock(Cache.class), mock(MqttUtil.class), mock(LiveCouponReadSupport.class), liveRelationRepository));

        assertThatCode(() -> service.saveBatchLiveCoupon(List.of())).doesNotThrowAnyException();

        // saveBatch 已从业务层移到 Repository：这里断言「没有触发批量写入」
        verify(liveRelationRepository, never()).saveCoupons(any());
    }

    @SuppressWarnings("unchecked")
    @DisplayName("直播商品：空批次直接返回")
    @Test
    void saveBatchLiveGoodsWithEmptyListIsNoop() {
        cn.breeze.modules.live.repository.LiveGoodsRepository liveGoodsRepository =
                mock(cn.breeze.modules.live.repository.LiveGoodsRepository.class);
        LiveGoodsServiceImpl service = spy(new LiveGoodsServiceImpl(
                mock(Cache.class), mock(OrderItemService.class), mock(MqttUtil.class), liveGoodsRepository));

        assertThatCode(() -> service.saveBatchLiveGoodsArray(List.of())).doesNotThrowAnyException();

        verify(liveGoodsRepository, never()).saveBatch(any());
    }

    @SuppressWarnings("unchecked")
    @DisplayName("直播商品：空 id 列表删除返回 false，不下发删除")
    @Test
    void removeLiveGoodsWithEmptyIdsReturnsFalse() {
        cn.breeze.modules.live.repository.LiveGoodsRepository liveGoodsRepository =
                mock(cn.breeze.modules.live.repository.LiveGoodsRepository.class);
        LiveGoodsServiceImpl service = spy(new LiveGoodsServiceImpl(
                mock(Cache.class), mock(OrderItemService.class), mock(MqttUtil.class), liveGoodsRepository));

        assertThat(service.removeLiveGoods(List.of())).isFalse();

        verify(liveGoodsRepository, never()).deleteByIds(any());
    }

    @SuppressWarnings("unchecked")
    @DisplayName("直播商品：空 id 列表为 null 时同样安全")
    @Test
    void removeLiveGoodsWithNullIdsReturnsFalse() {
        cn.breeze.modules.live.repository.LiveGoodsRepository liveGoodsRepository =
                mock(cn.breeze.modules.live.repository.LiveGoodsRepository.class);
        LiveGoodsServiceImpl service = spy(new LiveGoodsServiceImpl(
                mock(Cache.class), mock(OrderItemService.class), mock(MqttUtil.class), liveGoodsRepository));

        assertThat(service.removeLiveGoods(null)).isFalse();
    }
}
