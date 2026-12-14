package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.GoodsSearchParam;
import cn.breeze.modules.goods.mapper.GoodsSearchParamMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品搜索参数（检索文档）数据访问。
 *
 * <p>重建语义是「按商品整体替换」：先删掉该商品的旧记录，再批量写入新记录。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class GoodsSearchParamRepository {

    private final GoodsSearchParamMapper goodsSearchParamMapper;

    /**
     * 删除某商品的搜索参数。
     *
     * @param goodsId 商品 ID
     * @return 删除行数
     */
    public int deleteByGoodsId(String goodsId) {
        return goodsSearchParamMapper.delete(
                Wrappers.<GoodsSearchParam>lambdaQuery().eq(GoodsSearchParam::getGoodsId, goodsId));
    }

    /**
     * 批量写入搜索参数。
     *
     * @param rows 记录列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<GoodsSearchParam> rows) {
        if (rows == null || rows.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (GoodsSearchParam row : rows) {
            inserted += goodsSearchParamMapper.insert(row);
        }
        return inserted == rows.size();
    }
}
