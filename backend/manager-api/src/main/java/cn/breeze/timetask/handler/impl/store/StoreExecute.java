package cn.breeze.timetask.handler.impl.store;

import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import cn.breeze.modules.store.service.StoreService;
import cn.breeze.timetask.handler.EveryDayExecute;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 店铺信息更新
 *
 * @author Chopper
 * @since 2021/3/15 5:30 下午
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class StoreExecute implements EveryDayExecute {
    /**
     * 店铺
     */
    private final StoreService storeService;

    private final GoodsSkuService goodsSkuService;

    @Override
    public void execute() {
        // 获取所有开启的店铺
        List<Store> storeList = storeService.listByStatus(StoreStatusEnum.OPEN.name());

        for (Store store : storeList) {
            try {
                Long num = goodsSkuService.countSkuNum(store.getId());
                storeService.updateStoreGoodsNum(store.getId(), num);
            } catch (Exception e) {
                log.error("店铺id为{},更新商品数量失败", store.getId(), e);
            }
        }
    }
}
