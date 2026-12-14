package cn.breeze.modules.live.repository;

import cn.breeze.modules.live.entity.dos.LiveGoods;
import cn.breeze.modules.live.mapper.LiveGoodsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 直播间商品数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class LiveGoodsRepository {

    private final LiveGoodsMapper liveGoodsMapper;

    /**
     * 按直播间查商品，创建时间倒序（买家端列表）。
     *
     * @param liveRoomId 直播间主键
     * @return 商品列表
     */
    public List<LiveGoods> listByRoomIdOrderByCreateTimeDesc(String liveRoomId) {
        return liveGoodsMapper.selectList(new LambdaQueryWrapper<LiveGoods>()
                .eq(LiveGoods::getLiveRoomId, liveRoomId)
                .orderByDesc(LiveGoods::getCreateTime));
    }

    /**
     * 按直播间查商品（缓存穿透后的回源，不排序）。
     *
     * @param liveRoomId 直播间主键
     * @return 商品列表
     */
    public List<LiveGoods> listByRoomId(String liveRoomId) {
        return liveGoodsMapper.selectList(new LambdaQueryWrapper<LiveGoods>().eq(LiveGoods::getLiveRoomId, liveRoomId));
    }

    /**
     * 按 SKU 查直播间商品（下单后累计销量用）。
     *
     * @param skuIds SKU 主键集合
     * @return 商品列表
     */
    public List<LiveGoods> listBySkuIds(Collection<String> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return List.of();
        }
        return liveGoodsMapper.selectList(new LambdaQueryWrapper<LiveGoods>().in(LiveGoods::getSkuId, skuIds));
    }

    /**
     * 批量设置显示/隐藏。
     *
     * @param ids  商品主键集合
     * @param show true 表示显示（hide_flag = true）
     * @return 影响行数
     */
    public int updateHideFlag(Collection<String> ids, boolean show) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return liveGoodsMapper.update(
                null,
                new LambdaUpdateWrapper<LiveGoods>().in(LiveGoods::getId, ids).set(LiveGoods::getHideFlag, show));
    }

    /**
     * 取消直播间内所有商品的推荐状态（设置新推荐前调用）。
     *
     * <p>「一个直播间最多一个推荐商品」是业务不变量，所以清理范围是**整个直播间**，
     * 不是只清理"当前已推荐的"——后者在并发下会漏。
     *
     * @param liveRoomId 直播间主键
     * @return 影响行数
     */
    public int clearRecommendByRoomId(String liveRoomId) {
        return liveGoodsMapper.update(
                null,
                new LambdaUpdateWrapper<LiveGoods>()
                        .eq(LiveGoods::getLiveRoomId, liveRoomId)
                        .set(LiveGoods::getRecommend, false));
    }

    /**
     * 下单后累加直播间商品的「下单次数」与「购买数量」。
     *
     * <p>用 SQL 自增而不是「读出来加完写回」：同一 SKU 并发下单会丢更新，
     * 表现为直播间的销量数字比实际少。
     *
     * @param skuId SKU 主键
     * @param num   本单购买数量
     * @return 影响行数
     */
    public int increaseOrderStats(String skuId, int num) {
        return liveGoodsMapper.update(
                null,
                new LambdaUpdateWrapper<LiveGoods>()
                        .eq(LiveGoods::getSkuId, skuId)
                        .setSql("order_num = IFNULL(order_num, 0) + 1")
                        .setSql("buy_count = IFNULL(buy_count, 0) + " + num));
    }

    /**
     * 批量写入直播商品。
     *
     * @param goodsList 商品列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<LiveGoods> goodsList) {
        if (goodsList == null || goodsList.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (LiveGoods goods : goodsList) {
            inserted += liveGoodsMapper.insert(goods);
        }
        return inserted == goodsList.size();
    }

    /**
     * 按主键集合批量删除直播商品。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(java.util.Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return liveGoodsMapper.deleteByIds(ids) > 0 ? ids.size() : 0;
    }

    /**
     * 按主键查询直播商品。
     *
     * @param id 主键
     * @return 商品（不存在时为空）
     */
    public java.util.Optional<LiveGoods> findById(String id) {
        return java.util.Optional.ofNullable(liveGoodsMapper.selectById(id));
    }

    /**
     * 按主键更新直播商品。
     *
     * @param liveGoods 商品
     * @return 是否成功
     */
    public boolean updateById(LiveGoods liveGoods) {
        return liveGoodsMapper.updateById(liveGoods) > 0;
    }
}
