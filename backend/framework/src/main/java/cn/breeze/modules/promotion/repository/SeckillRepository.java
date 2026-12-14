package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.Seckill;
import cn.breeze.modules.promotion.mapper.SeckillMapper;
import org.springframework.stereotype.Repository;

/**
 * Seckill 促销数据访问（通用促销 CRUD，复用 {@link PromotionRepository}）。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@Repository
public class SeckillRepository extends PromotionRepository<Seckill> {

    /**
     * 构造器。
     *
     * @param mapper Seckill Mapper
     */
    public SeckillRepository(SeckillMapper mapper) {
        super(mapper);
    }
}
