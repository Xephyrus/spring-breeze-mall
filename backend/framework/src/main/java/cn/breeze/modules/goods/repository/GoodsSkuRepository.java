package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.dto.GoodsSkuDTO;
import cn.breeze.modules.goods.mapper.GoodsSkuMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品 SKU 数据访问。
 *
 * <p>goods 域的第一个 Repository：先只收「按商品查有效 SKU」这一条被外域（预约）反复使用的查询。
 * 以前预约域自己 `skuMapper.selectList(...)` 拼条件，等于跨域直接查别人的表，
 * 条件（`goods_id + store_id + delete_flag = 0`）也只有预约域知道。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class GoodsSkuRepository {

    private final GoodsSkuMapper goodsSkuMapper;

    /**
     * 按商品查**未删除**的 SKU 列表，并限定店铺。
     *
     * @param goodsId 商品 ID
     * @param storeId 店铺 ID
     * @return SKU 列表（无匹配时为空列表）
     */
    public List<GoodsSku> listActiveByGoodsAndStore(String goodsId, String storeId) {
        return goodsSkuMapper.selectList(new LambdaQueryWrapper<GoodsSku>()
                .eq(GoodsSku::getGoodsId, goodsId)
                .eq(GoodsSku::getStoreId, storeId)
                .eq(GoodsSku::getDeleteFlag, false));
    }

    /**
     * 按商品查全部未删除 SKU（不限店铺，调用方已确定归属时使用）。
     *
     * @param goodsId 商品 ID
     * @return SKU 列表
     */
    public List<GoodsSku> listActiveByGoods(String goodsId) {
        return goodsSkuMapper.selectList(new LambdaQueryWrapper<GoodsSku>()
                .eq(GoodsSku::getGoodsId, goodsId)
                .eq(GoodsSku::getDeleteFlag, false));
    }

    /**
     * 按商品查全部 SKU（不过滤删除标记，编辑/缓存清理场景使用）。
     *
     * @param goodsId 商品 ID
     * @return SKU 列表
     */
    public List<GoodsSku> listByGoodsId(String goodsId) {
        return goodsSkuMapper.selectList(new LambdaQueryWrapper<GoodsSku>().eq(GoodsSku::getGoodsId, goodsId));
    }

    /**
     * 按多个商品批量查 SKU（批量上下架、批量改价后的缓存清理）。
     *
     * @param goodsIds 商品 ID 集合
     * @return SKU 列表
     */
    public List<GoodsSku> listByGoodsIds(java.util.Collection<String> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return java.util.List.of();
        }
        return goodsSkuMapper.selectList(new LambdaQueryWrapper<GoodsSku>().in(GoodsSku::getGoodsId, goodsIds));
    }

    /**
     * 按 SKU 主键批量查**未删除**且属于指定店铺的 SKU（下单/结算校验用）。
     *
     * @param skuIds  SKU 主键集合
     * @param storeId 店铺 ID
     * @return SKU 列表
     */
    public List<GoodsSku> listByIdsAndStore(java.util.Collection<String> skuIds, String storeId) {
        if (skuIds == null || skuIds.isEmpty()) {
            return java.util.List.of();
        }
        return goodsSkuMapper.selectList(new LambdaQueryWrapper<GoodsSku>()
                .in(GoodsSku::getId, skuIds)
                .eq(GoodsSku::getStoreId, storeId)
                .eq(GoodsSku::getDeleteFlag, false));
    }

    /**
     * 统计店铺 SKU 数量（含已删除，与历史口径一致）。
     *
     * @param storeId 店铺 ID
     * @return SKU 数量
     */
    public long countByStore(String storeId) {
        return goodsSkuMapper.selectCount(new LambdaQueryWrapper<GoodsSku>().eq(GoodsSku::getStoreId, storeId));
    }

    /**
     * 商品上下架时同步全部 SKU 的启用/审核/删除标记。
     *
     * @param goodsId     商品 ID
     * @param marketEnable 是否上架
     * @param authFlag    审核标记
     * @param deleteFlag  删除标记
     * @return 影响行数
     */
    public int updateStatusByGoodsId(String goodsId, String marketEnable, String authFlag, boolean deleteFlag) {
        return goodsSkuMapper.update(
                null,
                new LambdaUpdateWrapper<GoodsSku>()
                        .eq(GoodsSku::getGoodsId, goodsId)
                        .set(GoodsSku::getMarketEnable, marketEnable)
                        .set(GoodsSku::getAuthFlag, authFlag)
                        .set(GoodsSku::getDeleteFlag, deleteFlag));
    }

    /**
     * 批量商品上下架。
     *
     * @param goodsIds     商品 ID 集合
     * @param marketEnable 是否上架
     * @return 影响行数
     */
    public int updateMarketEnableByGoodsIds(java.util.Collection<String> goodsIds, String marketEnable) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return 0;
        }
        return goodsSkuMapper.update(
                null,
                new LambdaUpdateWrapper<GoodsSku>()
                        .in(GoodsSku::getGoodsId, goodsIds)
                        .set(GoodsSku::getMarketEnable, marketEnable));
    }

    /**
     * 更新销量。
     *
     * @param skuId    SKU 主键
     * @param buyCount 销量
     * @return 影响行数
     */
    public int updateBuyCount(String skuId, int buyCount) {
        return goodsSkuMapper.update(
                null,
                new LambdaUpdateWrapper<GoodsSku>().eq(GoodsSku::getId, skuId).set(GoodsSku::getBuyCount, buyCount));
    }

    /**
     * 更新虚拟销量。
     *
     * @param skuId        SKU 主键
     * @param virtualSales 虚拟销量
     * @return 影响行数
     */
    public int updateVirtualSales(String skuId, int virtualSales) {
        return goodsSkuMapper.update(
                null,
                new LambdaUpdateWrapper<GoodsSku>()
                        .eq(GoodsSku::getId, skuId)
                        .set(GoodsSku::getVirtualSales, virtualSales));
    }

    /**
     * 批量更新虚拟销量。
     *
     * @param skuIds       SKU 主键集合
     * @param virtualSales 虚拟销量
     * @return 影响行数
     */
    public int batchUpdateVirtualSales(java.util.Collection<String> skuIds, int virtualSales) {
        if (skuIds == null || skuIds.isEmpty()) {
            return 0;
        }
        return goodsSkuMapper.update(
                null,
                new LambdaUpdateWrapper<GoodsSku>()
                        .in(GoodsSku::getId, skuIds)
                        .set(GoodsSku::getVirtualSales, virtualSales));
    }

    /**
     * 同步商品评分与评价数到全部 SKU。
     *
     * @param goodsId    商品 ID
     * @param grade      评分
     * @param commentNum 评价数
     * @return 影响行数
     */
    public int updateGrade(String goodsId, double grade, int commentNum) {
        return goodsSkuMapper.update(
                null,
                new LambdaUpdateWrapper<GoodsSku>()
                        .eq(GoodsSku::getGoodsId, goodsId)
                        .set(GoodsSku::getGrade, grade)
                        .set(GoodsSku::getCommentNum, commentNum));
    }

    /**
     * 批量设置运费模板。
     *
     * @param goodsIds   商品 ID 集合
     * @param templateId 运费模板 ID
     * @return 影响行数
     */
    public int updateFreightTemplateByGoodsIds(java.util.Collection<String> goodsIds, String templateId) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return 0;
        }
        return goodsSkuMapper.update(
                null,
                new LambdaUpdateWrapper<GoodsSku>()
                        .in(GoodsSku::getGoodsId, goodsIds)
                        .set(GoodsSku::getFreightTemplateId, templateId));
    }
    /**
     * 统计库存低于预警线的 SKU 数（可选店铺范围）。
     *
     * <p>预警线是「每行自己的 `alert_quantity`」，所以必须用列比较而不是常量阈值：
     * `quantity < alert_quantity`，并且 `alert_quantity > 0` 才纳入统计。
     *
     * @param storeId 店铺 ID，null 表示平台端看全部
     * @param marketEnable 上架状态
     * @return SKU 数
     */
    public long countAlertQuantity(String marketEnable, String storeId) {
        return goodsSkuMapper.selectCount(new LambdaQueryWrapper<GoodsSku>()
                .eq(GoodsSku::getMarketEnable, marketEnable)
                .eq(storeId != null, GoodsSku::getStoreId, storeId)
                .gt(GoodsSku::getAlertQuantity, 0)
                .apply("quantity < alert_quantity"));
    }

    /**
     * 查店铺的全部 SKU（盘点单初始化快照用）。
     *
     * @param storeId 店铺主键
     * @return SKU 列表
     */
    public java.util.List<GoodsSku> listByStoreId(String storeId) {
        return goodsSkuMapper.selectList(new LambdaQueryWrapper<GoodsSku>().eq(GoodsSku::getStoreId, storeId));
    }

    /**
     * 只取缩略图相关列，用于给列表补充当前图片（避免逐行查库）。
     *
     * @param skuIds  SKU 主键集合
     * @param storeId 店铺主键，空表示不限定
     * @return SKU 列表（只填 id/storeId/thumbnail）
     */
    public java.util.List<GoodsSku> listThumbnailsByIds(java.util.Collection<String> skuIds, String storeId) {
        if (skuIds == null || skuIds.isEmpty()) {
            return java.util.List.of();
        }
        return goodsSkuMapper.selectList(new LambdaQueryWrapper<GoodsSku>()
                .select(GoodsSku::getId, GoodsSku::getStoreId, GoodsSku::getThumbnail)
                .in(GoodsSku::getId, skuIds)
                .eq(storeId != null && !storeId.isBlank(), GoodsSku::getStoreId, storeId));
    }

    /**
     * 按主键查询 SKU。
     *
     * @param id SKU 主键
     * @return SKU（不存在时为空）
     */
    public Optional<GoodsSku> findById(String id) {
        return Optional.ofNullable(goodsSkuMapper.selectById(id));
    }

    /**
     * 按主键更新 SKU。
     *
     * @param goodsSku SKU
     * @return 是否成功
     */
    public boolean updateById(GoodsSku goodsSku) {
        return goodsSkuMapper.updateById(goodsSku) > 0;
    }

    /**
     * 批量新增 SKU。
     *
     * @param skuList SKU 列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<GoodsSku> skuList) {
        if (skuList == null || skuList.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (GoodsSku sku : skuList) {
            inserted += goodsSkuMapper.insert(sku);
        }
        return inserted == skuList.size();
    }

    /**
     * 批量按主键更新 SKU。
     *
     * @param skuList SKU 列表
     * @return 是否全部成功
     */
    public boolean updateBatchById(List<GoodsSku> skuList) {
        if (skuList == null || skuList.isEmpty()) {
            return true;
        }
        int updated = 0;
        for (GoodsSku sku : skuList) {
            updated += goodsSkuMapper.updateById(sku);
        }
        return updated == skuList.size();
    }

    /**
     * 批量新增或更新 SKU（有主键则更新，否则新增）。
     *
     * @param skuList SKU 列表
     * @return 是否全部成功
     */
    public boolean saveOrUpdateBatch(List<GoodsSku> skuList) {
        if (skuList == null || skuList.isEmpty()) {
            return true;
        }
        int affected = 0;
        for (GoodsSku sku : skuList) {
            affected += sku.getId() == null ? goodsSkuMapper.insert(sku) : goodsSkuMapper.updateById(sku);
        }
        return affected == skuList.size();
    }

    /**
     * SKU 分页（条件由查询参数提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<GoodsSku> pageMatching(IPage<GoodsSku> page, Wrapper<GoodsSku> wrapper) {
        return goodsSkuMapper.selectPage(page, wrapper);
    }

    /**
     * 按条件查询 SKU 列表。
     *
     * @param wrapper 查询条件
     * @return SKU 列表
     */
    public List<GoodsSku> listMatching(Wrapper<GoodsSku> wrapper) {
        return goodsSkuMapper.selectList(wrapper);
    }

    /**
     * 按主键集合查询 SKU（不过滤删除标记，与 selectBatchIds 语义一致）。
     *
     * @param ids SKU 主键集合
     * @return SKU 列表
     */
    public List<GoodsSku> listByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return goodsSkuMapper.selectByIds(ids);
    }

    /**
     * 后台 SKU 分页（带商品参数等扩展列）。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    public IPage<GoodsSkuDTO> queryByParams(IPage<GoodsSkuDTO> page, Wrapper<GoodsSkuDTO> queryWrapper) {
        return goodsSkuMapper.queryByParams(page, queryWrapper);
    }

    /**
     * 查商品下全部 SKU 主键。
     *
     * @param goodsId 商品 ID
     * @return SKU 主键列表
     */
    public List<String> listSkuIdsByGoodsId(String goodsId) {
        return goodsSkuMapper.getGoodsSkuIdByGoodsId(goodsId);
    }

    /**
     * 按条件更新 SKU（库存原子增减等不查实体的更新）。
     *
     * @param wrapper 更新条件
     * @return 是否至少更新一行
     */
    public boolean updateMatching(Wrapper<GoodsSku> wrapper) {
        return goodsSkuMapper.update(null, wrapper) > 0;
    }
}
