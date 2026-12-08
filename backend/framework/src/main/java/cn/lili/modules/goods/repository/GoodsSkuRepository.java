package cn.lili.modules.goods.repository;

import cn.lili.modules.goods.entity.dos.GoodsSku;
import cn.lili.modules.goods.mapper.GoodsSkuMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品 SKU 数据访问。
 *
 * <p>goods 域的第一个 Repository：先只收「按商品查有效 SKU」这一条被外域（预约）反复使用的查询。
 * 以前预约域自己 `skuMapper.selectList(...)` 拼条件，等于跨域直接查别人的表，
 * 条件（`goods_id + store_id + delete_flag = 0`）也只有预约域知道。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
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
}
