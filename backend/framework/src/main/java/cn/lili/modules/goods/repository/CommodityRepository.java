package cn.lili.modules.goods.repository;

import cn.lili.modules.goods.entity.dos.Commodity;
import cn.lili.modules.goods.mapper.CommodityMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Commodity 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class CommodityRepository {

    private final CommodityMapper commodityMapper;

    /**
     * 判断该 SKU 是否已添加为直播商品。
     *
     * @param skuId SKU 主键
     * @return 是否已添加
     */
    public boolean existsBySkuId(String skuId) {
        return commodityMapper.selectCount(new LambdaQueryWrapper<Commodity>().eq(Commodity::getSkuId, skuId)) > 0;
    }

    /**
     * 按微信直播商品 ID + 店铺删除直播商品。
     *
     * @param liveGoodsId 微信直播商品 ID
     * @param storeId     店铺 ID
     * @return 影响行数
     */
    public int deleteByLiveGoodsIdAndStore(String liveGoodsId, String storeId) {
        return commodityMapper.delete(new LambdaQueryWrapper<Commodity>()
                .eq(Commodity::getLiveGoodsId, liveGoodsId)
                .eq(Commodity::getStoreId, storeId));
    }

    /**
     * 按微信直播商品 ID 更新审核状态。
     *
     * @param liveGoodsId 微信直播商品 ID
     * @param auditStatus 审核状态
     * @return 影响行数
     */
    public int updateAuditStatus(String liveGoodsId, String auditStatus) {
        return commodityMapper.update(
                null,
                new LambdaUpdateWrapper<Commodity>()
                        .eq(Commodity::getLiveGoodsId, liveGoodsId)
                        .set(Commodity::getAuditStatus, auditStatus));
    }
}
