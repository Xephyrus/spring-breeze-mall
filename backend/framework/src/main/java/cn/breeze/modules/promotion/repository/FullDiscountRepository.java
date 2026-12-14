package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.FullDiscount;
import cn.breeze.modules.promotion.mapper.FullDiscountMapper;
import org.springframework.stereotype.Repository;

/**
 * FullDiscount 促销数据访问（通用促销 CRUD，复用 {@link PromotionRepository}）。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@Repository
public class FullDiscountRepository extends PromotionRepository<FullDiscount> {

    /**
     * 构造器。
     *
     * @param mapper FullDiscount Mapper
     */
    public FullDiscountRepository(FullDiscountMapper mapper) {
        super(mapper);
    }
}
