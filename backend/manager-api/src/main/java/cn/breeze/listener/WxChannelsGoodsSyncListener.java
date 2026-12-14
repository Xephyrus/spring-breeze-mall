package cn.breeze.listener;

import cn.breeze.common.utils.CollUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.message.QueueMessage;
import cn.breeze.modules.goods.entity.dos.Category;
import cn.breeze.modules.goods.entity.dos.Goods;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.enums.GoodsAuthEnum;
import cn.breeze.modules.goods.entity.enums.GoodsStatusEnum;
import cn.breeze.modules.goods.service.CategoryService;
import cn.breeze.modules.goods.service.GoodsService;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.wxchannels.entity.dos.WxChannelGoods;
import cn.breeze.modules.wxchannels.service.WxChannelGoodsService;
import cn.breeze.modules.wxchannels.service.WxChannelsApiService;
import cn.breeze.rocketmq.tags.GoodsTagsEnum;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class WxChannelsGoodsSyncListener {

    private final GoodsService goodsService;
    private final GoodsSkuService goodsSkuService;
    private final CategoryService categoryService;
    private final WxChannelGoodsService wxChannelGoodsService;
    private final WxChannelsApiService wxChannelsApiService;

    public void onMessage(QueueMessage messageExt) {
        GoodsTagsEnum tag = GoodsTagsEnum.valueOf(messageExt.getTags());
        switch (tag) {
            case UPDATE_GOODS_INDEX:
                try {
                    List<String> goodsIds = JsonUtil.parseArray(new String(messageExt.getBody()), String.class);
                    for (String goodsId : goodsIds) {
                        syncGoods(goodsId);
                    }
                } catch (Exception e) {
                    // 视频号同步失败不能影响主站商品业务，但必须留痕：MQ 重试靠日志定位
                    log.error("视频号商品索引同步失败，tag={}", tag, e);
                }
                break;
            case GOODS_AUDIT:
                try {
                    Goods goods = JsonUtil.parseObject(new String(messageExt.getBody()), Goods.class);
                    syncGoods(goods.getId());
                } catch (Exception e) {
                    log.error("视频号商品审核同步失败，tag={}", tag, e);
                }
                break;
            case DOWN:
                try {
                    List<String> goodsIds = JsonUtil.parseArray(new String(messageExt.getBody()), String.class);
                    for (String goodsId : goodsIds) {
                        updateStatus(goodsId, "PENDING");
                    }
                } catch (Exception e) {
                    log.error("视频号商品下架同步失败，tag={}", tag, e);
                }
                break;
            case GOODS_DELETE:
                try {
                    List<String> goodsIds = JsonUtil.parseArray(new String(messageExt.getBody()), String.class);
                    for (String goodsId : goodsIds) {
                        removeByGoodsId(goodsId);
                    }
                } catch (Exception e) {
                    log.error("视频号商品删除同步失败，tag={}", tag, e);
                }
                break;
            default:
                break;
        }
    }

    private void syncGoods(String goodsId) {
        Goods goods = goodsService.getById(goodsId);
        if (goods == null) {
            return;
        }
        List<GoodsSku> skus = goodsSkuService.getGoodsSkuListByGoodsId(goodsId);
        if (CollUtils.isEmpty(skus)) {
            return;
        }
        String[] cids = Strings.splitToArray(goods.getCategoryPath(), ",");
        String lastCid = cids.length > 0 ? cids[cids.length - 1] : null;
        String categoryName = null;
        if (Strings.isNotEmpty(lastCid)) {
            Category c = categoryService.getById(lastCid);
            if (c != null) {
                categoryName = c.getName();
            }
        }
        for (GoodsSku sku : skus) {
            WxChannelGoods cg = findOrNew(goods.getId(), sku.getId());
            cg.setGoodsId(goods.getId());
            cg.setSkuId(sku.getId());
            cg.setGoodsName(
                    Strings.isNotEmpty(sku.getSimpleSpecs())
                            ? goods.getGoodsName() + " " + sku.getSimpleSpecs()
                            : goods.getGoodsName());
            cg.setGoodsImage(sku.getThumbnail());
            cg.setCategoryId(lastCid);
            cg.setCategoryName(categoryName);
            cg.setStoreId(goods.getStoreId());
            cg.setStoreName(goods.getStoreName());
            cg.setCostPrice(sku.getCost());
            cg.setChannelPrice(sku.getPrice());
            cg.setStock(sku.getQuantity());
            String status = statusFor(goods, sku);
            cg.setStatus(status);
            wxChannelGoodsService.saveOrUpdate(cg);
            wxChannelsApiService.updateInventory(sku.getId(), sku.getQuantity());
            wxChannelsApiService.changeStatus(goods.getId(), status);
        }
    }

    private WxChannelGoods findOrNew(String goodsId, String skuId) {
        WxChannelGoods exist = wxChannelGoodsService.findByGoodsAndSku(goodsId, skuId);
        return exist != null ? exist : new WxChannelGoods();
    }

    private String statusFor(Goods goods, GoodsSku sku) {
        boolean approved = Strings.equals(goods.getAuthFlag(), GoodsAuthEnum.PASS.name());
        boolean upper = Strings.equals(sku.getMarketEnable(), GoodsStatusEnum.UPPER.name());
        if (approved && upper) {
            return "APPROVED";
        }
        if (!approved) {
            return "REJECTED";
        }
        return "PENDING";
    }

    private void updateStatus(String goodsId, String status) {
        List<WxChannelGoods> list = wxChannelGoodsService.listByGoodsId(goodsId);
        for (WxChannelGoods g : list) {
            g.setStatus(status);
            wxChannelGoodsService.updateById(g);
            wxChannelsApiService.changeStatus(goodsId, status);
        }
    }

    private void removeByGoodsId(String goodsId) {
        List<WxChannelGoods> list = wxChannelGoodsService.listByGoodsId(goodsId);
        if (CollUtils.isNotEmpty(list)) {
            List<String> ids = list.stream().map(WxChannelGoods::getId).collect(Collectors.toList());
            wxChannelGoodsService.removeByIds(ids);
        }
        wxChannelsApiService.changeStatus(goodsId, "REJECTED");
    }
}
