package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.Goods;
import cn.breeze.modules.goods.mapper.GoodsMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
 * {@code cn.breeze.modules.file.repository.FileRepository}。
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

    /**
     * 批量上下架：写启用状态与下架原因，并按目标状态清掉对应的定时计划。
     *
     * <p>「上架时清上架计划、下架时清下架计划」是上下架这个动作自带的收尾，
     * 放在这里与状态写入同一条 UPDATE，避免调用方先写状态再补一刀。
     *
     * @param goodsIds    商品 ID 集合
     * @param status      目标状态（UPPER / DOWN）
     * @param underReason 下架原因
     * @param storeId     店铺 ID，非空时限定店铺（店铺端操作）
     * @return 影响行数
     */
    public int updateMarketAble(Collection<String> goodsIds, String status, String underReason, String storeId) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return 0;
        }
        boolean upper = "UPPER".equals(status);
        return goodsMapper.update(
                null,
                new LambdaUpdateWrapper<Goods>()
                        .eq(storeId != null, Goods::getStoreId, storeId)
                        .in(Goods::getId, goodsIds)
                        .set(Goods::getMarketEnable, status)
                        .set(Goods::getUnderMessage, underReason)
                        .set(upper, Goods::getScheduledUpperTime, null)
                        .set(upper, Goods::getScheduledUpperReason, null)
                        .set(!upper, Goods::getScheduledDownTime, null)
                        .set(!upper, Goods::getScheduledDownReason, null));
    }

    /**
     * 写定时上下架计划。
     *
     * @param goodsIds      商品 ID 集合
     * @param upper         true 表示定时上架，false 表示定时下架
     * @param scheduledDate 计划执行时间
     * @param reason        计划原因
     * @param storeId       店铺 ID，非空时限定店铺
     * @return 影响行数
     */
    public int scheduleMarket(
            Collection<String> goodsIds, boolean upper, java.util.Date scheduledDate, String reason, String storeId) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return 0;
        }
        return goodsMapper.update(
                null,
                new LambdaUpdateWrapper<Goods>()
                        .in(Goods::getId, goodsIds)
                        .eq(storeId != null, Goods::getStoreId, storeId)
                        .set(upper, Goods::getScheduledUpperTime, scheduledDate)
                        .set(upper, Goods::getScheduledUpperReason, reason)
                        .set(!upper, Goods::getScheduledDownTime, scheduledDate)
                        .set(!upper, Goods::getScheduledDownReason, reason));
    }

    /**
     * 取消定时上下架计划：仅当库里的计划时间仍是读取时的值才清空（CAS，防覆盖新计划）。
     *
     * @param goodsId      商品 ID
     * @param upper        true 表示上架计划
     * @param expectedTime 读取时看到的计划时间
     * @param storeId      店铺 ID，非空时限定店铺
     * @return 影响行数；0 表示计划已被改动
     */
    public int cancelSchedule(String goodsId, boolean upper, java.util.Date expectedTime, String storeId) {
        return goodsMapper.update(
                null,
                new LambdaUpdateWrapper<Goods>()
                        .eq(Goods::getId, goodsId)
                        .eq(storeId != null, Goods::getStoreId, storeId)
                        .eq(upper, Goods::getScheduledUpperTime, expectedTime)
                        .eq(!upper, Goods::getScheduledDownTime, expectedTime)
                        .set(upper, Goods::getScheduledUpperTime, null)
                        .set(upper, Goods::getScheduledUpperReason, null)
                        .set(!upper, Goods::getScheduledDownTime, null)
                        .set(!upper, Goods::getScheduledDownReason, null));
    }

    /**
     * 按主键 + 店铺查商品（店铺端越权校验）。
     *
     * @param goodsId 商品 ID
     * @param storeId 店铺 ID
     * @return 商品（不存在或不属于该店铺时为空）
     */
    public java.util.Optional<Goods> findByIdAndStore(String goodsId, String storeId) {
        return java.util.Optional.ofNullable(goodsMapper.selectOne(
                new LambdaQueryWrapper<Goods>().eq(Goods::getId, goodsId).eq(Goods::getStoreId, storeId)));
    }
    /**
     * 统计商品数（后台概览用）：可选上架状态、审核状态、店铺范围。
     *
     * @param marketEnable 上架状态，null 不限制
     * @param authFlag     审核状态，null 不限制
     * @param storeId      店铺 ID，null 表示平台端看全部
     * @return 商品数
     */
    public long countForStatistics(String marketEnable, String authFlag, String storeId) {
        return goodsMapper.selectCount(new LambdaQueryWrapper<Goods>()
                .eq(Goods::getDeleteFlag, false)
                .eq(marketEnable != null, Goods::getMarketEnable, marketEnable)
                .eq(authFlag != null, Goods::getAuthFlag, authFlag)
                .eq(storeId != null, Goods::getStoreId, storeId));
    }

    /**
     * 统计某时间点之后上架的商品数（今日上新）。
     *
     * @param since 起始时间
     * @param marketEnable 上架状态
     * @return 商品数
     */
    public long countMarketEnabledSince(String marketEnable, java.util.Date since) {
        return goodsMapper.selectCount(new LambdaQueryWrapper<Goods>()
                .eq(Goods::getMarketEnable, marketEnable)
                .ge(Goods::getCreateTime, since));
    }

    /**
     * 按主键查询商品。
     *
     * @param id 商品主键
     * @return 商品（不存在时为空）
     */
    public Optional<Goods> findById(String id) {
        return Optional.ofNullable(goodsMapper.selectById(id));
    }

    /**
     * 新增商品。
     *
     * @param goods 商品
     * @return 是否成功
     */
    public boolean insert(Goods goods) {
        return goodsMapper.insert(goods) > 0;
    }

    /**
     * 按主键更新商品。
     *
     * @param goods 商品
     * @return 是否成功
     */
    public boolean updateById(Goods goods) {
        return goodsMapper.updateById(goods) > 0;
    }

    /**
     * 按条件查询商品列表。
     *
     * @param wrapper 查询条件
     * @return 商品列表
     */
    public List<Goods> listMatching(Wrapper<Goods> wrapper) {
        return goodsMapper.selectList(wrapper);
    }

    /**
     * 商品分页（条件由查询参数提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<Goods> pageMatching(IPage<Goods> page, Wrapper<Goods> wrapper) {
        return goodsMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键集合查询商品。
     *
     * @param ids 商品主键集合
     * @return 商品列表
     */
    public List<Goods> listByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return goodsMapper.selectList(new LambdaQueryWrapper<Goods>().in(Goods::getId, ids));
    }

    /**
     * 按审核/上架状态聚合计数（后台商品概览）。
     *
     * @param baseWrapper 查询条件（方法内追加 4 个计数列）
     * @return 聚合结果列表
     */
    public List<Map<String, Object>> countByStatus(QueryWrapper<Goods> baseWrapper) {
        return goodsMapper.selectMaps(baseWrapper.select(
                "COUNT(CASE WHEN auth_flag = 'PASS' AND market_enable = 'UPPER' THEN 1 END) as upperGoodsNum",
                "COUNT(CASE WHEN auth_flag = 'PASS' AND market_enable = 'DOWN' THEN 1 END) as downGoodsNum",
                "COUNT(CASE WHEN auth_flag = 'TOBEAUDITED' THEN 1 END) as auditGoodsNum",
                "COUNT(CASE WHEN auth_flag = 'REFUSE' THEN 1 END) as refuseGoodsNum"));
    }
}
