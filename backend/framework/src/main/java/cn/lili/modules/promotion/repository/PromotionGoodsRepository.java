package cn.lili.modules.promotion.repository;

import cn.lili.modules.promotion.entity.dos.PromotionGoods;
import cn.lili.modules.promotion.mapper.PromotionGoodsMapper;
import cn.lili.modules.promotion.tools.PromotionTools;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 促销商品（活动与商品的绑定关系）数据访问。
 *
 * <p>这张表只表达「某活动挂了某商品、这个商品的促销库存/销量是多少」，
 * 价格计算、库存扣减、活动互斥判断都不在这里。
 *
 * <p>活动生效时间判断复用 {@link PromotionTools#queryPromotionStatus}，它产出的是
 * {@code Consumer<QueryWrapper<T>>}，只能用字符串列名的 {@code QueryWrapper}——
 * 所以「按活动状态过滤」的方法保留 {@code QueryWrapper}，这是有意为之。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class PromotionGoodsRepository {

    private final PromotionGoodsMapper promotionGoodsMapper;

    /**
     * 查这些 SKU 当前参与中/待开始的促销商品（含全场与部分分类活动）。
     *
     * <p>条件结构：{@code (sku in (...) or scope=ALL or scope=PORTION_GOODS_CATEGORY)}
     * 且 {@code (活动进行中 or 待开始)}。分组不能被展平——展平会变成
     * 「sku 命中 或 全场 或 分类活动」与状态的笛卡尔组合，把无关活动算进来。
     *
     * @param skuIds SKU 主键集合
     * @return 促销商品列表
     */
    public List<PromotionGoods> listSkuValidPromotions(Collection<String> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return List.of();
        }
        QueryWrapper<PromotionGoods> wrapper = new QueryWrapper<>();
        wrapper.and(i -> i.or(j -> j.in("sku_id", skuIds))
                .or(n -> n.eq("scope_type", "ALL"))
                .or(n -> n.and(k -> k.eq("scope_type", "PORTION_GOODS_CATEGORY"))));
        wrapper.and(i -> i.or(PromotionTools.queryPromotionStatus(
                        cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.START))
                .or(PromotionTools.queryPromotionStatus(
                        cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.NEW)));
        return promotionGoodsMapper.selectList(wrapper);
    }

    /**
     * 查某 SKU 指定促销类型中「进行中」的促销商品。
     *
     * @param skuId          SKU 主键
     * @param promotionTypes 促销类型集合
     * @return 促销商品（不存在时为空）
     */
    public PromotionGoods findValidBySkuAndTypes(String skuId, Collection<String> promotionTypes) {
        if (promotionTypes == null || promotionTypes.isEmpty()) {
            return null;
        }
        QueryWrapper<PromotionGoods> wrapper = new QueryWrapper<>();
        wrapper.eq("sku_id", skuId);
        wrapper.in("promotion_type", promotionTypes);
        wrapper.and(
                PromotionTools.queryPromotionStatus(cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.START));
        return promotionGoodsMapper.selectOne(wrapper, false);
    }

    /**
     * 回写促销商品的库存与销量（活动配置被修改时调用）。
     *
     * @param promotionType 促销类型
     * @param promotionId   活动主键
     * @param skuId         SKU 主键
     * @param quantity      促销库存
     * @param num           已售数量
     * @return 影响行数
     */
    public int updateStockAndNum(
            String promotionType, String promotionId, String skuId, Integer quantity, Integer num) {
        return promotionGoodsMapper.update(
                null,
                new LambdaUpdateWrapper<PromotionGoods>()
                        .eq(PromotionGoods::getPromotionType, promotionType)
                        .eq(PromotionGoods::getPromotionId, promotionId)
                        .eq(PromotionGoods::getSkuId, skuId)
                        .set(PromotionGoods::getQuantity, quantity)
                        .set(PromotionGoods::getNum, num));
    }

    /**
     * 查某 SKU 下「不独占库存」的促销商品（用于清理这些活动的库存缓存）。
     *
     * @param skuId           SKU 主键
     * @param excludedTypes   不纳入的促销类型（独占库存的那些）
     * @return 促销商品列表
     */
    public List<PromotionGoods> listBySkuExcludingTypes(String skuId, Collection<String> excludedTypes) {
        return promotionGoodsMapper.selectList(new LambdaQueryWrapper<PromotionGoods>()
                .notIn(PromotionGoods::getPromotionType, excludedTypes)
                .eq(PromotionGoods::getSkuId, skuId));
    }

    /**
     * 把某 SKU 下「不独占库存」的促销商品库存统一改成新值。
     *
     * @param skuId         SKU 主键
     * @param excludedTypes 不纳入的促销类型
     * @param quantity      新库存
     * @return 影响行数
     */
    public int updateQuantityBySkuExcludingTypes(String skuId, Collection<String> excludedTypes, Integer quantity) {
        return promotionGoodsMapper.update(
                null,
                new LambdaUpdateWrapper<PromotionGoods>()
                        .notIn(PromotionGoods::getPromotionType, excludedTypes)
                        .eq(PromotionGoods::getSkuId, skuId)
                        .set(PromotionGoods::getQuantity, quantity));
    }

    /**
     * 按活动主键删除其全部促销商品（活动重配时整体重建）。
     *
     * @param promotionId 活动主键
     * @return 影响行数
     */
    public int deleteByPromotionId(String promotionId) {
        return promotionGoodsMapper.delete(
                new LambdaQueryWrapper<PromotionGoods>().eq(PromotionGoods::getPromotionId, promotionId));
    }

    /**
     * 删除活动下指定的若干 SKU 绑定。
     *
     * @param promotionId 活动主键
     * @param skuIds      SKU 主键集合
     * @return 影响行数
     */
    public int deleteByPromotionIdAndSkuIds(String promotionId, Collection<String> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return 0;
        }
        return promotionGoodsMapper.delete(new LambdaQueryWrapper<PromotionGoods>()
                .eq(PromotionGoods::getPromotionId, promotionId)
                .in(PromotionGoods::getSkuId, skuIds));
    }

    /**
     * 批量删除活动下的全部绑定。
     *
     * @param promotionIds 活动主键集合
     * @return 影响行数
     */
    public int deleteByPromotionIds(Collection<String> promotionIds) {
        if (promotionIds == null || promotionIds.isEmpty()) {
            return 0;
        }
        return promotionGoodsMapper.delete(
                new LambdaQueryWrapper<PromotionGoods>().in(PromotionGoods::getPromotionId, promotionIds));
    }

    /**
     * 按商品批量删除促销绑定（商品删除时清理）。
     *
     * @param goodsIds 商品 ID 集合
     * @return 影响行数
     */
    public int deleteByGoodsIds(Collection<String> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return 0;
        }
        return promotionGoodsMapper.delete(
                new LambdaQueryWrapper<PromotionGoods>().in(PromotionGoods::getGoodsId, goodsIds));
    }
}
