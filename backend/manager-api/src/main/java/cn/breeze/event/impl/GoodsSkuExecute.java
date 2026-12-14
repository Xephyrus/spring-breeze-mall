package cn.breeze.event.impl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.event.GoodsCommentCompleteEvent;
import cn.breeze.event.StoreSettingChangeEvent;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.dto.GoodsSearchParams;
import cn.breeze.modules.goods.service.GoodsService;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.member.entity.dos.MemberEvaluation;
import cn.breeze.modules.store.entity.dos.Store;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 商品SKU变化
 *
 * @author Chopper
 * @since 2020-07-03 11:20
 */
@Service
@RequiredArgsConstructor
public class GoodsSkuExecute implements GoodsCommentCompleteEvent, StoreSettingChangeEvent {

    /**
     * 商品
     */
    private final GoodsSkuService goodsSkuService;

    private final GoodsService goodsService;

    private final Cache<Object> cache;

    @Override
    public void goodsComment(MemberEvaluation memberEvaluation) {
        goodsService.updateGoodsCommentNum(memberEvaluation.getGoodsId(), memberEvaluation.getSkuId());
    }

    @Override
    public void storeSettingChange(Store store) {
        // 修改数据后，清除商品索引
        GoodsSearchParams goodsSearchParams = new GoodsSearchParams();
        goodsSearchParams.setStoreId(store.getId());
        List<String> goodsSkuKeys = new ArrayList<>();
        for (GoodsSku goodsSku : goodsSkuService.getGoodsSkuByList(goodsSearchParams)) {
            goodsSkuKeys.add(CachePrefix.GOODS_SKU.getPrefix() + goodsSku.getId());
        }
        cache.multiDel(goodsSkuKeys);
    }
}
