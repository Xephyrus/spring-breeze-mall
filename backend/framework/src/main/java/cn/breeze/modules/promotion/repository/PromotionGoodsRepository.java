package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.mapper.PromotionGoodsMapper;
import cn.breeze.modules.promotion.tools.PromotionTools;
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
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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
                        cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.START))
                .or(PromotionTools.queryPromotionStatus(
                        cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.NEW)));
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
        wrapper.and(PromotionTools.queryPromotionStatus(
                cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.START));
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

    /**
     * 按条件查单条促销商品。
     *
     * @param wrapper 查询条件
     * @return 促销商品（不存在时为空）
     */
    public java.util.Optional<PromotionGoods> findOneMatching(
            com.baomidou.mybatisplus.core.conditions.Wrapper<PromotionGoods> wrapper) {
        return java.util.Optional.ofNullable(promotionGoodsMapper.selectOne(wrapper, false));
    }

    /**
     * 促销商品分页（条件由搜索参数提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<PromotionGoods> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<PromotionGoods> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<PromotionGoods> wrapper) {
        return (com.baomidou.mybatisplus.extension.plugins.pagination.Page<PromotionGoods>)
                promotionGoodsMapper.selectPage(page, wrapper);
    }

    /**
     * 按条件查询促销商品列表。
     *
     * @param wrapper 查询条件
     * @return 促销商品列表
     */
    public List<PromotionGoods> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<PromotionGoods> wrapper) {
        return promotionGoodsMapper.selectList(wrapper);
    }

    /**
     * 查询已存在的重叠促销商品数（排除当前商品）。
     *
     * @param promotionType 促销类型
     * @param skuId         排除的 SKU
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @return 重叠数量
     */
    public Integer selectInnerOverlapPromotionGoodsWithout(
            String promotionType, String skuId, java.util.Date startTime, java.util.Date endTime, String promotionId) {
        return promotionGoodsMapper.selectInnerOverlapPromotionGoodsWithout(
                promotionType, skuId, startTime, endTime, promotionId);
    }

    /**
     * 查询重叠促销商品数。
     *
     * @param promotionType 促销类型
     * @param skuId         SKU
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @return 重叠数量
     */
    public Integer selectInnerOverlapPromotionGoods(
            String promotionType, String skuId, java.util.Date startTime, java.util.Date endTime) {
        return promotionGoodsMapper.selectInnerOverlapPromotionGoods(promotionType, skuId, startTime, endTime);
    }

    /**
     * 新增促销商品。
     *
     * @param promotionGoods 促销商品
     * @return 是否成功
     */
    public boolean insert(PromotionGoods promotionGoods) {
        return promotionGoodsMapper.insert(promotionGoods) > 0;
    }

    /**
     * 店铺改名后同步更新促销商品里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return promotionGoodsMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<PromotionGoods>lambdaUpdate()
                        .eq(PromotionGoods::getStoreId, storeId)
                        .set(PromotionGoods::getStoreName, storeName));
    }

    /**
     * 批量新增或更新促销商品（有主键即更新）。
     *
     * @param list 促销商品列表
     * @return 是否全部成功
     */
    public boolean saveOrUpdateBatch(List<PromotionGoods> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int affected = 0;
        for (PromotionGoods item : list) {
            affected +=
                    item.getId() == null ? promotionGoodsMapper.insert(item) : promotionGoodsMapper.updateById(item);
        }
        return affected == list.size();
    }

    /**
     * 批量新增促销商品。
     *
     * @param list 促销商品列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<PromotionGoods> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (PromotionGoods item : list) {
            inserted += promotionGoodsMapper.insert(item);
        }
        return inserted == list.size();
    }

    /**
     * 按条件删除促销商品。
     *
     * @param wrapper 查询条件
     * @return 删除行数
     */
    public int deleteMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<PromotionGoods> wrapper) {
        return promotionGoodsMapper.delete(wrapper);
    }
}
