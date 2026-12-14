package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionGoods;
import cn.breeze.modules.distribution.entity.enums.DistributionGoodsAuthEnum;
import cn.breeze.modules.distribution.entity.vos.DistributionGoodsVO;
import cn.breeze.modules.distribution.mapper.DistributionGoodsMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销商品数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@Repository
@RequiredArgsConstructor
public class DistributionGoodsRepository {

    private final DistributionGoodsMapper distributionGoodsMapper;

    /**
     * 分销商品分页视图（联表 SKU 库存与品牌）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<DistributionGoodsVO> pageVO(IPage<DistributionGoodsVO> page, Wrapper<DistributionGoodsVO> wrapper) {
        return distributionGoodsMapper.getDistributionGoodsVO(page, wrapper);
    }

    /**
     * 按条件查询分销商品列表。
     *
     * @param wrapper 查询条件
     * @return 分销商品列表
     */
    public List<DistributionGoods> listMatching(Wrapper<DistributionGoods> wrapper) {
        return distributionGoodsMapper.selectList(wrapper);
    }

    /**
     * 按 SKU 集合查询分销商品。
     *
     * @param skuIds SKU 主键集合
     * @return 分销商品列表
     */
    public List<DistributionGoods> listBySkuIds(Collection<String> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return List.of();
        }
        return distributionGoodsMapper.selectList(
                Wrappers.<DistributionGoods>lambdaQuery().in(DistributionGoods::getSkuId, skuIds));
    }

    /**
     * 按条件查单条分销商品（多行时抛异常，与 {@code selectOne(wrapper)} 语义一致）。
     *
     * @param wrapper 查询条件
     * @return 分销商品（不存在时为空）
     */
    public Optional<DistributionGoods> findOneMatching(Wrapper<DistributionGoods> wrapper) {
        return Optional.ofNullable(distributionGoodsMapper.selectOne(wrapper));
    }

    /**
     * 按条件查单条分销商品（多行时不抛异常）。
     *
     * @param wrapper 查询条件
     * @return 分销商品（不存在时为空）
     */
    public Optional<DistributionGoods> findOneMatchingQuiet(Wrapper<DistributionGoods> wrapper) {
        return Optional.ofNullable(distributionGoodsMapper.selectOne(wrapper, false));
    }

    /**
     * 按主键查询分销商品。
     *
     * @param id 主键
     * @return 分销商品（不存在时为空）
     */
    public Optional<DistributionGoods> findById(String id) {
        return Optional.ofNullable(distributionGoodsMapper.selectById(id));
    }

    /**
     * 按 SKU 查分销商品。
     *
     * @param skuId SKU 主键
     * @return 分销商品（不存在时为空）
     */
    public Optional<DistributionGoods> findBySkuId(String skuId) {
        return Optional.ofNullable(distributionGoodsMapper.selectOne(
                Wrappers.<DistributionGoods>lambdaQuery().eq(DistributionGoods::getSkuId, skuId)));
    }

    /**
     * 查分销员分享用的已审核商品。
     *
     * @param skuId   SKU 主键
     * @param goodsId 商品主键
     * @return 分销商品（不存在或未过审时为空）
     */
    public Optional<DistributionGoods> findApproved(String skuId, String goodsId) {
        return Optional.ofNullable(distributionGoodsMapper.selectOne(Wrappers.<DistributionGoods>lambdaQuery()
                .eq(DistributionGoods::getSkuId, skuId)
                .eq(DistributionGoods::getGoodsId, goodsId)
                .eq(DistributionGoods::getAuthStatus, DistributionGoodsAuthEnum.PASS.name())));
    }

    /**
     * 统计已审核通过的该 SKU 商品数（分享访问的前置校验）。
     *
     * @param skuId   SKU 主键
     * @param goodsId 商品主键
     * @return 数量
     */
    public long countApproved(String skuId, String goodsId) {
        return distributionGoodsMapper.selectCount(Wrappers.<DistributionGoods>lambdaQuery()
                .eq(DistributionGoods::getSkuId, skuId)
                .eq(DistributionGoods::getGoodsId, goodsId)
                .eq(DistributionGoods::getAuthStatus, DistributionGoodsAuthEnum.PASS.name()));
    }

    /**
     * 按条件统计分销商品数。
     *
     * @param wrapper 查询条件
     * @return 数量
     */
    public long countMatching(Wrapper<DistributionGoods> wrapper) {
        return distributionGoodsMapper.selectCount(wrapper);
    }

    /**
     * 新增分销商品。
     *
     * @param goods 分销商品
     * @return 是否成功
     */
    public boolean insert(DistributionGoods goods) {
        return distributionGoodsMapper.insert(goods) > 0;
    }

    /**
     * 批量新增分销商品。
     *
     * @param goodsList 分销商品列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<DistributionGoods> goodsList) {
        if (goodsList == null || goodsList.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (DistributionGoods goods : goodsList) {
            inserted += distributionGoodsMapper.insert(goods);
        }
        return inserted == goodsList.size();
    }

    /**
     * 按主键更新分销商品。
     *
     * @param goods 分销商品
     * @return 是否成功
     */
    public boolean updateById(DistributionGoods goods) {
        return distributionGoodsMapper.updateById(goods) > 0;
    }

    /**
     * 批量更新分销商品（按主键）。
     *
     * @param goodsList 分销商品列表
     * @return 是否全部成功
     */
    public boolean updateBatchById(List<DistributionGoods> goodsList) {
        if (goodsList == null || goodsList.isEmpty()) {
            return true;
        }
        int updated = 0;
        for (DistributionGoods goods : goodsList) {
            updated += distributionGoodsMapper.updateById(goods);
        }
        return updated == goodsList.size();
    }

    /**
     * 按主键集合查询分销商品。
     *
     * @param ids 主键集合
     * @return 分销商品列表
     */
    public List<DistributionGoods> listByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return distributionGoodsMapper.selectByIds(ids);
    }

    /**
     * 按条件删除分销商品。
     *
     * @param wrapper 删除条件
     * @return 是否删除了至少一行
     */
    public boolean deleteMatching(Wrapper<DistributionGoods> wrapper) {
        return distributionGoodsMapper.delete(wrapper) > 0;
    }

    /**
     * 按主键删除分销商品。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return distributionGoodsMapper.deleteById(id) > 0;
    }

    /**
     * 按主键批量删除分销商品。
     *
     * @param ids 主键集合
     * @return 是否删除了至少一行
     */
    public boolean deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return distributionGoodsMapper.deleteByIds(ids) > 0;
    }

    /**
     * 店铺改名后同步更新分销商品里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return distributionGoodsMapper.update(
                null,
                Wrappers.<DistributionGoods>lambdaUpdate()
                        .eq(DistributionGoods::getStoreId, storeId)
                        .set(DistributionGoods::getStoreName, storeName));
    }
}
