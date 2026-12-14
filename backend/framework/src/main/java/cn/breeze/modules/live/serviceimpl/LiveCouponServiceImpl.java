package cn.breeze.modules.live.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.live.entity.dos.LiveCoupon;
import cn.breeze.modules.live.repository.LiveRelationRepository;
import cn.breeze.modules.live.service.LiveCouponService;
import cn.breeze.modules.live.support.LiveCouponReadSupport;
import cn.breeze.modules.live.util.MqttUtil;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Service
@RequiredArgsConstructor
public class LiveCouponServiceImpl implements LiveCouponService {

    private final Cache<Object> cache;
    private final MqttUtil mqttUtil;
    private final LiveCouponReadSupport couponReads;

    private final String COUPON = "coupon/";

    private final LiveRelationRepository liveRelationRepository;

    @Override
    public void saveBatchLiveCoupon(List<LiveCoupon> liveCouponList) {
        // 空批次没有任何房间可清、可发，直接返回（原来 get(0) 会 NPE）
        if (liveCouponList == null || liveCouponList.isEmpty()) {
            return;
        }
        String liveRoomId = liveCouponList.get(0).getLiveRoomId();
        // 先清空，再保存
        deleteByLiveRoomId(liveRoomId);
        liveRelationRepository.saveCoupons(liveCouponList);
        sendLiveCouponMessage(liveRoomId, liveCouponList);
    }

    @Override
    public List<LiveCoupon> liveCouponList(String liveRoomId) {
        return liveRelationRepository.listCouponsByRoomId(liveRoomId);
    }

    @Override
    public void deleteByLiveRoomId(String liveRoomId) {
        liveRelationRepository.deleteCouponsByRoomId(liveRoomId);
    }

    @Override
    public List<LiveCoupon> getByCache(String liveId) {
        List<LiveCoupon> object = cache.get(CachePrefix.LIVE_COUPON_LIST.getPrefix() + liveId);
        if (object != null) {
            return object;
        } else {
            List<LiveCoupon> liveCouponList = liveCouponList(liveId);
            setCache(liveId, liveCouponList);
            return liveCouponList;
        }
    }

    public void setCache(String liveId, List<LiveCoupon> liveCouponList) {
        cache.put(CachePrefix.LIVE_COUPON_LIST.getPrefix() + liveId, liveCouponList);
    }

    @Override
    public LiveCoupon getById(String id) {
        return liveRelationRepository.findCouponById(id).orElse(null);
    }

    @Override
    public boolean setRecommend(String id) {
        LiveCoupon liveCoupon = getById(id);
        // 取消所有商品的推荐状态
        liveRelationRepository.clearCouponRecommendByRoomId(liveCoupon.getLiveRoomId());
        // 设置当前商品为推荐
        liveCoupon.setRecommend(true);
        return updateAndSendMqtt(liveCoupon);
    }

    @Override
    public boolean cancelRecommend(String id) {
        LiveCoupon liveCoupon = getById(id);
        liveCoupon.setRecommend(false);
        return updateAndSendMqtt(liveCoupon);
    }

    @Override
    public boolean removeLiveCoupon(List<String> ids) {
        return liveRelationRepository.deleteCouponsByIds(ids) > 0;
    }

    /**
     * 复用直播领券查询，按直播间及优惠券主键读取唯一关联，多条记录时仍抛出异常。
     *
     * @param liveRoomId 直播间主键
     * @param couponId 优惠券主键
     * @return 直播券关联，不存在时为null
     */
    @Override
    public LiveCoupon getByLiveRoomIdAndCouponId(String liveRoomId, String couponId) {
        return couponReads.getByLiveRoomIdAndCouponId(liveRoomId, couponId);
    }

    private boolean updateAndSendMqtt(LiveCoupon liveCoupon) {
        boolean update = liveRelationRepository.updateCoupon(liveCoupon);
        sendLiveCouponMessage(liveCoupon.getLiveRoomId(), null);
        return update;
    }

    void sendLiveCouponMessage(String liveRoomId, List<LiveCoupon> liveCouponList) {
        if (liveCouponList == null) {
            liveCouponList = liveCouponList(liveRoomId);
        }

        cache.put(CachePrefix.LIVE_COUPON_LIST.getPrefix() + liveRoomId, liveCouponList, 86400L);

        String jsonStr = JsonUtil.toJson(liveCouponList);
        mqttUtil.sendSensorData(COUPON + liveRoomId, jsonStr);
    }
}
