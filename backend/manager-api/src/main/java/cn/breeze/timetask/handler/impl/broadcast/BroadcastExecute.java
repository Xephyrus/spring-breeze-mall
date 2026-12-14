package cn.breeze.timetask.handler.impl.broadcast;

import cn.breeze.modules.goods.service.CommodityService;
import cn.breeze.timetask.handler.EveryHourExecute;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 小程序直播状态获取
 *
 * @author Bulbasaur
 * @since 2021/5/20 2:52 下午
 */
@Component
@RequiredArgsConstructor
public class BroadcastExecute implements EveryHourExecute {

    private final CommodityService commodityService;

    @Override
    public void execute() {
        // 同步直播商品状态
        commodityService.getGoodsWareHouse();
    }
}
