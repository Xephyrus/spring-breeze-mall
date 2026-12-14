package cn.breeze.modules.promotion.support;

import cn.breeze.common.enums.PromotionTypeEnum;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.PointsGoods;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.entity.dto.BargainActivityGoodsDTO;
import cn.breeze.modules.promotion.entity.enums.PromotionsScopeTypeEnum;

/**
 * 促销商品装配：由商品 SKU / 积分商品 / 砍价商品参数生成 {@link PromotionGoods}。
 *
 * <p>原来这些逻辑写在 {@code PromotionGoods} 的三个构造器里，用 {@code BeanUtil.copyProperties}
 * 做反射拷贝（还带 varargs 忽略列表）。现在搬到服务层装配器：
 * 实体保持纯数据，字段级赋值由 MapStruct 生成，改名/类型变化编译期暴露。
 *
 * @author Bulishi
 */
public final class PromotionGoodsAssembler {

    private PromotionGoodsAssembler() {}

    /**
     * 由商品 SKU 生成促销商品。
     *
     * @param sku 商品 SKU
     * @return 促销商品
     */
    public static PromotionGoods create(GoodsSku sku) {
        PromotionGoods goods = new PromotionGoods();
        if (sku != null) {
            PromotionConvertMapper.INSTANCE.applySku(sku, goods);
            goods.setSkuId(sku.getId());
            goods.setOriginalPrice(sku.getPrice());
        }
        return goods;
    }

    /**
     * 由积分商品 + 商品 SKU 生成促销商品。
     *
     * @param pointsGoods 积分商品
     * @param sku         商品 SKU
     * @return 促销商品
     */
    public static PromotionGoods create(PointsGoods pointsGoods, GoodsSku sku) {
        PromotionGoods goods = new PromotionGoods();
        if (pointsGoods != null) {
            PromotionConvertMapper.INSTANCE.applySkuKeepId(sku, goods);
            PromotionConvertMapper.INSTANCE.applyPointsGoods(pointsGoods, goods);
            goods.setPromotionId(pointsGoods.getId());
            goods.setQuantity(pointsGoods.getActiveStock());
            goods.setOriginalPrice(sku.getPrice());
            goods.setPromotionType(PromotionTypeEnum.POINTS_GOODS.name());
            goods.setScopeId(sku.getId());
        }
        return goods;
    }

    /**
     * 由砍价商品参数生成促销商品。
     *
     * @param dto 砍价商品参数
     * @return 促销商品
     */
    public static PromotionGoods create(BargainActivityGoodsDTO dto) {
        PromotionGoods goods = new PromotionGoods();
        if (dto != null) {
            PromotionConvertMapper.INSTANCE.applyBargain(dto, goods);
            PromotionConvertMapper.INSTANCE.applyBargainSku(dto.getGoodsSku(), goods);
            goods.setQuantity(dto.getStock());
            goods.setPromotionId(dto.getId());
            goods.setPromotionType(PromotionTypeEnum.BARGAIN.name());
            goods.setTitle(PromotionTypeEnum.BARGAIN.name() + "-" + dto.getGoodsName());
            goods.setScopeType(PromotionsScopeTypeEnum.PORTION_GOODS.name());
        }
        return goods;
    }
}
