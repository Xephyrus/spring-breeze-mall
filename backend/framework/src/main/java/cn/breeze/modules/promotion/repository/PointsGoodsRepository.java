package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.PointsGoods;
import cn.breeze.modules.promotion.mapper.PointsGoodsMapper;
import org.springframework.stereotype.Repository;

/**
 * PointsGoods 促销数据访问（通用促销 CRUD，复用 {@link PromotionRepository}）。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@Repository
public class PointsGoodsRepository extends PromotionRepository<PointsGoods> {

    /**
     * 构造器。
     *
     * @param mapper PointsGoods Mapper
     */
    public PointsGoodsRepository(PointsGoodsMapper mapper) {
        super(mapper);
    }
}
