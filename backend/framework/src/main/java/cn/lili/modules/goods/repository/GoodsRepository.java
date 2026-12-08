package cn.lili.modules.goods.repository;

import cn.lili.modules.goods.entity.dos.Goods;
import cn.lili.modules.goods.mapper.GoodsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品（SPU）数据访问。
 *
 * <p>商品域的主干 Repository：先收「按品牌/分类/店铺查询」与「批量上下架、删除、运费模板、
 * 销量、评价数」这些被审核流、店铺停业、定时上下架反复使用的写入意图。
 *
 * <p>为什么不收商品列表分页与检索：那部分条件（关键词、价格区间、分类路径、排序）由
 * {@code GoodsSearchParams} 按入参动态拼装，硬塞进来会变成十几个重载。约定见
 * {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class GoodsRepository {

    private final GoodsMapper goodsMapper;

    /**
     * 按品牌批量查商品（品牌删除前的引用校验）。
     *
     * @param brandIds 品牌 ID 集合
     * @return 商品列表
     */
    public List<Goods> listByBrandIds(Collection<String> brandIds) {
        if (brandIds == null || brandIds.isEmpty()) {
            return List.of();
        }
        return goodsMapper.selectList(new LambdaQueryWrapper<Goods>().in(Goods::getBrandId, brandIds));
    }

    /**
     * 统计分类（含子分类）下的**未删除**商品数。
     *
     * @param categoryId 分类 ID
     * @return 商品数
     */
    public long countByCategoryPath(String categoryId) {
        return goodsMapper.selectCount(new LambdaQueryWrapper<Goods>()
                .like(Goods::getCategoryPath, categoryId)
                .eq(Goods::getDeleteFlag, false));
    }

    /**
     * 按分类路径查商品（分类改名后清缓存用，含已删除）。
     *
     * @param categoryId 分类 ID
     * @return 商品列表
     */
    public List<Goods> listByCategoryPath(String categoryId) {
        return goodsMapper.selectList(new LambdaQueryWrapper<Goods>().like(Goods::getCategoryPath, categoryId));
    }

    /**
     * 统计店铺商品数。
     *
     * @param storeId 店铺 ID
     * @return 商品数
     */
    public long countByStore(String storeId) {
        return goodsMapper.selectCount(new LambdaQueryWrapper<Goods>().eq(Goods::getStoreId, storeId));
    }

    /**
     * 按主键批量统计**属于指定店铺**的商品数（店铺权限校验：数量对不上说明有不属于本店的）。
     *
     * @param goodsIds 商品 ID 集合
     * @param storeId  店铺 ID
     * @return 符合条件的商品数
     */
    public long countByIdsAndStore(Collection<String> goodsIds, String storeId) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return 0;
        }
        return goodsMapper.selectCount(
                new LambdaQueryWrapper<Goods>().in(Goods::getId, goodsIds).eq(Goods::getStoreId, storeId));
    }

    /**
     * 按主键批量查**属于指定店铺**的商品（店铺操作的范围限制）。
     *
     * @param goodsIds 商品 ID 集合
     * @param storeId  店铺 ID
     * @return 商品列表
     */
    public List<Goods> listByIdsAndStore(Collection<String> goodsIds, String storeId) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return List.of();
        }
        return goodsMapper.selectList(
                new LambdaQueryWrapper<Goods>().in(Goods::getId, goodsIds).eq(Goods::getStoreId, storeId));
    }

    /**
     * 批量软删除商品：同时下架并置删除标记，且限定店铺。
     *
     * @param goodsIds     商品 ID 集合
     * @param storeId      店铺 ID
     * @param downStatus   下架状态值
     * @return 影响行数
     */
    public int markDeletedByIdsAndStore(Collection<String> goodsIds, String storeId, String downStatus) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return 0;
        }
        return goodsMapper.update(
                null,
                new LambdaUpdateWrapper<Goods>()
                        .eq(Goods::getStoreId, storeId)
                        .in(Goods::getId, goodsIds)
                        .set(Goods::getMarketEnable, downStatus)
                        .set(Goods::getDeleteFlag, true));
    }

    /**
     * 批量设置运费模板；{@code storeId} 非空时限定店铺（店铺端操作）。
     *
     * @param goodsIds   商品 ID 集合
     * @param templateId 运费模板 ID
     * @param storeId    店铺 ID，可为 null 表示不限制
     * @return 影响行数
     */
    public int updateFreightTemplate(Collection<String> goodsIds, String templateId, String storeId) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return 0;
        }
        return goodsMapper.update(
                null,
                new LambdaUpdateWrapper<Goods>()
                        .in(Goods::getId, goodsIds)
                        .eq(storeId != null, Goods::getStoreId, storeId)
                        .set(Goods::getTemplateId, templateId));
    }

    /**
     * 清空商品的定时上下架计划（上架/编辑后作废旧计划）。
     *
     * @param goodsId 商品 ID
     * @return 影响行数
     */
    public int clearSchedule(String goodsId) {
        return goodsMapper.update(
                null,
                new LambdaUpdateWrapper<Goods>()
                        .eq(Goods::getId, goodsId)
                        .set(Goods::getScheduledUpperTime, null)
                        .set(Goods::getScheduledUpperReason, null)
                        .set(Goods::getScheduledDownTime, null)
                        .set(Goods::getScheduledDownReason, null));
    }

    /**
     * 更新商品销量。
     *
     * @param goodsId  商品 ID
     * @param buyCount 销量
     * @return 影响行数
     */
    public int updateBuyCount(String goodsId, int buyCount) {
        return goodsMapper.update(
                null, new LambdaUpdateWrapper<Goods>().eq(Goods::getId, goodsId).set(Goods::getBuyCount, buyCount));
    }

    /**
     * 更新商品评价数。
     *
     * @param goodsId    商品 ID
     * @param commentNum 评价数
     * @return 影响行数
     */
    public int updateCommentNum(String goodsId, int commentNum) {
        return goodsMapper.update(
                null, new LambdaUpdateWrapper<Goods>().eq(Goods::getId, goodsId).set(Goods::getCommentNum, commentNum));
    }
}
