package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.GoodsGroupGoods;
import cn.breeze.modules.goods.mapper.GoodsGroupGoodsMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品分组-商品关联数据访问。
 *
 * <p>更新语义是「重设选中商品的分组」：先按商品删掉旧关联，再按新分组批量写入；
 * 未选中的商品不受影响——所以这里没有「按分组整体删除」的方法。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class GoodsGroupGoodsRepository {

    private final GoodsGroupGoodsMapper goodsGroupGoodsMapper;

    /**
     * 统计分组下的商品数量。
     *
     * @param groupId 分组 ID
     * @return 数量
     */
    public long countByGroupId(String groupId) {
        return goodsGroupGoodsMapper.selectCount(
                Wrappers.<GoodsGroupGoods>lambdaQuery().eq(GoodsGroupGoods::getGroupId, groupId));
    }

    /**
     * 删除指定商品的现有分组关联（只影响这些商品）。
     *
     * @param goodsIds 商品 ID 集合
     * @return 删除行数
     */
    public int deleteByGoodsIds(Collection<String> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return 0;
        }
        return goodsGroupGoodsMapper.delete(
                Wrappers.<GoodsGroupGoods>lambdaQuery().in(GoodsGroupGoods::getGoodsId, goodsIds));
    }

    /**
     * 批量写入分组-商品关联。
     *
     * @param list 关联列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<GoodsGroupGoods> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (GoodsGroupGoods rel : list) {
            inserted += goodsGroupGoodsMapper.insert(rel);
        }
        return inserted == list.size();
    }
}
