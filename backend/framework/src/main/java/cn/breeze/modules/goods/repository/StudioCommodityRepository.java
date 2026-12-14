package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.StudioCommodity;
import cn.breeze.modules.goods.mapper.StudioCommodityMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 直播间-商品关联数据访问。
 *
 * <p>关联表只承载「某直播间挂了某商品」这一事实，所有操作都是按（直播间, 商品）定位。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StudioCommodityRepository {

    private final StudioCommodityMapper studioCommodityMapper;

    /**
     * 判断直播间是否已关联该商品。
     *
     * @param roomId  直播间号
     * @param goodsId 直播间商品 ID
     * @return 是否已关联
     */
    public boolean existsByRoomAndGoods(Integer roomId, Integer goodsId) {
        return studioCommodityMapper.selectCount(new LambdaQueryWrapper<StudioCommodity>()
                        .eq(StudioCommodity::getRoomId, roomId)
                        .eq(StudioCommodity::getGoodsId, goodsId))
                > 0;
    }

    /**
     * 解除直播间与商品的关联。
     *
     * @param roomId  直播间号
     * @param goodsId 直播间商品 ID
     * @return 影响行数
     */
    public int deleteByRoomAndGoods(Integer roomId, Integer goodsId) {
        QueryWrapper<StudioCommodity> wrapper =
                new QueryWrapper<StudioCommodity>().eq("room_id", roomId).eq("goods_id", goodsId);
        return studioCommodityMapper.delete(wrapper);
    }

    /**
     * 新增直播间-商品关联。
     *
     * @param studioCommodity 关联
     * @return 是否成功
     */
    public boolean insert(StudioCommodity studioCommodity) {
        return studioCommodityMapper.insert(studioCommodity) > 0;
    }
}
