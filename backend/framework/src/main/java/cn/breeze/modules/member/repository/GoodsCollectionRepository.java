package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.GoodsCollection;
import cn.breeze.modules.member.mapper.GoodsCollectionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * GoodsCollection 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class GoodsCollectionRepository {

    private final GoodsCollectionMapper goodsCollectionMapper;

    /**
     * 查会员对某 SKU 的收藏记录。
     *
     * @param memberId 会员主键
     * @param skuId    SKU 主键，为空时不按 SKU 过滤
     * @return 收藏（不存在时为空）
     */
    public Optional<GoodsCollection> findByMemberAndSku(String memberId, String skuId) {
        return Optional.ofNullable(goodsCollectionMapper.selectOne(new LambdaQueryWrapper<GoodsCollection>()
                .eq(GoodsCollection::getMemberId, memberId)
                .eq(skuId != null, GoodsCollection::getSkuId, skuId)));
    }

    /**
     * 判断会员是否收藏了某 SKU。
     *
     * @param memberId 会员主键
     * @param skuId    SKU 主键，为空时不按 SKU 过滤
     * @return 是否已收藏
     */
    public boolean existsByMemberAndSku(String memberId, String skuId) {
        return goodsCollectionMapper.selectCount(new LambdaQueryWrapper<GoodsCollection>()
                        .eq(GoodsCollection::getMemberId, memberId)
                        .eq(skuId != null, GoodsCollection::getSkuId, skuId))
                > 0;
    }

    /**
     * 取消会员对某 SKU 的收藏。
     *
     * @param memberId 会员主键
     * @param skuId    SKU 主键，为空时不按 SKU 过滤
     * @return 影响行数
     */
    public int deleteByMemberAndSku(String memberId, String skuId) {
        return goodsCollectionMapper.delete(new LambdaQueryWrapper<GoodsCollection>()
                .eq(GoodsCollection::getMemberId, memberId)
                .eq(skuId != null, GoodsCollection::getSkuId, skuId));
    }

    /**
     * 按 SKU 批量删除收藏（商品下架/删除时清理）。
     *
     * @param skuIds SKU 主键集合
     * @return 影响行数
     */
    public int deleteBySkuIds(java.util.Collection<String> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return 0;
        }
        return goodsCollectionMapper.delete(
                new LambdaQueryWrapper<GoodsCollection>().in(GoodsCollection::getSkuId, skuIds));
    }

    /**
     * 我的收藏分页（联表：收藏 + 商品 + SKU）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<cn.breeze.modules.member.entity.vo.GoodsCollectionVO>
            pageCollectionVO(
                    com.baomidou.mybatisplus.core.metadata.IPage<cn.breeze.modules.member.entity.vo.GoodsCollectionVO>
                            page,
                    com.baomidou.mybatisplus.core.conditions.Wrapper<
                                    cn.breeze.modules.member.entity.vo.GoodsCollectionVO>
                            wrapper) {
        return goodsCollectionMapper.goodsCollectionVOList(page, wrapper);
    }

    /**
     * 新增收藏。
     *
     * @param goodsCollection 收藏记录
     * @return 是否成功
     */
    public boolean insert(GoodsCollection goodsCollection) {
        return goodsCollectionMapper.insert(goodsCollection) > 0;
    }
}
