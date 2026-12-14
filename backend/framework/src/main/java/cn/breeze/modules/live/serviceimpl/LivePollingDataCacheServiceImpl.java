package cn.breeze.modules.live.serviceimpl;

import cn.breeze.modules.live.convert.LiveConvertMapper;
import cn.breeze.modules.live.entity.dos.LiveCoupon;
import cn.breeze.modules.live.entity.dos.LiveGoods;
import cn.breeze.modules.live.entity.dos.LiveRoom;
import cn.breeze.modules.live.entity.vos.LivePollingDataVO;
import cn.breeze.modules.live.service.LiveCouponService;
import cn.breeze.modules.live.service.LiveGoodsService;
import cn.breeze.modules.live.service.LivePollingDataCacheService;
import cn.breeze.modules.live.service.LiveRoomService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Service
@RequiredArgsConstructor
public class LivePollingDataCacheServiceImpl implements LivePollingDataCacheService {

    private final LiveRoomService liveRoomService;

    private final LiveGoodsService liveGoodsService;

    private final LiveCouponService liveCouponService;

    @Override
    public LivePollingDataVO getGlobalPollingData(String liveId) {

        LiveRoom liveDetail = liveRoomService.getLiveRoomUserDetail(liveId);
        List<LiveGoods> goodsList = liveGoodsService.getByCache(liveId);
        List<LiveCoupon> liveCoupon = liveCouponService.getByCache(liveId);

        // 缓存里存的是展示视图，不是实体：避免把后台配置字段一起缓存并下发
        return LivePollingDataVO.builder()
                .liveDetail(LiveConvertMapper.INSTANCE.toLiveRoomVO(liveDetail))
                .goodsList(goodsList.stream()
                        .map(LiveConvertMapper.INSTANCE::toLiveGoodsVO)
                        .toList())
                .liveCoupon(liveCoupon.stream()
                        .map(LiveConvertMapper.INSTANCE::toLiveCouponVO)
                        .toList())
                .build();
    }
}
